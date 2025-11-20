import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Utils {
    public static Map<String, String> parsePostParams(HttpExchange exchange) throws IOException {
        InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
        BufferedReader br = new BufferedReader(isr);
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        String raw = sb.toString();
        Map<String, String> map = new HashMap<>();
        if (raw.isEmpty()) return map;
        String[] pairs = raw.split("&");
        for (String p : pairs) {
            String[] kv = p.split("=", 2);
            String k = decode(kv[0]);
            String v = kv.length > 1 ? decode(kv[1]) : "";
            map.put(k, v);
        }
        return map;
    }

    private static String decode(String s) {
        return java.net.URLDecoder.decode(s, StandardCharsets.UTF_8);
    }

    public static String getSessionId(HttpExchange exchange) {
        List<String> cookies = exchange.getRequestHeaders().get("Cookie");
        if (cookies == null) return null;
        for (String c : cookies) {
            String[] parts = c.split(";");
            for (String p : parts) {
                p = p.trim();
                if (p.startsWith("SESSIONID=")) {
                    return p.substring("SESSIONID=".length());
                }
            }
        }
        return null;
    }

    public static String getOrCreateSession(HttpExchange exchange) {
        String sessionId = getSessionId(exchange);
        if (sessionId == null) {
            sessionId = SessionManager.createSession();
            exchange.getResponseHeaders().add("Set-Cookie", "SESSIONID=" + sessionId + "; Path=/");
        }
        return sessionId;
    }

    public static void sendHtml(com.sun.net.httpserver.HttpExchange e, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        e.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        e.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = e.getResponseBody()) {
            os.write(bytes);
        }
    }
}
