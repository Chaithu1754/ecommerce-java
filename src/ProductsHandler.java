import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.sql.*;
import java.util.*;

public class ProductsHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String sessionId = Utils.getOrCreateSession(exchange);

        if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            try {
                Map<String, String> params = Utils.parsePostParams(exchange);
                int pid = Integer.parseInt(params.getOrDefault("productId", "0"));
                int qty = Integer.parseInt(params.getOrDefault("qty", "1"));
                Map<Integer, Integer> cart = SessionManager.getCart(sessionId);
                cart.put(pid, cart.getOrDefault(pid, 0) + qty);
            } catch (Exception e) { /* ignore */ }
        }

        StringBuilder html = new StringBuilder();
        html.append("<html><body><h3>Products</h3>");
        html.append("<a href='/'>Home</a> | <a href='/cart'>View Cart</a><br><br>");

        try (Connection conn = Database.getConnection()) {
            String sql = "SELECT id, name, description, price, stock FROM products";
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String desc = rs.getString("description");
                    double price = rs.getDouble("price");
                    int stock = rs.getInt("stock");

                    html.append("<div style='border:1px solid #ddd;padding:8px;margin:6px;'>");
                    html.append("<b>").append(name).append("</b><br>");
                    html.append(desc).append("<br>");
                    html.append("Price: Rs ").append(price).append("<br>");
                    html.append("Stock: ").append(stock).append("<br>");
                    html.append("<form method='post' action='/products'>");
                    html.append("<input type='hidden' name='productId' value='").append(id).append("'>");
                    html.append("Qty: <input name='qty' value='1' size='2'/>");
                    html.append("<input type='submit' value='Add to Cart'/>");
                    html.append("</form>");
                    html.append("</div>");
                }
            }
        } catch (SQLException e) {
            html.append("DB Error: ").append(e.getMessage());
        }

        html.append("</body></html>");
        Utils.sendHtml(exchange, html.toString());
    }
}
