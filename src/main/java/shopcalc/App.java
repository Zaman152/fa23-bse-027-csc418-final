package shopcalc;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class App {
    private static final String ERROR = "Error: x must be a number";

    public static void main(String[] args) throws IOException {
        String regNo = System.getenv().getOrDefault("REG_NO", "unset");
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", e -> send(e, 200, "ShopCalc " + regNo));
        server.createContext("/score", App::score);
        server.createContext("/metrics", e -> send(e, 200,
                "# TYPE shopcalc_info gauge\nshopcalc_info{reg_no=\"" + regNo + "\"} 1\n"));
        server.start();
    }

    private static void score(HttpExchange e) throws IOException {
        String query = e.getRequestURI().getQuery();
        double x;
        try {
            if (query == null || !query.startsWith("x=")) {
                throw new NumberFormatException();
            }
            x = new BigDecimal(query.substring(2)).doubleValue();
        } catch (NumberFormatException ex) {
            send(e, 400, ERROR);
            return;
        }
        double result = Calculator.score(x);
        if (!Double.isFinite(result)) {
            send(e, 400, ERROR);
            return;
        }
        send(e, 200, BigDecimal.valueOf(result).stripTrailingZeros().toPlainString());
    }

    private static void send(HttpExchange e, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        e.getResponseHeaders().set("Content-Type", "text/plain; version=0.0.4; charset=utf-8");
        e.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = e.getResponseBody()) {
            out.write(bytes);
        }
    }
}
