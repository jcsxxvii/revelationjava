package site;

// References and AI use. Add each prompt you used inside its own li tag.
final class SourcesPage {
    static String render() {
        String content = """
    <div class="wrap">
      <section class="page-head">
        <h1>Sources</h1>
        <p class="lead">Cited texts and a note on how this site was made.</p>
      </section>
      <ul class="sources">
        <li><a href="https://bible.usccb.org/bible" target="_blank" rel="noopener">The Bible. <em>New American Bible, Revised Edition.</em> USCCB.</a></li>
        <li><a href="https://www.vatican.va/archive/ENG0015/_INDEX.HTM" target="_blank" rel="noopener"><em>Catechism of the Catholic Church.</em> 2nd ed. Vatican: Libreria Editrice Vaticana, 1997. Nos. 50&ndash;141.</a></li>
        <li><a href="https://www.vatican.va/archive/hist_councils/ii_vatican_council/documents/vat-ii_const_19651118_dei-verbum_en.html" target="_blank" rel="noopener">Second Vatican Council. <em>Dei Verbum.</em> 18 November 1965.</a></li>
        <li><a href="https://www.vatican.va/roman_curia/pontifical_councils/justpeace/documents/rc_pc_justpeace_doc_20060526_compendio-dott-soc_en.html" target="_blank" rel="noopener">Pontifical Council for Justice and Peace. <em>Compendium of the Social Doctrine of the Church.</em> 2004.</a></li>
        <li><a href="https://www.usccb.org/offices/justice-and-peace/catholic-social-teaching" target="_blank" rel="noopener">United States Conference of Catholic Bishops. Seven Themes of Catholic Social Teaching.</a></li>
        <li>De La Salle&ndash;College of Saint Benilde. Course syllabus, <em>Faith in Action: Bible and the Church.</em></li>
        <li><a href="https://www.catholic.com" target="_blank" rel="noopener">Further reading: Catholic Answers.</a></li>
      </ul>
      <section class="ethics">
        <h2>Ethical use of tools</h2>
        <p>AI tools, including Claude (Anthropic), were used to help draft the design, wording, and code of this site.</p>
        <p>Prompts used:</p>
        <ol><li>[Paste prompt here]</li></ol>
      </section>
    </div>
""";

        String footer = """
  <footer class="site-footer center">
    <div class="wrap serif links">
      <a href="https://www.vatican.va" target="_blank" rel="noopener">Vatican.va</a>
      <a href="https://www.usccb.org" target="_blank" rel="noopener">USCCB.org</a>
      <a href="https://bible.usccb.org" target="_blank" rel="noopener">Bible.usccb.org</a>
    </div>
  </footer>
""";

        return Layout.page("Sources", "/sources", content, footer);
    }
}
