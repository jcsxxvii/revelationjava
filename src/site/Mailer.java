package site;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

// Sends email through the Mailgun HTTP API.
final class Mailer {
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private Mailer() {}

    // Returns true when the message was accepted.
    static boolean send(String to, String subject, String text, String html) {
        if (!SiteConfig.mailReady()) {
            // Mailgun is not set up yet. Print the message so you can test the flow.
            System.out.println("[mail not configured] to: " + to + " | subject: " + subject);
            System.out.println(text);
            return true;
        }

        try {
            String base = SiteConfig.MAILGUN_REGION.equalsIgnoreCase("eu")
                    ? "https://api.eu.mailgun.net" : "https://api.mailgun.net";
            String body = field("from", SiteConfig.MAIL_FROM) + "&" + field("to", to) + "&"
                    + field("subject", subject) + "&" + field("text", text) + "&" + field("html", html);
            String login = Base64.getEncoder()
                    .encodeToString(("api:" + SiteConfig.MAILGUN_API_KEY).getBytes(StandardCharsets.UTF_8));

            HttpRequest request = HttpRequest.newBuilder(
                            URI.create(base + "/v3/" + SiteConfig.MAILGUN_DOMAIN + "/messages"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Basic " + login)
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (status / 100 == 2) {
                return true;
            }
            // Mailgun explains the problem in the response body. Show it in the Render logs.
            System.err.println("Mailgun refused the message. HTTP " + status + ": " + response.body());
            System.err.println("  Using: " + base + " | domain: " + SiteConfig.MAILGUN_DOMAIN
                    + " | from: " + SiteConfig.MAIL_FROM + " | key ends with: " + keyTail());
            System.err.println("  Hint: " + hint(status));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            // Includes network errors and a malformed domain value.
            System.err.println("Mail send failed: " + e);
        }
        return false;
    }

    private static String hint(int status) {
        return switch (status) {
            case 401 -> "The API key was rejected. Use the private API key (or a domain sending key) for THIS domain, "
                    + "and check MAILGUN_REGION matches where the domain was created (us or eu).";
            case 403 -> "Forbidden. A Mailgun sandbox domain only sends to recipients you add under "
                    + "\"Authorized Recipients\" (and they must confirm). A custom domain must be verified (DNS).";
            case 404 -> "Domain not found. Check MAILGUN_DOMAIN spelling, and MAILGUN_REGION (us vs eu).";
            case 400 -> "Bad request. Check MAIL_FROM: its domain must match MAILGUN_DOMAIN.";
            default -> "See the Mailgun response above.";
        };
    }

    private static String keyTail() {
        String k = SiteConfig.MAILGUN_API_KEY;
        return k.length() <= 4 ? "(too short)" : "..." + k.substring(k.length() - 4);
    }

    private static String field(String name, String value) {
        return name + "=" + URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
