package site;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

// Site settings. Secrets are read from a .env file, or from environment variables on the host.
// Environment variables win over the .env file. Never type a key into this file.
public final class SiteConfig {
    // Values from the .env file. This must stay above the settings below.
    private static final Map<String, String> FILE = readEnvFile();

    public static final String PROJECT_NAME = "God's Revelation";

    // YouTube video ID (the part after "v=" in the link). Leave empty to hide the video.
    public static final String YOUTUBE_ID = setting("YOUTUBE_ID", "");

    // Mailgun. Put these in the .env file (see .env.example).
    public static final String MAILGUN_API_KEY = cleanKey(setting("MAILGUN_API_KEY", ""));
    public static final String MAILGUN_DOMAIN = cleanDomain(setting("MAILGUN_DOMAIN", ""));
    // Use "eu" if your Mailgun domain was created in the EU region.
    public static final String MAILGUN_REGION = setting("MAILGUN_REGION", "us").toLowerCase();
    public static final String MAIL_FROM = setting("MAIL_FROM", PROJECT_NAME + " <noreply@" + MAILGUN_DOMAIN + ">");

    // Public address of the site. Used in email links. Use https on the host.
    public static final String SITE_URL = stripSlash(setting("SITE_URL", "http://localhost:8080"));

    // Folder for reflections and subscribers.
    public static final String DATA_DIR = setting("DATA_DIR", "data");

    // True when the host sits behind a proxy that sets X-Forwarded-For.
    public static final boolean BEHIND_PROXY = !setting("BEHIND_PROXY", "true").equalsIgnoreCase("false");

    public static final boolean SECURE = SITE_URL.startsWith("https://");

    private SiteConfig() {}

    // True when both Mailgun values are filled in.
    public static boolean mailReady() {
        return usable(MAILGUN_API_KEY) && usable(MAILGUN_DOMAIN);
    }

    private static boolean usable(String value) {
        return !value.isBlank() && !value.startsWith("PASTE_");
    }

    private static String setting(String name, String fallback) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            value = FILE.get(name);
        }
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    // Reads lines like NAME=value. Lines starting with # are ignored.
    // Looks for .env in the project folder, then in Render's secret files folder.
    private static Map<String, String> readEnvFile() {
        Map<String, String> values = new HashMap<>();
        for (Path file : new Path[] { Path.of(".env"), Path.of("/etc/secrets/.env") }) {
            if (!Files.isRegularFile(file)) {
                continue;
            }
            try {
                for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                    String text = line.trim();
                    int eq = text.indexOf('=');
                    if (text.isEmpty() || text.startsWith("#") || eq < 1) {
                        continue;
                    }
                    String value = text.substring(eq + 1).trim();
                    if (value.length() >= 2 && (value.startsWith("\"") && value.endsWith("\"")
                            || value.startsWith("'") && value.endsWith("'"))) {
                        value = value.substring(1, value.length() - 1);
                    }
                    values.putIfAbsent(text.substring(0, eq).trim(), value);
                }
            } catch (IOException e) {
                System.err.println("Could not read " + file + ": " + e.getMessage());
            }
        }
        return values;
    }

    // Removes quotes, spaces, and an accidental "api:" prefix that often sneak in when pasting a key.
    private static String cleanKey(String key) {
        String k = unquote(key.trim());
        if (k.startsWith("api:")) {
            k = k.substring(4);
        }
        return k.trim();
    }

    // Keeps only the bare domain, for example mg.example.com (no https://, no slashes).
    private static String cleanDomain(String domain) {
        String d = unquote(domain.trim()).replaceFirst("^https?://", "");
        int slash = d.indexOf('/');
        if (slash >= 0) {
            d = d.substring(0, slash);
        }
        return d.trim();
    }

    private static String unquote(String v) {
        while (v.length() >= 2 && (v.startsWith("\"") && v.endsWith("\"")
                || v.startsWith("'") && v.endsWith("'"))) {
            v = v.substring(1, v.length() - 1).trim();
        }
        return v;
    }

    private static String stripSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
