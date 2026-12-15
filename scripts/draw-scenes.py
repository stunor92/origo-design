#!/usr/bin/env python3
"""Tegner hovedbildene til OriGo Arrangør og OriGo Filer: to flate scener i stil med tegningene.

    arrangor.jpg  OriGo Arrangør: arenaen på løpsdagen, i en glenne ved skogkanten. Teltene og
                  målbuen er i mose (organiser-brand), med postflagg i målfållen, tidtakingen og
                  funksjonærer i vester.
    arkiv.jpg     OriGo Filer: klubbens arkivhylle, med permer i petrol (drive-brand) og grått,
                  arkivesker, kartruller og en åpen perm med et ark.

Flate former og runde kanter, ingen tekst: etikettene og arkene har grå streker. Motivet står til
høyre, som posten i skogsbildet, så teksten til venstre aldri står oppå det. Formene er trukket med
et fast frø, så bildene blir like hver gang.

Trenger numpy og Pillow.

    scripts/draw-scenes.py                     # skriver brand/bilder/arrangor.jpg og arkiv.jpg
    scripts/draw-scenes.py arrangor /tmp/x.png
    scripts/draw-scenes.py arkiv /tmp/x.png
"""
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
W, H = 1600, 678  # samme format som skog.jpg og kartene
S = 3  # tegnes i tre ganger størrelsen og skaleres ned, for glatte kanter
SEED = 11

WHITE = (255, 255, 255)
INK = (52, 58, 62)
LINE = (190, 198, 202)
ORANGE = (230, 96, 20)  # postflagget, som i skogsbildet

MOSS = (94, 127, 27)  # organiser-brand
MOSS_LIGHT = (128, 160, 52)
MOSS_DEEP = (42, 58, 10)  # organiser-deep

PETROL = (4, 141, 164)  # drive-brand
PETROL_DEEP = (1, 76, 90)  # drive-deep
PETROL_LIGHT = (132, 218, 239)
PETROL_SURFACE = (226, 244, 248)  # surface-drive


def canvas(top, bottom):
    """Et lerret med en loddrett overgang fra top til bottom."""
    t = np.linspace(0, 1, H * S, dtype=np.float32)[:, None, None]
    grad = np.array(top, np.float32) * (1 - t) + np.array(bottom, np.float32) * t
    img = np.repeat(grad, W * S, 1)
    return Image.fromarray(img.clip(0, 255).astype(np.uint8)).convert("RGBA")


class Pen:
    """Tegner i bildepiksler på et lerret som er S ganger større."""

    def __init__(self, image):
        self.d = ImageDraw.Draw(image)

    def poly(self, pts, fill):
        self.d.polygon([(x * S, y * S) for x, y in pts], fill=fill)

    def rect(self, x0, y0, x1, y1, fill, r=0):
        box = [x0 * S, y0 * S, x1 * S, y1 * S]
        self.d.rounded_rectangle(box, radius=r * S, fill=fill) if r else self.d.rectangle(box, fill=fill)

    def circle(self, x, y, r, fill=None, outline=None, width=1.0):
        self.d.ellipse([(x - r) * S, (y - r) * S, (x + r) * S, (y + r) * S], fill=fill, outline=outline,
                       width=round(width * S))

    def line(self, pts, fill, width):
        self.d.line([(x * S, y * S) for x, y in pts], fill=fill, width=round(width * S), joint="curve")
        for x, y in (pts[0], pts[-1]):  # runde ender
            self.circle(x, y, width / 2, fill=fill)

    def strokes(self, x, y, width, rows, gap, height=4.0, color=LINE, seed=0):
        """Grå streker i stedet for tekst."""
        r = np.random.default_rng(seed)
        for k in range(rows):
            frac = 0.55 if k == rows - 1 and rows > 1 else r.uniform(0.75, 1.0)
            self.rect(x, y + k * gap, x + width * frac, y + k * gap + height, color, r=height / 2)


def save(image, out):
    image = image.convert("RGB").resize((W, H), Image.LANCZOS)
    image.save(out, quality=88, optimize=True, progressive=True) if out.suffix == ".jpg" else image.save(out)
    print(out)


# ------------------------------------------------------------------ arrangor.jpg

def spruce(p, x, base, height, color):
    """En gran: tre trekanter over hverandre, smalere oppover."""
    width = height * 0.42
    for k in range(3):
        top = base - height + k * height * 0.22
        bottom = base - height * (0.42 - k * 0.2) if k < 2 else base
        half = width * (0.55 + 0.22 * k) / 2
        p.poly([(x, top), (x + half, bottom), (x - half, bottom)], color)


def broadleaf(p, x, base, height, crown, trunk):
    p.rect(x - 3, base - height * 0.4, x + 3, base, trunk)
    r = height * 0.32
    p.d.ellipse([(x - r) * S, (base - height) * S, (x + r) * S, (base - height * 0.3) * S], fill=crown)


def cloud(p, x, y, size, color=(246, 250, 250)):
    p.rect(x - size, y - size * 0.18, x + size, y + size * 0.18, color, r=size * 0.18)
    p.circle(x - size * 0.3, y - size * 0.18, size * 0.32, fill=color)
    p.circle(x + size * 0.2, y - size * 0.25, size * 0.42, fill=color)


def tent(p, x, base, width, roof, valance, depth=1.0):
    """Et partytelt: fire bein, en topp og en kappe rundt kanten."""
    height = width * 0.72
    leg = max(2.2 * depth, 1.6)
    eave = base - height * 0.62
    p.rect(x - width / 2 + 2, eave, x - width / 2 + 2 + leg, base, (120, 124, 126))
    p.rect(x + width / 2 - 2 - leg, eave, x + width / 2 - 2, base, (120, 124, 126))
    p.rect(x - width * 0.3, eave, x - width * 0.3 + leg * 0.8, base - 2 * depth, (150, 154, 156))
    p.poly([(x - width / 2 - 6 * depth, eave), (x, base - height), (x + width / 2 + 6 * depth, eave)], roof)
    p.rect(x - width / 2 - 6 * depth, eave, x + width / 2 + 6 * depth, eave + 13 * depth, valance)


def flag(p, x, base, size, pole=True):
    """Postflagget: et kvadrat delt på skrå, hvitt øverst til venstre og oransje nederst til høyre."""
    top = base - size * 2.1
    if pole:
        p.line([(x, top - 4), (x, base)], (90, 94, 96), max(size * 0.09, 1.4))
    x0, y0 = x - size / 2, top + 2
    p.rect(x0, y0, x0 + size, y0 + size, WHITE)
    p.poly([(x0 + size, y0), (x0 + size, y0 + size), (x0, y0 + size)], ORANGE)


def person(p, x, base, height, vest, skin=(236, 196, 160), legs=(64, 70, 76), stride=0.0):
    head = height * 0.12
    body_top = base - height + head * 2.1
    hip = base - height * 0.46
    p.line([(x - height * 0.05, hip), (x - height * 0.05 - stride, base)], legs, height * 0.09)
    p.line([(x + height * 0.05, hip), (x + height * 0.05 + stride, base)], legs, height * 0.09)
    p.rect(x - height * 0.13, body_top, x + height * 0.13, hip + height * 0.04, vest, r=height * 0.06)
    p.circle(x, base - height + head, head, fill=skin)


def arena():
    rng = np.random.default_rng(SEED)
    im = canvas((206, 228, 234), (244, 243, 230))  # himmelen, lysere mot horisonten
    p = Pen(im)
    horizon = 430

    for x, y, size in [(250, 120, 90), (720, 70, 60), (1250, 110, 110)]:
        cloud(p, x, y, size)

    # Åsene bak, blågrønne og dempede.
    xs = np.linspace(-20, W + 20, 80)
    ridge = horizon - 120 + 30 * np.sin(xs / 230 + 1.3) + 16 * np.sin(xs / 90)
    p.poly([(x, y) for x, y in zip(xs, ridge)] + [(W + 20, horizon + 20), (-20, horizon + 20)], (180, 204, 196))

    # Skogkanten i to lag: lysere bak, mørkere foran, med noen løvtrær i høstfarger.
    for x in np.arange(-10, W + 20, 17):
        spruce(p, x + rng.uniform(-6, 6), horizon + 4, rng.uniform(110, 200), (128, 162, 128))
    for x in np.arange(-10, W + 20, 23):
        spruce(p, x + rng.uniform(-8, 8), horizon + 22, rng.uniform(130, 250), (62, 104, 70))
    for x in rng.uniform(0, W, 9):
        broadleaf(p, x, horizon + 24, rng.uniform(110, 150), [(224, 168, 60), (206, 132, 48)][int(rng.random() < 0.4)], (110, 90, 70))

    # Glenna.
    p.poly([(-20, horizon + 16)] + [(x, horizon + 16 + 4 * np.sin(x / 140)) for x in range(0, W + 40, 40)]
           + [(W + 20, H + 10), (-20, H + 10)], (172, 202, 118))
    p.poly([(-20, 560), (W + 20, 500), (W + 20, H + 10), (-20, H + 10)], (160, 194, 106))
    for _ in range(60):  # gresstuster
        x, y = rng.uniform(0, W), rng.uniform(horizon + 40, H)
        s_ = 2 + (y - horizon) / 50
        for dx in (-0.4, 0.0, 0.4):
            p.line([(x, y), (x + s_ * dx, y - s_ * 1.5)], (142, 178, 92), max(s_ * 0.22, 1.0))

    # Teltene bak, langs skogkanten, med en funksjonær.
    for x, w_, roof in [(860, 84, MOSS_LIGHT), (958, 90, MOSS), (1056, 84, MOSS_LIGHT)]:
        tent(p, x, horizon + 58, w_, roof, MOSS_DEEP, depth=0.7)
    person(p, 1010, horizon + 62, 40, (255, 196, 40))

    # Fållen inn mot målbuen: tau i mose og hvitt mellom stolper, med postflagg.
    arch_x, arch_base, arch_w, arch_h = 1255, 585, 190, 200
    ropes = [((1110, 488), (arch_x - arch_w / 2 + 14, arch_base - 4)),
             ((1175, 480), (arch_x + arch_w / 2 - 14, arch_base - 4))]
    for a_, b_ in ropes:
        posts = []
        for t in np.linspace(0, 1, 6):
            x, y = a_[0] + (b_[0] - a_[0]) * t, a_[1] + (b_[1] - a_[1]) * t
            top = y - 18 - 22 * t
            posts.append((x, top))
            p.line([(x, top), (x, y)], (110, 112, 112), 1.6 + 1.4 * t)
        p.line(posts, MOSS, 2.4)
    flag(p, 1142, 506, 13)
    flag(p, 1185, 540, 16)

    # Løperen på vei inn i mål.
    person(p, arch_x - 10, arch_base - 30, 64, ORANGE, stride=10)

    # Målbuen: to søyler og en bjelke i mose, med en hvit stripe i stedet for tekst, og mållinja.
    for side in (-1, 1):
        cx_ = arch_x + side * arch_w / 2
        p.rect(cx_ - 14, arch_base - arch_h, cx_ + 14, arch_base, MOSS, r=6)
    p.rect(arch_x - arch_w / 2 - 14, arch_base - arch_h - 6, arch_x + arch_w / 2 + 14, arch_base - arch_h + 46, MOSS, r=8)
    p.rect(arch_x - arch_w / 2 + 6, arch_base - arch_h + 14, arch_x + arch_w / 2 - 6, arch_base - arch_h + 26, MOSS_LIGHT, r=6)
    p.rect(arch_x - 38, arch_base - arch_h + 15, arch_x + 38, arch_base - arch_h + 25, WHITE, r=5)
    p.rect(arch_x - arch_w / 2 + 14, arch_base - 3, arch_x + arch_w / 2 - 14, arch_base + 4, WHITE)

    # Tidtakingen foran til høyre: et stort telt med et bord, en pc og to funksjonærer.
    tent(p, 1505, 668, 210, MOSS, MOSS_DEEP, depth=1.5)
    p.rect(1420, 620, 1580, 630, (236, 238, 238), r=3)
    p.rect(1430, 630, 1438, 668, (150, 154, 156))
    p.rect(1562, 630, 1570, 668, (150, 154, 156))
    p.poly([(1470, 620), (1516, 620), (1524, 590), (1478, 590)], INK)  # skjermen på pc-en
    p.rect(1462, 616, 1528, 622, (90, 96, 100), r=2)
    person(p, 1395, 672, 96, (255, 196, 40))
    person(p, 1548, 672, 88, MOSS_LIGHT)
    flag(p, 1338, 668, 26)
    return im


# ------------------------------------------------------------------ arkiv.jpg

def binder(p, x, base, width, height, color, label=WHITE, seed=0, lean=0.0):
    """En perm sett fra ryggen: etikett med streker, og fingerhullet nederst."""
    top = base - height
    if lean:  # en perm som heller, som et parallellogram
        p.poly([(x, base), (x + width, base), (x + width + lean, top), (x + lean, top)], color)
        return
    p.rect(x, top, x + width, base, color, r=3)
    p.rect(x + width * 0.18, top + height * 0.12, x + width * 0.82, top + height * 0.42, label, r=2)
    p.strokes(x + width * 0.26, top + height * 0.17, width * 0.48, 3, height * 0.07, height=2.2, color=LINE, seed=seed)
    p.circle(x + width / 2, base - height * 0.16, width * 0.17, fill=tuple(int(c * 0.7) for c in color))


def archive():
    rng = np.random.default_rng(SEED)
    im = canvas((236, 247, 249), PETROL_SURFACE)
    p = Pen(im)

    # Gulvet.
    floor = 600
    p.rect(-10, floor, W + 10, H + 10, (200, 222, 226))
    p.rect(-10, floor, W + 10, floor + 4, (184, 208, 213))

    # Hylla: sider og tre hyllebord, i lys bjørk.
    wood, wood_edge = (222, 196, 156), (196, 166, 122)
    x0, x1 = 860, 1560
    shelves = [168, 362, 556]
    p.rect(x0 - 16, -10, x0, floor, wood_edge)
    p.rect(x1, -10, x1 + 16, floor, wood_edge)
    p.rect(x0, -10, x1, floor, (214, 232, 236))  # bakveggen i hylla, litt mørkere enn veggen
    for y in shelves:
        p.rect(x0 - 16, y, x1 + 16, y + 14, wood)
        p.rect(x0 - 16, y + 14, x1 + 16, y + 18, wood_edge)

    colors = [PETROL, PETROL_DEEP, PETROL, (150, 160, 164), PETROL_LIGHT, (92, 102, 108), PETROL, (236, 238, 238)]

    # Øverste hylle: permer, kuttet av toppen av bildet.
    x = x0 + 14
    k = 0
    while x < x1 - 60:
        w_ = rng.uniform(34, 50)
        binder(p, x, shelves[0], w_, rng.uniform(176, 196), colors[k % len(colors)], seed=k)
        x += w_ + 3
        k += 1

    # Midterste hylle: permer, en som heller, og arkivesker.
    x = x0 + 14
    for i in range(9):
        w_ = rng.uniform(36, 52)
        binder(p, x, shelves[1], w_, rng.uniform(150, 168), colors[(k + i) % len(colors)], seed=20 + i)
        x += w_ + 3
    binder(p, x + 2, shelves[1], 44, 160, PETROL_DEEP, lean=44)
    x += 120
    box, box_edge = (214, 190, 150), (190, 162, 120)
    for i in range(1):
        bx = x + i * 112
        p.rect(bx, shelves[1] - 110, bx + 104, shelves[1], box)
        p.rect(bx, shelves[1] - 110, bx + 104, shelves[1] - 98, box_edge)
        p.rect(bx + 26, shelves[1] - 76, bx + 78, shelves[1] - 46, WHITE, r=3)
        p.strokes(bx + 32, shelves[1] - 70, 40, 3, 8, height=2.4, seed=40 + i)

    # Nederste hylle: kartruller i en kasse, en stabel brettede kart og flere permer.
    x = x0 + 24
    for i, (h_, tilt) in enumerate([(170, -0.16), (200, -0.05), (160, 0.04), (186, 0.12), (150, 0.2)]):
        bx, by = x + 12 + i * 26, shelves[2] - 40  # rullene står i kassa og heller litt
        tx, ty = bx + np.sin(tilt) * h_, by - np.cos(tilt) * h_
        nx, ny = np.cos(tilt) * 11, np.sin(tilt) * 11
        p.poly([(bx - nx, by - ny), (bx + nx, by + ny), (tx + nx, ty + ny), (tx - nx, ty - ny)], (248, 247, 240))
        p.poly([(bx - nx, by - ny), (bx + nx, by + ny), (bx + nx * 0.6 + np.sin(tilt) * 40, by + ny * 0.6 - np.cos(tilt) * 40),
                (bx - nx * 0.6 + np.sin(tilt) * 40, by - ny * 0.6 - np.cos(tilt) * 40)], (248, 247, 240))
        p.circle(tx, ty, 11, fill=(232, 230, 220))
        p.circle(tx, ty, 6, outline=(196, 192, 180), width=1.4)
        p.line([(tx - nx * 0.8 + np.sin(tilt) * -30, ty - ny * 0.8 - np.cos(tilt) * -30), (tx - nx * 0.8, ty - ny * 0.8)],
               [(255, 196, 84), (150, 209, 138), (140, 212, 242)][i % 3], 3.0)
    p.rect(x - 10, shelves[2] - 84, x + 146, shelves[2], PETROL_DEEP, r=4)
    p.rect(x - 10, shelves[2] - 84, x + 146, shelves[2] - 74, PETROL, r=4)
    # Brettede o-kart: hvite med kanter i kartets farger.
    sx = x + 180
    for i in range(7):
        y = shelves[2] - 12 - i * 12
        p.rect(sx + rng.uniform(-6, 6), y - 10, sx + 150 + rng.uniform(-6, 6), y, WHITE, r=2)
        edge = [(255, 196, 84), (150, 209, 138), (140, 212, 242), (204, 235, 194)][i % 4]
        p.rect(sx + 10 + rng.uniform(0, 30), y - 6, sx + 120 + rng.uniform(0, 20), y - 3, edge, r=1.5)
    x = sx + 190
    i = 0
    while x < x1 - 50:
        w_ = rng.uniform(38, 54)
        binder(p, x, shelves[2], w_, rng.uniform(150, 172), colors[(i + 3) % len(colors)], seed=60 + i)
        x += w_ + 3
        i += 1

    # Foran hylla: en krakk med en åpen perm og et ark som er tatt ut.
    sx0, sx1, top = 560, 800, 520
    p.rect(sx0 + 14, top, sx0 + 26, floor + 30, wood_edge)
    p.rect(sx1 - 26, top, sx1 - 14, floor + 30, wood_edge)
    p.rect(sx0, top - 14, sx1, top, wood, r=4)
    # Permen ligger åpen: to permsider i petrol, arkene oppå.
    p.poly([(sx0 + 30, top - 14), (sx0 + 128, top - 14), (sx0 + 120, top - 34), (sx0 + 44, top - 34)], PETROL_DEEP)
    p.poly([(sx0 + 132, top - 14), (sx0 + 230, top - 14), (sx0 + 216, top - 34), (sx0 + 140, top - 34)], PETROL)
    p.poly([(sx0 + 40, top - 20), (sx0 + 126, top - 20), (sx0 + 120, top - 38), (sx0 + 52, top - 38)], WHITE)
    p.poly([(sx0 + 134, top - 20), (sx0 + 220, top - 20), (sx0 + 208, top - 38), (sx0 + 140, top - 38)], WHITE)
    # Arket er lent mot hylla: et innbydelsesark med flagget og streker.
    ax, ay, aw, ah = 616, 300, 150, 206
    p.poly([(ax, ay), (ax + aw, ay - 8), (ax + aw + 6, ay + ah - 8), (ax + 6, ay + ah)], WHITE)
    p.rect(ax + 14, ay + 12, ax + 46, ay + 44, PETROL)
    p.poly([(ax + 46, ay + 12), (ax + 46, ay + 44), (ax + 14, ay + 44)], PETROL_LIGHT)
    p.strokes(ax + 56, ay + 16, 80, 2, 12, height=4.5, color=(150, 160, 164), seed=80)
    p.strokes(ax + 16, ay + 66, 120, 9, 14, height=3.5, seed=81)
    p.rect(ax + 16, ay + 66 + 9 * 14 + 4, ax + 70, ay + 66 + 9 * 14 + 10, PETROL, r=3)
    return im


which = {"arrangor": arena, "arkiv": archive}
if len(sys.argv) > 2:
    save(which[sys.argv[1]](), Path(sys.argv[2]))
else:
    for name, draw in which.items():
        save(draw(), ROOT / f"brand/bilder/{name}.jpg")
