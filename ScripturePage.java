package site;

// Biblical insights page.
final class ScripturePage {
    static String render(String user) {
        String content = """
    <div class="wrap split">
      <section>
        <p class="eyebrow">Biblical Insight</p>
        <h1>In Scripture</h1>
        <p class="lead">Revelation begins with God&rsquo;s initiative, not our search.</p>
        <ol class="verses">
          <li id="romans"><span class="num">1:20</span><p><a href="https://bible.usccb.org/bible/romans/1" target="_blank" rel="noopener">Romans 1:20</a>. <em>&ldquo;Ever since the creation of the world, his invisible attributes of eternal power and divinity have been able to be understood and perceived in what he has made.&rdquo;</em></p></li>
          <li id="hebrews"><span class="num">1:1&ndash;2</span><p><a href="https://bible.usccb.org/bible/hebrews/1" target="_blank" rel="noopener">Hebrews 1:1&ndash;2</a>. <em>&ldquo;In times past, God spoke in partial and various ways to our ancestors through the prophets; in these last days, he spoke to us through a son&hellip;&rdquo;</em></p></li>
          <li id="john"><span class="num">1:14</span><p><a href="https://bible.usccb.org/bible/john/1" target="_blank" rel="noopener">John 1:14</a>. <em>&ldquo;And the Word became flesh and made his dwelling among us&hellip;&rdquo;</em></p></li>
          <li id="timothy"><span class="num">3:16</span><p><a href="https://bible.usccb.org/bible/2timothy/3" target="_blank" rel="noopener">2 Timothy 3:16</a>. <em>&ldquo;All scripture is inspired by God and is useful for teaching, for refutation, for correction, and for training in righteousness&hellip;&rdquo;</em></p></li>
        </ol>
        <p class="note">Scripture quotations: New American Bible, Revised Edition.</p>
      </section>
      <aside class="panel">
        <div class="rule">
          <h2>How to read this</h2>
          <ul class="plain">
            <li>Know the book: who wrote it, to whom, and in what form.</li>
            <li>Read the whole of Scripture, in the Church&rsquo;s living tradition.</li>
            <li>Keep Christ at the center.</li>
          </ul>
          <p class="note">See Dei Verbum 12.</p>
        </div>
      </aside>
    </div>

    <div class="wrap">
      <blockquote class="pullquote">
        <p>&ldquo;Sacred Scripture is the speech of God as it is put down in writing under the breath of the Holy Spirit.&rdquo;</p>
        <footer>Catechism of the Catholic Church 81</footer>
      </blockquote>
      <p class="next"><a href="/church">Next: The Church</a></p>
    </div>
""";
        return Layout.page("Scripture", "/scripture", content, user);
    }
}
