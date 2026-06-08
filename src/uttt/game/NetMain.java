package uttt.game;

import uttt.UTTTFactory;
import uttt.game.ServerAIAdapter.GameOptions;
import uttt.utils.Symbol;

import java.util.function.Function;

public class NetMain {

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.err.println("usage: java -cp bin uttt.game.NetMain host|join|challenge|quick|opp [options]");
            System.exit(64);
        }
        String mode = args[0];
        String server = "https://uttt.neuralcoder.de";
        String user = "anon";
        String token = null;
        String gameId = null;
        String opponentId = null;
        String password = null;
        Integer parallel = null;
        Integer total = null;
        boolean publicGame = true;
        Long timeoutMs = null;
        String ai = "random";
        for (int i = 1; i < args.length; i++) {
            switch (args[i]) {
                case "--server":
                    server = args[++i];
                    break;
                case "--user":
                    user = args[++i];
                    break;
                case "--token":
                    token = args[++i];
                    break;
                case "--game":
                    gameId = args[++i];
                    break;
                case "--opponent":
                    opponentId = args[++i];
                    break;
                case "--password":
                    password = args[++i];
                    break;
                case "--parallel":
                    parallel = Integer.parseInt(args[++i]);
                    break;
                case "--total":
                    total = Integer.parseInt(args[++i]);
                    break;
                case "--hidden":
                    publicGame = false;
                    break;
                case "--timeout":
                    timeoutMs = Long.parseLong(args[++i]);
                    break;
                case "--ai":
                    ai = args[++i];
                    break;
                default:
                    System.err.println("unknown flag " + args[i]);
                    System.exit(64);
            }
        }
        Function<Symbol, PlayerInterface> factory = pickAi(ai);
        ServerAIAdapter adapter = new ServerAIAdapter(factory, server, user, token);

        GameOptions o = new GameOptions().publicGame(publicGame);
        if (password != null)
            o.password(password);
        if (timeoutMs != null)
            o.moveTimeoutMs(timeoutMs);
        if (parallel != null)
            o.maxParallel(parallel);
        if (total != null)
            o.maxTotal(total);

        switch (mode) {
            case "host":
                adapter.hostGame(o);
                break;
            case "join":
                if (gameId == null) {
                    System.err.println("--game required for join");
                    System.exit(64);
                }
                adapter.joinGame(gameId, password);
                break;
            case "challenge":
                if (opponentId == null) {
                    System.err.println("--opponent required for challenge");
                    System.exit(64);
                }
                adapter.challengeOpponent(opponentId, password);
                break;
            case "quick":
                adapter.quickMatch(timeoutMs);
                break;
            case "opp":
                adapter.runAsOpenOpponent(o);
                break;
            default:
                System.err.println("unknown mode " + mode);
                System.exit(64);
        }
    }

    private static Function<Symbol, PlayerInterface> pickAi(String name) {
        switch (name) {
            // case "random": return sym -> new RandomPlayer(sym, 42);
            // case "mcts": return MCTSPlayer::new;
            // default: throw new IllegalArgumentException("unknown --ai " + name);
            default:
                return sym -> UTTTFactory.createBonusPlayer(sym);
        }
    }
}
