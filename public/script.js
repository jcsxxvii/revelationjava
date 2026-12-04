// Saves reflections in this browser only.
(function () {
  const form = document.getElementById("reflection-form");
  if (!form) return;

  const KEY = "reflections";
  const section = document.getElementById("saved");
  const list = document.getElementById("saved-list");
  const status = document.getElementById("status");
  let memory = [];

  function load() {
    try { return JSON.parse(localStorage.getItem(KEY)) || []; }
    catch (e) { return memory; }
  }
  function store(items) {
    memory = items;
    try { localStorage.setItem(KEY, JSON.stringify(items)); return true; }
    catch (e) { return false; }
  }
  function line(tag, text, className) {
    const el = document.createElement(tag);
    el.textContent = text;
    if (className) el.className = className;
    return el;
  }
  function render() {
    const items = load();
    section.hidden = items.length === 0;
    list.replaceChildren();
    items.forEach((item, index) => {
      const li = document.createElement("li");
      const remove = line("button", "Remove", "remove");
      remove.type = "button";
      remove.addEventListener("click", () => {
        const next = load();
        next.splice(index, 1);
        store(next);
        render();
      });
      li.append(
        line("p", (item.author || "Anonymous") + " \u00b7 " + item.date, "meta"),
        line("h3", item.passage),
        line("p", item.response),
        remove
      );
      list.append(li);
    });
  }

  form.addEventListener("submit", (event) => {
    event.preventDefault();
    const data = new FormData(form);
    const passage = data.get("passage").trim();
    const response = data.get("response").trim();
    if (!passage || !response) {
      status.textContent = "Please answer both questions before saving.";
      return;
    }
    const items = load();
    items.unshift({
      author: data.get("author").trim(),
      passage,
      response,
      date: new Date().toLocaleDateString()
    });
    const saved = store(items);
    form.reset();
    render();
    status.textContent = saved
      ? "Saved in this browser. Nothing is published."
      : "Shown below, but this browser could not keep it.";
  });

  render();
})();
