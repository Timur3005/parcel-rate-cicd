package sf.delivery;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class ParcelRateApp {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", ParcelRateApp::handle);
        server.start();
    }

    private static void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!"GET".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "GET");
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            switch (exchange.getRequestURI().getRawPath()) {
                case "/health" -> sendJson(exchange, 200, "{\"status\":\"ok\"}");
                case "/api/shipping" -> sendQuote(exchange);
                default -> sendJson(exchange, 404, "{\"error\":\"not_found\"}");
            }
        }
    }

    private static void sendQuote(HttpExchange exchange) throws IOException {
        int price;
        try {
            Map<String, String> parameters = parseQuery(exchange.getRequestURI().getRawQuery());
            price = priceRub(parameters.get("grams"), parameters.get("zone"));
        } catch (IllegalArgumentException ex) {
            sendJson(exchange, 400, "{\"error\":\"invalid_shipping_parameters\"}");
            return;
        }
        sendJson(exchange, 200, "{\"priceRub\":" + price + "}");
    }

    private static Map<String, String> parseQuery(String query) {
        String[] pairs = query == null ? new String[0] : query.split("&", 3);
        if (pairs.length != 2) {
            throw new IllegalArgumentException("Expected exactly two query parameters");
        }

        Map<String, String> parameters = new HashMap<>();
        for (String pair : pairs) {
            String[] parts = pair.split("=", 2);
            if (parts.length != 2) {
                throw new IllegalArgumentException("Expected a name and value");
            }
            parameters.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
        }
        return parameters;
    }

    static int priceRub(String grams, String zone) {
        if (grams == null || !grams.matches("[1-9][0-9]{0,4}")) {
            throw new IllegalArgumentException("Expected grams as a positive decimal integer");
        }
        int weight = Integer.parseInt(grams);
        if (weight > 30_000) {
            throw new IllegalArgumentException("Weight exceeds 30000 grams");
        }
        int rate = switch (zone) {
            case "local" -> 70;
            case "remote" -> 120;
            case null, default -> throw new IllegalArgumentException("Expected local or remote zone");
        };
        return 150 + Math.ceilDiv(weight, 1000) * rate;
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
    }
}
