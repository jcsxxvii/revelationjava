// Small helpers for forms. The site works without this file.
(function () {
  // Shows how many characters are left in a text area.
  document.querySelectorAll(".count").forEach((counter) => {
    const field = document.getElementById(counter.dataset.for);
    const max = Number(counter.dataset.max);
    if (!field) return;
    const update = () => { counter.textContent = field.value.length + " of " + max + " characters"; };
    field.addEventListener("input", update);
    update();
  });

  // Keeps only digits in the verification code.
  const code = document.getElementById("code");
  if (code) {
    code.addEventListener("input", () => { code.value = code.value.replace(/\D/g, "").slice(0, 6); });
  }

  // Stops a second click from sending the same form twice.
  document.querySelectorAll("form").forEach((form) => {
    form.addEventListener("submit", () => {
      const button = form.querySelector('button[type="submit"]');
      if (!button || form.classList.contains("quiz")) return;
      setTimeout(() => { button.disabled = true; }, 0);
    });
  });
  window.addEventListener("pageshow", () => {
    document.querySelectorAll('button[type="submit"]').forEach((b) => { b.disabled = false; });
  });
})();
