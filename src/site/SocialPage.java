package site;

// Catholic Social Teaching page.
final class SocialPage {
    static String render(String user) {
        String content = """
    <div class="wrap">
      <section class="page-head">
        <h1>Social Teaching</h1>
        <p class="eyebrow">From Revelation to Action</p>
        <p class="lead">God&rsquo;s word asks for a response. The Church&rsquo;s social teaching shows what that response looks like.</p>
      </section>

      <section class="principles" aria-label="Three principles">
        <article class="principle" id="dignity">
          <div class="side">
            <h2>Human Dignity</h2>
            <p class="cite"><a href="https://bible.usccb.org/bible/genesis/1" target="_blank" rel="noopener">Genesis 1:27</a><br>CCC 1700&ndash;1709</p>
            <span class="tag">Inclusivity</span>
          </div>
          <div>
            <blockquote>&ldquo;God created mankind in his image; in the image of God he created them; male and female he created them.&rdquo;</blockquote>
            <p>Every person bears the image of God. Worth is a gift, not something earned, and nobody can lose it.</p>
            <p><strong>In practice.</strong> Treat classmates, staff, and strangers with respect, whatever their background or ability.</p>
          </div>
        </article>

        <article class="principle" id="common-good">
          <div class="side">
            <h2>Common Good</h2>
            <p class="cite"><a href="https://bible.usccb.org/bible/acts/2" target="_blank" rel="noopener">Acts 2:44&ndash;45</a><br>CCC 1905&ndash;1912</p>
            <span class="tag">Social Responsibility</span>
          </div>
          <div>
            <blockquote>&ldquo;All who believed were together and had all things in common; they would sell their property and possessions and divide them among all according to each one&rsquo;s need.&rdquo;</blockquote>
            <p>The common good is the set of social conditions that lets every person and group reach fulfillment. Revelation calls us beyond private belief.</p>
            <p><strong>In practice.</strong> Join school and community efforts, and ask who benefits from a decision and who is left out.</p>
          </div>
        </article>

        <article class="principle" id="solidarity">
          <div class="side">
            <h2>Solidarity</h2>
            <p class="cite"><a href="https://bible.usccb.org/bible/matthew/25" target="_blank" rel="noopener">Matthew 25:40</a><br>CCC 1939&ndash;1942</p>
            <span class="tag">Faith</span>
          </div>
          <div>
            <blockquote>&ldquo;Amen, I say to you, whatever you did for one of these least brothers of mine, you did for me.&rdquo;</blockquote>
            <p>We belong to one another, especially to the poor. Solidarity is a firm commitment to the good of all, not a passing feeling.</p>
            <p><strong>In practice.</strong> Take part in outreach, speak up for those who are ignored, and keep serving after the event ends.</p>
          </div>
        </article>
      </section>

      <section class="more" aria-labelledby="more-title">
        <h2 id="more-title">Four more themes</h2>
        <p>The U.S. bishops list seven themes of Catholic Social Teaching. Beyond the three above, these four complete the list.</p>
        <ul class="dashes two">
          <li><strong>Rights and Responsibilities.</strong> Every person has a right to what makes life decent, and a duty to others.</li>
          <li><strong>Option for the Poor and Vulnerable.</strong> The needs of the poor come first when we decide how to act.</li>
          <li><strong>The Dignity of Work.</strong> Work shares in God&rsquo;s creation. Workers deserve fair pay and safe conditions.</li>
          <li><strong>Care for God&rsquo;s Creation.</strong> The earth is a gift we are asked to protect.</li>
        </ul>
      </section>

      <section class="benilde" aria-labelledby="benilde-title">
        <h2 id="benilde-title">The Benildean connection</h2>
        <p>Saint Benilde Romançon was a De La Salle Brother who spent his life teaching children. The three Benildean values at Benilde turn these principles into habits: faith that listens, inclusivity that welcomes, and social responsibility that serves.</p>
      </section>

      <p class="next"><a href="/reflect">Next: Write a reflection</a></p>
    </div>
""";

        content += "<section class=\"wrap banner\"><img src=\"/banner2.png\" alt=\"People at a table with aesthetic lighting\" width=\"1100\" height=\"367\" loading=\"lazy\"></section>";

        return Layout.page("Social Teaching", "/social", content, user);
    }
}
