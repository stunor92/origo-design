#!/usr/bin/env python3
"""
Tegner logoene og skriften OriGo Grotesk fra én kilde.

Ordmerket er «ORIGO» i store bokstaver: O-ene og G-en er sirkler med samme mål som kompassmerket, og den
første O-en er merket, med nålen inni. Produktnavnet («Arrangør», «Kart», «Filer», «Løype» …) står etter i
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
    ("origo-drive", "#048DA4", {"nb": "Filer", "nn": "Filer", "sv": "Filer", "en": "Drive"}),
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


def sharp(pts, w):
    """Et strøk med spisse knekker, der to skrå strøk møtes i en spiss (M, Y)."""
    return LineString(pts).buffer(w / 2, cap_style=2, join_style=2, mitre_limit=10)


def arm_leg(a0, a1, l0, l1, w, stem_x):
    """Armen og beinet i K: armen går inn i stammen og er skåret langs stammens midtlinje, beinet begynner inne
    i armen og er skåret langs armens midtlinje, så ingen ende stikker ut."""
    arm = stroke([a0, (a1[0] - (a0[0] - a1[0]) * 0.4, a1[1] - (a0[1] - a1[1]) * 0.4)], w).intersection(box(stem_x, -2000, 3000, 2000))
    dx, dy = l1[0] - l0[0], l1[1] - l0[1]
    leg = stroke([(l0[0] - dx * 0.3, l0[1] - dy * 0.3), l1], w)
    ex, ey = a1[0] - a0[0], a1[1] - a0[1]
    n = (-ey, ex) if (-ey) * dx + ex * dy > 0 else (ey, -ex)  # normalen mot beinets side
    far = 5000
    side = Polygon([(a0[0] - ex * far, a0[1] - ey * far), (a0[0] + ex * far, a0[1] + ey * far),
                    (a0[0] + ex * far + n[0] * far, a0[1] + ey * far + n[1] * far),
                    (a0[0] - ex * far + n[0] * far, a0[1] - ey * far + n[1] * far)])
    return unary_union([arm, leg.intersection(side)])


def ring(cx, cy, rx, ry, w):
    return Polygon(arc(cx, cy, rx + w / 2, ry + w / 2, 0, 360, 96)).difference(
        Polygon(arc(cx, cy, rx - w / 2, ry - w / 2, 0, 360, 96)))


def clipy(g, lo=0, hi=None):
    return g.intersection(box(-2000, lo, 3000, hi if hi is not None else 2000))


# ---------------------------------------------------------------------------------------------------------
# OriGo Grotesk: de latinske bokstavene de nordiske språkene og engelsk bruker, sifre og vanlig tegnsetting.
# Bokstavene i grotesk() står i produktnavnene i logoene; resten står i more_glyphs().

# Midtlinja i «s», som «S» og «$» også er tegnet fra, strukket så s-en går fra grunnlinja til x-høyden.
_S = path(bez((492, 418), (450, 476), (380, 476), (300, 476)),
          bez((300, 476), (180, 476), (114, 432), (114, 372)),
          bez((114, 372), (114, 298), (190, 282), (300, 266)),
          bez((300, 266), (420, 250), (500, 224), (500, 156)),
          bez((500, 156), (500, 92), (420, 64), (300, 64)),
          bez((300, 64), (205, 64), (130, 84), (84, 136)))
S_PATH = [(x, GROTESK_W / 2 + (y - 64) * (X_HEIGHT - GROTESK_W) / (476 - 64)) for x, y in _S]


def grotesk(w=GROTESK_W):
    X, C = X_HEIGHT, CAP
    L = 45 + w / 2  # venstre stamme, midtlinje
    s = lambda pts, cut0=False, cut1=False: stroke(pts, w, cut0, cut1)
    r = lambda cx, cy, rx, ry, rw=w: ring(cx, cy, rx, ry, rw)
    dot = lambda cx, cy: Point(cx, cy).buffer(w * 0.6, quad_segs=16)
    g = {"space": (None, 240)}
    g["o"] = (r(310, X / 2, 201, X / 2 - w / 2), 620)
    g["n"] = (unary_union([s([(L, 0), (L, X)]), s(path(arc(290, 330, 290 - L, 156, 180, 0), [(580 - L, 330), (580 - L, 0)]))]), 580)
    g["r"] = (unary_union([s([(L, 0), (L, X)]), s(arc(290, 330, 290 - L, 156, 180, 58), cut1=True)]), 430)
    g["i"] = (unary_union([s([(L, 0), (L, X)]), dot(L, 680)]), 218)
    # e: hel ring, åpningen nede til høyre skåret ut, tverrstreken kant i kant med bollen.
    e_open = Polygon([(405, 270 - w / 2), (1000, 270 - w / 2), (1000, 143 - (1000 - 468))])
    e_bar = s([(L - 30, 270), (700, 270)]).intersection(Polygon(arc(310, 270, 201 + w / 2, 216 + w / 2, 0, 360, 96)))
    g["e"] = (unary_union([r(310, 270, 201, 216).difference(e_open), e_bar]), 620)
    g["c"] = (s(arc(310, 270, 201, 206, 42, 318), True, True), 590)
    g["a"] = (unary_union([s(path(arc(300, 330, 211, 156, 152, 0), [(511, 330), (511, 0)]), cut0=True), r(290, 172, 157, 118)]), 620)
    g["g"] = (unary_union([r(300, 270, 191, 216), s(path([(491, X), (491, -50)], arc(300, -50, 191, 126, 0, -158)), cut1=True)]), 610)
    g["oslash"] = (unary_union([g["o"][0], stroke([(70, -40), (550, 580)], 92)]), 620)
    g["p"] = (unary_union([s([(L, DESC), (L, X)]), r(320, 270, 201, 216)]), 630)
    g["b"] = (unary_union([s([(L, 0), (L, ASC)]), r(320, 270, 201, 216)]), 630)
    g["u"] = (unary_union([s([(580 - L, X), (580 - L, 0)]), s(path([(L, X), (L, 210)], arc(290, 210, 290 - L, 156, 180, 360)))]), 580)
    r1, c2 = 250 - L, 750 - 2 * L
    g["m"] = (unary_union([s([(L, 0), (L, X)]),
                           s(path(arc(250, 330, r1, 156, 180, 0), [(500 - L, 330), (500 - L, 0)])),
                           s(path(arc(c2, 330, r1, 156, 180, 0), [(1000 - 3 * L, 330), (1000 - 3 * L, 0)]))]), 1045 - 3 * L)
    g["t"] = (unary_union([s(path([(160, 720), (160, 170)], arc(340, 170, 180, 116, 180, 285)), True, True),
                           s([(45, 476), (350, 476)])]), 420)
    g["s"] = (s(S_PATH, True, True), 600)
    g["v"] = (clipy(unary_union([s([(70, X + 60), (300, -60)]), s([(530, X + 60), (300, -60)])]), 0, X), 600)
    g["y"] = (clipy(unary_union([s([(70, X + 60), (312, 20)]), s([(530, X + 60), (170, DESC - 40)])]), DESC, X), 600)
    g["k"] = (unary_union([s([(L, 0), (L, ASC)]), clipy(arm_leg((500, X + 40), (140, 180), (250, 300), (530, -40), w, L), 0, X)]), 560)
    g["d"] = (unary_union([s([(511, 0), (511, ASC)]), r(300, 270, 201, 216)]), 630)
    g["l"] = (s([(L, 0), (L, ASC)]), 218)
    for base, name, dots in (("a", "adieresis", True), ("o", "odieresis", True), ("a", "aring", False)):
        shape, adv = g[base]
        extra = unary_union([dot(adv / 2 - 110, 680), dot(adv / 2 + 110, 680)]) if dots else r(adv / 2 - 5, 700, 70, 66, 70)
        g[name] = (unary_union([shape, extra]), adv)
    g["O"] = (r(390, C / 2, 281, C / 2 - w / 2), 780)
    g["A"] = (unary_union([clipy(unary_union([s([(40, -60), (345, C + 60)]), s([(650, -60), (345, C + 60)])]), 0, C),
                           s([(170, 220), (520, 220)])]), 690)
    g["B"] = (unary_union([s([(L, 0), (L, C)]),
                           s(path([(L, C - w / 2), (330, C - w / 2)], arc(330, 530, 168, 136, 90, -90), [(330, 394), (L, 394)])),
                           s(path([(L, 394), (350, 394)], arc(350, 224, 190, 170, 90, -90), [(350, w / 2), (L, w / 2)]))]), 650)
    g["C"] = (s(arc(380, C / 2, 271, C / 2 - w / 2, 44, 316), True, True), 700)
    g["D"] = (unary_union([s([(L, 0), (L, C)]),
                           s(path([(L, C - w / 2), (320, C - w / 2)], arc(320, C / 2, 271, C / 2 - w / 2, 90, -90), [(320, w / 2), (L, w / 2)]))]), 700)
    g["G"] = (unary_union([s(arc(380, C / 2, 271, C / 2 - w / 2, 44, 350), cut0=True),
                           s([(420, 320), (651 + w / 2, 320)]), s([(651, 320), (651, 120)])]), 730)
    g["K"] = (unary_union([s([(L, 0), (L, C)]), clipy(arm_leg((600, C + 60), (140, 230), (300, 380), (640, -60), w, L), 0, C)]), 650)
    g["F"] = (unary_union([s([(L, 0), (L, C)]), s([(L, C - w / 2), (520, C - w / 2)]), s([(L, 394), (470, 394)])]), 550)
    g["L"] = (unary_union([s([(L, 0), (L, C)]), s([(L, w / 2), (530, w / 2)])]), 560)
    g["M"] = (unary_union([s([(L, 0), (L, C)]), s([(731, 0), (731, C)]),
                           clipy(sharp([(L, C), (420, 210), (731, C)], w), 0, C)]), 840)
    more_glyphs(g, w)
    return g


def more_glyphs(g, w):
    """Resten av alfabetet, de nordiske bokstavene, sifrene og tegnsettingen, i samme strøk som bokstavene
    over. De står for seg, så bokstavene i logoene ikke endrer seg når disse gjør det."""
    X, C = X_HEIGHT, CAP
    L = 45 + w / 2
    s = lambda pts, cut0=False, cut1=False: stroke(pts, w, cut0, cut1)
    r = lambda cx, cy, rx, ry, rw=w: ring(cx, cy, rx, ry, rw)
    dot = lambda cx, cy: Point(cx, cy).buffer(w * 0.6, quad_segs=16)
    T = C - w / 2  # midtlinja i en toppstrek
    B = w / 2      # midtlinja i en bunnstrek
    move = lambda shape, dx=0, dy=0: affinity.translate(shape, dx, dy)
    flip = lambda shape, adv: affinity.rotate(shape, 180, origin=(adv / 2, C / 2))

    # Små bokstaver
    g["dotlessi"] = (s([(L, 0), (L, X)]), 218)
    g["h"] = (unary_union([s([(L, 0), (L, ASC)]), g["n"][0]]), 580)
    g["f"] = (unary_union([s(path([(150, 0), (150, 560)], arc(330, 560, 180, 146, 180, 62)), cut1=True),
                           s([(35, 476), (360, 476)])]), 400)
    g["j"] = (unary_union([s(path([(200, X), (200, -40)], arc(40, -40, 160, 146, 0, -105)), cut1=True), dot(200, 680)]), 318)
    g["q"] = (unary_union([s([(511, DESC), (511, X)]), r(300, 270, 201, 216)]), 630)
    g["w"] = (clipy(unary_union([s([(50, X + 60), (235, -60)]), s([(235, -60), (420, X + 60)]),
                                 s([(420, X + 60), (605, -60)]), s([(605, -60), (790, X + 60)])]), 0, X), 840)
    g["x"] = (clipy(unary_union([s([(60, X + 50), (520, -50)]), s([(520, X + 50), (60, -50)])]), 0, X), 580)
    def zed(x0, x1, top):
        """Z: to strøk og en skråstrek som går rett inn i hjørnene, med samme tykkelse som strøkene."""
        rise, d = top - 2 * w, w
        for _ in range(20):  # horisontal bredde d der skråstrekens tykkelse blir w
            d = w * math.hypot(x1 - x0 - d, rise) / rise
        diag = Polygon([(x1 - d, top - w), (x1, top - w), (x0 + d, w), (x0, w)])
        return unary_union([box(x0, top - w, x1, top), diag, box(x0, 0, x1, w)])

    g["z"] = (zed(60, 510, X), 570)
    g["ae"] = (unary_union([g["a"][0], move(g["e"][0], 412)]), 1032)
    g["thorn"] = (unary_union([s([(L, DESC), (L, ASC)]), r(320, 270, 201, 216)]), 630)
    g["eth"] = (unary_union([r(300, 270, 201, 216),
                             s(path([(501, 270), (501, 440)], bez((501, 440), (501, 600), (420, 690), (270, 750))), cut1=True),
                             s([(290, 610), (590, 690)])]), 640)
    g["eng"] = (unary_union([s([(L, 0), (L, X)]),
                             s(path(arc(290, 330, 290 - L, 156, 180, 0), [(580 - L, 330), (580 - L, -40)],
                                    arc(330, -40, 150, 146, 0, -105)), cut1=True)]), 580)
    g["dcroat"] = (unary_union([g["d"][0], s([(330, 650), (640, 650)])]), 650)
    g["tbar"] = (unary_union([g["t"][0], s([(45, 300), (275, 300)])]), 420)

    # Store bokstaver
    stem = s([(L, 0), (L, C)])
    g["E"] = (unary_union([stem, s([(L, T), (520, T)]), s([(L, 394), (470, 394)]), s([(L, B), (530, B)])]), 590)
    g["H"] = (unary_union([stem, s([(621, 0), (621, C)]), s([(L, 370), (621, 370)])]), 720)
    g["I"] = (stem, 218)
    g["J"] = (s(path([(430, C), (430, 250)], arc(250, 250, 180, 196, 0, -165)), cut1=True), 540)
    g["N"] = (unary_union([stem, s([(631, 0), (631, C)]), clipy(s([(L, C + 30), (631, -30)]), 0, C)]), 730)
    bowl_p = s(path([(L, T), (330, T)], arc(330, 480, 200, 186, 90, -90), [(330, 294), (L, 294)]))
    g["P"] = (unary_union([stem, bowl_p]), 640)
    bowl_r = s(path([(L, T), (330, T)], arc(330, 500, 190, 166, 90, -90), [(330, 334), (L, 334)]))
    leg = clipy(s(bez((300, 334), (400, 320), (500, 220), (580, -60)), cut1=True), 0, C)
    g["R"] = (unary_union([stem, bowl_r, leg]), 660)
    big = lambda pts, sx, sy, dx=0, dy=0: [(x * sx + dx, y * sy + dy) for x, y in pts]
    g["S"] = (s(big(S_PATH, 1.12, (C - w) / (X - w), -6, w / 2 - w / 2 * (C - w) / (X - w)), True, True), 650)
    g["T"] = (unary_union([s([(30, T), (610, T)]), s([(320, 0), (320, C)])]), 640)
    g["U"] = (s(path([(L, C), (L, 260)], arc(360, 260, 360 - L, 206, 180, 360), [(621, 260), (621, C)])), 720)
    g["V"] = (clipy(unary_union([s([(40, C + 60), (345, -60)]), s([(650, C + 60), (345, -60)])]), 0, C), 690)
    g["W"] = (clipy(unary_union([s([(30, C + 60), (250, -60)]), s([(250, -60), (470, C + 60)]),
                                 s([(470, C + 60), (690, -60)]), s([(690, -60), (910, C + 60)])]), 0, C), 940)
    g["X"] = (clipy(unary_union([s([(50, C + 50), (610, -50)]), s([(610, C + 50), (50, -50)])]), 0, C), 660)
    g["Y"] = (unary_union([clipy(sharp([(40, C + 60), (330, 330), (620, C + 60)], w), 0, C),
                           s([(330, 0), (330, 330)])]), 660)
    g["Z"] = (zed(60, 580, C), 640)
    g["Q"] = (unary_union([g["O"][0], s([(450, 210), (690, -60)], cut1=True)]), 780)
    g["AE"] = (unary_union([clipy(s([(30, -60), (450, C + 60)]), 0, C), s([(400, T), (900, T)]),
                            s([(480, 0), (480, C)]), s([(480, 380), (850, 380)]), s([(480, B), (910, B)]),
                            s([(170, 220), (480, 220)])]), 970)
    g["Oslash"] = (unary_union([g["O"][0], stroke([(110, -50), (670, 770)], 92)]), 780)
    g["Thorn"] = (unary_union([stem, s(path([(L, 560), (330, 560)], arc(330, 380, 200, 180, 90, -90), [(330, 200), (L, 200)]))]), 640)
    g["Eth"] = (unary_union([move(g["D"][0], 60), s([(10, 370), (330, 370)])]), 760)
    g["Dcroat"] = g["Eth"]
    g["Eng"] = (unary_union([stem, s(path(arc(360, 420, 360 - L, 246, 180, 0), [(621, 420), (621, 0)],
                                          arc(470, 0, 151, 150, 0, -110)), cut1=True)]), 720)
    g["Tbar"] = (unary_union([g["T"][0], s([(150, 360), (490, 360)])]), 640)

    # Sifre: like brede, så tall står under hverandre.
    N = 600
    g["zero"] = (r(300, C / 2, 200, C / 2 - w / 2), N)
    g["one"] = (unary_union([s([(360, 0), (360, C)]), s([(360, C - 30), (150, 540)], cut1=True)]), N)
    g["two"] = (unary_union([s(path(arc(300, 500, 200, 166, 165, 0), arc(300, 500, 200, 166, 0, -40),
                                    [(453, 393), (100, B)]), cut0=True), s([(100, B), (530, B)])]), N)
    g["three"] = (unary_union([s(path(arc(290, 524, 190, 142, 160, -90), [(290, 382), (250, 382)]), cut0=True),
                               s(path([(250, 382), (300, 382)], arc(300, 218, 214, 164, 90, -160)), cut1=True)]), N)
    g["four"] = (unary_union([s([(420, 0), (420, C)]), clipy(s([(420, C), (60, 220)]), 0, C),
                              s([(60, 220), (560, 220)])]), N)
    five_bowl = arc(300, 236, 218, 182, 140, -150)
    g["five"] = (s(path([(510, T), (150, T), five_bowl[0]], five_bowl), cut1=True), N)
    six = unary_union([r(300, 236, 200, 182), s(bez((100, 236), (100, 560), (230, T), (450, T - 30)), cut1=True)])
    g["six"] = (six, N)
    g["seven"] = (unary_union([s([(60, T), (540, T)]), clipy(s([(540, T), (210, -60)]), 0, C)]), N)
    g["eight"] = (unary_union([r(300, 530, 165, 136), r(300, 196, 205, 142)]), N)
    g["nine"] = (flip(six, N), N)

    # Tegnsetting
    pd = lambda x: dot(x, 65)
    g["period"] = (pd(130), 260)
    g["comma"] = (unary_union([pd(130), stroke([(165, 80), (95, -140)], 74)]).difference(box(-100, -2000, 1000, -140)), 260)
    g["colon"] = (unary_union([pd(130), dot(130, X - 65)]), 260)
    g["semicolon"] = (unary_union([g["comma"][0], dot(130, X - 65)]), 260)
    g["exclam"] = (unary_union([s([(130, 250), (130, C)]), pd(130)]), 260)
    g["question"] = (unary_union([s(path(arc(280, 524, 190, 142, 160, -90), [(280, 382), (280, 240)]), cut0=True), pd(280)]), 540)
    g["hyphen"] = (s([(60, 290), (340, 290)]), 400)
    g["endash"] = (s([(60, 290), (540, 290)]), 600)
    g["emdash"] = (s([(60, 290), (940, 290)]), 1000)
    g["underscore"] = (s([(30, -140), (570, -140)]), 600)
    g["quotesingle"] = (s([(110, C), (110, 480)]), 220)
    g["quotedbl"] = (unary_union([s([(110, C), (110, 480)]), s([(270, C), (270, 480)])]), 380)
    # Anførselstegnene er kommaet: ’ og ” løftet opp, ‘ og “ snudd.
    comma = g["comma"][0]
    up = lambda shape: move(shape, 0, C - 130)
    g["quoteright"] = (up(comma), 260)
    g["quoteleft"] = (affinity.rotate(up(comma), 180, origin=(130, C - 65)), 260)
    g["quotedblright"] = (unary_union([up(comma), up(move(comma, 170))]), 430)
    g["quotedblleft"] = (affinity.rotate(g["quotedblright"][0], 180, origin=(215, C - 65)), 430)
    g["quotesinglbase"] = (comma, 260)
    g["quotedblbase"] = (unary_union([comma, move(comma, 170)]), 430)
    chev = lambda x: s([(x + 150, 450), (x, 270), (x + 150, 90)])
    g["guillemotleft"] = (unary_union([chev(70), chev(250)]), 520)
    g["guillemotright"] = (affinity.scale(g["guillemotleft"][0], -1, 1, origin=(260, 0)), 520)
    g["guilsinglleft"] = (chev(70), 340)
    g["guilsinglright"] = (affinity.scale(chev(70), -1, 1, origin=(170, 0)), 340)
    g["parenleft"] = (s(arc(420, 270, 280, 470, 118, 242), True, True), 340)
    g["parenright"] = (affinity.scale(g["parenleft"][0], -1, 1, origin=(170, 0)), 340)
    g["bracketleft"] = (s([(250, C + 40), (L + 20, C + 40), (L + 20, -180), (250, -180)]), 320)
    g["bracketright"] = (affinity.scale(g["bracketleft"][0], -1, 1, origin=(160, 0)), 320)
    g["slash"] = (clipy(s([(40, -120), (440, C + 120)]), -60, C + 40), 480)
    g["backslash"] = (affinity.scale(g["slash"][0], -1, 1, origin=(240, 0)), 480)
    g["bar"] = (s([(130, DESC), (130, ASC)]), 260)
    g["plus"] = (unary_union([s([(80, 300), (520, 300)]), s([(300, 80), (300, 520)])]), N)
    g["minus"] = (s([(80, 300), (520, 300)]), N)
    g["equal"] = (unary_union([s([(80, 200), (520, 200)]), s([(80, 400), (520, 400)])]), N)
    g["multiply"] = (unary_union([s([(130, 130), (470, 470)]), s([(130, 470), (470, 130)])]), N)
    g["less"] = (s([(500, 520), (110, 300), (500, 80)]), N)
    g["greater"] = (affinity.scale(g["less"][0], -1, 1, origin=(300, 0)), N)
    g["percent"] = (unary_union([r(190, 560, 100, 110, 90), r(630, 160, 100, 110, 90),
                                 clipy(s([(140, -60), (680, C + 60)]), 0, C)]), 820)
    g["numbersign"] = (unary_union([s([(250, 0), (300, C)]), s([(460, 0), (510, C)]),
                                    s([(70, 470), (640, 470)]), s([(60, 250), (630, 250)])]), 700)
    star = unary_union([stroke([(0, 0), (0, 150)], 90)] + [affinity.rotate(stroke([(0, 0), (0, 150)], 90), a, origin=(0, 0)) for a in (72, 144, 216, 288)])
    g["asterisk"] = (move(star, 260, 560), 520)
    g["ampersand"] = (unary_union([s(path(bez((620, 0), (450, 180), (300, 330), (230, 410)),
                                          bez((230, 410), (150, 500), (150, 666), (300, 666)),
                                          bez((300, 666), (440, 666), (450, 520), (360, 450)),
                                          bez((360, 450), (250, 370), (90, 300), (90, 180)),
                                          bez((90, 180), (90, 90), (170, 54), (280, 54)),
                                          bez((280, 54), (450, 54), (560, 180), (580, 300))), True, True)]), 700)
    g["at"] = (unary_union([s(path(arc(480, 300, 400, 380, -20, 360 - 60)), cut1=True),
                            r(470, 300, 130, 140, 96), stroke([(620, 440), (620, 230)], 96),
                            stroke(arc(720, 230, 100, 100, 180, 320), 96)]), 960)
    g["ellipsis"] = (unary_union([pd(130), pd(390), pd(650)]), 780)
    g["periodcentered"] = (dot(130, 300), 260)
    g["degree"] = (r(190, 600, 100, 100, 80), 380)
    g["dollar"] = (unary_union([s(big(S_PATH, 1.0, 1.3, 0, 20), True, True), s([(300, -80), (300, C + 40)])]), N)
    g["euro"] = (unary_union([s(arc(380, C / 2, 250, C / 2 - w / 2, 44, 316), True, True),
                              s([(20, 430), (380, 430)]), s([(20, 270), (360, 270)])]), N)
    g["section"] = (unary_union([s(big(S_PATH, 0.9, 1.0, 20, 180), True, False), s(big(S_PATH, 0.9, 1.0, 20, -40), False, True)]), 560)

    # Aksenter: over bokstaven, midt over det den har over grunnlinja.
    def mid(shape):
        x0, _, x1, _ = clipy(shape, 0, X).bounds
        return (x0 + x1) / 2

    aw = w * 0.85
    acute = lambda cx, y, h: stroke([(cx - 60, y), (cx + 70, y + h)], aw, True, True)
    grave = lambda cx, y, h: stroke([(cx + 60, y), (cx - 70, y + h)], aw, True, True)
    caron = lambda cx, y, h: stroke([(cx - 130, y + h), (cx, y + 20), (cx + 130, y + h)], aw)
    circ = lambda cx, y, h: stroke([(cx - 130, y + 20), (cx, y + h), (cx + 130, y + 20)], aw)
    dier = lambda cx, y, h: unary_union([dot(cx - 110, y + 65), dot(cx + 110, y + 65)])
    marks = {"acute": acute, "grave": grave, "caron": caron, "circumflex": circ, "dieresis": dier}

    def compose(name, base, mark):
        shape, adv = g[base]
        upper = base[0].isupper()
        y, h = (C + 60, 130) if upper else (615, 160)
        cx = mid(shape)
        out = unary_union([shape, marks[mark](cx, y, h)])
        x0 = out.bounds[0]
        if x0 < 25:  # merket stikker ut til venstre: gi bokstaven luft
            out, adv = move(out, 25 - x0), adv + 25 - x0
        x1 = out.bounds[2]
        if x1 > adv - 25:
            adv = x1 + 25
        g[name] = (out, adv)

    for base in "aeiouyAEIOUY":
        compose(base + "acute", "dotlessi" if base == "i" else base, "acute")
    for base in "aeiouAEIOU":
        compose(base + "grave", "dotlessi" if base == "i" else base, "grave")
        compose(base + "circumflex", "dotlessi" if base == "i" else base, "circumflex")
    for base in "euiEUIAO":
        compose(base + "dieresis", "dotlessi" if base == "i" else base, "dieresis")
    for base in "cszCSZ":
        compose(base + "caron", base, "caron")
    ring_up = r(g["A"][1] / 2, C + 135, 76, 70, 70)
    g["Aring"] = (unary_union([g["A"][0], ring_up]), g["A"][1])


# Tegnene skriften har, og navnene på formene deres.
CHARS = {**{c: c for c in "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz"},
         " ": "space", "\u00A0": "space",
         "æ": "ae", "ø": "oslash", "å": "aring", "ä": "adieresis", "ö": "odieresis",
         "Æ": "AE", "Ø": "Oslash", "Å": "Aring", "Ä": "Adieresis", "Ö": "Odieresis",
         "ü": "udieresis", "Ü": "Udieresis", "ë": "edieresis", "Ë": "Edieresis", "ï": "idieresis", "Ï": "Idieresis",
         "ð": "eth", "Ð": "Eth", "þ": "thorn", "Þ": "Thorn", "đ": "dcroat", "Đ": "Dcroat",
         "ŋ": "eng", "Ŋ": "Eng", "ŧ": "tbar", "Ŧ": "Tbar", "ı": "dotlessi",
         "č": "ccaron", "Č": "Ccaron", "š": "scaron", "Š": "Scaron", "ž": "zcaron", "Ž": "Zcaron",
         **{ch: base + "acute" for ch, base in zip("áéíóúýÁÉÍÓÚÝ", "aeiouyAEIOUY")},
         **{ch: base + "grave" for ch, base in zip("àèìòùÀÈÌÒÙ", "aeiouAEIOU")},
         **{ch: base + "circumflex" for ch, base in zip("âêîôûÂÊÎÔÛ", "aeiouAEIOU")},
         **dict(zip("0123456789", ["zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine"])),
         ".": "period", ",": "comma", ":": "colon", ";": "semicolon", "!": "exclam", "?": "question",
         "-": "hyphen", "\u2010": "hyphen", "\u2011": "hyphen", "–": "endash", "—": "emdash", "_": "underscore",
         "'": "quotesingle", '"': "quotedbl", "’": "quoteright", "‘": "quoteleft", "”": "quotedblright",
         "“": "quotedblleft", "‚": "quotesinglbase", "„": "quotedblbase", "«": "guillemotleft",
         "»": "guillemotright", "‹": "guilsinglleft", "›": "guilsinglright", "(": "parenleft", ")": "parenright",
         "[": "bracketleft", "]": "bracketright", "/": "slash", "\\": "backslash", "|": "bar", "+": "plus",
         "−": "minus", "=": "equal", "×": "multiply", "<": "less", ">": "greater", "%": "percent",
         "#": "numbersign", "*": "asterisk", "&": "ampersand", "@": "at", "…": "ellipsis", "·": "periodcentered",
         "°": "degree", "$": "dollar", "€": "euro", "§": "section"}
CMAP = {ord(c): name for c, name in CHARS.items()}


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
    # Windows klipper det som går utenfor usWin*, så de må romme aksentene over versalene.
    top = max([ASC + 40] + [getattr(glyf[n], "yMax", 0) for n in glyphs])
    bottom = min([DESC - 20] + [getattr(glyf[n], "yMin", 0) for n in glyphs])
    # Fet, som stilen sier: fsSelection bit 5 og macStyle bit 0.
    fb.setupOS2(sTypoAscender=ASC, sTypoDescender=DESC, usWinAscent=top, usWinDescent=-bottom, usWeightClass=700,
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
    kotlin_escape = {"\\": "\\\\", '"': '\\"', "$": "\\$", "\u00A0": "\\u00A0"}
    chars = "".join(kotlin_escape.get(chr(c), chr(c)) for c in sorted(CMAP) if c != 0x20)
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
