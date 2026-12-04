package site;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

// Starts the web server and sends each address to its page.
public class Main {
    private static final int MAX_BODY_BYTES = 8192;
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]{1,64}@[A-Za-z0-9.-]{1,190}\\.[A-Za-z]{2,}$");
    private static final Pattern TOKEN = Pattern.compile("^[A-Za-z0-9_-]{8,64}$");
    private static final RateLimiter POSTS = new RateLimiter(60, 60_000L);

    private static final Map<String, String> ASSETS = Map.of(
            "/styles.css", "text/css",
            "/script.js", "text/javascript",
            "/banner.png", "image/png",
            "/banner2.png", "image/png");

    // Only this site's own files, Google Fonts and the optional YouTube embed are allowed.
    private static final String CSP = "default-src 'self'; script-src 'self'; style-src 'self' https://fonts.googleapis.com; "
            + "font-src https://fonts.gstatic.com; img-src 'self' data:; frame-src https://www.youtube-nocookie.com; "
            + "form-action 'self'; base-uri 'self'; object-src 'none'; frame-ancestors 'none'";

    public static void main(String[] args) throws IOException {
        Store.init();

        // The hosting service sets PORT. 8080 is used on your own computer.
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/", Main::handle);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        ScheduledExecutorService jobs = Executors.newSingleThreadScheduledExecutor();
        jobs.scheduleAtFixedRate(Main::cleanUp, 5, 5, TimeUnit.MINUTES);
        jobs.scheduleAtFixedRate(Newsletter::sendIfDue, 1, 30, TimeUnit.MINUTES);

        System.out.println("Site running at http://localhost:" + port);
        System.out.println(SiteConfig.mailReady()
                ? "Mailgun is configured."
                : "Mailgun is not configured. Codes will be printed here instead of emailed.");
    }

    private static void cleanUp() {
        try {
            Auth.sweep();
            RateLimiter.sweepAll();
        } catch (RuntimeException e) {
            System.err.println("Cleanup failed: " + e);
        }
    }

    private static void handle(HttpExchange exchange) {
        try (exchange) {
            addSecurityHeaders(exchange);
            route(exchange);
        } catch (Exception e) {
            System.err.println("Request failed: " + e);
            try {
                send(exchange, 500, "text/plain", "Something went wrong.".getBytes(StandardCharsets.UTF_8));
            } catch (Exception ignored) {
                // The response may already be started.
            }
        }
    }

    private static void route(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String ip = clientIp(exchange);
        String user = Auth.userFor(cookie(exchange, "sid"));

        if (method.equals("POST")) {
            post(exchange, path, ip, user);
        } else if (method.equals("GET") || method.equals("HEAD")) {
            get(exchange, path, user);
        } else {
            send(exchange, 405, "text/plain", "Method not allowed".getBytes(StandardCharsets.UTF_8));
        }
    }

    // GET pages

    private static void get(HttpExchange exchange, String path, String user) throws IOException {
        switch (path) {
            case "/" -> page(exchange, 200, HomePage.render(user));
            case "/scripture" -> page(exchange, 200, ScripturePage.render(user));
            case "/church" -> page(exchange, 200, ChurchPage.render(user));
            case "/social" -> page(exchange, 200, SocialPage.render(user));
            case "/reflect" -> page(exchange, 200, ReflectPage.render(user));
            case "/quiz" -> page(exchange, 200, QuizPage.render(user));
            case "/sources" -> page(exchange, 200, SourcesPage.render(user));
            case "/login" -> {
                if (user != null) {
                    redirect(exchange, "/reflect");
                } else {
                    page(exchange, 200, LoginPage.login());
                }
            }
            case "/verify" -> {
                String email = pendingEmail(exchange);
                if (email == null) {
                    redirect(exchange, "/login");
                } else {
                    page(exchange, 200, LoginPage.verify(email));
                }
            }
            case "/newsletter/confirm" -> {
                String token = query(exchange).get("token");
                boolean ok = token != null && TOKEN.matcher(token).matches() && Newsletter.confirm(token);
                redirect(exchange, ok ? "/?status=confirmed" : "/?status=invalid");
            }
            case "/newsletter/unsubscribe" -> {
                String token = query(exchange).get("token");
                boolean ok = token != null && TOKEN.matcher(token).matches() && Newsletter.unsubscribe(token);
                redirect(exchange, ok ? "/?status=unsub" : "/?status=invalid");
            }
            default -> {
                if (ASSETS.containsKey(path)) {
                    sendAsset(exchange, path.substring(1), ASSETS.get(path));
                } else {
                    page(exchange, 404, Layout.page("Not found", "",
                            "<div class=\"wrap page-head\"><h1>Page not found</h1><p class=\"lead\"><a href=\"/\">Return home</a></p></div>", user));
                }
            }
        }
    }

    // POST actions

    private static void post(HttpExchange exchange, String path, String ip, String user) throws IOException {
        if (!sameOrigin(exchange)) {
            send(exchange, 403, "text/plain", "Forbidden".getBytes(StandardCharsets.UTF_8));
            return;
        }
        if (!POSTS.allow(ip)) {
            redirect(exchange, "/?status=limit");
            return;
        }
        byte[] body = exchange.getRequestBody().readNBytes(MAX_BODY_BYTES + 1);
        if (body.length > MAX_BODY_BYTES) {
            send(exchange, 413, "text/plain", "Request too large".getBytes(StandardCharsets.UTF_8));
            return;
        }
        Map<String, String> form = readForm(new String(body, StandardCharsets.UTF_8));

        switch (path) {
            case "/quiz" -> page(exchange, 200, QuizPage.result(form, user));
            case "/login" -> requestCode(exchange, form.getOrDefault("email", "").trim().toLowerCase(), ip);
            case "/resend" -> {
                String email = pendingEmail(exchange);
                if (email == null) {
                    redirect(exchange, "/login");
                } else {
                    requestCode(exchange, email, ip);
                }
            }
            case "/verify" -> verifyCode(exchange, form.getOrDefault("code", "").trim(), ip);
            case "/logout" -> {
                Auth.endSession(cookie(exchange, "sid"));
                setCookie(exchange, "sid", "", 0);
                redirect(exchange, "/?status=out");
            }
            case "/reflect" -> saveReflection(exchange, form, user);
            case "/reflect/delete" -> {
                if (user == null) {
                    redirect(exchange, "/login");
                    return;
                }
                String id = form.getOrDefault("id", "");
                if (TOKEN.matcher(id).matches()) {
                    Store.deleteReflection(user, id);
                }
                redirect(exchange, "/reflect?status=removed");
            }
            case "/subscribe" -> subscribe(exchange, form, ip);
            default -> send(exchange, 404, "text/plain", "Not found".getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void requestCode(HttpExchange exchange, String email, String ip) throws IOException {
        if (!validEmail(email)) {
            redirect(exchange, "/login?status=email");
            return;
        }
        switch (Auth.requestCode(email, ip)) {
            case OK -> {
                setCookie(exchange, "pending", URLEncoder.encode(email, StandardCharsets.UTF_8), 600);
                redirect(exchange, "/verify?status=sent");
            }
            case WAIT -> {
                setCookie(exchange, "pending", URLEncoder.encode(email, StandardCharsets.UTF_8), 600);
                redirect(exchange, "/verify?status=wait");
            }
            case LIMITED -> redirect(exchange, "/login?status=limit");
            case FAILED -> redirect(exchange, "/login?status=mailfail");
        }
    }

    private static void verifyCode(HttpExchange exchange, String code, String ip) throws IOException {
        String email = pendingEmail(exchange);
        if (email == null) {
            redirect(exchange, "/login");
            return;
        }
        if (Auth.verify(email, code, ip)) {
            setCookie(exchange, "sid", Auth.startSession(email), 7 * 24 * 3600);
            setCookie(exchange, "pending", "", 0);
            redirect(exchange, "/reflect?status=signedin");
        } else {
            redirect(exchange, "/verify?status=bad");
        }
    }

    private static void saveReflection(HttpExchange exchange, Map<String, String> form, String user) throws IOException {
        if (user == null) {
            redirect(exchange, "/login?status=signin");
            return;
        }
        String author = oneLine(form.get("author"));
        String passage = oneLine(form.get("passage"));
        String response = form.getOrDefault("response", "").replace("\r", "").trim();

        if (passage.isEmpty() || response.isEmpty()) {
            redirect(exchange, "/reflect?status=empty");
        } else if (author.length() > 60 || passage.length() > 120 || response.length() > 1500) {
            redirect(exchange, "/reflect?status=toolong");
        } else if (!Store.addReflection(user, author, passage, response)) {
            redirect(exchange, "/reflect?status=full");
        } else {
            redirect(exchange, "/reflect?status=saved");
        }
    }

    private static void subscribe(HttpExchange exchange, Map<String, String> form, String ip) throws IOException {
        String from = form.getOrDefault("from", "/");
        if (!Layout.MENU.containsKey(from)) {
            from = "/";
        }
        // Real visitors never fill the hidden field. Bots often do.
        if (!form.getOrDefault("website", "").isEmpty()) {
            redirect(exchange, from + "?status=sub");
            return;
        }
        String email = form.getOrDefault("email", "").trim().toLowerCase();
        if (!validEmail(email)) {
            redirect(exchange, from + "?status=email");
        } else if (Newsletter.subscribe(email, ip)) {
            redirect(exchange, from + "?status=sub");
        } else {
            redirect(exchange, from + "?status=limit");
        }
    }

    // Helpers

    private static boolean validEmail(String email) {
        return email.length() <= 254 && EMAIL.matcher(email).matches();
    }

    private static String oneLine(String text) {
        return text == null ? "" : text.replaceAll("\\s+", " ").trim();
    }

    // The address that is waiting for a code, taken from a short-lived cookie.
    private static String pendingEmail(HttpExchange exchange) {
        String raw = cookie(exchange, "pending");
        if (raw == null) {
            return null;
        }
        try {
            String email = URLDecoder.decode(raw, StandardCharsets.UTF_8);
            return validEmail(email) ? email : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    // Blocks form posts that come from another website.
    private static boolean sameOrigin(HttpExchange exchange) {
        String host = exchange.getRequestHeaders().getFirst("Host");
        String source = exchange.getRequestHeaders().getFirst("Origin");
        if (source == null || source.equals("null")) {
            source = exchange.getRequestHeaders().getFirst("Referer");
        }
        if (host == null || source == null) {
            return false;
        }
        try {
            return host.equalsIgnoreCase(URI.create(source).getAuthority());
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // Behind a proxy the visitor address is the first entry of X-Forwarded-For.
    // This header can be faked, so the limits per email address matter more than the limits per visitor.
    private static String clientIp(HttpExchange exchange) {
        if (SiteConfig.BEHIND_PROXY) {
            String forwarded = exchange.getRequestHeaders().getFirst("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                String first = forwarded.split(",")[0].trim();
                return first.length() > 45 ? first.substring(0, 45) : first;
            }
        }
        return exchange.getRemoteAddress().getAddress().getHostAddress();
    }

    private static String cookie(HttpExchange exchange, String name) {
        List<String> headers = exchange.getRequestHeaders().get("Cookie");
        if (headers == null) {
            return null;
        }
        for (String header : headers) {
            for (String part : header.split(";")) {
                String pair = part.trim();
                int eq = pair.indexOf('=');
                if (eq > 0 && pair.substring(0, eq).equals(name)) {
                    return pair.substring(eq + 1);
                }
            }
        }
        return null;
    }

    private static void setCookie(HttpExchange exchange, String name, String value, int seconds) {
        exchange.getResponseHeaders().add("Set-Cookie", name + "=" + value + "; Path=/; HttpOnly; SameSite=Lax; Max-Age="
                + seconds + (SiteConfig.SECURE ? "; Secure" : ""));
    }

    private static Map<String, String> query(HttpExchange exchange) {
        String raw = exchange.getRequestURI().getRawQuery();
        return raw == null ? Map.of() : readForm(raw);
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

    // Responses

    private static void addSecurityHeaders(HttpExchange exchange) {
        var headers = exchange.getResponseHeaders();
        headers.set("Content-Security-Policy", CSP);
        headers.set("X-Content-Type-Options", "nosniff");
        headers.set("X-Frame-Options", "DENY");
        headers.set("Referrer-Policy", "strict-origin-when-cross-origin");
        headers.set("Permissions-Policy", "camera=(), microphone=(), geolocation=()");
        if (SiteConfig.SECURE) {
            headers.set("Strict-Transport-Security", "max-age=31536000");
        }
    }

    // Sends a page and fills in the short message for ?status=.
    private static void page(HttpExchange exchange, int status, String html) throws IOException {
        String key = query(exchange).get("status");
        html = html.replace("<!--flash-->", Layout.flash(key == null ? null : Layout.FLASH.get(key)));
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        send(exchange, status, "text/html", html.getBytes(StandardCharsets.UTF_8));
    }

    private static void redirect(HttpExchange exchange, String to) throws IOException {
        exchange.getResponseHeaders().set("Location", to);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(303, -1);
    }

    private static void sendAsset(HttpExchange exchange, String name, String type) throws IOException {
        Path file = Path.of("public", name);
        if (!Files.isRegularFile(file)) {
            send(exchange, 404, "text/plain", "Not found".getBytes(StandardCharsets.UTF_8));
            return;
        }
        exchange.getResponseHeaders().set("Cache-Control", "public, max-age=300");
        send(exchange, 200, type, Files.readAllBytes(file));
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
