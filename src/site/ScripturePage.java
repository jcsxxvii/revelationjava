package site;

// Biblical insights page.
final class ScripturePage {
    static String render() {
        String content = """
    <div class="wrap split">
      <section>
        <p class="eyebrow">Biblical Insight</p>
        <h1>In Scripture</h1>
        <p class="lead">Revelation begins with God&rsquo;s initiative, not our search.</p>
        <ol class="verses">
          <li id="romans"><span class="num">20</span><p><a href="https://bible.usccb.org/bible/romans/1" target="_blank" rel="noopener">Romans 1:20</a> &mdash; <em>&ldquo;Ever since the creation of the world, his invisible attributes of eternal power and divinity have been able to be understood and perceived in what he has made.&rdquo;</em></p></li>
          <li id="hebrews"><span class="num">1&ndash;2</span><p><a href="https://bible.usccb.org/bible/hebrews/1" target="_blank" rel="noopener">Hebrews 1:1&ndash;2</a> &mdash; <em>&ldquo;In times past, God spoke in partial and various ways to our ancestors through the prophets; in these last days, he spoke to us through a son&hellip;&rdquo;</em></p></li>
          <li id="john"><span class="num">14</span><p><a href="https://bible.usccb.org/bible/john/1" target="_blank" rel="noopener">John 1:14</a> &mdash; <em>&ldquo;And the Word became flesh and made his dwelling among us&hellip;&rdquo;</em></p></li>
        </ol>
        <p class="note">Scripture quotations: New American Bible, Revised Edition.</p>
      </section>
      <aside class="panel">
        <div class="rule">
          <h2>How to read this</h2>
          <ul class="plain">
            <li>Context of the book.</li>
            <li>The Church&rsquo;s living tradition.</li>
            <li>Christ as the center.</li>
          </ul>
        </div>
      </aside>
    </div>
""";

        String footer = """
  <footer class="site-footer dark center">
    <div class="wrap">
      <p class="serif">&ldquo;Sacred Scripture is the speech of God as it is put down in writing under the breath of the Holy Spirit.&rdquo; &mdash; Catechism 81</p>
    </div>
  </footer>
""";

        return Layout.page("Scripture", "/scripture", content, footer);
    }
}
