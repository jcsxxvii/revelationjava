package site;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Prayer and reflection page. Reflections are saved on the server for the signed-in email.
final class ReflectPage {
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("d MMM yyyy").withZone(ZoneId.of("Asia/Manila"));

    static String render(String user) {
        String form = user == null ? signedOutCard() : formCard(user);
        String saved = user == null ? "" : savedSection(user);

        String content = """
    <div class="wrap split even">
      <section>
        <p class="eyebrow">A Short Prayer</p>
        <p class="prayer-text">Lord, you have spoken in creation,<br>in the Scriptures, and in your Son.<br>Open what is closed in me.<br>Teach me to listen, and to love<br>the person in front of me.<br>Amen.</p>
        <p class="note">Based on Dei Verbum 2 and the Benildean call to faith in action.</p>
      </section>
      %s
    </div>

    <div class="wrap">
      %s
      <section class="personal">
        <h2>Our reflections on faith and Church involvement</h2>
        <p>As Benildeans, We believe in living my faith in addition to 
        participating in Church activities and prayer. 
        We can show my faith by being more patient and understanding of others, 
        accepting of differences and generous to those in need.</p>
        <p>Through our participation in the Church we can be 
        reminded of our responsibility to other members of the community 
        to show them love and support. Our hope is that by incorporating 
        these ideas into our everyday life, we can inspire others to do 
        the same and bring about a more positive environment for everyone.</p>
      </section>
      <p class="next"><a href="/quiz">Next: Take the quiz</a></p>
    </div>
""".formatted(form, saved);

        return Layout.page("Reflect", "/reflect", content, user);
    }

    private static String signedOutCard() {
        return """
<section class="form-card">
        <h2>Write a reflection</h2>
        <p>Sign in with your email to write reflections and keep them. We send a six digit code, so there is no password to remember.</p>
        <p class="actions"><a class="button" href="/login">Sign in</a></p>
      </section>""";
    }

    private static String formCard(String user) {
        return """
<section class="form-card">
        <h2>Write a reflection</h2>
        <form method="post" action="/reflect">
          <label for="name">Name (optional)</label>
          <input id="name" name="author" type="text" maxlength="60" autocomplete="name">
          <label for="passage">Which passage stayed with you?</label>
          <input id="passage" name="passage" type="text" maxlength="120" required>
          <label for="response">What will you do with what you have heard?</label>
          <textarea id="response" name="response" rows="4" maxlength="1500" required></textarea>
          <p class="count" data-for="response" data-max="1500"></p>
          <button type="submit">Save reflection</button>
          <p class="privacy">Signed in as %s. Only you can see what you save.</p>
        </form>
      </section>""".formatted(Layout.escape(user));
    }

    private static String savedSection(String user) {
        List<Store.Reflection> items = Store.reflectionsFor(user);
        StringBuilder list = new StringBuilder();
        for (Store.Reflection r : items) {
            String who = r.author().isEmpty() ? "Anonymous" : Layout.escape(r.author());
            list.append("<li><p class=\"meta\">").append(who).append(" &middot; ")
                    .append(DATE.format(java.time.Instant.ofEpochMilli(r.time()))).append("</p>")
                    .append("<h3>").append(Layout.escape(r.passage())).append("</h3>")
                    .append("<p class=\"entry\">").append(Layout.escape(r.response())).append("</p>")
                    .append("<form method=\"post\" action=\"/reflect/delete\"><input type=\"hidden\" name=\"id\" value=\"")
                    .append(Layout.escape(r.id())).append("\"><button class=\"remove\" type=\"submit\">Remove</button></form></li>\n");
        }
        String body = items.isEmpty()
                ? "<p class=\"empty\">You have not saved a reflection yet. Write your first one above.</p>"
                : "<ul>" + list + "</ul>";
        return "<section id=\"saved\" class=\"saved\"><h2>Your saved reflections</h2>" + body + "</section>";
    }
}
