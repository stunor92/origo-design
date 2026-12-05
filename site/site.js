// Merkevare- og temabryteren, menyen på smal skjerm, aktiv lenke i menyen, kopiering og ikonsøket.
(function () {
  "use strict";
  var root = document.documentElement;
  var toastTimer;

  function toast(text) {
    var el = document.getElementById("toast");
    el.textContent = text;
    el.classList.add("show");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(function () { el.classList.remove("show"); }, 1600);
  }

  function copy(text, label) {
    var done = function () { toast((label || text) + " er kopiert"); };
    if (navigator.clipboard) navigator.clipboard.writeText(text).then(done, function () { toast(text); });
    else toast(text);
  }

  // ---------------------------------------------------------------- merkevare og tema

  var favicon = document.querySelector("link[rel=icon]");
  var faviconFile = { origo: "origo", orimap: "orimap", drive: "oridrive" };

  function markPressed() {
    document.querySelectorAll("[data-set-brand]").forEach(function (b) {
      if (b.closest(".segmented")) b.setAttribute("aria-pressed", String(b.dataset.setBrand === root.dataset.brand));
    });
    document.querySelectorAll("[data-set-theme]").forEach(function (b) {
      b.setAttribute("aria-pressed", String(b.dataset.setTheme === root.dataset.themeChoice));
    });
    favicon.href = "site/logoer/" + faviconFile[root.dataset.brand] + "-merke-lys.png";
  }

  function applyTheme() {
    var choice = root.dataset.themeChoice || "system";
    root.dataset.theme = choice === "system" ? (dark.matches ? "dark" : "light") : choice;
  }

  var dark = matchMedia("(prefers-color-scheme: dark)");
  dark.addEventListener("change", applyTheme);

  document.addEventListener("click", function (e) {
    var brand = e.target.closest("[data-set-brand]");
    if (brand) {
      root.dataset.brand = brand.dataset.setBrand;
      localStorage.setItem("origo-site-brand", root.dataset.brand);
      markPressed();
      if (!brand.closest(".segmented")) window.scrollTo({ top: 0 });
      return;
    }
    var theme = e.target.closest("[data-set-theme]");
    if (theme) {
      root.dataset.themeChoice = theme.dataset.setTheme;
      localStorage.setItem("origo-site-theme", root.dataset.themeChoice);
      applyTheme();
      markPressed();
      return;
    }
    var copyable = e.target.closest("[data-copy]");
    if (copyable) copy(copyable.dataset.copy);
  });
  markPressed();

  // ---------------------------------------------------------------- meny

  var nav = document.getElementById("nav");
  var menuButton = document.getElementById("menu-button");
  menuButton.addEventListener("click", function () {
    var open = nav.classList.toggle("open");
    menuButton.setAttribute("aria-expanded", String(open));
  });
  nav.addEventListener("click", function (e) {
    if (e.target.closest("a")) { nav.classList.remove("open"); menuButton.setAttribute("aria-expanded", "false"); }
  });

  // Aktiv lenke: den siste seksjonen som har passert toppen av vinduet.
  var links = {};
  nav.querySelectorAll('a[href^="#"]').forEach(function (a) { links[a.getAttribute("href").slice(1)] = a; });
  var sections = Array.prototype.slice.call(document.querySelectorAll("section.page"));
  var ticking = false;
  function markActive() {
    ticking = false;
    var line = document.querySelector(".topbar").offsetHeight + 120;
    var current = null;
    sections.forEach(function (s) { if (s.getBoundingClientRect().top <= line) current = s.id; });
    if (window.innerHeight + window.scrollY >= document.documentElement.scrollHeight - 2) current = sections[sections.length - 1].id;
    Object.keys(links).forEach(function (id) { links[id].classList.toggle("active", id === current); });
  }
  window.addEventListener("scroll", function () {
    if (!ticking) { ticking = true; requestAnimationFrame(markActive); }
  }, { passive: true });
  markActive();

  // ---------------------------------------------------------------- ikoner

  var search = document.getElementById("icon-search");
  var cells = Array.prototype.slice.call(document.querySelectorAll(".icon-cell"));
  var count = document.getElementById("icon-count");
  var empty = document.getElementById("icon-empty");

  function filter() {
    var words = search.value.toLowerCase().trim().split(/\s+/).filter(Boolean);
    var shown = 0;
    cells.forEach(function (cell) {
      var hit = words.every(function (w) { return cell.dataset.search.indexOf(w) !== -1; });
      cell.hidden = !hit;
      if (hit) shown++;
    });
    count.textContent = words.length ? shown + " av " + cells.length : cells.length + " ikoner";
    empty.hidden = shown !== 0;
  }
  search.addEventListener("input", filter);
  filter();

  var dialog = document.getElementById("icon-dialog");
  var currentIcon;

  function openIcon(name) {
    var cell = document.querySelector('.icon-cell[data-icon="' + name + '"]');
    var data = window.ORIGO_ICONS[name];
    if (!cell || !data) return;
    currentIcon = name;
    var svg = cell.querySelector("svg").outerHTML;
    var sized = function (px) { return svg.replace("<svg ", '<svg width="' + px + '" height="' + px + '" '); };
    document.getElementById("icon-previews").innerHTML =
      '<div class="on-surface">' + sized(72) + sized(24) + "</div>" +
      '<div class="on-brand">' + sized(72) + sized(24) + "</div>";
    document.getElementById("icon-dialog-name").textContent = "OrigoIcons." + name;
    document.getElementById("icon-dialog-doc").innerHTML = data.doc || '<p class="muted">Ingen beskrivelse i koden.</p>';
    var download = document.getElementById("icon-download");
    download.href = "site/ikoner/" + name + ".svg";
    download.setAttribute("download", name + ".svg");
    document.getElementById("icon-source").href = window.ORIGO_ICONS_URL + "#L" + data.line;
    if (!dialog.open) dialog.showModal();
    history.replaceState(null, "", "#ikon-" + name);
  }

  document.getElementById("icon-grid").addEventListener("click", function (e) {
    var cell = e.target.closest(".icon-cell");
    if (cell) openIcon(cell.dataset.icon);
  });
  document.getElementById("icon-copy").addEventListener("click", function () {
    copy("OrigoIcons." + currentIcon);
  });
  dialog.addEventListener("close", function () {
    if (location.hash.indexOf("#ikon-") === 0) history.replaceState(null, "", "#ikoner");
  });
  dialog.addEventListener("click", function (e) { if (e.target === dialog) dialog.close(); });

  if (location.hash.indexOf("#ikon-") === 0) {
    document.getElementById("ikoner").scrollIntoView();
    openIcon(decodeURIComponent(location.hash.slice(6)));
  }
})();
