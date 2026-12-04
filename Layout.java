package site;

import java.util.LinkedHashMap;
import java.util.Map;

// Header, navigation, newsletter form, footer and the page frame shared by every page.
final class Layout {
    static final Map<String, String> MENU = new LinkedHashMap<>();

    // A short message shown at the top after an action. The key comes from ?status=.
    record Flash(boolean error, String text) {}

    static final Map<String, Flash> FLASH = Map.ofEntries(
            Map.entry("signedin", new Flash(false, "You are signed in.")),
            Map.entry("out", new Flash(false, "You are signed out.")),
            Map.entry("signin", new Flash(false, "Sign in to write and keep reflections.")),
            Map.entry("saved", new Flash(false, "Reflection saved.")),
            Map.entry("removed", new Flash(false, "Reflection removed.")),
            Map.entry("sent", new Flash(false, "We sent a six digit code to your email. It expires in 10 minutes.")),
            Map.entry("sub", new Flash(false, "Check your inbox to confirm your subscription.")),
            Map.entry("confirmed", new Flash(false, "Subscription confirmed. The first Weekly Word arrives on Monday.")),
            Map.entry("unsub", new Flash(false, "You are unsubscribed.")),
            Map.entry("wait", new Flash(true, "A code was sent a moment ago. Wait a minute before asking for another.")),
            Map.entry("bad", new Flash(true, "That code is wrong or has expired. Check it or ask for a new one.")),
            Map.entry("email", new Flash(true, "Enter a valid email address.")),
            Map.entry("empty", new Flash(true, "Fill in both the passage and your response.")),
            Map.entry("toolong", new Flash(true, "That entry is too long. Shorten it and try again.")),
            Map.entry("full", new Flash(true, "You have reached 50 reflections. Remove one to add another.")),
            Map.entry("mailfail", new Flash(true, "We could not send the email. Please try again later.")),
            Map.entry("limit", new Flash(true, "Too many attempts or a temporary problem. Please try again later.")),
            Map.entry("invalid", new Flash(true, "That link is not valid or has already been used.")));

    static {
        MENU.put("/", "Home");
        MENU.put("/scripture", "Scripture");
        MENU.put("/church", "Church");
        MENU.put("/social", "Social Teaching");
        MENU.put("/reflect", "Reflect");
        MENU.put("/quiz", "Quiz");
        MENU.put("/sources", "Sources");
    }

    // user is the signed-in email, or null.
    static String page(String title, String current, String content, String user) {
        StringBuilder links = new StringBuilder();
        MENU.forEach((path, label) -> links
                .append("<a href=\"").append(path).append('"')
                .append(path.equals(current) ? " aria-current=\"page\"" : "")
                .append('>').append(label).append("</a>\n"));
        links.append(user == null
                ? "<a href=\"/login\"" + ("/login".equals(current) ? " aria-current=\"page\"" : "") + ">Sign in</a>\n"
                : "<form method=\"post\" action=\"/logout\"><button class=\"nav-button\" type=\"submit\">Sign out</button></form>\n");

        String name = escape(SiteConfig.PROJECT_NAME);
        String from = MENU.containsKey(current) ? current : "/";

        return """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>%s | %s</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Instrument+Sans:wght@400;500;600&family=Instrument+Serif:ital@0;1&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="/styles.css">
</head>
<body>
  <a class="skip" href="#main">Skip to content</a>
  <header class="site-header">
    <div class="wrap header-row">
      <a class="brand" href="/">%s</a>
      <nav aria-label="Main">
%s      </nav>
    </div>
  </header>
<!--flash-->
  <main id="main">
%s
  </main>

  <section class="newsletter" id="newsletter" aria-labelledby="newsletter-title">
    <div class="wrap newsletter-row">
      <div>
        <h2 id="newsletter-title">Weekly Word</h2>
        <p>One verse and one question, sent every Monday. You can unsubscribe at any time.</p>
      </div>
      <form class="subscribe" method="post" action="/subscribe">
        <input type="hidden" name="from" value="%s">
        <div class="trap" aria-hidden="true"><label for="nl-site">Leave this empty</label><input id="nl-site" name="website" type="text" tabindex="-1" autocomplete="off"></div>
        <label class="sr" for="nl-email">Email address</label>
        <input id="nl-email" name="email" type="email" required maxlength="254" autocomplete="email" placeholder="you@example.com">
        <button type="submit">Subscribe</button>
      </form>
    </div>
  </section>

  <footer class="site-footer">
    <div class="wrap footer-row">
      <p>Faith &middot; Inclusivity &middot; Social Responsibility</p>
      <p class="footer-links">
        <a href="https://www.vatican.va" target="_blank" rel="noopener">Vatican</a>
        <a href="https://www.usccb.org" target="_blank" rel="noopener">USCCB</a>
        <a href="https://www.catholic.com" target="_blank" rel="noopener">Catholic Answers</a>
        <a href="/sources">Sources</a>
      </p>
    </div>
  </footer>
  <script src="/script.js" defer></script>
</body>
</html>
""".formatted(escape(title), name, name, links, content, from);
    }

    static String flash(Flash f) {
        if (f == null) {
            return "";
        }
        return "  <div class=\"flash" + (f.error() ? " error\" role=\"alert\"" : "\" role=\"status\"") + ">"
                + escape(f.text()) + "</div>\n";
    }

    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
