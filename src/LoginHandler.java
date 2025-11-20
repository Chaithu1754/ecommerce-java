import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.sql.*;
import java.util.*;

public class LoginHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            String html = "<html><body>"
                        + "<h3>Login</h3>"
                        + "<form method='post' action='/login'>"
                        + "Username: <input name='username'/><br>"
                        + "Password: <input type='password' name='password'/><br>"
                        + "<input type='submit' value='Login'/>"
                        + "</form>"
                        + "<a href='/'>Home</a>"
                        + "</body></html>";
            Utils.sendHtml(exchange, html);
            return;
        }

        try {
            Map<String, String> params = Utils.parsePostParams(exchange);
            String username = params.get("username");
            String password = params.get("password");

            String message;
            try (Connection conn = Database.getConnection()) {
                String sql = "SELECT id FROM users WHERE username=? AND password=?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, username);
                    ps.setString(2, password);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            int userId = rs.getInt("id");
                            String sessionId = Utils.getSessionId(exchange);
                            if (sessionId == null) {
                                sessionId = SessionManager.createSession();
                                exchange.getResponseHeaders().add("Set-Cookie", "SESSIONID=" + sessionId + "; Path=/");
                            }
                            SessionManager.setUser(sessionId, userId);
                            message = "Login successful. <a href='/products'>Go to Products</a>";
                        } else {
                            message = "Invalid credentials.";
                        }
                    }
                }
            }
            Utils.sendHtml(exchange, wrap(message));
        } catch (Exception ex) {
            Utils.sendHtml(exchange, wrap("Error: " + ex.getMessage()));
        }
    }

    private String wrap(String m) {
        return "<html><body>" + m + "<br><a href='/'>Home</a></body></html>";
    }
}
