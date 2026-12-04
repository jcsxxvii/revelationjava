package site;

// Site settings. Every value can also be set as an environment variable on the host.
public final class SiteConfig {
    public static final String PROJECT_NAME = "God's Revelation";

    // YouTube video ID (the part after "v=" in the link). Leave empty to hide the video.
    public static final String YOUTUBE_ID = "";

    // ------------------------------------------------------------------
    // MAILGUN: PUT YOUR API KEY AND DOMAIN HERE
    // On the host, set these as environment variables instead of typing
    // them in this file, so the key never goes into GitHub.
    // While the key is still the placeholder, no email is sent and the
    // code is printed in the server console so you can test locally.
    // ------------------------------------------------------------------
    public static final String MAILGUN_API_KEY = setting("MAILGUN_API_KEY", "PASTE_YOUR_MAILGUN_API_KEY_HERE");
    public static final String MAILGUN_DOMAIN = setting("MAILGUN_DOMAIN", "PASTE_YOUR_MAILGUN_DOMAIN_HERE");
    // Use "eu" if your Mailgun domain was created in the EU region.
    public static final String MAILGUN_REGION = setting("MAILGUN_REGION", "us");
    public static final String MAIL_FROM = setting("MAIL_FROM", PROJECT_NAME + " <noreply@" + MAILGUN_DOMAIN + ">");

    // Public address of the site. Used in email links. Use https on the host.
    public static final String SITE_URL = stripSlash(setting("SITE_URL", "http://localhost:8080"));

    // Folder for reflections and subscribers.
    public static final String DATA_DIR = setting("DATA_DIR", "data");

    // True when the host sits behind a proxy that sets X-Forwarded-For.
    public static final boolean BEHIND_PROXY = !setting("BEHIND_PROXY", "true").equalsIgnoreCase("false");

    public static final boolean SECURE = SITE_URL.startsWith("https://");

    private SiteConfig() {}

    public static boolean mailReady() {
        return usable(MAILGUN_API_KEY) && usable(MAILGUN_DOMAIN);
    }

    private static boolean usable(String value) {
        return !value.isBlank() && !value.startsWith("PASTE_");
    }

    private static String setting(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private static String stripSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
