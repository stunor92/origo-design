#!/usr/bin/env python3
"""Bygger Kompass, designsystemets nettside: kom i gang, profilen, ikonene, komponentene og lekeplassen.

Hver del er en side i sin egen mappe (profil/farger/, komponenter/AccentCard/, …), og alle lenker går fra
roten av utgaven (<base>). Siden lages fra kildene som allerede står i repoet, så den aldri forteller noe annet enn koden:

  - fargene, typografien, avstandene og hjørnene fra brand/tokens.json,
  - teksten fra brand/README.md (hver «## »-seksjon havner på sin side),
  - logoene fra brand/logoer/ og bildene fra brand/bilder/,
  - ikonene fra stiene og KDoc-en i OrigoIcons.kt,
  - komponentene fra de offentlige @Composable-funksjonene og KDoc-en deres,
  - eksemplene live fra playgrounden (valgfritt, med --playground: mappa
    `./kotlin build -m playground -v release` bygger, som legges under lekeplass/app/): hele på
    Lekeplass-siden og eksemplene på hver komponent på komponentsiden,
  - bildene ShowcaseTest tegner av eksemplene, som vises til de er lastet live og i nettlesere uten
    WasmGC (valgfritt, med --examples),
  - versjonen fra design/module.yaml.

Lenkene til kilden peker på --ref (main som standard; en release bygges med taggen sin).

Bare standardbiblioteket.

    scripts/build-site.py /tmp/origo-design-site
    scripts/build-site.py /tmp/origo-design-site --examples /tmp/eksempler
    scripts/build-site.py /tmp/origo-design-site --examples /tmp/eksempler --ref 0.15.0
    scripts/build-site.py /tmp/origo-design-site --examples /tmp/eksempler \
        --playground build/tasks/_playground_buildWasmJsAppWasmJsRelease
"""
import argparse
import html
import json
import re
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
BRAND = ROOT / "brand"
SITE = ROOT / "site"
ICONS_KT = ROOT / "design/src/no/stunor/origo/ui/icons/OrigoIcons.kt"
UI = ROOT / "design/src/no/stunor/origo/ui"
# Mappene under ui/ med komponenter, og overskriften de får på siden.
COMPONENT_DIRS = [
    ("components", "Generelle"),
    ("components/form", "Skjema (form/)"),
    ("components/image", "Bilde (image/)"),
    ("components/map", "Kart (map/)"),
    ("web", "Web (web/)"),
    ("illustration", "Illustrasjoner (illustration/)"),
]
# Tegningene av utstyret med forklarende tekst, som OriGos hjelpesider viser.
EQUIPMENT_SVGS = BRAND / "illustrasjoner" / "utstyr"
REPO_URL = "https://github.com/stunor92/origo-design"
PAGES_URL = "https://stunor92.github.io/origo-design/"
# Git-refen lenkene til kilden peker på; settes med --ref.
REF = "main"
# Om siden har lekeplassen (--playground), så komponentsidene viser eksemplene live.
PLAYGROUND = False


def blob_url(path: str = "") -> str:
    return f"{REPO_URL}/blob/{REF}/{path}"

BRANDS = [
    # id i tokens.json, id i filnavn, navn, aksent
    ("origo", "origo", "OriGo", "oransje"),
    ("organiser", "oriorganiser", "OriGo Arrangør", "mose"),
    ("orimap", "orimap", "OriGo Kart", "rød"),
    ("drive", "oridrive", "OriGo Drive", "petrol"),
    ("course", "oricourse", "OriGo Løype", "løypelilla"),
]


def esc(text: str) -> str:
    return html.escape(text, quote=True)


# ---------------------------------------------------------------- markdown

def inline(text: str, link_base: str) -> str:
    """Den delen av Markdown brand-tekstene bruker: `kode`, **fet**, *kursiv* og [lenker](mål)."""
    parts = re.split(r"(`[^`]+`)", text)
    out = []
    for part in parts:
        if part.startswith("`") and part.endswith("`") and len(part) > 1:
            out.append(f"<code>{esc(part[1:-1])}</code>")
            continue
        s = esc(part)

        def link(m: re.Match) -> str:
            label, target = m.group(1), html.unescape(m.group(2))
            if not re.match(r"^[a-z]+:", target) and not target.startswith("#"):
                target = link_base + target
            return f'<a href="{esc(target)}">{label}</a>'

        s = re.sub(r"\[([^\]]+)\]\(([^)]+)\)", link, s)
        s = re.sub(r"\*\*(.+?)\*\*", r"<strong>\1</strong>", s)
        s = re.sub(r"(?<![\w*])\*(?!\s)(.+?)(?<!\s)\*(?![\w*])", r"<em>\1</em>", s)
        out.append(s)
    # Lenketekst med kode i ([`tokens.json`](tokens.json)) blir splittet over; sy den sammen igjen.
    joined = "".join(out)
    joined = re.sub(
        r"\[(<code>[^<]*</code>)\]\(([^)]+)\)",
        lambda m: f'<a href="{esc(link_base + html.unescape(m.group(2)))}">{m.group(1)}</a>',
        joined,
    )
    return joined


def markdown(text: str, link_base: str) -> str:
    """Avsnitt, punktlister, kodeblokker (```) og overskrifter fra ### og ned. Nok for brand/README.md."""
    blocks, para, items = [], [], []
    code: list[str] | None = None

    def flush():
        if para:
            blocks.append(f"<p>{inline(' '.join(para), link_base)}</p>")
            para.clear()
        if items:
            lis = "".join(f"<li>{inline(i, link_base)}</li>" for i in items)
            blocks.append(f"<ul>{lis}</ul>")
            items.clear()

    for line in text.splitlines():
        stripped = line.strip()
        if code is not None:
            if stripped.startswith("```"):
                blocks.append(f'<pre class="code"><code>{esc(chr(10).join(code))}</code></pre>')
                code = None
            else:
                code.append(line)
            continue
        if stripped.startswith("```"):
            flush()
            code = []
        elif not stripped:
            flush()
        elif stripped.startswith("#"):
            flush()
            level = len(stripped) - len(stripped.lstrip("#"))
            blocks.append(f"<h{min(level + 1, 6)}>{inline(stripped[level:].strip(), link_base)}</h{min(level + 1, 6)}>")
        elif stripped.startswith("- "):
            if para:
                flush()
            items.append(stripped[2:])
        elif items and line.startswith("  "):
            items[-1] += " " + stripped
        else:
            if items:
                flush()
            para.append(stripped)
    flush()
    return "\n".join(blocks)


def readme_sections(path: Path) -> tuple[str, dict[str, str]]:
    """Innledningen og hver «## »-seksjon i brand/README.md, med overskriften som nøkkel."""
    intro, sections, current = [], {}, None
    for line in path.read_text(encoding="utf-8").splitlines():
        if line.startswith("## "):
            current = line[3:].strip()
            sections[current] = []
        elif line.startswith("# ") and current is None:
            continue
        elif current is None:
            intro.append(line)
        else:
            sections[current].append(line)
    return "\n".join(intro), {k: "\n".join(v).strip() for k, v in sections.items()}


def brand_descriptions(intro: str) -> dict[str, str]:
    """«- **OriMap** er …»-linjene i innledningen, så merkevarene beskrives ett sted."""
    found = {}
    for line in intro.splitlines():
        m = re.match(r"^- \*\*(Ori[^*]+)\*\*\s+(.*)$", line.strip())
        if m:
            found[m.group(1)] = m.group(2)
    return found


# ---------------------------------------------------------------- kotlin

def kdoc_text(raw: str) -> str:
    lines = []
    for line in raw.strip().removeprefix("/**").removesuffix("*/").splitlines():
        lines.append(re.sub(r"^\s*\*\s?", "", line).rstrip())
    return "\n".join(lines).strip()


def kdoc_html(text: str) -> str:
    """KDoc til HTML: [Referanser] og `kode` som kode, tomme linjer som avsnitt, «- » som liste."""
    text = re.sub(r"\[([\w.]+)\]", r"`\1`", text)
    return markdown(text, blob_url())


def parse_icons() -> list[dict]:
    source = ICONS_KT.read_text(encoding="utf-8")
    pattern = re.compile(
        r"(?P<doc>/\*\*(?:(?!\*/).)*?\*/\s*)?val (?P<name>\w+): ImageVector by lazy \{(?P<body>.*?)\n    \}",
        re.S,
    )
    icons = []
    for m in pattern.finditer(source):
        body = re.sub(r"//[^\n]*", "", m.group("body"))
        stroke_part, _, fill_part = body.partition("fills =")
        strokes = re.findall(r'"([^"]+)"', stroke_part.split("strokes =", 1)[-1])
        fills = re.findall(r'"([^"]+)"', fill_part)
        line = source[: m.start("name")].count("\n") + 1
        icons.append({
            "name": m.group("name"),
            "doc": kdoc_text(m.group("doc")) if m.group("doc") else "",
            "strokes": strokes,
            "fills": fills,
            "line": line,
        })
    listed = re.search(r"internal val all: List<ImageVector> get\(\) =\s*listOf\((.*?)\)", source, re.S)
    if listed:
        names = set(re.findall(r"\w+", listed.group(1)))
        missing = [i["name"] for i in icons if i["name"] not in names]
        if missing:
            raise SystemExit(f"Ikoner som ikke står i OrigoIcons.all: {', '.join(missing)}")
    if not icons:
        raise SystemExit(f"Fant ingen ikoner i {ICONS_KT}")
    # Symbolene `OrigoIcons.selected` bytter til den fylte utgaven: fanene og knappene i toppmenyen.
    selected = re.search(r"fun selected\(icon: ImageVector\): ImageVector = when \(icon\) \{(.*?)\n    \}", source, re.S)
    tabs = set(re.findall(r"(\w+) -> \w+Filled", selected.group(1))) if selected else set()
    for icon in icons:
        icon["tab"] = icon["name"] in tabs
    return icons


def icon_svg(icon: dict, extra: str = "") -> str:
    paths = "".join(f'<path d="{esc(d)}"/>' for d in icon["strokes"])
    paths += "".join(f'<path d="{esc(d)}" fill="currentColor" stroke="none"/>' for d in icon["fills"])
    return (
        f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 256 256" fill="none" stroke="currentColor" '
        f'stroke-width="16" stroke-linecap="round" stroke-linejoin="round"{extra}>{paths}</svg>'
    )


def parse_components() -> list[dict]:
    """De offentlige @Composable-funksjonene på toppnivå i COMPONENT_DIRS, med KDoc-en foran. Også de med
    typeparameter (`fun <T> OptionSelector`) og de som utvider et scope (`fun BoxScope.ExpandableFab`)."""
    pattern = re.compile(
        r"(?P<doc>/\*\*(?:(?!\*/).)*?\*/\s*)?(?P<ann>(?:@[\w.]+(?:\([^)]*\))?\s*)*)"
        r"^fun (?:<[^>]*>\s*)?(?:\w+\.)?(?P<name>[A-Z]\w*)\(",
        re.S | re.M,
    )
    found = []
    for folder, _ in COMPONENT_DIRS:
        for path in sorted((UI / folder).glob("*.kt")):
            source = path.read_text(encoding="utf-8")
            for m in pattern.finditer(source):
                if "@Composable" not in (m.group("ann") or ""):
                    continue
                found.append({
                    "name": m.group("name"),
                    "doc": kdoc_text(m.group("doc")) if m.group("doc") else "",
                    "path": path.relative_to(ROOT).as_posix(),
                    "line": source[: m.start("name")].count("\n") + 1,
                    "group": folder,
                })
    return found


def library_version() -> str:
    module = (ROOT / "design/module.yaml").read_text(encoding="utf-8")
    m = re.search(r"^\s*version:\s*([\w.\-]+)\s*# x-release-please-version", module, re.M)
    return m.group(1) if m else "?"


# ---------------------------------------------------------------- farger

def luminance(hex_color: str) -> float:
    rgb = [int(hex_color[i:i + 2], 16) / 255 for i in (1, 3, 5)]
    lin = [c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4 for c in rgb]
    return 0.2126 * lin[0] + 0.7152 * lin[1] + 0.0722 * lin[2]


def contrast(a: str, b: str) -> float:
    la, lb = sorted((luminance(a), luminance(b)), reverse=True)
    return (la + 0.05) / (lb + 0.05)


COLOR_GROUPS = [
    ("Flater og tekst", lambda n: n in {"surface-100", "surface-200", "ink", "ink-muted", "ink-inverse", "border"}),
    ("OriGo", lambda n: n.startswith("origo-") or n == "surface-origo"),
    ("Arrangør", lambda n: n.startswith("organiser-") or n == "surface-organiser"),
    ("Kart", lambda n: n.startswith("orimap-") or n == "surface-orimap"),
    ("Drive", lambda n: n.startswith("drive-") or n == "surface-drive"),
    ("Løype", lambda n: n.startswith("course-") or n == "surface-course"),
    ("Status", lambda n: n.startswith(("success", "error", "alert"))),
    ("Kart og løype", lambda n: n in {"result-blue", "start-red", "entry-green"}),
]


def color_section(tokens: list[dict]) -> str:
    by_group: dict[str, list[dict]] = {g: [] for g, _ in COLOR_GROUPS}
    rest = []
    for t in tokens:
        for group, test in COLOR_GROUPS:
            if test(t["name"]):
                by_group[group].append(t)
                break
        else:
            rest.append(t)
    if rest:
        by_group["Andre"] = rest

    background = {th: next(t["value"][th] for t in tokens if t["name"] == "surface-100") for th in ("light", "dark")}
    out = []
    for group, items in by_group.items():
        if not items:
            continue
        cards = []
        for t in items:
            swatches = []
            for theme, label in (("light", "Lys"), ("dark", "Mørk")):
                value = t["value"][theme].lower()
                ratio = contrast(value, background[theme])
                text = "#000" if contrast(value, "#000000") >= contrast(value, "#ffffff") else "#fff"
                swatches.append(
                    f'<button class="swatch" style="background:{value};color:{text}" data-copy="{value}" '
                    f'title="Kopier {value}"><span>{label}</span><span class="hex">{value}</span>'
                    f'<span class="ratio" title="Kontrast mot surface-100">{ratio:.1f}:1</span></button>'
                )
            cards.append(
                f'<article class="color" id="farge-{esc(t["name"])}">'
                f'<div class="swatches">{"".join(swatches)}</div>'
                f'<h4><code>{esc(t["name"])}</code></h4><p>{inline(t.get("usage", ""), "")}</p></article>'
            )
        out.append(f'<h3>{esc(group)}</h3><div class="color-grid">{"".join(cards)}</div>')
    return "\n".join(out)


def css_variables(tokens: list[dict]) -> str:
    def block(theme: str) -> str:
        return "".join(f"--{t['name']}:{t['value'][theme]};" for t in tokens)

    return (
        f":root,:root[data-theme=light]{{{block('light')}color-scheme:light}}"
        f":root[data-theme=dark]{{{block('dark')}color-scheme:dark}}"
    )


# ---------------------------------------------------------------- sider

def photo(name, alt, brands):
    return (f'<figure class="photo"><img src="site/bilder/{name}" alt="{esc(alt)}" loading="lazy">'
            f'<figcaption>{esc(brands)} · <a href="site/bilder/{name}" download>{name}</a> · 1600 × 678</figcaption></figure>')


def logo_section() -> str:
    cards = []
    kinds = (("ordmerke", "Ordmerke"), ("ordmerke-ensfarget", "Ensfarget"), ("merke", "Merke"), ("ikon", "App-ikon"))
    for _, file_id, name, _ in BRANDS:
        for kind, kind_label in kinds:
            for variant, variant_label in (("lys", "lys bunn"), ("mork", "mørk bunn")):
                file = f"{file_id}-{kind}-{variant}.svg"
                cards.append(
                    f'<figure class="logo-card {variant} {kind.split("-")[0]}">'
                    f'<div class="logo-stage"><img src="site/logoer/{file}" alt="{name} {kind_label.lower()}, {variant_label}" loading="lazy"></div>'
                    f'<figcaption><strong>{name}</strong> {kind_label.lower()}, {variant_label}'
                    f'<a href="site/logoer/{file}" download>{file}</a></figcaption></figure>'
                )
    return f'<div class="logo-grid">{"".join(cards)}</div>'


# Gruppene på ikonsiden, i rekkefølge. Hvert symbol står i én gruppe; en fylt utgave («…Filled») og
# variantene i ICON_VARIANTS står sammen med grunnsymbolet og listes ikke her. Bygget stopper når et
# symbol mangler, så et nytt symbol får en plass her i samme endring.
ICON_GROUPS = [
    ("Faner og sider", "Fanene i appene og sidene de åpner. De fleste har en fylt utgave for den valgte fanen.",
     ["Overview", "Calendar", "Results", "Account", "Club", "NoClub", "Event", "Area", "Map"]),
    ("Navigasjon", "", ["CaretLeft", "CaretRight", "CaretUp", "CaretDown", "ArrowRight", "ArrowUp", "ArrowDown",
                        "Menu", "More", "Close", "Fullscreen", "DragHandle"]),
    ("Handlinger", "", ["Plus", "Minus", "Check", "Edit", "Trash", "Search", "Filter", "Clear", "Refresh", "Undo", "Redo", "Copy",
                        "Share", "Link", "Upload", "Printer", "Play", "Pause"]),
    ("Status", "Fylte merker med tegnet som hull, like store, så de kan stå i samme kolonne.",
     ["StatusNotStarted", "StatusIncluded", "StatusDone", "StatusMinus", "StatusError", "StatusWarning",
      "StatusInfo", "Help", "Dot", "Cancelled"]),
    ("Konto og innstillinger", "", ["Envelope", "Lock", "Shield", "SignOut", "AccessControl", "Sun", "Moon",
                                    "ThemeSystem", "Globe"]),
    ("Løp og disipliner", "", ["Training", "QuickTraining", "Flask", "Championship", "Level", "FootO", "SkiO", "MtbO",
                               "PreO", "Sprint", "MiddleDistance", "LongDistance", "UltraLongDistance"]),
    ("Kart og løype", "", ["Start", "Finish", "Control", "Courses", "Classes", "CourseAssignment", "RedZone",
                           "Parking", "Forest", "FloorPlan", "Playground", "Layers"]),
    ("Deltakere og resultater", "", ["Runner", "Team", "Participants", "Registration", "SwapRunner", "RemoveRunner",
                                     "Bib", "Hash", "Place1", "Place2", "Place3", "OverallResults", "Clock",
                                     "StartTimes", "Stopwatch", "BulletList", "NumberedList", "Table", "Chart"]),
    ("Arrangøren", "", ["SetupWizard", "Preparation", "RaceDay", "AfterRace", "RaceData", "Fees", "Settlement",
                        "Publish", "CallUp", "Speaker", "Display", "ArenaDisplay", "Podium", "Notice", "CloseRace",
                        "ChangeLog", "Guide", "Feedback"]),
    ("Brikke og utstyr", "", ["Chip", "RentedOut", "ChipCheck", "ChipReader", "LiveStation", "TimingStation",
                              "Devices", "Usb", "Bluetooth", "Numpad", "QrCode", "Camera", "Torch"]),
    ("Filer", "", ["File", "Document", "ImageFile", "CourseFile", "MapFile", "Image"]),
    ("Reise", "Symbolene på Entur-kortet.", ["Bus", "Tram", "Boat"]),
]

# Varianter som ikke heter «…Filled», men er samme symbol i en annen tilstand: grunnsymbolet med
# navnet på tilstanden, og variantene med sine.
ICON_VARIANTS = {
    "Torch": ("Av", [("TorchOn", "På")]),
}


def icon_families(icons: list[dict]) -> list[tuple[str, str, list[list[tuple[dict, str]]]]]:
    """Gruppene med symbolene i: hvert symbol som en liste av (ikon, tilstand), grunnsymbolet først."""
    by_name = {i["name"]: i for i in icons}
    placed: set[str] = set()
    groups = []
    for title, note, names in ICON_GROUPS:
        families = []
        for name in names:
            if name not in by_name:
                raise SystemExit(f"ICON_GROUPS nevner {name}, som ikke finnes i OrigoIcons.kt")
            if name in placed:
                raise SystemExit(f"{name} står i to grupper i ICON_GROUPS")
            if name + "Filled" in by_name:
                family = [(by_name[name], "Vanlig"), (by_name[name + "Filled"], "Fylt")]
            elif name in ICON_VARIANTS:
                base_label, variants = ICON_VARIANTS[name]
                family = [(by_name[name], base_label)] + [(by_name[v], label) for v, label in variants]
            else:
                family = [(by_name[name], "")]
            placed.update(i["name"] for i, _ in family)
            families.append(family)
        groups.append((title, note, families))
    missing = [i["name"] for i in icons if i["name"] not in placed]
    if missing:
        raise SystemExit(
            f"Ikoner uten gruppe på nettsiden: {', '.join(missing)}. Legg dem i ICON_GROUPS i scripts/build-site.py."
        )
    return groups


def icon_section(icons: list[dict]) -> str:
    out = []
    for title, note, families in icon_families(icons):
        cells = []
        for family in families:
            base = family[0][0]
            search = " ".join((i["name"] + " " + i["doc"]).lower() for i, _ in family) + " " + title.lower()
            if len(family) == 1:
                cells.append(
                    f'<button class="icon-cell" data-icon="{esc(base["name"])}" data-search="{esc(search)}" title="{esc(base["name"])}">'
                    f'{icon_svg(base, " aria-hidden=\"true\"")}<span>{esc(base["name"])}</span></button>'
                )
                continue
            variants = "".join(
                f'<button class="icon-variant{" filled" if i["name"].endswith("Filled") else ""}" data-icon="{esc(i["name"])}" '
                f'title="{esc(i["name"])}">{icon_svg(i, " aria-hidden=\"true\"")}<small>{esc(label)}</small></button>'
                for i, label in family
            )
            cells.append(
                f'<div class="icon-cell icon-family" data-search="{esc(search)}">'
                f'<div class="icon-variants">{variants}</div><span>{esc(base["name"])}</span></div>'
            )
        note_html = f'<p class="muted">{esc(note)}</p>' if note else ""
        out.append(
            f'<div class="icon-group"><h3>{esc(title)}</h3>{note_html}<div class="icon-grid">{"".join(cells)}</div></div>'
        )
    return (
        f'<div class="icon-tools"><input type="search" id="icon-search" placeholder="Søk i {len(icons)} ikoner" '
        f'aria-label="Søk i ikonene"><span id="icon-count"></span></div>'
        f'<div id="icon-groups">{"".join(out)}</div>'
        f'<p class="empty" id="icon-empty" hidden>Ingen ikoner passer søket.</p>'
    )


# Merkevarenes navn i filnavnene ShowcaseTest skriver, mot id-en siden bruker.
EXAMPLE_BRANDS = {"origo": "origo", "organiser": "oriorganiser", "orimap": "orimap", "drive": "oridrive", "course": "oricourse"}


def load_examples(folder: Path | None, components: list[dict]) -> dict[str, list[dict]]:
    """Eksemplene fra examples.json i [folder], per komponent. Tomt uten --examples."""
    if folder is None:
        return {}
    manifest = folder / "examples.json"
    if not manifest.exists():
        raise SystemExit(f"Fant ikke {manifest}. Tegn eksemplene med ShowcaseTest først (se README.md).")
    names = {c["name"] for c in components}
    by_component: dict[str, list[dict]] = {}
    for example in json.loads(manifest.read_text(encoding="utf-8")):
        if example["component"] not in names:
            raise SystemExit(f"Eksemplet {example['file']} hører til {example['component']}, som ikke er en komponent på siden")
        for brand in EXAMPLE_BRANDS.values():
            for theme in ("light", "dark"):
                if not (folder / f"{example['file']}-{brand}-{theme}.png").exists():
                    raise SystemExit(f"Mangler bildet {example['file']}-{brand}-{theme}.png i {folder}")
        by_component.setdefault(example["component"], []).append(example)
    return by_component


def example_figure(example: dict) -> str:
    """Bildene av ett eksempel i alle merkevarene og temaene; CSS viser det som passer bryterne øverst."""
    imgs = "".join(
        f'<img data-example="{site_brand}-{theme}" src="site/eksempler/{example["file"]}-{file_brand}-{theme}.png" '
        f'width="{example["width"]}" alt="" loading="lazy">'
        for site_brand, file_brand in EXAMPLE_BRANDS.items() for theme in ("light", "dark")
    )
    title = f'<figcaption>{esc(example["title"])}</figcaption>' if example.get("title") else ""
    return f'<figure class="example" style="--example-width:{example["width"]}px">{imgs}{title}</figure>'


def component_slug(name: str) -> str:
    return f"komponenter/{name}/"


def group_label(folder: str) -> str:
    """«Skjema (form/)» → «Skjema», til menyen og brødsmulene."""
    return re.sub(r"\s*\(.*\)$", "", dict(COMPONENT_DIRS)[folder])


def merged_components(components: list[dict]) -> list[dict]:
    """Én side per navn: funksjoner med samme navn (overlastinger) slås sammen, i rekkefølgen
    COMPONENT_DIRS og så alfabetisk, som i menyen."""
    by_name: dict[str, dict] = {}
    for c in components:
        if c["name"] in by_name:
            merged = by_name[c["name"]]
            merged["sources"].append((c["path"], c["line"]))
            if c["doc"] and c["doc"] not in merged["docs"]:
                merged["docs"].append(c["doc"])
            continue
        by_name[c["name"]] = {**c, "sources": [(c["path"], c["line"])], "docs": [c["doc"]] if c["doc"] else []}
    order = [folder for folder, _ in COMPONENT_DIRS]
    return sorted(by_name.values(), key=lambda c: (order.index(c["group"]), c["name"].lower()))


def lead_and_rest(doc: str) -> tuple[str, str]:
    """Første avsnitt av KDoc-en som ingress, resten under."""
    parts = re.split(r"\n\s*\n", doc.strip(), maxsplit=1)
    return parts[0], (parts[1] if len(parts) > 1 else "")


def first_sentence(doc: str) -> str:
    lead = " ".join(lead_and_rest(doc)[0].split())
    m = re.match(r"(.+?[.!?])(\s|$)", lead)
    return m.group(1) if m else lead


def components_overview(components: list[dict], examples: dict[str, list[dict]]) -> str:
    out = []
    for folder, title in COMPONENT_DIRS:
        cards = []
        for c in components:
            if c["group"] != folder:
                continue
            summary = kdoc_html(first_sentence(c["docs"][0])) if c["docs"] else '<p class="muted">Ingen beskrivelse i koden.</p>'
            live = '<span class="badge">Live</span>' if c["name"] in examples else ""
            cards.append(
                f'<a class="component-card" href="{component_slug(c["name"])}">'
                f'<span class="component-card-head"><code>{esc(c["name"])}</code>{live}</span>{summary}</a>'
            )
        if cards:
            out.append(
                f'<section class="component-group" id="{esc(folder.replace("/", "-"))}"><h2>{esc(group_label(folder))}</h2>'
                f'<div class="component-grid">{"".join(cards)}</div></section>'
            )
    return "".join(out)


def live_section(c: dict, examples: dict[str, list[dict]]) -> str:
    """Eksemplene på komponenten ([examples]: navnet mot bildene, en tom liste når de ikke er tegnet). Med
    playgrounden: live i en ramme (site.js lager den), med bildene til den er klar og i nettlesere uten
    WasmGC. Uten: bare bildene."""
    if c["name"] not in examples:
        return ""
    shown = examples[c["name"]]
    figures = "".join(example_figure(e) for e in shown)
    if not PLAYGROUND:
        return f'<section class="live static" aria-label="Eksempler">{figures}</section>'
    return (
        f'<section class="live" aria-label="Live eksempler" data-component="{esc(c["name"])}" '
        f'data-src="lekeplass/app/?komponent={esc(c["name"])}">'
        f'<div class="live-fallback">{figures or "<p class=muted>Laster …</p>"}</div></section>'
    )


def component_page(c: dict, examples: dict[str, list[dict]], prev: dict | None, nxt: dict | None) -> str:
    docs = c["docs"]
    lead, rest = lead_and_rest(docs[0]) if docs else ("", "")
    more = [rest] + docs[1:] if rest else docs[1:]
    sources = "".join(
        f'<a class="ghost" href="{blob_url(path)}#L{line}">{esc(Path(path).name)}:{line}</a>' for path, line in c["sources"]
    )
    try_link = (
        f'<a class="primary" href="lekeplass/#{esc(c["name"])}-1">Åpne i lekeplassen</a>'
        if PLAYGROUND and c["name"] in examples else ""
    )
    lead_html = f'<div class="lead">{kdoc_html(lead)}</div>' if lead else '<p class="lead muted">Ingen beskrivelse i koden.</p>'
    usage = "".join(f'<div class="prose">{kdoc_html(d)}</div>' for d in more if d.strip())
    pager = '<nav class="pager" aria-label="Forrige og neste">'
    pager += (f'<a class="prev" href="{component_slug(prev["name"])}"><small>Forrige</small>{esc(prev["name"])}</a>'
              if prev else "<span></span>")
    pager += (f'<a class="next" href="{component_slug(nxt["name"])}"><small>Neste</small>{esc(nxt["name"])}</a>'
              if nxt else "<span></span>")
    pager += "</nav>"
    return (
        f'<nav class="crumbs" aria-label="Brødsmuler"><a href="komponenter/">Komponenter</a>'
        f'<span aria-hidden="true">/</span><a href="komponenter/#{esc(c["group"].replace("/", "-"))}">{esc(group_label(c["group"]))}</a></nav>'
        f'<header class="page-head"><h1><code>{esc(c["name"])}</code></h1><div class="actions">{try_link}{sources}</div></header>'
        f'{lead_html}{live_section(c, examples)}'
        + (f'<h2>Bruk</h2>{usage}' if usage else "")
        + pager
    )


def components_sidebar(components: list[dict], examples: dict[str, list[dict]]) -> list:
    groups = [("", [("komponenter/", "Oversikt", "")])]
    for folder, _ in COMPONENT_DIRS:
        links = [(component_slug(c["name"]), c["name"], "live" if c["name"] in examples else "")
                 for c in components if c["group"] == folder]
        if links:
            groups.append((group_label(folder), links))
    return groups


def equipment_section() -> str:
    """Tegningene av utstyret slik hjelpesidene viser dem, med teksten. Appene viser dem uten tekst."""
    figures = []
    for svg in sorted(EQUIPMENT_SVGS.glob("*.svg")):
        m = re.search(r'viewBox="0 0 (\d+) (\d+)"', svg.read_text(encoding="utf-8"))
        w, h = (int(m.group(1)), int(m.group(2))) if m else (320, 170)
        figures.append(
            f'<figure class="equipment"><img src="site/illustrasjoner/{svg.name}" width="{w}" height="{h}" alt="" loading="lazy">'
            f'<figcaption>{esc(svg.name)}</figcaption></figure>'
        )
    return f'<div class="equipment-list">{"".join(figures)}</div>'


def type_section(type_tokens: dict) -> str:
    out = []
    for group in type_tokens["groups"]:
        family = type_tokens["families"][group["family"]]
        rows = []
        for s in group["styles"]:
            style = f'font-family:{esc(family)};font-size:{s["fontSize"]};line-height:{s["lineHeight"]};font-weight:{s["fontWeight"]}'
            rows.append(
                f'<div class="type-row"><div class="type-meta"><code>{esc(s["name"])}</code>'
                f'<span>{s["fontSize"]} / {s["lineHeight"]} · {s["fontWeight"]}</span></div>'
                f'<div class="type-sample" style="{style}">Løypa går gjennom skogen</div></div>'
            )
        out.append(
            f'<h3>{esc(group["name"])} <span class="muted">· <code>{esc(group["family"])}</code></span></h3>'
            f'<p class="muted"><code>{esc(family)}</code></p><div class="type-list">{"".join(rows)}</div>'
        )
    return "\n".join(out)


def space_section(tokens: dict) -> str:
    spaces = "".join(
        f'<div class="space-row"><code>{esc(t["name"])}</code><span class="space-bar" style="width:{t["value"]}"></span>'
        f'<span class="muted">{t["value"]}</span><span>{inline(t.get("usage", ""), "")}</span></div>'
        for t in tokens["spacing"]["tokens"]
    )
    radii = "".join(
        f'<div class="radius-card"><div class="radius-shape" style="border-radius:{t["value"]}"></div>'
        f'<code>{esc(t["name"])}</code><span class="muted">{t["value"]}</span><p>{inline(t.get("usage", ""), "")}</p></div>'
        for t in tokens["radius"]["tokens"]
    )
    return f'<h3>Avstand</h3><div class="space-list">{spaces}</div><h3>Hjørner</h3><div class="radius-grid">{radii}</div>'


def brand_cards(descriptions: dict) -> str:
    cards = []
    for token_id, file_id, name, accent in BRANDS:
        desc = descriptions.get(name, "")
        cards.append(
            f'<article class="brand-card" data-brand-card="{token_id}" style="--card-surface:var(--surface-{token_id});'
            f'--card-primary:var(--{token_id}-primary)">'
            f'<img class="only-light" src="site/logoer/{file_id}-ordmerke-lys.svg" alt="{name}">'
            f'<img class="only-dark" src="site/logoer/{file_id}-ordmerke-mork.svg" alt="{name}">'
            f'<p><strong>{name}</strong> {inline(desc, blob_url("brand/"))}</p>'
            f'<p class="accent"><span class="dot"></span>Aksent: {accent}</p>'
            f'<button class="ghost" data-set-brand="{token_id}">Vis siden i {name}</button></article>'
        )
    return f'<div class="brand-grid">{"".join(cards)}</div>'


# Hovedmenyen øverst: (sti, navn). Hver side hører til én av dem.
TOP_NAV = [
    ("kom-i-gang/", "Kom i gang"),
    ("profil/", "Profil"),
    ("ikoner/", "Ikoner"),
    ("komponenter/", "Komponenter"),
    ("lekeplass/", "Lekeplass"),
]
# Ikonene fra OrigoIcons på kortene på forsiden.
HOME_CARDS = [
    ("kom-i-gang/", "Guide", "Kom i gang", "Legg biblioteket til i appen og velg merkevaren."),
    ("profil/", "Image", "Profil", "Merkevarene, farger, typografi, logoer, oppsett og foto."),
    ("profil/farger/", "Dot", "Farger", "{colors} tokens i lyst og mørkt tema, med kontrasten."),
    ("ikoner/", "Control", "Ikoner", "{icons} symboler tegnet på samme rutenett, til nedlasting."),
    ("komponenter/", "Table", "Komponenter", "{components} komponenter, {live} av dem med eksempler{how}."),
    ("lekeplass/", "Play", "Lekeplass", "Prøv hver komponent i alle merkevarene, temaene og breddene."),
]


def sidebar_html(groups: list, current: str) -> str:
    out = []
    for title, links in groups:
        items = "".join(
            f'<a href="{href}"{" aria-current=page" if href == current else ""}>{esc(label)}'
            f'{"<span class=dot title=Live></span>" if badge == "live" else ""}</a>'
            for href, label, badge in links
        )
        heading = f"<h2>{esc(title)}</h2>" if title else ""
        out.append(f'<div class="side-group">{heading}{items}</div>')
    return "".join(out)


def page_root(path: str) -> str:
    return "../" * path.count("/") or "./"


def build(out: Path, examples_dir: Path | None = None, playground_dir: Path | None = None) -> None:
    tokens = json.loads((BRAND / "tokens.json").read_text(encoding="utf-8"))
    color_tokens = tokens["color"]["tokens"]
    intro, sections = readme_sections(BRAND / "README.md")
    descriptions = brand_descriptions(intro)
    for _, _, name, _ in BRANDS:
        if name not in descriptions:
            raise SystemExit(f"brand/README.md beskriver ikke {name} i lista øverst")
    icons = parse_icons()
    components = parse_components()
    examples = load_examples(examples_dir, components)
    # Uten bildene vet playgrounden likevel hvilke komponenter som har eksempler: navnene i showcaseExamples.
    live_names = set(examples) | (showcase_components() if PLAYGROUND else set())
    live = {name: examples.get(name, []) for name in live_names}
    merged = merged_components(components)
    version = library_version()
    icon_by_name = {i["name"]: i for i in icons}

    def readme(title: str) -> str:
        text = sections.pop(title, "")
        return f'<div class="prose">{markdown(text, blob_url("brand/"))}</div>' if text else ""

    intro_rest = "\n".join(
        line for line in intro.splitlines() if not line.strip().startswith("- **") and line.strip() != "Fire merkevarer, én profil."
    )

    # (sti, toppmeny, tittel, innhold); sidene i Profil får menyen sin til venstre.
    profile = [
        ("profil/", "Merkevarene", brand_cards(descriptions)
         + f'<div class="prose">{markdown(intro_rest, blob_url("brand/"))}</div>'
         + (f'<h2>Prinsipper</h2>{readme("Prinsipper")}' if "Prinsipper" in sections else "")),
        ("profil/farger/", "Farger", readme("Farger") + color_section(color_tokens)),
        ("profil/typografi/", "Typografi", readme("Typografi") + type_section(tokens["type"])),
        ("profil/logoer/", "Logoer", readme("Logo") + logo_section()),
        ("profil/oppsett/", "Oppsett", readme("Oppsett") + space_section(tokens)),
        ("profil/foto/", "Foto", readme("Foto") + photo("skog.jpg", "Høstskog med en orienteringspost", "OriGo og OriDrive")
         + photo("kart.jpg", "Et oppdiktet orienteringskart under arbeid", "OriMap")
         + photo("loype.jpg", "Et oppdiktet orienteringskart med en løype", "OriCourse")),
        ("profil/illustrasjoner/", "Illustrasjoner", readme("Illustrasjoner") + equipment_section()
         + '<p class="see-also">Se også <a href="komponenter/Illustration/"><code>Illustration</code></a> og '
           '<a href="komponenter/EquipmentIllustration/"><code>EquipmentIllustration</code></a>, live.</p>'),
    ]
    getting_started = readme("Kom i gang")
    icons_intro = readme("Ikoner")
    components_intro = readme("Komponenter")
    # Det som står igjen i README-en får egne sider i Profil, så ingenting faller bort når teksten vokser.
    for title in list(sections):
        slug = re.sub(r"[^a-z0-9]+", "-", title.lower().replace("æ", "ae").replace("ø", "o").replace("å", "a")).strip("-")
        profile.append((f"profil/{slug}/", title, readme(title)))
    profile_sidebar = [("", [(path, title, "") for path, title, _ in profile])]

    pages = []  # (sti, toppmeny, tittel, innhold, meny til venstre, ekstra i bunnen)

    # Forsiden.
    counts = {"colors": len(color_tokens), "icons": len(icons), "components": len(merged),
              "live": sum(1 for c in merged if c["name"] in live), "how": " live" if PLAYGROUND else ""}
    cards = "".join(
        f'<a class="home-card" href="{href}">{icon_svg(icon_by_name[icon], " aria-hidden=\"true\"")}'
        f'<h3>{esc(title)}</h3><p>{esc(text.format(**counts))}</p></a>'
        for href, icon, title, text in HOME_CARDS
    )
    home = (
        '<section class="hero"><div class="hero-text">'
        '<p class="eyebrow">Designsystemet til OriGo, OriMap, OriDrive og OriCourse</p>'
        '<h1>Kompass</h1>'
        '<p>Fire merkevarer, én profil. Farger, typografi, ikoner og komponenter, rett fra kildene i repoet, '
        'og en lekeplass der du prøver komponentene live.</p>'
        '<div class="hero-actions"><a class="primary" href="kom-i-gang/">Kom i gang</a>'
        '<a class="ghost on-dark" href="lekeplass/">Åpne lekeplassen</a></div>'
        '</div></section>'
        f'<h2 class="section-title">Finn fram</h2><div class="home-grid">{cards}</div>'
        f'<h2 class="section-title">Merkevarene</h2>{brand_cards(descriptions)}'
    )
    pages.append(("", "", "Kompass", home, None))

    pages.append(("kom-i-gang/", "kom-i-gang/", "Kom i gang", getting_started or
                  f'<pre class="code"><code>dependencies:\n  - no.stunor.origo:origo-design:{esc(version)}</code></pre>', None))
    for path, title, content in profile:
        pages.append((path, "profil/", title, content, profile_sidebar))
    pages.append(("ikoner/", "ikoner/", "Ikoner", icons_intro + icon_section(icons), None))
    component_sidebar = components_sidebar(merged, live)
    pages.append(("komponenter/", "komponenter/", "Komponenter",
                  components_intro + components_overview(merged, live), component_sidebar))
    for index, c in enumerate(merged):
        prev = merged[index - 1] if index > 0 else None
        nxt = merged[index + 1] if index + 1 < len(merged) else None
        pages.append((component_slug(c["name"]), "komponenter/", c["name"], component_page(c, live, prev, nxt), component_sidebar))
    if PLAYGROUND:
        playground_page = ('<div class="playground-frame"><iframe title="Lekeplassen" data-src="lekeplass/app/?innebygd" '
                           'allow="clipboard-write"></iframe></div>')
    else:
        playground_page = (
            '<h1>Lekeplass</h1><div class="prose"><p>Lekeplassen er ikke bygd med denne utgaven av siden. Bygg den med '
            '<code>./kotlin build -m playground -v release</code> og gi mappa til <code>scripts/build-site.py --playground</code>.</p></div>'
        )
    pages.append(("lekeplass/", "lekeplass/", "Lekeplass", playground_page, None))

    header_logos = "".join(
        f'<img class="brand-logo" data-logo="{token_id}-{variant}" src="site/logoer/{file_id}-merke-{variant}.svg" alt="">'
        for token_id, file_id, _, _ in BRANDS for variant in ("lys", "mork")
    )
    # Velgeren viser produktnavnet alene («Kart»), så de fem får plass på én linje.
    brand_options = "".join(f'<button data-set-brand="{t}">{n.removeprefix("OriGo ") or n}</button>' for t, _, n, _ in BRANDS)
    theme_icons = "".join(
        f'<span data-theme-icon="{choice}">{icon_svg(icon_by_name[name], " aria-hidden=\"true\"")}</span>'
        for choice, name in (("light", "Sun"), ("dark", "Moon"), ("system", "ThemeSystem"))
    )
    # Hvert symbol med familien sin (grunnsymbolet og variantene, med tilstanden), så dialogen viser dem sammen.
    family_of = {}
    for _, _, families in icon_families(icons):
        for family in families:
            members = [[i["name"], label] for i, label in family]
            for i, _ in family:
                family_of[i["name"]] = members
    is_tab = {i["name"]: i["tab"] for i in icons}
    icon_data = json.dumps(
        {
            i["name"]: {"doc": kdoc_html(i["doc"]) if i["doc"] else "", "line": i["line"], "family": family_of[i["name"]],
                        "tab": any(is_tab[m[0]] for m in family_of[i["name"]])}
            for i in icons
        },
        ensure_ascii=False,
    ).replace("</", "<\\/")
    # Lenkene fra den gamle siden, der alt lå på én side med ankere: #farger, #komponent-AccentCard, #ikon-Bus.
    old_anchors = {"merkevarene": "profil/", "kom-i-gang": "kom-i-gang/", "ikoner": "ikoner/", "komponenter": "komponenter/"}
    old_anchors.update({path.split("/")[1]: path for path, _, _ in profile if path != "profil/"})
    old_anchors.update({"foto": "profil/foto/", "logoer": "profil/logoer/"})

    template = (SITE / "index.html").read_text(encoding="utf-8")
    dialog = (SITE / "icon-dialog.html").read_text(encoding="utf-8")
    footer = (
        f'<footer class="footer"><span>Kompass · bygd fra <a href="{REPO_URL}">stunor92/origo-design</a> · '
        f'versjon {esc(version)}</span><span><a href="site/tokens.json">tokens.json</a> · '
        f'<a href="{REPO_URL}/releases">Versjoner</a></span></footer>'
    )

    out.mkdir(parents=True, exist_ok=True)
    for folder in ["site", "lekeplass", "kom-i-gang", "profil", "ikoner", "komponenter"]:
        if (out / folder).exists():
            shutil.rmtree(out / folder)

    for path, section, title, content, sidebar in pages:
        top = "".join(
            f'<a href="{href}"{" aria-current=true" if href == section else ""}>{esc(label)}</a>' for href, label in TOP_NAV
        )
        side = sidebar_html(sidebar, path) if sidebar else ""
        layout = "with-sidebar" if sidebar else ("playground" if path == "lekeplass/" else "plain")
        heading = "" if path in ("", "lekeplass/") or path.startswith("komponenter/") and path != "komponenter/" else f"<h1>{esc(title)}</h1>"
        extra, scripts = "", ""
        if path == "ikoner/":
            extra = dialog
            scripts = (f'<script>window.ORIGO_ICONS = {icon_data}; window.ORIGO_ICONS_URL = '
                       f'"{blob_url(ICONS_KT.relative_to(ROOT).as_posix())}";</script>')
        if path == "":
            scripts = f"<script>window.ORIGO_OLD_ANCHORS = {json.dumps(old_anchors)};</script>"
        main = f'{heading}{content}{"" if path == "lekeplass/" else footer}'
        page = (
            template.replace("{{CSS_VARS}}", css_variables(color_tokens))
            .replace("{{ROOT}}", page_root(path))
            .replace("{{PATH}}", path)
            .replace("{{TITLE}}", esc("Kompass · designsystemet til OriGo, OriMap, OriDrive og OriCourse" if not path else f"{title} · Kompass"))
            .replace("{{VERSION}}", esc(version))
            .replace("{{HEADER_LOGOS}}", header_logos)
            .replace("{{BRAND_OPTIONS}}", brand_options)
            .replace("{{THEME_ICONS}}", theme_icons)
            .replace("{{TOPNAV}}", top)
            .replace("{{SIDEBAR}}", side)
            .replace("{{LAYOUT}}", layout)
            .replace("{{REPO_URL}}", REPO_URL)
            .replace("{{EXTRA}}", extra)
            .replace("{{SCRIPTS}}", scripts)
            .replace("{{PLAYGROUND}}", "true" if PLAYGROUND else "false")
            .replace("{{MAIN}}", main)
        )
        leftover = re.findall(r"\{\{\w+\}\}", page)
        if leftover:
            raise SystemExit(f"Ufylte felt i site/index.html: {', '.join(sorted(set(leftover)))}")
        target = out / path / "index.html"
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(page, encoding="utf-8")

    assets = out / "site"
    shutil.copytree(SITE, assets, ignore=shutil.ignore_patterns("index.html", "icon-dialog.html"))
    shutil.copytree(BRAND / "logoer", assets / "logoer", ignore=shutil.ignore_patterns("*.md"))
    shutil.copytree(BRAND / "bilder", assets / "bilder", ignore=shutil.ignore_patterns("*.md"))
    shutil.copytree(EQUIPMENT_SVGS, assets / "illustrasjoner")
    shutil.copy2(BRAND / "tokens.json", assets / "tokens.json")
    (assets / "ikoner").mkdir()
    for icon in icons:
        (assets / "ikoner" / f"{icon['name']}.svg").write_text(icon_svg(icon) + "\n", encoding="utf-8")
    if examples:
        (assets / "eksempler").mkdir()
        for shown in examples.values():
            for e in shown:
                for png in examples_dir.glob(f"{e['file']}-*.png"):
                    shutil.copy2(png, assets / "eksempler" / png.name)
    if playground_dir is not None:
        shutil.copytree(playground_dir, out / "lekeplass" / "app")
    count = sum(len(v) for v in examples.values())
    print(
        f"Skrev Kompass til {out}: {len(pages)} sider, {len(icons)} ikoner, {len(color_tokens)} farger, "
        f"{len(merged)} komponenter ({counts['live']} live), {count} eksempelbilder"
        f"{', med lekeplassen' if PLAYGROUND else ''}."
    )


def showcase_components() -> set[str]:
    """Komponentene som har et eksempel i showcaseExamples, lest fra kilden."""
    source = (ROOT / "showcase/src/no/stunor/origo/ui/showcase/ShowcaseExamples.kt").read_text(encoding="utf-8")
    return set(re.findall(r'ShowcaseExample\("(\w+)"', source))


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("out", type=Path, help="mappa siden skrives til, gjerne den Pages serverer")
    parser.add_argument("--examples", type=Path, help="mappa ShowcaseTest skrev eksemplene til (origo.showcase.dir)")
    parser.add_argument("--ref", default="main", help="git-refen lenkene til kilden peker på, f.eks. taggen til en release")
    parser.add_argument("--playground", type=Path, help="mappa `./kotlin build -m playground -v release` bygde playgrounden til")
    args = parser.parse_args()
    global REF, PLAYGROUND
    REF = args.ref
    if args.playground is not None:
        if not (args.playground / "index.html").exists():
            raise SystemExit(f"Fant ingen playground i {args.playground}. Bygg den med ./kotlin build -m playground -v release.")
        PLAYGROUND = True
    build(args.out, args.examples, args.playground)


if __name__ == "__main__":
    main()
