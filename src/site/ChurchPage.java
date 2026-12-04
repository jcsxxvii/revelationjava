package site;

// Church teaching and Catholic Social Teaching page.
final class ChurchPage {
    static String render() {
        String content = """
    <div class="wrap">
      <section class="page-head">
        <h1>The Church</h1>
        <p class="eyebrow">Teaching and Social Witness</p>
        <p class="lead">What God revealed in Christ is handed on in Scripture and Tradition, and lived in love of neighbor.</p>
      </section>

      <section class="columns">
        <div>
          <h2>Scripture and Tradition</h2>
          <ul class="dashes">
            <li>One sacred deposit of the word of God.</li>
            <li>The Magisterium serves the word; it does not stand above it.</li>
            <li>The Spirit guides the Church into the truth already given in Christ.</li>
          </ul>
        </div>
        <div>
          <h2>A living communion</h2>
          <ul class="dashes">
            <li>Liturgy makes the mystery present.</li>
            <li>The saints show revelation believed.</li>
            <li>Every baptized person shares the mission.</li>
          </ul>
        </div>
      </section>

      <section class="principles">
        <p class="eyebrow">From Revelation to Action</p>
        <ol>
          <li><span class="num">01</span><h3>Human Dignity</h3><p>Every person bears the image of God. <span class="ref">Genesis 1:27</span></p></li>
          <li><span class="num">02</span><h3>Common Good</h3><p>Revelation calls us beyond private belief. <span class="ref">Acts 2:44&ndash;45</span></p></li>
          <li><span class="num">03</span><h3>Solidarity</h3><p>We belong to one another, especially the poor. <span class="ref">1 Corinthians 12:26</span></p></li>
        </ol>
      </section>
    </div>
""";

        String footer = """
  <footer class="site-footer center">
    <div class="wrap serif links">
      <a href="https://www.vatican.va/archive/hist_councils/ii_vatican_council/documents/vat-ii_const_19651118_dei-verbum_en.html" target="_blank" rel="noopener">Dei Verbum</a>
      <a href="https://www.vatican.va/archive/ENG0015/_INDEX.HTM" target="_blank" rel="noopener">Catechism of the Catholic Church</a>
      <a href="https://www.vatican.va/roman_curia/pontifical_councils/justpeace/documents/rc_pc_justpeace_doc_20060526_compendio-dott-soc_en.html" target="_blank" rel="noopener">Compendium of the Social Doctrine of the Church</a>
    </div>
  </footer>
""";

        return Layout.page("Church", "/church", content, footer);
    }
}
