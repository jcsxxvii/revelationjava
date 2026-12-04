package site;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;

// Starts the web server and sends each address to its page.
public class Main {
    private static final int MAX_FORM_BYTES = 4096;

    public static void main(String[] args) throws IOException {
        // The hosting service sets PORT. 8080 is used on your own computer.
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/", Main::handle);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("Site running at http://localhost:" + port);
    }

    private static void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if (method.equals("POST") && path.equals("/quiz")) {
                byte[] body = exchange.getRequestBody().readNBytes(MAX_FORM_BYTES);
                Map<String, String> form = readForm(new String(body, StandardCharsets.UTF_8));
                sendPage(exchange, 200, QuizPage.result(form));
                return;
            }
            if (!method.equals("GET") && !method.equals("HEAD")) {
                send(exchange, 405, "text/plain", "Method not allowed".getBytes(StandardCharsets.UTF_8));
                return;
            }

            switch (path) {
                case "/" -> sendPage(exchange, 200, HomePage.render());
                case "/scripture" -> sendPage(exchange, 200, ScripturePage.render());
                case "/church" -> sendPage(exchange, 200, ChurchPage.render());
                case "/reflect" -> sendPage(exchange, 200, ReflectPage.render());
                case "/quiz" -> sendPage(exchange, 200, QuizPage.render());
                case "/sources" -> sendPage(exchange, 200, SourcesPage.render());
                case "/styles.css" -> sendFile(exchange, "styles.css", "text/css");
                case "/script.js" -> sendFile(exchange, "script.js", "text/javascript");
                default -> sendPage(exchange, 404, Layout.page("Not found", "",
                        "<div class=\"wrap page-head\"><h1>Page not found</h1><p class=\"lead\"><a href=\"/\">Return home</a></p></div>", ""));
            }
        }
    }

    // Turns "q1=2&q2=0" into a map of names and values.
    private static Map<String, String> readForm(String body) {
        Map<String, String> form = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                try {
                    form.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                             URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
                } catch (IllegalArgumentException ignored) {
                    // Skip values that are not encoded correctly.
                }
            }
        }
        return form;
    }

    private static void sendPage(HttpExchange exchange, int status, String html) throws IOException {
        send(exchange, status, "text/html", html.getBytes(StandardCharsets.UTF_8));
    }

    private static void sendFile(HttpExchange exchange, String name, String type) throws IOException {
        send(exchange, 200, type, Files.readAllBytes(Path.of("public", name)));
    }

    private static void send(HttpExchange exchange, int status, String type, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        if (exchange.getRequestMethod().equals("HEAD")) {
            exchange.sendResponseHeaders(status, -1);
            return;
        }
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }
}
