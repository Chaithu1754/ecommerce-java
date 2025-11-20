import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.sql.*;
import java.util.*;

public class RegisterHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            String html = "<html><body>"
                        + "<h3>Register</h3>"
                        + "<form method='post' action='/register'>"
                        + "Username: <input name='username'/><br>"
                        + "Password: <input type='password' name='password'/><br>"
                        + "<input type='submit' value='Register'/>"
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
            if (username == null || password == null || username.isEmpty() || password.isEmpty()) {
                message = "Please enter username and password.";
                Utils.sendHtml(exchange, wrap(message));
                return;
            }

            try (Connection conn = Database.getConnection()) {
                String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, username);
                    ps.setString(2, password);
                    ps.executeUpdate();
                    message = "Registration successful. <a href='/login'>Login</a>";
                } catch (SQLException e) {
                    message = "Username may already exist. Try another username.";
                }
            } catch (SQLException e) {
                message = "DB error: " + e.getMessage();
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
