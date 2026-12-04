package site;

// Church teaching page.
final class ChurchPage {
    // YouTube video ID (the part after "v=" in the link). Leave empty to hide the video.
    private static final String VIDEO_ID = "YzDx5Yfui_M";

    private static String video() {
        if (!VIDEO_ID.matches("^[A-Za-z0-9_-]{6,20}$")) {
            return "";
        }
        return "<section class=\"video\"><h2>God's Revelation in the Bible</h2><div class=\"frame\">"
                + "<iframe title=\"Church video\" allowfullscreen loading=\"lazy\" src=\"https://www.youtube-nocookie.com/embed/"
                + VIDEO_ID + "\"></iframe></div></section>";
    }

    static String render(String user) {
        String content = """
    <div class="wrap">
      <section class="page-head">
        <h1>The Church</h1>
        <p class="eyebrow">Teaching and Tradition</p>
        <p class="lead">What God revealed in Christ is handed on in Scripture and Tradition.</p>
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

      <section class="terms" aria-labelledby="terms-title">
        <h2 id="terms-title">Key terms</h2>
        <dl>
          <div><dt>Revelation</dt><dd>God makes himself and his plan known to us. <span class="ref">CCC 50&ndash;53</span></dd></div>
          <div><dt>Deposit of faith</dt><dd>The one body of truth, found in Scripture and Tradition, entrusted to the Church. <span class="ref">CCC 84</span></dd></div>
          <div><dt>Tradition</dt><dd>The living handing on of the Gospel, from the apostles to every generation. <span class="ref">CCC 75&ndash;79</span></dd></div>
          <div><dt>Canon</dt><dd>The list of books the Church receives as inspired: 46 in the Old Testament and 27 in the New. <span class="ref">CCC 120</span></dd></div>
          <div><dt>Magisterium</dt><dd>The teaching office of the pope and the bishops, who serve the word of God. <span class="ref">CCC 85&ndash;87</span></dd></div>
        </dl>
      </section>

      <section class="documents" aria-labelledby="documents-title">
        <h2 id="documents-title">Read the documents</h2>
        <ul class="plain">
          <li><a href="https://www.vatican.va/archive/hist_councils/ii_vatican_council/documents/vat-ii_const_19651118_dei-verbum_en.html" target="_blank" rel="noopener">Dei Verbum</a></li>
          <li><a href="https://www.vatican.va/archive/ENG0015/_INDEX.HTM" target="_blank" rel="noopener">Catechism of the Catholic Church</a></li>
          <li><a href="https://www.vatican.va/roman_curia/pontifical_councils/justpeace/documents/rc_pc_justpeace_doc_20060526_compendio-dott-soc_en.html" target="_blank" rel="noopener">Compendium of the Social Doctrine of the Church</a></li>
        </ul>
      </section>

      %s
      <p class="next"><a href="/social">Next: Social Teaching</a></p>
    </div>
""".formatted(video());
        return Layout.page("Church", "/church", content, user);
    }
}
