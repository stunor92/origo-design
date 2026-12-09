// Merkevare- og temabryteren, versjonsvelgeren, menyen på smal skjerm, aktiv lenke i menyen, kopiering og ikonsøket.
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
  var faviconFile = { origo: "origo", orimap: "orimap", drive: "oridrive", course: "oricourse" };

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

  // ---------------------------------------------------------------- versjon

  // På GitHub Pages ligger siste release i roten, main under next/, forrige major under v/<versjon>/
  // og forhåndsvisningene under pr-preview/pr-<nummer>/; versions.json i roten sier hvilke som finnes
  // (scripts/pages-branch.sh). Uten den, som når siden vises lokalt, står bare versjonsnummeret.
  (function () {
    var m = location.pathname.match(/^(.*?\/)(next\/|v\/[^\/]+\/|pr-preview\/[^\/]+\/)?[^\/]*$/);
    var label = document.querySelector(".version");
    if (!m || !label || !window.fetch) return;
    var base = m[1], here = m[2] || "";
    fetch(base + "versions.json", { cache: "no-cache" })
      .then(function (r) { return r.ok ? r.json() : null; })
      .then(function (v) {
        if (!v || !v.release) return;
        var options = [["", "v" + v.release], ["next/", "Neste (main)"]];
        if (v.previous) options.push(["v/" + v.previous + "/", "v" + v.previous]);
        var preview = here.match(/^pr-preview\/pr-(\d+)\/$/);
        if (preview) options.push([here, "PR " + preview[1]]);
        var select = document.createElement("select");
        select.className = "version";
        select.setAttribute("aria-label", "Versjon av biblioteket");
        options.forEach(function (o) {
          var option = new Option(o[1], o[0], false, o[0] === here);
          select.add(option);
        });
        select.addEventListener("change", function () { location.href = base + select.value + location.hash; });
        label.replaceWith(select);
      })
      .catch(function () {});
  })();

  // ---------------------------------------------------------------- ikoner

  var search = document.getElementById("icon-search");
  var cells = Array.prototype.slice.call(document.querySelectorAll(".icon-cell"));
  var groups = Array.prototype.slice.call(document.querySelectorAll(".icon-group"));
  var count = document.getElementById("icon-count");
  var empty = document.getElementById("icon-empty");
  var total = Object.keys(window.ORIGO_ICONS).length;

  function filter() {
    var words = search.value.toLowerCase().trim().split(/\s+/).filter(Boolean);
    var shown = 0;
    cells.forEach(function (cell) {
      var hit = words.every(function (w) { return cell.dataset.search.indexOf(w) !== -1; });
      cell.hidden = !hit;
      if (hit) shown += cell.querySelectorAll("[data-icon]").length || 1;
    });
    groups.forEach(function (g) { g.hidden = !g.querySelector(".icon-cell:not([hidden])"); });
    count.textContent = words.length ? shown + " av " + total : total + " ikoner";
    empty.hidden = shown !== 0;
  }
  search.addEventListener("input", filter);
  filter();

  var dialog = document.getElementById("icon-dialog");
  var currentIcon;

  function svgOf(name) {
    var el = document.querySelector('[data-icon="' + name + '"] svg');
    return el ? el.outerHTML : "";
  }
  function sized(svg, px) { return svg.replace("<svg ", '<svg width="' + px + '" height="' + px + '" '); }
  function escapeHtml(s) { return s.replace(/[&<>"]/g, function (c) { return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[c]; }); }

  function openIcon(name) {
    var data = window.ORIGO_ICONS[name];
    if (!data || !svgOf(name)) return;
    currentIcon = name;
    var family = data.family || [[name, ""]];
    var previews = family.map(function (m) { return sized(svgOf(m[0]), 72); }).join("") +
      family.map(function (m) { return sized(svgOf(m[0]), 24); }).join("");
    document.getElementById("icon-previews").innerHTML =
      '<div class="on-surface">' + previews + "</div>" + '<div class="on-brand">' + previews + "</div>";
    // En fane (OrigoIcons.selected): slik appene bruker de to utgavene, i en liste, som valgt fane og på knappen i toppmenyen.
    var modes = document.getElementById("icon-modes");
    var filled = family.filter(function (m) { return /Filled$/.test(m[0]); })[0];
    if (filled && data.tab) {
      var plain = svgOf(family[0][0]), full = svgOf(filled[0]), label = escapeHtml(family[0][0]);
      modes.innerHTML =
        '<div class="icon-mode"><div class="demo muted-row">' + sized(plain, 22) + label + "</div>I en liste og en fane som ikke er valgt</div>" +
        '<div class="icon-mode"><div class="demo selected">' + sized(full, 22) + label + "</div>Valgt fane</div>" +
        '<div class="icon-mode"><div class="demo button">' + sized(full, 18) + label + "</div>Knapp i toppmenyen på web</div>";
      modes.hidden = false;
    } else {
      modes.innerHTML = "";
      modes.hidden = true;
    }
    var names = family.map(function (m) { return "OrigoIcons." + m[0] + (m[1] ? " (" + m[1].toLowerCase() + ")" : ""); });
    document.getElementById("icon-dialog-name").textContent = family.length > 1 ? names.join(" · ") : "OrigoIcons." + name;
    var docs = family.map(function (m) { return window.ORIGO_ICONS[m[0]].doc; }).filter(Boolean);
    document.getElementById("icon-dialog-doc").innerHTML = docs.join("") || '<p class="muted">Ingen beskrivelse i koden.</p>';
    var download = document.getElementById("icon-download");
    download.href = "site/ikoner/" + name + ".svg";
    download.setAttribute("download", name + ".svg");
    download.textContent = family.length > 1 ? "Last ned " + name + ".svg" : "Last ned SVG";
    document.getElementById("icon-copy").textContent = family.length > 1 ? "Kopier " + name : "Kopier navnet";
    document.getElementById("icon-source").href = window.ORIGO_ICONS_URL + "#L" + data.line;
    if (!dialog.open) dialog.showModal();
    history.replaceState(null, "", "#ikon-" + name);
  }

  document.getElementById("icon-groups").addEventListener("click", function (e) {
    var target = e.target.closest("[data-icon]");
    if (target) openIcon(target.dataset.icon);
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
