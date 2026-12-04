package site;

// Prayer and reflection form. Replace the bracketed text with your own words.
final class ReflectPage {
    static String render() {
        String content = """
    <div class="wrap split even">
      <section>
        <p class="eyebrow">A Short Prayer</p>
        <p class="prayer-text">Lord, you have spoken in creation,<br>in the Scriptures, and in your Son.<br>Open what is closed in me.<br>Teach me to listen, and to love<br>the person in front of me.<br>Amen.</p>
        <p class="note">Based on Dei Verbum 2 and the Benildean call to faith in action.</p>
      </section>

      <section class="form-card">
        <h2>Write a reflection</h2>
        <form id="reflection-form">
          <label for="name">Name (optional)</label>
          <input id="name" name="author" type="text" autocomplete="name">
          <label for="passage">Which passage stayed with you?</label>
          <input id="passage" name="passage" type="text" required>
          <label for="response">What will you do with what you have heard?</label>
          <textarea id="response" name="response" rows="4" required></textarea>
          <button type="submit">Save reflection</button>
          <p class="privacy" id="status" role="status">Your words stay in this browser. Nothing is published.</p>
        </form>
      </section>
    </div>

    <div class="wrap">
      <section id="saved" class="saved" hidden>
        <h2>Saved reflections</h2>
        <ul id="saved-list"></ul>
      </section>

      <section class="personal">
        <h2>Our reflections on faith and Church involvement</h2>
        <p>[Write your personal reflection here: what God&rsquo;s revelation means to you.]</p>
        <p>[Describe how you take part, or hope to take part, in the life of the Church and your community.]</p>
      </section>
    </div>
""";

        String footer = """
<script src="/script.js"></script>
""";

        return Layout.page("Reflect", "/reflect", content, footer);
    }
}
