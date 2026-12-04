package site;

import java.io.IOException;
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

        String base = SiteConfig.MAILGUN_REGION.equalsIgnoreCase("eu")
                ? "https://api.eu.mailgun.net" : "https://api.mailgun.net";
        String body = field("from", SiteConfig.MAIL_FROM) + "&" + field("to", to) + "&"
                + field("subject", subject) + "&" + field("text", text) + "&" + field("html", html);
        String login = Base64.getEncoder()
                .encodeToString(("api:" + SiteConfig.MAILGUN_API_KEY).getBytes(StandardCharsets.UTF_8));

        HttpRequest request = HttpRequest.newBuilder(URI.create(base + "/v3/" + SiteConfig.MAILGUN_DOMAIN + "/messages"))
                .timeout(Duration.ofSeconds(15))
                .header("Authorization", "Basic " + login)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        try {
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / 100 == 2) {
                return true;
            }
            System.err.println("Mailgun refused the message. HTTP status " + response.statusCode());
        } catch (IOException e) {
            System.err.println("Could not reach Mailgun: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return false;
    }

    private static String field(String name, String value) {
        return name + "=" + URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
