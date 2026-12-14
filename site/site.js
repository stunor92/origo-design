// Kompass: merkevare- og temabryteren, versjonsvelgeren, menyen på smal skjerm, kopiering, ikonsøket,
// komponentene live (rammene med lekeplassen) og lenkene fra den gamle siden med alt på én side.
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

  // <base> peker på roten av utgaven; et anker på denne siden må derfor ha med stien.
  function here(hash) { return location.pathname + location.search + (hash || ""); }

  // ---------------------------------------------------------------- lenker fra den gamle siden

  if (window.ORIGO_OLD_ANCHORS && location.hash.length > 1) {
    var anchor = decodeURIComponent(location.hash.slice(1));
    var target = window.ORIGO_OLD_ANCHORS[anchor];
    if (!target && anchor.indexOf("komponent-") === 0) target = "komponenter/" + anchor.slice(10) + "/";
    if (!target && anchor.indexOf("ikon-") === 0) target = "ikoner/#" + anchor;
    if (!target && anchor.indexOf("farge-") === 0) target = "profil/farger/#" + anchor;
    if (target) { location.replace(new URL(target, document.baseURI).href); return; }
  }

  // ---------------------------------------------------------------- merkevare og tema

  var favicon = document.querySelector("link[rel=icon]");
  var faviconFile = { origo: "origo", organiser: "oriorganiser", orimap: "orimap", drive: "oridrive", course: "oricourse" };
  var themeNames = { light: "Lyst tema", dark: "Mørkt tema", system: "Tema som systemet" };
  var themeOrder = ["light", "dark", "system"];
  var dark = matchMedia("(prefers-color-scheme: dark)");

  function frames() { return Array.prototype.slice.call(document.querySelectorAll("iframe[data-origo]")); }

  // Lekeplassen i rammene følger bryterne her (playground/src/main.kt).
  function tellFrames() {
    frames().forEach(function (f) {
      if (f.contentWindow) f.contentWindow.postMessage({ origo: "theme", brand: root.dataset.brand, dark: root.dataset.theme === "dark" }, "*");
    });
  }

  function markPressed() {
    document.querySelectorAll("[data-set-brand]").forEach(function (b) {
      if (b.closest(".segmented")) b.setAttribute("aria-pressed", String(b.dataset.setBrand === root.dataset.brand));
    });
    var choice = root.dataset.themeChoice || "system";
    var button = document.getElementById("theme-button");
    button.setAttribute("aria-label", themeNames[choice] + ". Trykk for å bytte.");
    button.title = themeNames[choice];
    favicon.href = "site/logoer/" + faviconFile[root.dataset.brand] + "-merke-lys.svg";
  }

  function applyTheme() {
    var choice = root.dataset.themeChoice || "system";
    root.dataset.theme = choice === "system" ? (dark.matches ? "dark" : "light") : choice;
    tellFrames();
  }
  dark.addEventListener("change", applyTheme);

  document.getElementById("theme-button").addEventListener("click", function () {
    var next = themeOrder[(themeOrder.indexOf(root.dataset.themeChoice || "system") + 1) % themeOrder.length];
    root.dataset.themeChoice = next;
    localStorage.setItem("origo-site-theme", next);
    applyTheme();
    markPressed();
    toast(themeNames[next]);
  });

  document.addEventListener("click", function (e) {
    var brand = e.target.closest("[data-set-brand]");
    if (brand) {
      root.dataset.brand = brand.dataset.setBrand;
      localStorage.setItem("origo-site-brand", root.dataset.brand);
      markPressed();
      tellFrames();
      if (!brand.closest(".segmented")) window.scrollTo({ top: 0 });
      return;
    }
    var copyable = e.target.closest("[data-copy]");
    if (copyable) copy(copyable.dataset.copy);
    // Ankere på samme side, som <base> ellers ville sendt til forsiden.
    var link = e.target.closest('a[href^="#"]');
    if (link) {
      e.preventDefault();
      var el = document.getElementById(link.getAttribute("href").slice(1));
      if (el) { el.scrollIntoView(); history.replaceState(null, "", here(link.getAttribute("href"))); }
    }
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
  var current = nav.querySelector("[aria-current=page]");
  if (current && current.scrollIntoView && nav.scrollHeight > nav.clientHeight) {
    nav.scrollTop = current.offsetTop - nav.clientHeight / 3;
  }

  // ---------------------------------------------------------------- versjon

  // På GitHub Pages ligger siste release i roten, main under next/, forrige major under v/<versjon>/
  // og forhåndsvisningene under pr-preview/pr-<nummer>/; versions.json i roten sier hvilke som finnes
  // (scripts/pages-branch.sh). Uten den, som når siden vises lokalt, står bare versjonsnummeret.
  (function () {
    var rootPath = new URL(document.baseURI).pathname;
    var m = rootPath.match(/^(.*?\/)(next\/|v\/[^\/]+\/|pr-preview\/[^\/]+\/)?$/);
    var label = document.querySelector(".version");
    if (!m || !label || !window.fetch) return;
    var base = m[1], version = m[2] || "", page = location.pathname.slice(rootPath.length);
    fetch(base + "versions.json", { cache: "no-cache" })
      .then(function (r) { return r.ok ? r.json() : null; })
      .then(function (v) {
        if (!v || !v.release) return;
        var options = [["", "v" + v.release], ["next/", "Neste (main)"]];
        if (v.previous) options.push(["v/" + v.previous + "/", "v" + v.previous]);
        var preview = version.match(/^pr-preview\/pr-(\d+)\/$/);
        if (preview) options.push([version, "PR " + preview[1]]);
        var select = document.createElement("select");
        select.className = "version";
        select.setAttribute("aria-label", "Versjon av biblioteket");
        options.forEach(function (o) { select.add(new Option(o[1], o[0], false, o[0] === version)); });
        select.addEventListener("change", function () { location.href = base + select.value + page + location.hash; });
        label.replaceWith(select);
      })
      .catch(function () {});
  })();

  // ---------------------------------------------------------------- lekeplassen

  // Kotlin/Wasm trenger WasmGC (Chrome, Firefox, Safari 18.2 og nyere). Uten den står bildene.
  var wasmGc = (function () {
    try { return WebAssembly.validate(new Uint8Array([0, 97, 115, 109, 1, 0, 0, 0, 1, 5, 1, 95, 1, 120, 0])); }
    catch (e) { return false; }
  })();

  function frame(src, title) {
    var f = document.createElement("iframe");
    f.dataset.origo = "";
    f.title = title;
    f.src = src;
    return f;
  }

  window.addEventListener("message", function (e) {
    var data = e.data;
    if (!data || !data.origo) return;
    var f = frames().filter(function (x) { return x.contentWindow === e.source; })[0];
    if (!f) return;
    if (data.origo === "height") {
      f.style.height = data.value + "px";
      var live = f.closest(".live");
      if (live && !live.classList.contains("ready")) {
        live.classList.add("ready");
        tellFrames();
      }
    } else if (data.origo === "select") {
      history.replaceState(null, "", here("#" + data.value));
    }
  });

  // Komponentsiden: eksemplene live, med parameterne. Bildene står til lekeplassen har tegnet.
  document.querySelectorAll(".live[data-src]").forEach(function (live) {
    if (!wasmGc) return;
    live.classList.add("loading");
    var f = frame(live.dataset.src, "Eksemplene på " + live.dataset.component + ", live");
    live.appendChild(f);
    setTimeout(function () {
      if (!live.classList.contains("ready")) { live.classList.remove("loading"); f.remove(); }
    }, 30000);
  });

  // Lekeplassen: hele playgrounden i rammen, med eksemplet adressen peker på.
  var playground = document.querySelector(".playground-frame iframe[data-src]");
  if (playground) {
    if (!wasmGc) {
      playground.parentNode.innerHTML = '<div class="prose"><h1>Lekeplass</h1><p>Lekeplassen trenger en nettleser med WasmGC: Chrome, Firefox, Edge eller Safari 18.2 og nyere.</p></div>';
    } else {
      playground.dataset.origo = "";
      playground.addEventListener("load", tellFrames);
      playground.src = playground.dataset.src + location.hash;
    }
  }

  // ---------------------------------------------------------------- ikoner

  var search = document.getElementById("icon-search");
  if (!search) return;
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
    history.replaceState(null, "", here("#ikon-" + name));
  }

  document.getElementById("icon-groups").addEventListener("click", function (e) {
    var target = e.target.closest("[data-icon]");
    if (target) openIcon(target.dataset.icon);
  });
  document.getElementById("icon-copy").addEventListener("click", function () {
    copy("OrigoIcons." + currentIcon);
  });
  dialog.addEventListener("close", function () {
    if (location.hash.indexOf("#ikon-") === 0) history.replaceState(null, "", here());
  });
  dialog.addEventListener("click", function (e) { if (e.target === dialog) dialog.close(); });

  if (location.hash.indexOf("#ikon-") === 0) openIcon(decodeURIComponent(location.hash.slice(6)));
})();
