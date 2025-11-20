import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.net.InetSocketAddress;
import java.io.IOException;
import java.io.OutputStream;

public class MainServer {
    public static void main(String[] args) throws Exception {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        System.out.println("Starting server at http://localhost:" + port);

        server.createContext("/", new RootHandler());
        server.createContext("/register", new RegisterHandler());
        server.createContext("/login", new LoginHandler());
        server.createContext("/products", new ProductsHandler());
        server.createContext("/cart", new CartHandler());
        server.createContext("/checkout", new CheckoutHandler());

        server.setExecutor(null);
        server.start();
    }

    static class RootHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String html = "<html><body>"
                        + "<h2>Simple E-commerce Demo</h2>"
                        + "<a href='/products'>View Products</a><br>"
                        + "<a href='/register'>Register</a><br>"
                        + "<a href='/login'>Login</a><br>"
                        + "<a href='/cart'>View Cart</a><br>"
                        + "</body></html>";
            Utils.sendHtml(t, html);
        }
    }
}
