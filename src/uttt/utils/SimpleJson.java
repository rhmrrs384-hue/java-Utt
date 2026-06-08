package uttt.utils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Self-contained JSON parser/serializer.
 * Alternative to Jackson/Gson.
 * Parses Long, Double, ArrayList, LinkedHashMap
 */
public final class SimpleJson {

    private SimpleJson() {
    }

    public static Object parse(String s) {
        Parser p = new Parser(s);
        Object v = p.readValue();
        p.skipWs();
        if (p.pos < p.src.length())
            throw new IllegalArgumentException("trailing input at " + p.pos);
        return v;
    }

    public static String stringify(Object v) {
        StringBuilder sb = new StringBuilder();
        writeValue(sb, v);
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private static void writeValue(StringBuilder sb, Object v) {
        if (v == null) {
            sb.append("null");
            return;
        }
        if (v instanceof String) {
            writeString(sb, (String) v);
            return;
        }
        if (v instanceof Number || v instanceof Boolean) {
            sb.append(v);
            return;
        }
        if (v instanceof Map) {
            sb.append('{');
            boolean first = true;
            for (Map.Entry<String, Object> e : ((Map<String, Object>) v).entrySet()) {
                if (!first)
                    sb.append(',');
                first = false;
                writeString(sb, e.getKey());
                sb.append(':');
                writeValue(sb, e.getValue());
            }
            sb.append('}');
            return;
        }
        if (v instanceof List) {
            sb.append('[');
            boolean first = true;
            for (Object o : (List<?>) v) {
                if (!first)
                    sb.append(',');
                first = false;
                writeValue(sb, o);
            }
            sb.append(']');
            return;
        }
        throw new IllegalArgumentException("cannot serialize " + v.getClass());
    }

    private static void writeString(StringBuilder sb, String s) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20)
                        sb.append(String.format("\\u%04x", (int) c));
                    else
                        sb.append(c);
            }
        }
        sb.append('"');
    }

    private static final class Parser {
        final String src;
        int pos = 0;

        Parser(String s) {
            this.src = s;
        }

        void skipWs() {
            while (pos < src.length() && Character.isWhitespace(src.charAt(pos)))
                pos++;
        }

        char peek() {
            skipWs();
            if (pos >= src.length())
                throw new IllegalArgumentException("unexpected EOF");
            return src.charAt(pos);
        }

        Object readValue() {
            char c = peek();
            if (c == '"')
                return readString();
            if (c == '{')
                return readObject();
            if (c == '[')
                return readArray();
            if (c == 't' || c == 'f')
                return readBool();
            if (c == 'n') {
                expect("null");
                return null;
            }
            return readNumber();
        }

        void expect(String w) {
            if (!src.startsWith(w, pos))
                throw new IllegalArgumentException("expected " + w + " at " + pos);
            pos += w.length();
        }

        Boolean readBool() {
            if (src.startsWith("true", pos)) {
                pos += 4;
                return Boolean.TRUE;
            }
            if (src.startsWith("false", pos)) {
                pos += 5;
                return Boolean.FALSE;
            }
            throw new IllegalArgumentException("bad literal at " + pos);
        }

        String readString() {
            if (src.charAt(pos) != '"')
                throw new IllegalArgumentException("expected '\"' at " + pos);
            pos++;
            StringBuilder sb = new StringBuilder();
            while (pos < src.length()) {
                char c = src.charAt(pos++);
                if (c == '"')
                    return sb.toString();
                if (c == '\\') {
                    char esc = src.charAt(pos++);
                    switch (esc) {
                        case '"':
                            sb.append('"');
                            break;
                        case '\\':
                            sb.append('\\');
                            break;
                        case '/':
                            sb.append('/');
                            break;
                        case 'b':
                            sb.append('\b');
                            break;
                        case 'f':
                            sb.append('\f');
                            break;
                        case 'n':
                            sb.append('\n');
                            break;
                        case 'r':
                            sb.append('\r');
                            break;
                        case 't':
                            sb.append('\t');
                            break;
                        case 'u':
                            sb.append((char) Integer.parseInt(src.substring(pos, pos + 4), 16));
                            pos += 4;
                            break;
                        default:
                            throw new IllegalArgumentException("bad escape at " + pos);
                    }
                } else
                    sb.append(c);
            }
            throw new IllegalArgumentException("unterminated string");
        }

        Number readNumber() {
            int start = pos;
            if (src.charAt(pos) == '-')
                pos++;
            while (pos < src.length() && "0123456789.eE+-".indexOf(src.charAt(pos)) >= 0)
                pos++;
            String tok = src.substring(start, pos);
            if (tok.contains(".") || tok.contains("e") || tok.contains("E"))
                return Double.parseDouble(tok);
            return Long.parseLong(tok);
        }

        Map<String, Object> readObject() {
            expect("{");
            Map<String, Object> m = new LinkedHashMap<>();
            skipWs();
            if (peek() == '}') {
                pos++;
                return m;
            }
            while (true) {
                skipWs();
                String key = readString();
                skipWs();
                if (src.charAt(pos++) != ':')
                    throw new IllegalArgumentException("expected ':' at " + pos);
                Object v = readValue();
                m.put(key, v);
                skipWs();
                char c = src.charAt(pos++);
                if (c == '}')
                    return m;
                if (c != ',')
                    throw new IllegalArgumentException("expected ',' or '}' at " + pos);
            }
        }

        List<Object> readArray() {
            expect("[");
            List<Object> l = new ArrayList<>();
            skipWs();
            if (peek() == ']') {
                pos++;
                return l;
            }
            while (true) {
                Object v = readValue();
                l.add(v);
                skipWs();
                char c = src.charAt(pos++);
                if (c == ']')
                    return l;
                if (c != ',')
                    throw new IllegalArgumentException("expected ',' or ']' at " + pos);
            }
        }
    }

    // Convenience accessors.
    @SuppressWarnings("unchecked")
    public static Map<String, Object> asObj(Object v) {
        return (Map<String, Object>) v;
    }

    @SuppressWarnings("unchecked")
    public static List<Object> asArr(Object v) {
        return (List<Object>) v;
    }

    public static String asStr(Object v) {
        return v == null ? null : (String) v;
    }

    public static long asLong(Object v) {
        if (v instanceof Long)
            return (Long) v;
        if (v instanceof Double)
            return ((Double) v).longValue();
        if (v instanceof Integer)
            return (Integer) v;
        throw new IllegalArgumentException("not a number: " + v);
    }

    public static boolean asBool(Object v) {
        return Boolean.TRUE.equals(v);
    }
}
