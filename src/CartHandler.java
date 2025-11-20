import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.sql.*;
import java.util.*;

public class CartHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String sessionId = Utils.getOrCreateSession(exchange);
        Map<Integer, Integer> cart = SessionManager.getCart(sessionId);
        Integer userId = SessionManager.getUserId(sessionId);

        StringBuilder html = new StringBuilder();
        html.append("<html><body><h3>Your Cart</h3>");
        html.append("<a href='/products'>Continue Shopping</a><br><br>");

        if (cart == null || cart.isEmpty()) {
            html.append("Cart is empty.<br>");
        } else {
            double total = 0.0;
            html.append("<form method='post' action='/checkout'>");
            html.append("<table border='1' cellpadding='6'><tr><th>Product</th><th>Qty</th><th>Price</th></tr>");
            try (Connection conn = Database.getConnection()) {
                String sql = "SELECT id, name, price FROM products WHERE id=?";
                for (Map.Entry<Integer, Integer> e : cart.entrySet()) {
                    int pid = e.getKey();
                    int qty = e.getValue();
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setInt(1, pid);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                String name = rs.getString("name");
                                double price = rs.getDouble("price");
                                html.append("<tr><td>").append(name).append("</td>");
                                html.append("<td>").append(qty).append("</td>");
                                html.append("<td>").append(price * qty).append("</td></tr>");
                                total += price * qty;
                            }
                        }
                    }
                }
            } catch (SQLException ex) {
                html.append("<tr><td colspan='3'>DB error: ").append(ex.getMessage()).append("</td></tr>");
            }
            html.append("</table><br>");
            html.append("Total: Rs ").append(total).append("<br>");
            if (userId == null) {
                html.append("Please <a href='/login'>login</a> to checkout.<br>");
            } else {
                html.append("<input type='submit' value='Place Order'/>");
            }
            html.append("</form>");
        }
        html.append("</body></html>");
        Utils.sendHtml(exchange, html.toString());
    }
}
