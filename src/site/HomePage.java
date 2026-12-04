package site;

import java.util.regex.Pattern;

// Home page: title, purpose and Benildean identity.
final class HomePage {
    private static final Pattern VIDEO_ID = Pattern.compile("^[A-Za-z0-9_-]{6,20}$");

    static String render(String user) {
        String content = """
    <div class="wrap">
      <section class="hero">
        <div>
          <p class="eyebrow">De La Salle&ndash;College of Saint Benilde</p>
          <h1>God&rsquo;s Revelation</h1>
          <p class="lead">How God makes himself known: in creation, in Scripture, and in Jesus Christ.</p>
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

      <section class="path" aria-labelledby="path-title">
        <h2 id="path-title">How to use this site</h2>
        <ol>
          <li><span class="step">1</span><div><h3><a href="/scripture">Read Scripture</a></h3><p>Start with the passages where God speaks.</p></div></li>
          <li><span class="step">2</span><div><h3><a href="/church">Learn what the Church teaches</a></h3><p>See how revelation is handed on.</p></div></li>
          <li><span class="step">3</span><div><h3><a href="/social">Look at Social Teaching</a></h3><p>See how it is lived with others.</p></div></li>
          <li><span class="step">4</span><div><h3><a href="/reflect">Reflect, then take the quiz</a></h3><p>Write what you will do, and <a href="/quiz">test what you learned</a>.</p></div></li>
        </ol>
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

        if (VIDEO_ID.matcher(SiteConfig.YOUTUBE_ID).matches()) {
            content += "<section class=\"wrap video\"><h2>Watch</h2><div class=\"frame\">"
                    + "<iframe title=\"Course video\" allowfullscreen loading=\"lazy\" src=\"https://www.youtube-nocookie.com/embed/"
                    + SiteConfig.YOUTUBE_ID + "\"></iframe></div></section>";
        }

        content += "<section class=\"wrap banner\"><img src=\"/banner.png\" alt=\"A soft, warm photo of flowers as the background with a blurred rosary on the right.\" width=\"1100\" height=\"367\" loading=\"lazy\"></section>";

        return Layout.page("Home", "/", content, user);
    }
}
