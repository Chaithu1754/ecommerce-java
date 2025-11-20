import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {
    private static final Map<String, Map<String, Object>> sessions = new ConcurrentHashMap<>();

    public static String createSession() {
        String id = UUID.randomUUID().toString();
        Map<String, Object> data = new HashMap<>();
        data.put("cart", new HashMap<Integer, Integer>());
        sessions.put(id, data);
        return id;
    }

    public static Map<String, Object> getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    public static void setUser(String sessionId, int userId) {
        Map<String, Object> s = sessions.get(sessionId);
        if (s != null) s.put("userId", userId);
    }

    public static Integer getUserId(String sessionId) {
        Map<String, Object> s = sessions.get(sessionId);
        if (s == null) return null;
        Object o = s.get("userId");
        return o == null ? null : (Integer)o;
    }

    @SuppressWarnings("unchecked")
    public static Map<Integer, Integer> getCart(String sessionId) {
        Map<String, Object> s = sessions.get(sessionId);
        if (s == null) return null;
        return (Map<Integer, Integer>) s.get("cart");
    }
}
