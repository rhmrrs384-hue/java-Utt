package uttt.game;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;

import uttt.UTTTFactory;
import uttt.utils.Move;
import uttt.utils.Symbol;
import uttt.utils.SimpleJson;

/**
 * Lifsts {@link PlayerInterface} AI to a remote UTTT game server.
 * <p>
 * Entry points: {@link #hostGame}, {@link #joinGame},{@link #challengeOpponent}, {@link #quickMatch}
 * Games are played via the {@code playFromTicket} helper.
 * {@link #runAsOpenOpponent} stays online and plays each spawned game on a worker thread.
 * Configuration via {@link GameOptions} object
 */
public class ServerAIAdapter {

    private final Function<Symbol, PlayerInterface> aiFactory;
    // Mutable so we can rebase to the final URL after an http -> https redirect.
    private String httpBase;
    private String wsBase;
    private final String username;
    private final String token; // null when tokens disabled

    private final HttpClient http = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    public ServerAIAdapter(Function<Symbol, PlayerInterface> aiFactory,
            String serverUrl, String username, String token) {
        this.aiFactory = aiFactory;
        this.username = username;
        this.token = token;
        rebase(serverUrl.replaceAll("/$", ""));
    }

    private void rebase(String newBase) {
        if (newBase == null || newBase.equals(httpBase))
            return;
        if (httpBase != null) {
            System.out.println("[adapter] rebasing " + httpBase + " -> " + newBase);
        }
        this.httpBase = newBase;
        this.wsBase = newBase.startsWith("https")
                ? "wss" + newBase.substring(5)
                : "ws" + newBase.substring(4);
    }

    // ---------------- Options ----------------

    /** All options for any mode. Each field is ignored where it doesn't apply. */
    public static class GameOptions {
        public boolean publicGame = true;
        public String password = null;
        public Long moveTimeoutMs = null;
        public Symbol hostSymbol = Symbol.CROSS;
        // Opponent caps. null (or <= 0) means unlimited.
        public Integer maxParallel = null;
        public Integer maxTotal = null;

        public GameOptions publicGame(boolean v) {
            this.publicGame = v;
            return this;
        }

        public GameOptions password(String v) {
            this.password = v;
            return this;
        }

        public GameOptions moveTimeoutMs(long v) {
            this.moveTimeoutMs = v;
            return this;
        }

        public GameOptions hostSymbol(Symbol s) {
            this.hostSymbol = s;
            return this;
        }

        public GameOptions maxParallel(int v) {
            this.maxParallel = v;
            return this;
        }

        public GameOptions maxTotal(int v) {
            this.maxTotal = v;
            return this;
        }
    }

    // ---------------- Entry points ----------------

    /** Create a one-off game and play it as host. Blocks until game_over. */
    public Symbol hostGame(GameOptions o) throws Exception {
        Map<String, Object> body = baseBody();
        body.put("isPublic", o.publicGame);
        body.put("hostSymbol", o.hostSymbol == Symbol.CIRCLE ? "O" : "X");
        if (o.password != null)
            body.put("password", o.password);
        if (o.moveTimeoutMs != null)
            body.put("moveTimeoutMs", o.moveTimeoutMs);
        Map<String, Object> r = postJson("/api/games", body);
        return playFromTicket(SimpleJson.asStr(r.get("gameId")),
                SimpleJson.asStr(r.get("hostTicket")), "host");
    }

    /** Join an existing game as guest. Blocks until game_over. */
    public Symbol joinGame(String gameId, String password) throws Exception {
        Map<String, Object> body = baseBody();
        if (password != null)
            body.put("password", password);
        Map<String, Object> r = postJson("/api/games/" + gameId + "/join", body);
        return playFromTicket(gameId, SimpleJson.asStr(r.get("guestTicket")), "guest");
    }

    /** Challenge an open opponent. Server creates the game; we play as guest. */
    public Symbol challengeOpponent(String opponentId, String password) throws Exception {
        Map<String, Object> body = baseBody();
        if (password != null)
            body.put("password", password);
        Map<String, Object> r = postJson("/api/opponents/" + opponentId + "/challenge", body);
        return playFromTicket(SimpleJson.asStr(r.get("gameId")),
                SimpleJson.asStr(r.get("guestTicket")), "guest");
    }

    /** Let the server decide whether to join or host. */
    public Symbol quickMatch(Long moveTimeoutMs) throws Exception {
        Map<String, Object> body = baseBody();
        if (moveTimeoutMs != null)
            body.put("moveTimeoutMs", moveTimeoutMs);
        Map<String, Object> r = postJson("/api/quickmatch", body);
        return playFromTicket(SimpleJson.asStr(r.get("gameId")),
                SimpleJson.asStr(r.get("ticket")),
                SimpleJson.asStr(r.get("role")));
    }

    /**
     * Register as an open opponent and serve challenges. Blocks until
     * {@code maxTotal} games have finished, or forever if unlimited.
     */
    public void runAsOpenOpponent(GameOptions o) throws Exception {
        Map<String, Object> body = baseBody();
        body.put("isPublic", o.publicGame);
        if (o.password != null)
            body.put("password", o.password);
        if (o.moveTimeoutMs != null)
            body.put("moveTimeoutMs", o.moveTimeoutMs);
        if (o.maxParallel != null && o.maxParallel > 0)
            body.put("maxParallel", (long) o.maxParallel);
        if (o.maxTotal != null && o.maxTotal > 0)
            body.put("maxTotal", (long) o.maxTotal);
        Map<String, Object> r = postJson("/api/opponents", body);
        String opponentId = SimpleJson.asStr(r.get("opponentId"));
        String controlTicket = SimpleJson.asStr(r.get("controlTicket"));
        int maxTotal = (o.maxTotal != null && o.maxTotal > 0) ? o.maxTotal : Integer.MAX_VALUE;
        runOpponentLoop(opponentId, controlTicket, maxTotal);
    }

    // ---------------- Shared play loop ----------------

    private Symbol playFromTicket(String gameId, String ticket, String role) throws Exception {
        MsgQueue q = openWs("/ws?gameId=" + gameId + "&ticket=" + ticket + "&role=" + role);
        Symbol mySymbol = null;
        PlayerInterface ai = null;
        while (true) {
            String raw = q.take();
            if (raw == null)
                throw new IllegalStateException("server closed before game_over");
            Map<String, Object> m = SimpleJson.asObj(SimpleJson.parse(raw));
            String type = SimpleJson.asStr(m.get("type"));
            switch (type) {
                case "hello":
                    mySymbol = parseSymbol(SimpleJson.asStr(m.get("symbol")));
                    ai = aiFactory.apply(mySymbol);
                    System.out.println("[" + role + "] hello: symbol=" + mySymbol
                            + " opponent=" + m.get("opponentName")
                            + " timeoutMs=" + m.get("moveTimeoutMs"));
                    break;
                case "your_turn": {
                    if (ai == null)
                        throw new IllegalStateException("your_turn before hello");
                    SimulatorInterface sim = stateToSimulator(SimpleJson.asObj(m.get("state")));
                    Move mv = ai.getPlayerMove(sim, null);
                    Map<String, Object> out = new LinkedHashMap<>();
                    out.put("type", "move");
                    out.put("gameId", gameId);
                    out.put("boardIndex", (long) mv.getBoardIndex());
                    out.put("markIndex", (long) mv.getMarkIndex());
                    q.send(SimpleJson.stringify(out));
                    break;
                }
                case "state":
                    break;
                case "game_over": {
                    Symbol winner = parseSymbol(SimpleJson.asStr(m.get("winner")));
                    System.out.println("[" + role + "] game over: winner=" + winner
                            + " reason=" + m.get("reason"));
                    q.close("done");
                    return winner;
                }
                case "error":
                    System.err.println("[" + role + "] server error: " + m.get("message"));
                    break;
                default:
                    System.err.println("[" + role + "] unknown message type: " + type);
            }
        }
    }

    private void runOpponentLoop(String opponentId, String controlTicket, int maxTotal) throws Exception {
        MsgQueue ctl = openWs("/ws?opponentId=" + opponentId + "&ticket=" + controlTicket + "&role=opponent");
        System.out.println("[opponent] control socket open");
        List<Thread> workers = new ArrayList<>();
        // Drain messages on the calling thread; spawn a worker per challenge.
        // The server caps spawns at our maxTotal, so we just keep listening
        // until the socket closes (or until we've locally hit the cap).
        while (workers.size() < maxTotal) {
            String raw = ctl.take();
            if (raw == null)
                break;
            Map<String, Object> m = SimpleJson.asObj(SimpleJson.parse(raw));
            String type = SimpleJson.asStr(m.get("type"));
            if ("opponent_new_game".equals(type)) {
                String gameId = SimpleJson.asStr(m.get("gameId"));
                String hostTicket = SimpleJson.asStr(m.get("hostTicket"));
                Thread t = new Thread(() -> {
                    try {
                        playFromTicket(gameId, hostTicket, "host");
                    } catch (Exception e) {
                        System.err.println("[opponent] game " + gameId + " failed: " + e);
                    }
                }, "uttt-opp-" + gameId);
                t.start();
                workers.add(t);
            } else if ("error".equals(type)) {
                System.err.println("[opponent] server error: " + m.get("message"));
            }
        }
        ctl.close("done");
        for (Thread t : workers)
            t.join();
    }

    // ---------------- WebSocket helper ----------------

    /** Bidirectional message channel: queued inbound text, send method, close. */
    private static final class MsgQueue implements WebSocket.Listener {
        final BlockingQueue<String> in = new ArrayBlockingQueue<>(64);
        final StringBuilder partial = new StringBuilder();
        final AtomicBoolean closed = new AtomicBoolean(false);
        WebSocket ws;

        void send(String json) {
            ws.sendText(json, true);
        }

        void close(String reason) {
            ws.sendClose(WebSocket.NORMAL_CLOSURE, reason);
        }

        String take() throws InterruptedException {
            while (true) {
                String s = in.poll(1, TimeUnit.SECONDS);
                if (s != null)
                    return s;
                if (closed.get() && in.isEmpty())
                    return null;
            }
        }

        @Override
        public void onOpen(WebSocket w) {
            w.request(1);
        }

        @Override
        public CompletionStage<?> onText(WebSocket w, CharSequence data, boolean last) {
            partial.append(data);
            if (last) {
                in.offer(partial.toString());
                partial.setLength(0);
            }
            w.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onClose(WebSocket w, int code, String reason) {
            closed.set(true);
            return null;
        }

        @Override
        public void onError(WebSocket w, Throwable err) {
            closed.set(true);
        }
    }

    private MsgQueue openWs(String wsPath) throws Exception {
        MsgQueue q = new MsgQueue();
        URI uri = URI.create(wsBase + wsPath);
        q.ws = http.newWebSocketBuilder().buildAsync(uri, q).get();
        return q;
    }

    // ---------------- Helpers ----------------

    private Map<String, Object> baseBody() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("username", username);
        if (token != null)
            body.put("token", token);
        return body;
    }

    private Map<String, Object> postJson(String path, Map<String, Object> body) throws Exception {
        String json = SimpleJson.stringify(body);
        for (int attempt = 0; attempt < 2; attempt++) {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(httpBase + path))
                    .version(HttpClient.Version.HTTP_1_1)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            int code = resp.statusCode();
            if (code >= 300 && code < 400 && attempt == 0) {
                String loc = resp.headers().firstValue("Location").orElse(null);
                if (loc != null) {
                    URI target = URI.create(loc);
                    if (target.getScheme() != null && target.getAuthority() != null) {
                        rebase(target.getScheme() + "://" + target.getAuthority());
                        continue;
                    }
                }
            }
            if (code / 100 != 2) {
                throw new IllegalStateException("POST " + path + " -> " + code + " " + resp.body());
            }
            URI finalUri = resp.uri();
            if (finalUri != null && finalUri.getScheme() != null && finalUri.getAuthority() != null) {
                rebase(finalUri.getScheme() + "://" + finalUri.getAuthority());
            }
            return SimpleJson.asObj(SimpleJson.parse(resp.body()));
        }
        throw new IllegalStateException("POST " + path + " failed after redirect retry");
    }

    private static Symbol parseSymbol(String s) {
        if ("X".equals(s))
            return Symbol.CROSS;
        if ("O".equals(s))
            return Symbol.CIRCLE;
        return Symbol.EMPTY;
    }

    private static SimulatorInterface stateToSimulator(Map<String, Object> state) {
        SimulatorInterface sim = UTTTFactory.createSimulator();
        List<Object> boards = SimpleJson.asArr(state.get("boards"));
        BoardInterface[] outBoards = new BoardInterface[9];
        for (int i = 0; i < 9; i++) {
            List<Object> cells = SimpleJson.asArr(boards.get(i));
            BoardInterface b = UTTTFactory.createBoard();
            MarkInterface[] marks = new MarkInterface[9];
            for (int j = 0; j < 9; j++) {
                marks[j] = UTTTFactory.createMark(parseSymbol(SimpleJson.asStr(cells.get(j))), j);
            }
            b.setMarks(marks);
            outBoards[i] = b;
        }
        sim.setBoards(outBoards);
        sim.setCurrentPlayerSymbol(parseSymbol(SimpleJson.asStr(state.get("current"))));
        sim.setIndexNextBoard((int) SimpleJson.asLong(state.get("nextBoard")));
        return sim;
    }
}
