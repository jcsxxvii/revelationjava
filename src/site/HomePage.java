package site;

// Home page: title, purpose and Benildean identity.
final class HomePage {
    static String render() {
        String content = """
    <div class="wrap">
      <section class="hero">
        <div>
          <p class="eyebrow">De La Salle&ndash;College of Saint Benilde</p>
          <h1>God&rsquo;s Revelation</h1>
          <p class="lead">How God makes himself known &mdash; in creation, in Scripture, and in Jesus Christ.</p>
          <p class="intro">A course site on revelation, the Church, and Catholic Social Teaching, shaped by Benildean faith, inclusivity, and social responsibility.</p>
          <p class="actions"><a class="button" href="/scripture">Begin with Scripture</a><a class="text-link" href="/reflect">Write a reflection</a></p>
        </div>
        <figure class="arch">
          <blockquote>&ldquo;In His goodness and wisdom God chose to reveal Himself&hellip;&rdquo;</blockquote>
          <figcaption>Dei Verbum 2</figcaption>
        </figure>
      </section>

      <section class="cards" aria-label="Three ways God is made known">
        <a class="card" href="/scripture#romans"><h2>Creation</h2><p>The world speaks of its Maker.</p></a>
        <a class="card" href="/scripture"><h2>Scripture</h2><p>God&rsquo;s word, written for the Church.</p></a>
        <a class="card" href="/scripture#john"><h2>Christ</h2><p>The fullness of revelation.</p></a>
      </section>
    </div>

    <section class="band">
      <div class="wrap values">
        <div><h3>Faith</h3><p>We listen to God, who speaks first.</p></div>
        <div><h3>Inclusivity</h3><p>Every person is welcome to hear and to ask.</p></div>
        <div><h3>Social Responsibility</h3><p>What we receive, we live out in service.</p></div>
      </div>
    </section>
""";

        if (!SiteConfig.YOUTUBE_ID.isBlank()) {
            content += "<section class=\"wrap video\"><h2>Watch</h2><div class=\"frame\">"
                    + "<iframe title=\"Course video\" allowfullscreen loading=\"lazy\" src=\"https://www.youtube-nocookie.com/embed/"
                    + SiteConfig.YOUTUBE_ID + "\"></iframe></div></section>";
        }

        String footer = """
  <footer class="site-footer dark">
    <div class="wrap footer-row">
      <p>Faith &middot; Inclusivity &middot; Social Responsibility</p>
      <p>Benilde</p>
    </div>
  </footer>
""";

        return Layout.page("Home", "/", content, footer);
    }
}
