#!/usr/bin/env python3
"""
Tegner logoene og skriften OriGo Grotesk fra én kilde.

Ordmerket er «ORIGO» i store bokstaver: O-ene og G-en er sirkler med samme mål som kompassmerket, og den
første O-en er merket, med nålen inni. Produktnavnet («Arrangør», «Kart», «Arkiv», «Løype» …) står etter i
OriGo Grotesk. Endene er kuttet på skrå i 45°, samme vinkel som nålen. Alt er bygd av strøk med fast
tykkelse, slik ikonene er.

Skriptet skriver:
  - design/composeResources/font/origo_grotesk.ttf: skriften, som `BrandLogo` skriver produktnavnet med.
  - design/src/no/stunor/origo/ui/components/BrandLogoShapes.kt: konturene til «ORIGO» og nålen, som
    `BrandLogo` tegner i koden.
  - brand/logoer/: alle logoene som SVG, og merkene, app-ikonene og de bokmålske ordmerkene også som PNG.

Endrer du formene, endrer du dem her og kjører skriptet igjen; rediger aldri filene det skriver:

    python3 scripts/brand-logos.py

Krever shapely, fontTools og Pillow (`pip install shapely fonttools pillow`).
"""
from __future__ import annotations

import math
import os
from functools import reduce

from fontTools.fontBuilder import FontBuilder
from fontTools.pens.ttGlyphPen import TTGlyphPen
from PIL import Image, ImageDraw
from shapely import affinity
from shapely.geometry import LineString, MultiPolygon, Point, Polygon, box
from shapely.geometry.polygon import orient
from shapely.ops import unary_union

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FONT_FILE = os.path.join(ROOT, "design/composeResources/font/origo_grotesk.ttf")
KOTLIN_FILE = os.path.join(ROOT, "design/src/no/stunor/origo/ui/components/BrandLogoShapes.kt")
LOGO_DIR = os.path.join(ROOT, "brand/logoer")

# Merkevarene: filnavn, logofarge og produktnavnet på bokmål, nynorsk, svensk og engelsk. Samme farger som
# `*-brand` i tokens.json og `logo` i Brand.kt, og samme navn som `brand_product_*` i strings.xml.
BRANDS = [
    ("origo", "#C55C14", None),
    ("origo-organiser", "#5E7F1B", {"nb": "Arrangør", "nn": "Arrangør", "sv": "Arrangör", "en": "Organiser"}),
    ("origo-maps", "#CC0000", {"nb": "Kart", "nn": "Kart", "sv": "Karta", "en": "Maps"}),
    ("origo-drive", "#048DA4", {"nb": "Arkiv", "nn": "Arkiv", "sv": "Arkiv", "en": "Drive"}),
    ("origo-course", "#A0259F", {"nb": "Løype", "nn": "Løype", "sv": "Bana", "en": "Course"}),
]
INK_LIGHT, INK_DARK, DARK_BG = "#111111", "#FFFFFF", "#151515"

# ---------------------------------------------------------------------------------------------------------
# Strøk. Enheter: versalhøyden er 720, grunnlinja y = 0, y oppover (som i en font).

CAP = 720          # versalhøyde
X_HEIGHT = 540
ASC, DESC = 760, -240
W = 128            # strektykkelse i «ORIGO»; produktnavnet bruker GROTESK_W
GROTESK_W = 108


def arc(cx, cy, rx, ry, a0, a1, n=48):
    return [(cx + rx * math.cos(math.radians(a0 + (a1 - a0) * i / n)),
             cy + ry * math.sin(math.radians(a0 + (a1 - a0) * i / n))) for i in range(n + 1)]


def bez(p0, p1, p2, p3, n=24):
    out = []
    for i in range(n + 1):
        t = i / n
        u = 1 - t
        out.append((u**3 * p0[0] + 3 * u * u * t * p1[0] + 3 * u * t * t * p2[0] + t**3 * p3[0],
                    u**3 * p0[1] + 3 * u * u * t * p1[1] + 3 * u * t * t * p2[1] + t**3 * p3[1]))
    return out


def path(*segs):
    pts = []
    for s in segs:
        pts += s if not pts else s[1:] if pts[-1] == s[0] else s
    return pts


def _cut(poly, end, inner, w):
    """Kompass-snittet: enden kuttes på 45° eller -45°, den av dem som står nærmest på tvers av strøket."""
    tang = math.degrees(math.atan2(end[1] - inner[1], end[0] - inner[0]))
    angle = min((45, -45), key=lambda a: abs((a - tang + 180) % 180 - 90))
    a = math.radians(angle)
    d = (math.cos(a), math.sin(a))
    n = (-d[1], d[0])
    if (inner[0] - end[0]) * n[0] + (inner[1] - end[1]) * n[1] < 0:
        n = (-n[0], -n[1])
    far = 5000
    p1 = (end[0] - d[0] * far, end[1] - d[1] * far)
    p2 = (end[0] + d[0] * far, end[1] + d[1] * far)
    outside = Polygon([p1, p2, (p2[0] - n[0] * far, p2[1] - n[1] * far), (p1[0] - n[0] * far, p1[1] - n[1] * far)])
    # Bare rundt enden, så snittet ikke skjærer gjennom resten av en bue.
    return poly.difference(outside.intersection(Point(end).buffer(w * 1.15, quad_segs=16)))


def stroke(pts, w, cut0=False, cut1=False):
    pts = list(pts)

    def extend(p, q):
        dx, dy = p[0] - q[0], p[1] - q[1]
        length = math.hypot(dx, dy)
        return (p[0] + dx / length * w, p[1] + dy / length * w)

    def back(i, step):  # et punkt et stykke inn i strøket, for retningen ved enden
        j, acc = i, 0.0
        while 0 <= j + step < len(pts) and acc < 30:
            acc += math.dist(pts[j], pts[j + step])
            j += step
        return pts[j]

    ext = list(pts)
    if cut0:
        ext = [extend(pts[0], back(0, 1))] + ext
    if cut1:
        ext = ext + [extend(pts[-1], back(len(pts) - 1, -1))]
    g = LineString(ext).buffer(w / 2, cap_style=2, join_style=1, quad_segs=16)
    if cut0:
        g = _cut(g, pts[0], back(0, 1), w)
    if cut1:
        g = _cut(g, pts[-1], back(len(pts) - 1, -1), w)
    return g


def ring(cx, cy, rx, ry, w):
    return Polygon(arc(cx, cy, rx + w / 2, ry + w / 2, 0, 360, 96)).difference(
        Polygon(arc(cx, cy, rx - w / 2, ry - w / 2, 0, 360, 96)))


def clipy(g, lo=0, hi=None):
    return g.intersection(box(-2000, lo, 3000, hi if hi is not None else 2000))


# ---------------------------------------------------------------------------------------------------------
# OriGo Grotesk: bokstavene produktnavnene trenger på fire språk.

def grotesk(w=GROTESK_W):
    X, C = X_HEIGHT, CAP
    L = 45 + w / 2  # venstre stamme, midtlinje
    s = lambda pts, cut0=False, cut1=False: stroke(pts, w, cut0, cut1)
    r = lambda cx, cy, rx, ry, rw=w: ring(cx, cy, rx, ry, rw)
    dot = lambda cx, cy: Point(cx, cy).buffer(w * 0.6, quad_segs=16)
    g = {"space": (None, 240)}
    g["o"] = (r(310, X / 2, 201, X / 2 - w / 2), 620)
    g["n"] = (unary_union([s([(L, 0), (L, X)]), s(path(arc(290, 330, 290 - L, 146, 180, 0), [(580 - L, 330), (580 - L, 0)]))]), 580)
    g["r"] = (unary_union([s([(L, 0), (L, X)]), s(arc(290, 330, 290 - L, 146, 180, 58), cut1=True)]), 430)
    g["i"] = (unary_union([s([(L, 0), (L, X)]), dot(L, 680)]), 218)
    # e: hel ring, åpningen nede til høyre skåret ut, tverrstreken kant i kant med bollen.
    e_open = Polygon([(405, 270 - w / 2), (1000, 270 - w / 2), (1000, 143 - (1000 - 468))])
    e_bar = s([(L - 30, 270), (700, 270)]).intersection(Polygon(arc(310, 270, 201 + w / 2, 206 + w / 2, 0, 360, 96)))
    g["e"] = (unary_union([r(310, 270, 201, 206).difference(e_open), e_bar]), 620)
    g["c"] = (s(arc(310, 270, 201, 206, 42, 318), True, True), 590)
    g["a"] = (unary_union([s(path(arc(300, 330, 211, 146, 152, 0), [(511, 330), (511, 0)]), cut0=True), r(290, 172, 157, 108)]), 620)
    g["g"] = (unary_union([r(300, 270, 191, 206), s(path([(491, X), (491, -50)], arc(300, -50, 191, 126, 0, -158)), cut1=True)]), 610)
    g["oslash"] = (unary_union([g["o"][0], stroke([(70, -40), (550, 580)], 92)]), 620)
    g["p"] = (unary_union([s([(L, DESC), (L, X)]), r(320, 270, 201, 206)]), 630)
    g["b"] = (unary_union([s([(L, 0), (L, ASC)]), r(320, 270, 201, 206)]), 630)
    g["u"] = (unary_union([s([(580 - L, X), (580 - L, 0)]), s(path([(L, X), (L, 210)], arc(290, 210, 290 - L, 146, 180, 360)))]), 580)
    r1, c2 = 250 - L, 750 - 2 * L
    g["m"] = (unary_union([s([(L, 0), (L, X)]),
                           s(path(arc(250, 330, r1, 146, 180, 0), [(500 - L, 330), (500 - L, 0)])),
                           s(path(arc(c2, 330, r1, 146, 180, 0), [(1000 - 3 * L, 330), (1000 - 3 * L, 0)]))]), 1045 - 3 * L)
    g["t"] = (unary_union([s(path([(160, 720), (160, 170)], arc(340, 170, 180, 106, 180, 285)), True, True),
                           s([(45, 476), (350, 476)])]), 420)
    g["s"] = (s(path(bez((492, 418), (450, 476), (380, 476), (300, 476)),
                     bez((300, 476), (180, 476), (114, 432), (114, 372)),
                     bez((114, 372), (114, 298), (190, 282), (300, 266)),
                     bez((300, 266), (420, 250), (500, 224), (500, 156)),
                     bez((500, 156), (500, 92), (420, 64), (300, 64)),
                     bez((300, 64), (205, 64), (130, 84), (84, 136))), True, True), 600)
    g["v"] = (clipy(unary_union([s([(70, X + 60), (300, -60)]), s([(530, X + 60), (300, -60)])]), 0, X), 600)
    g["y"] = (clipy(unary_union([s([(70, X + 60), (312, 20)]), s([(530, X + 60), (170, DESC - 40)])]), DESC, X), 600)
    g["k"] = (unary_union([s([(L, 0), (L, ASC)]),
                           clipy(unary_union([s([(500, X + 40), (140, 180)]), s([(250, 300), (530, -40)])]), 0, X)]), 560)
    g["d"] = (unary_union([s([(511, 0), (511, ASC)]), r(300, 270, 201, 206)]), 630)
    g["l"] = (s([(L, 0), (L, ASC)]), 218)
    for base, name, dots in (("a", "adieresis", True), ("o", "odieresis", True), ("a", "aring", False)):
        shape, adv = g[base]
        extra = unary_union([dot(adv / 2 - 110, 680), dot(adv / 2 + 110, 680)]) if dots else r(adv / 2 - 5, 700, 70, 66, 70)
        g[name] = (unary_union([shape, extra]), adv)
    g["O"] = (r(390, C / 2, 281, C / 2 - w / 2), 780)
    g["A"] = (unary_union([clipy(unary_union([s([(40, -60), (345, C + 60)]), s([(650, -60), (345, C + 60)])]), 0, C),
                           s([(170, 220), (520, 220)])]), 690)
    g["B"] = (unary_union([s([(L, 0), (L, C)]),
                           s(path([(L, C - w / 2), (330, C - w / 2)], arc(330, 525, 168, 131, 90, -90), [(330, 394), (L, 394)])),
                           s(path([(L, 394), (350, 394)], arc(350, 229, 190, 165, 90, -90), [(350, w / 2), (L, w / 2)]))]), 650)
    g["C"] = (s(arc(380, C / 2, 271, C / 2 - w / 2, 44, 316), True, True), 700)
    g["D"] = (unary_union([s([(L, 0), (L, C)]),
                           s(path([(L, C - w / 2), (320, C - w / 2)], arc(320, C / 2, 271, C / 2 - w / 2, 90, -90), [(320, w / 2), (L, w / 2)]))]), 700)
    g["G"] = (unary_union([s(arc(380, C / 2, 271, C / 2 - w / 2, 44, 350), cut0=True),
                           s([(420, 320), (651 + w / 2, 320)]), s([(651, 320), (651, 120)])]), 730)
    g["K"] = (unary_union([s([(L, 0), (L, C)]),
                           clipy(unary_union([s([(600, C + 60), (140, 230)]), s([(300, 380), (640, -60)])]), 0, C)]), 650)
    g["L"] = (unary_union([s([(L, 0), (L, C)]), s([(L, w / 2), (530, w / 2)])]), 560)
    g["M"] = (unary_union([s([(L, 0), (L, C)]), s([(731, 0), (731, C)]),
                           clipy(unary_union([s([(L, C), (420, 160)]), s([(731, C), (420, 160)])]), 0, C)]), 840)
    return g


CMAP = {**{ord(c): c for c in "abcdegiklmnoprstuvyABCDGKLMO"},
        0x20: "space", 0xF8: "oslash", 0xE4: "adieresis", 0xF6: "odieresis", 0xE5: "aring"}


def write_font(glyphs):
    def to_glyph(shape):
        pen = TTGlyphPen(None)
        polys = [] if shape is None or shape.is_empty else (shape.geoms if isinstance(shape, MultiPolygon) else [shape])
        for p in polys:
            p = orient(p.simplify(0.6), sign=-1.0)  # TrueType: ytterkontur med klokka
            for contour in [p.exterior, *p.interiors]:
                pts = [(round(x), round(y)) for x, y in list(contour.coords)[:-1]]
                pts = [q for i, q in enumerate(pts) if q != pts[i - 1]]
                if len(pts) < 3:
                    continue
                pen.moveTo(pts[0])
                for q in pts[1:]:
                    pen.lineTo(q)
                pen.closePath()
        return pen.glyph()

    order = [".notdef"] + list(glyphs)
    fb = FontBuilder(1000, isTTF=True)
    fb.setupGlyphOrder(order)
    fb.setupCharacterMap(CMAP)
    fb.setupGlyf({".notdef": to_glyph(None), **{n: to_glyph(s) for n, (s, _) in glyphs.items()}})
    glyf = fb.font["glyf"]
    metrics = {".notdef": (500, 0)}
    for name, (_, adv) in glyphs.items():
        gl = glyf[name]
        gl.recalcBounds(glyf)
        metrics[name] = (round(adv), getattr(gl, "xMin", 0))
    fb.setupHorizontalMetrics(metrics)
    fb.setupHorizontalHeader(ascent=ASC + 40, descent=DESC - 20)
    # Fullt navn og PostScript-navn krever iOS: uten dem avviser App Store appen (ITMS-90853, «'name'
    # table usability»).
    fb.setupNameTable({"familyName": "OriGo Grotesk", "styleName": "Bold",
                       "uniqueFontIdentifier": "OriGo Grotesk Bold",
                       "fullName": "OriGo Grotesk Bold", "psName": "OriGoGrotesk-Bold",
                       "version": "Version 1.000",
                       "copyright": "OriGo. Tegnet i scripts/brand-logos.py i stunor92/origo-design."})
    # Fet, som stilen sier: fsSelection bit 5 og macStyle bit 0.
    fb.setupOS2(sTypoAscender=ASC, sTypoDescender=DESC, usWinAscent=ASC + 40, usWinDescent=-(DESC - 20), usWeightClass=700,
                fsSelection=0x20)
    fb.font["head"].macStyle = 0x01
    fb.setupPost()
    os.makedirs(os.path.dirname(FONT_FILE), exist_ok=True)
    fb.save(FONT_FILE)


# ---------------------------------------------------------------------------------------------------------
# Ordmerket «ORIGO» og nålen.

R = CAP / 2         # O-ene er sirkler: ytre radius er halve versalhøyden
RI = R - W / 2      # midtlinjeradius
GAP = 70            # luft mellom bokstavene
PRODUCT_GAP = 180   # luft mellom «ORIGO» og produktnavnet
PRODUCT_SIZE = 900  # produktnavnets skriftstørrelse (fontenheter per em)
# Nålen: A øverst, B til høyre, C til venstre, D nederst, som andeler av O-ens ramme (y nedover).
NEEDLE = [(0.30, 0.04), (0.69, 0.42), (0.31, 0.57), (0.70, 0.95)]
NEEDLE_LINE = 0.018  # kantlinja rundt den hvite halvdelen, som andel av O-ens høyde


def wordmark():
    """«ORIGO»: (ringen, «RI», «GO», bredde). R-beinet svinger ut; G-en har tverrstrek med 45°-snitt."""
    o1 = ring(R, R, RI, RI, W)
    x = 2 * R + GAP
    stem = stroke([(x + W / 2, 0), (x + W / 2, CAP)], W)
    top, mid = CAP - W / 2, CAP * 0.45
    by, br, bx = (top + mid) / 2, (top - mid) / 2, x + W / 2 + 170
    bowl = stroke(path([(x + W / 2, top), (bx, top)], arc(bx, by, br, br, 90, -90), [(bx, mid), (x + W / 2, mid)]), W)
    leg = stroke(bez((bx - 40, mid), (bx + 70, mid - 40), (bx + br - 10, 160), (bx + br + 60, W / 2 - 10)), W, cut1=True)
    r = unary_union([stem, bowl, clipy(leg, 0, CAP)])
    x = bx + br + W / 2 + 40 + GAP * 1.1
    i = stroke([(x + W / 2, 0), (x + W / 2, CAP)], W)
    x += W + GAP
    cx = x + R
    g = unary_union([stroke(arc(cx, R, RI, RI, 42, 362), W, cut0=True),
                     stroke([(cx + 40, R - 10), (cx + R + 40, R - 10)], W, cut0=True)]).intersection(Point(cx, R).buffer(R, quad_segs=64))
    x += 2 * R + GAP
    o2 = ring(x + R, R, RI, RI, W)
    return o1, unary_union([r, i]), unary_union([g, o2]), x + 2 * R


def needle():
    """Nålen i den første O-en: (fargedelen, den hvite delen). Fargedelen er øvre trekant og en kantlinje
    innenfor den nedre, så de to trekantene møtes kant i kant og ingenting stikker ut."""
    pts = [(a * 2 * R, (1 - b) * 2 * R) for a, b in NEEDLE]  # y oppover
    a, b, c, d = pts
    upper = Polygon([a, b, c])
    lower = Polygon([c, b, d])
    white = lower.buffer(-NEEDLE_LINE * 2 * R, join_style=2)
    return unary_union([upper, lower.difference(white)]), white


# ---------------------------------------------------------------------------------------------------------
# Tegning: alt er shapely-former i fontenheter (y opp) som skrives som SVG-stier, Compose-stier og PNG.

def polys(shape):
    if shape is None or shape.is_empty:
        return []
    return list(shape.geoms) if hasattr(shape, "geoms") else [shape]


def svg_path(shape, dx=0.0, dy=0.0, s=1.0, top=CAP):
    """Stien i SVG-koordinater: y nedover, med y = 0 ved [top]."""
    d = []
    for p in polys(shape):
        for contour in [p.exterior, *p.interiors]:
            pts = list(contour.coords)[:-1]
            d.append("M" + " L".join(f"{dx + x * s:.1f},{dy + (top - y) * s:.1f}" for x, y in pts) + "Z")
    return "".join(d)


def text_shape(glyphs, text, x, size=PRODUCT_SIZE):
    s = size / 1000
    parts = []
    for ch in text:
        name = CMAP.get(ord(ch))
        if name is None:
            raise SystemExit(f"OriGo Grotesk har ikke tegnet «{ch}» ({text}). Tegn det i grotesk() først.")
        shape, adv = glyphs[name]
        if shape is not None:
            parts.append(affinity.translate(affinity.scale(shape, s, s, origin=(0, 0)), x, 0))
        x += adv * s
    return unary_union(parts), x


class Drawing:
    """Lag med farger, i fontenheter med y oppover, innenfor rammen (x0, y0, x1, y1)."""

    def __init__(self, frame, background=None, radius=0):
        self.frame, self.background, self.radius, self.layers = frame, background, radius, []

    def add(self, shape, color):
        self.layers.append((shape, color))

    def svg(self):
        x0, y0, x1, y1 = self.frame
        w, h = x1 - x0, y1 - y0
        out = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w:.0f} {h:.0f}">']
        if self.background:
            out.append(f'<rect width="{w:.0f}" height="{h:.0f}" rx="{self.radius:.0f}" fill="{self.background}"/>')
        for shape, color in self.layers:
            d = svg_path(shape, -x0, 0, 1, y1)
            if d:
                out.append(f'<path fill="{color}" fill-rule="evenodd" d="{d}"/>')
        out.append("</svg>\n")
        return "".join(out)

    def png(self, height):
        x0, y0, x1, y1 = self.frame
        k = 4  # tegnes i firedobbel størrelse og skaleres ned, så kantene blir glatte
        s = height * k / (y1 - y0)
        size = (round((x1 - x0) * s), height * k)
        img = Image.new("RGBA", size, (0, 0, 0, 0))
        if self.background:
            ImageDraw.Draw(img).rounded_rectangle([0, 0, size[0] - 1, size[1] - 1], radius=self.radius * s, fill=self.background)
        for shape, color in self.layers:
            mask = Image.new("L", size, 0)
            draw = ImageDraw.Draw(mask)
            for p in polys(shape):
                pt = lambda q: ((q[0] - x0) * s, (y1 - q[1]) * s)
                draw.polygon([pt(q) for q in p.exterior.coords], fill=255)
                for hole in p.interiors:
                    draw.polygon([pt(q) for q in hole.coords], fill=0)
            img.paste(Image.new("RGBA", size, color), (0, 0), mask)
        return img.resize((size[0] // k, height), Image.LANCZOS)


def logo(glyphs, color, product, dark, mono):
    ink = INK_DARK if dark else INK_LIGHT
    o1, ri, go, width = wordmark()
    tinted, white = needle()
    x = width
    name = None
    if product:
        name, x = text_shape(glyphs, product, width + PRODUCT_GAP)
    pad = 30
    d = Drawing((-pad, DESC * PRODUCT_SIZE / 1000 - pad, x + pad, CAP + pad))
    d.add(unary_union([o1, ri]), ink)
    d.add(go, ink if (mono or product or dark and mono) else color)
    if name is not None:
        # Produktnavnet står i merkefargen på lys bunn og i hvitt på mørk; ensfarget i blekkfargen.
        d.add(name, ink if (mono or dark) else color)
    d.add(white, "#FFFFFF")
    d.add(tinted, color)  # nålen har alltid merkefargen, også i de ensfargede
    return d


def mark(color, dark):
    o1, _, _, _ = wordmark()
    tinted, white = needle()
    pad = 20
    d = Drawing((-pad, -pad, 2 * R + pad, 2 * R + pad))
    d.add(o1, INK_DARK if dark else INK_LIGHT)
    d.add(white, "#FFFFFF")
    d.add(tinted, color)
    return d


def app_icon(glyphs, color, product, dark):
    """App-ikonet: kompassmerket på hvit eller mørk flate, med en stripe i merkefargen nederst der
    produktnavnet står i hvitt. OriGo har ingen stripe."""
    size = 1024
    o1, _, _, _ = wordmark()
    tinted, white = needle()
    d = Drawing((0, 0, size, size), DARK_BG if dark else "#FFFFFF", radius=size * 0.225)
    stripe_h = size * 0.27 if product else 0
    mark_h = size * (0.56 if product else 0.64)
    s = mark_h / (2 * R)
    cy = stripe_h + (size - stripe_h) / 2 + (size * 0.02 if product else 0)
    place = lambda g: affinity.translate(affinity.scale(g, s, s, origin=(0, 0)), size / 2 - R * s, cy - R * s)
    d.add(place(o1), INK_DARK if dark else INK_LIGHT)
    d.add(place(white), "#FFFFFF")
    d.add(place(tinted), color)
    if product:
        d.add(box(0, 0, size, stripe_h).intersection(rounded_square(size, size * 0.225)), color)
        text, tw = text_shape(glyphs, product, 0, 1000)
        th = CAP  # versalhøyden avgjør størrelsen, så alle ikonene får like store bokstaver
        k = min(stripe_h * 0.42 / th, size * 0.8 / tw)
        text = affinity.scale(text, k, k, origin=(0, 0))
        d.add(affinity.translate(text, (size - tw * k) / 2, (stripe_h - th * k) / 2), "#FFFFFF")
    return d


def rounded_square(size, radius):
    return box(radius, radius, size - radius, size - radius).buffer(radius, quad_segs=32)


# ---------------------------------------------------------------------------------------------------------

def kotlin_source():
    o1, ri, go, width = wordmark()
    tinted, white = needle()
    chars = "".join(sorted(chr(c) for c in CMAP if c != 0x20))
    p = lambda shape: svg_path(shape, 0, 0, 1, CAP)
    return f'''// Generert av scripts/brand-logos.py. Rediger ikke: endre formene der og kjør skriptet igjen.
package no.stunor.origo.ui.components

/**
 * Konturene til ordmerket «ORIGO» og nålen, i enheter der versalhøyden er {CAP} og y går nedover fra toppen
 * av bokstavene. Stiene er SVG-stier som fylles med partall/oddetall-regelen.
 */
internal object BrandLogoShapes {{
    const val CAP_HEIGHT = {CAP}f
    const val WORDMARK_WIDTH = {width:.1f}f

    /** Hvor produktnavnet begynner, og skriftstørrelsen det står i (OriGo Grotesk, em = 1000). */
    const val PRODUCT_START = {width + PRODUCT_GAP:.1f}f
    const val PRODUCT_FONT_SIZE = {PRODUCT_SIZE}f

    /** Hvor langt produktnavnets nedre lengder (g, p, y) går under grunnlinja. */
    const val DESCENT = {-DESC * PRODUCT_SIZE / 1000:.1f}f

    /** Tegnene OriGo Grotesk har. Et produktnavn med andre tegn må tegnes i scripts/brand-logos.py først. */
    const val FONT_CHARACTERS = "{chars}"

    /** Den første O-en, som er ringen i kompassmerket. Den er {2 * R:.0f} × {2 * R:.0f}, med øvre venstre hjørne i 0, 0. */
    const val RING = "{p(o1)}"

    /** «RI». */
    const val RI = "{p(ri)}"

    /** «GO», som er oransje i OriGo. */
    const val GO = "{p(go)}"

    /** Nålen: delen i merkefargen (øvre trekant og kantlinja rundt den nedre) og den hvite delen. */
    const val NEEDLE_TINTED = "{p(tinted)}"
    const val NEEDLE_WHITE = "{p(white)}"
}}
'''


def main():
    glyphs = grotesk()
    write_font(glyphs)
    with open(KOTLIN_FILE, "w", encoding="utf-8") as f:
        f.write(kotlin_source())
    os.makedirs(LOGO_DIR, exist_ok=True)
    for old in os.listdir(LOGO_DIR):
        if old.endswith((".png", ".svg")):
            os.remove(os.path.join(LOGO_DIR, old))

    def save(name, drawing, png_height=None):
        with open(os.path.join(LOGO_DIR, name + ".svg"), "w", encoding="utf-8") as f:
            f.write(drawing.svg())
        if png_height:
            drawing.png(png_height).save(os.path.join(LOGO_DIR, name + ".png"), optimize=True)

    for file_id, color, names in BRANDS:
        for dark, variant in ((False, "lys"), (True, "mork")):
            save(f"{file_id}-merke-{variant}", mark(color, dark), 512)
            save(f"{file_id}-ikon-{variant}", app_icon(glyphs, color, names and names["nb"], dark), 1024)
            save(f"{file_id}-ordmerke-ensfarget-{variant}", logo(glyphs, color, names and names["nb"], dark, True), 256)
            if names is None:
                save(f"{file_id}-ordmerke-{variant}", logo(glyphs, color, None, dark, False), 256)
                continue
            for lang in ("nb", "nn", "sv", "en"):
                suffix = "" if lang == "nb" else f"-{lang}"
                save(f"{file_id}-ordmerke-{variant}{suffix}", logo(glyphs, color, names[lang], dark, False), 256 if lang == "nb" else None)
    print(f"Skrev {FONT_FILE}, {KOTLIN_FILE} og {len(os.listdir(LOGO_DIR))} filer i {LOGO_DIR}")


if __name__ == "__main__":
    main()
