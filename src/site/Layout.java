package site;

import java.util.LinkedHashMap;
import java.util.Map;

// Header, navigation and page frame shared by every page.
final class Layout {
    private static final Map<String, String> MENU = new LinkedHashMap<>();

    static {
        MENU.put("/", "Home");
        MENU.put("/scripture", "Scripture");
        MENU.put("/church", "Church");
        MENU.put("/reflect", "Reflect");
        MENU.put("/quiz", "Quiz");
        MENU.put("/sources", "Sources");
    }

    static String page(String title, String current, String content, String footer) {
        StringBuilder links = new StringBuilder();
        MENU.forEach((path, label) -> links
                .append("<a href=\"").append(path).append('"')
                .append(path.equals(current) ? " aria-current=\"page\"" : "")
                .append('>').append(label).append("</a>\n"));

        String name = escape(SiteConfig.PROJECT_NAME);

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
  <header class="site-header">
    <div class="wrap header-row">
      <a class="brand" href="/">%s</a>
      <nav aria-label="Main">
%s      </nav>
    </div>
  </header>
  <main>
%s
  </main>
%s
</body>
</html>
""".formatted(title, name, name, links, content, footer);
    }

    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
