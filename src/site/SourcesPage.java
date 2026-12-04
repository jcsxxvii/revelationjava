package site;

// References, team, data use and AI use. Add each prompt you used inside its own li tag.
final class SourcesPage {
    static String render(String user) {
        String content = """
    <div class="wrap">
      <section class="page-head">
        <h1>Sources</h1>
        <p class="lead">Cited texts, the project team, and a note on how this site was made.</p>
      </section>
      <ul class="sources">
        <li><a href="https://bible.usccb.org/bible" target="_blank" rel="noopener">The Bible. <em>New American Bible, Revised Edition.</em> USCCB.</a></li>
        <li><a href="https://www.vatican.va/archive/ENG0015/_INDEX.HTM" target="_blank" rel="noopener"><em>Catechism of the Catholic Church.</em> 2nd ed. Vatican: Libreria Editrice Vaticana, 1997. Nos. 50&ndash;141, 1700&ndash;1709, 1905&ndash;1912, 1939&ndash;1942.</a></li>
        <li><a href="https://www.vatican.va/archive/hist_councils/ii_vatican_council/documents/vat-ii_const_19651118_dei-verbum_en.html" target="_blank" rel="noopener">Second Vatican Council. <em>Dei Verbum.</em> 18 November 1965.</a></li>
        <li><a href="https://www.vatican.va/roman_curia/pontifical_councils/justpeace/documents/rc_pc_justpeace_doc_20060526_compendio-dott-soc_en.html" target="_blank" rel="noopener">Pontifical Council for Justice and Peace. <em>Compendium of the Social Doctrine of the Church.</em> 2004.</a></li>
        <li><a href="https://www.usccb.org/offices/justice-and-peace/catholic-social-teaching" target="_blank" rel="noopener">United States Conference of Catholic Bishops. Seven Themes of Catholic Social Teaching.</a></li>
        <li>De La Salle&ndash;College of Saint Benilde. Course syllabus, <em>Faith in Action: Bible and the Church.</em></li>
        <li><a href="https://www.catholic.com" target="_blank" rel="noopener">Further reading: Catholic Answers.</a></li>
      </ul>

      <section class="team">
        <h2>Project team</h2>
        <ul>
          <li>Louisse Angela Into: Created the design and coded the website. Added her reflection.</li>
          <li>Santino Arron Sta Maria: Provided the needed information (verses, sources, etc.). Added his reflection.</li>
        </ul>
      </section>

      <section class="ethics">
        <h2>Ethical use of AI tools</h2>
        <p>AI tools, including Claude (Anthropic) and Cursor (also known as Grok Build), were used to assist with drafting the design and code of this site.</p>
        <p>Prompts used:</p>
        <ol><li>"Please generate a mockup of a website using the color palette of white, gold, brown, and a hint of green."</li>
        <li>"How do I change the fonts for all of the pages?"</li></ol>
      </section>

      <section class="ethics">
        <h2>Your data</h2>
        <p>Your email address is used for sign-in codes and, if you subscribe, the Weekly Word. Reflections are saved only under your email and are visible only to you. Use the Remove button to delete a reflection, or the unsubscribe link in any newsletter to leave the list.</p>
      </section>
    </div>
""";
        return Layout.page("Sources", "/sources", content, user);
    }
}
