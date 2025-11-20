import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.sql.*;
import java.util.*;

public class CheckoutHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String sessionId = Utils.getOrCreateSession(exchange);
        Integer userId = SessionManager.getUserId(sessionId);
        Map<Integer,Integer> cart = SessionManager.getCart(sessionId);

        String message;
        if (userId == null) {
            message = "You must login to place an order.";
            Utils.sendHtml(exchange, wrap(message));
            return;
        }
        if (cart == null || cart.isEmpty()) {
            message = "Cart is empty.";
            Utils.sendHtml(exchange, wrap(message));
            return;
        }

        double total = 0.0;
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String psql = "SELECT price, stock FROM products WHERE id = ?";
                for (Map.Entry<Integer,Integer> e : cart.entrySet()) {
                    int pid = e.getKey();
                    int qty = e.getValue();
                    try (PreparedStatement ps = conn.prepareStatement(psql)) {
                        ps.setInt(1, pid);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                double price = rs.getDouble("price");
                                int stock = rs.getInt("stock");
                                if (stock < qty) {
                                    throw new SQLException("Not enough stock for product id " + pid);
                                }
                                total += price * qty;
                            } else {
                                throw new SQLException("Product not found: " + pid);
                            }
                        }
                    }
                }

                String insOrder = "INSERT INTO orders (user_id, total) VALUES (?, ?)";
                try (PreparedStatement psOrder = conn.prepareStatement(insOrder, Statement.RETURN_GENERATED_KEYS)) {
                    psOrder.setInt(1, userId);
                    psOrder.setDouble(2, total);
                    psOrder.executeUpdate();
                    try (ResultSet keys = psOrder.getGeneratedKeys()) {
                        if (keys.next()) {
                            int orderId = keys.getInt(1);
                            String insItem = "INSERT INTO order_items (order_id, product_id, qty, price) VALUES (?, ?, ?, ?)";
                            String updStock = "UPDATE products SET stock = stock - ? WHERE id = ?";
                            for (Map.Entry<Integer,Integer> e : cart.entrySet()) {
                                int pid = e.getKey();
                                int qty = e.getValue();
                                double price = 0;
                                try (PreparedStatement p = conn.prepareStatement("SELECT price FROM products WHERE id=?")) {
                                    p.setInt(1, pid);
                                    try (ResultSet rs = p.executeQuery()) {
                                        if (rs.next()) price = rs.getDouble("price");
                                    }
                                }
                                try (PreparedStatement psItem = conn.prepareStatement(insItem)) {
                                    psItem.setInt(1, orderId);
                                    psItem.setInt(2, pid);
                                    psItem.setInt(3, qty);
                                    psItem.setDouble(4, price);
                                    psItem.executeUpdate();
                                }
                                try (PreparedStatement psUpd = conn.prepareStatement(updStock)) {
                                    psUpd.setInt(1, qty);
                                    psUpd.setInt(2, pid);
                                    psUpd.executeUpdate();
                                }
                            }
                        } else {
                            throw new SQLException("Failed to create order.");
                        }
                    }
                }
                conn.commit();
                cart.clear();
                message = "Order placed successfully! Total: Rs " + total;
            } catch (SQLException ex) {
                conn.rollback();
                message = "Order failed: " + ex.getMessage();
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            message = "DB error: " + e.getMessage();
        }
        Utils.sendHtml(exchange, wrap(message));
    }

    private String wrap(String m) {
        return "<html><body>" + m + "<br><a href='/products'>Products</a></body></html>";
    }
}
