#!/usr/bin/env python3
"""Tegner hovedbildene til OriGo Løype og OriGo Kart: et oppdiktet orienteringskart.

    loype.jpg  OriGo Løype: kartet med en løype i løypelilla (course-brand), slik løypetrykket står på
               et o-kart.
    kart.jpg   OriGo Kart: det samme kartet under arbeid. Til venstre er det ferdig tegnet, til høyre er det
               grunnlaget: laserskyggen og grunnkurvene med det gamle kartet dempet oppå, og en høydekurve er halvveis tegnet, med punktene og
               pennen i merkefargen til OriGo Kart (maps-brand).

Terrenget finnes ikke. Høydekurvene, vegetasjonen, vannet og stiene er laget av støy med et fast
frø, så bildene blir like hver gang og ingen har rettighetene til et ekte kart. Fargene er
ISOM-kartets. Motivet ligger til høyre, der skogsbildet har posten, så teksten til venstre aldri
står oppå det.

Trenger numpy og Pillow.

    scripts/draw-map.py                  # skriver brand/bilder/loype.jpg og brand/bilder/kart.jpg
    scripts/draw-map.py loype /tmp/x.png
    scripts/draw-map.py kart /tmp/x.png
"""
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
W, H = 1600, 678  # samme format som skog.jpg, så de to kan bytte plass
S = 3  # tegnes i tre ganger størrelsen og skaleres ned, for glatte kanter
SEED = 7

# ISOM-fargene, litt dempet.
WHITE = (255, 255, 255)
OPEN = (255, 196, 84)
ROUGH_OPEN = (255, 224, 160)
GREEN_1 = (204, 235, 194)
GREEN_2 = (150, 209, 138)
BROWN = (196, 104, 40)
WATER = (140, 212, 242)
WATER_LINE = (0, 150, 220)
BLACK = (30, 30, 30)
COURSE = (160, 37, 159)  # course-brand, løypelilla
EDIT = (204, 0, 0)  # maps-brand

rng = np.random.default_rng(SEED)
w, h = W * S, H * S
yy, xx = np.mgrid[0:h, 0:w].astype(np.float32) / S  # i bildepiksler


def noise(cell, octaves=4):
    """Glatt verdistøy: tilfeldige rutenett skalert opp bikubisk, flere oktaver, 0–1."""
    out = np.zeros((h, w), np.float32)
    amp, total = 1.0, 0.0
    for _ in range(octaves):
        gw, gh = int(W / cell) + 3, int(H / cell) + 3
        grid = Image.fromarray(rng.random((gh, gw)).astype(np.float32), "F")
        big = np.asarray(grid.resize((gw * cell * S, gh * cell * S), Image.BICUBIC))
        ox, oy = rng.integers(0, cell * S, 2)
        out += amp * big[oy:oy + h, ox:ox + w]
        total += amp
        amp *= 0.5
        cell = max(cell // 2, 4)
    out /= total
    return (out - out.min()) / (out.max() - out.min())


def blend(img, mask, color):
    a = np.clip(mask, 0, 1)[..., None]
    img[:] = img * (1 - a) + np.array(color, np.float32) * a


def soft(field, threshold, edge=0.006):
    """Myk terskel, så flatekanter blir glatte."""
    return np.clip((field - threshold) / edge + 0.5, 0, 1)


# ------------------------------------------------------------------ terrenget

height = noise(320, 3) * 1.0
for cx, cy, r, a in [(1180, 260, 210, 0.55), (560, 470, 260, 0.45), (1460, 560, 160, 0.35), (300, 120, 180, 0.3)]:
    height += a * np.exp(-((xx - cx) ** 2 + (yy - cy) ** 2) / (2 * r * r))
height -= 0.5 * np.exp(-((xx - 860) ** 2 / (2 * 190 ** 2) + (yy - 560) ** 2 / (2 * 110 ** 2)))  # søkket med vannet

img = np.empty((h, w, 3), np.float32)
img[:] = WHITE

veg = noise(180, 3)
opn = noise(220, 3)
blend(img, soft(opn, 0.66, 0.002), ROUGH_OPEN)
blend(img, soft(opn, 0.80, 0.002), OPEN)
blend(img, soft(veg, 0.63, 0.002) * (1 - soft(opn, 0.62, 0.002)), GREEN_1)
blend(img, soft(veg, 0.75, 0.002) * (1 - soft(opn, 0.62, 0.002)), GREEN_2)

# Vann i søkket, myr rundt.
water_level = np.quantile(height, 0.035)
lake = soft(-height, -water_level, 0.004)
marsh = soft(-height, -(water_level + 0.06), 0.004) * (1 - lake)
stripes = ((yy * S) % (6 * S) < 1.3 * S).astype(np.float32)
blend(img, marsh * stripes, WATER_LINE)
blend(img, lake, WATER)

# Høydekurvene: avstanden til nærmeste kurve i høyde, delt på stigningen, gir avstanden i piksler.
step = 0.045
gy, gx = np.gradient(height)
grad = np.hypot(gx, gy) * S + 1e-9  # høyde per bildepiksel
level = np.round(height / step)
dist = np.abs(height - level * step) / grad
index = (level % 5 == 0)
width = np.where(index, 2.2, 1.1)
contour = np.clip(width / 2 - dist + 0.5 / S, 0, 1) * (1 - lake)
blend(img, contour, BROWN)

# Strandkanten.
lake_edge = np.abs(height - water_level) / grad
blend(img, np.clip(0.8 - lake_edge + 0.5 / S, 0, 1), BLACK)

im = Image.fromarray(img.clip(0, 255).astype(np.uint8))
draw = ImageDraw.Draw(im)


def spline(points, n=24):
    """Catmull–Rom gjennom punktene, i bildepiksler."""
    pts = [points[0]] + list(points) + [points[-1]]
    out = []
    for i in range(1, len(pts) - 2):
        p0, p1, p2, p3 = (np.array(p, float) for p in pts[i - 1:i + 3])
        for t in np.linspace(0, 1, n, endpoint=False):
            out.append(0.5 * ((2 * p1) + (-p0 + p2) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t * t
                              + (-p0 + 3 * p1 - 3 * p2 + p3) * t ** 3))
    out.append(np.array(points[-1], float))
    return out


def dashed(points, width, dash, gap, color=BLACK):
    line = spline(points)
    pos, on = 0.0, True
    seg = [line[0]]
    for a, b in zip(line, line[1:]):
        length = float(np.linalg.norm(b - a))
        while length > 0:
            room = (dash if on else gap) - pos
            if length < room:
                pos += length
                seg.append(b) if on else None
                length = 0
            else:
                cut = a + (b - a) * (room / float(np.linalg.norm(b - a)))
                if on:
                    seg.append(cut)
                    draw.line([tuple(p * S) for p in seg], fill=color, width=round(width * S), joint="curve")
                a, length, pos, on = cut, length - room, 0.0, not on
                seg = [cut]
    if on and len(seg) > 1:
        draw.line([tuple(p * S) for p in seg], fill=color, width=round(width * S), joint="curve")


# Stier og en kjørevei.
dashed([(-20, 330), (180, 300), (390, 360), (600, 330), (760, 250), (980, 220), (1200, 300), (1420, 270), (1620, 310)], 1.6, 14, 4)
dashed([(700, -20), (730, 120), (760, 250)], 1.2, 7, 3)
dashed([(1050, 700), (1080, 560), (1180, 470), (1260, 380), (1200, 300)], 1.2, 7, 3)
dashed([(300, 700), (340, 560), (460, 520), (560, 600), (640, 700)], 1.2, 7, 3)

# Steiner og knauser.
for _ in range(70):
    x, y = rng.uniform(0, W), rng.uniform(0, H)
    j = (int(y * S), int(x * S))
    if lake[min(j[0], h - 1), min(j[1], w - 1)] > 0:
        continue
    r = rng.uniform(1.8, 2.8) * S
    color = BLACK if rng.random() < 0.55 else BROWN
    draw.ellipse([x * S - r, y * S - r, x * S + r, y * S + r], fill=color)

finished = im.copy()  # det ferdige kartet, før løypa

# ------------------------------------------------------------------ loype.jpg

# Løypa: start, poster og mål, i løypelilla, til høyre for teksten.
stroke, ring = 3.2, 22
start = (930, 120)
controls = [(1090, 170), (1290, 140), (1410, 330), (1250, 500)]
finish = (1090, 395)


def shorten(a, b, ra, rb):
    a, b = np.array(a, float), np.array(b, float)
    d = (b - a) / np.linalg.norm(b - a)
    return tuple((a + d * ra) * S), tuple((b - d * rb) * S)


tri = 34
path = [start] + controls + [finish]
for i, (a, b) in enumerate(zip(path, path[1:])):
    ra = tri + 6 if i == 0 else ring + 4
    rb = ring + 9 if b == finish else ring + 4
    draw.line(shorten(a, b, ra, rb), fill=COURSE, width=round(stroke * S))
d = np.array(controls[0], float) - np.array(start, float)
ang = np.arctan2(d[1], d[0])
corners = [(start[0] + tri * np.cos(ang + k * 2 * np.pi / 3), start[1] + tri * np.sin(ang + k * 2 * np.pi / 3)) for k in range(3)]
draw.polygon([(x * S, y * S) for x, y in corners], outline=COURSE, width=round(stroke * S))
for x, y in controls:
    draw.ellipse([(x - ring) * S, (y - ring) * S, (x + ring) * S, (y + ring) * S], outline=COURSE, width=round(stroke * S))
for r in (ring - 6, ring + 2):
    x, y = finish
    draw.ellipse([(x - r) * S, (y - r) * S, (x + r) * S, (y + r) * S], outline=COURSE, width=round(stroke * S))

course = im


# ------------------------------------------------------------------ kart.jpg

def hillshade():
    """Laserskyggen: lys fra nordvest, i grått, slik grunnlaget ser ut før kartet er tegnet."""
    e = 260.0  # overdrivelse, så de slake bakkene synes
    dx, dy = gx * S * e, gy * S * e
    n = np.sqrt(dx * dx + dy * dy + 1)
    light = np.array([-1.0, -1.0, 1.3]) / np.linalg.norm([-1.0, -1.0, 1.3])
    shade = (-dx * light[0] - dy * light[1] + light[2]) / n
    v = 165 + 85 * np.clip(shade, 0, 1)
    out = np.repeat(v[..., None], 3, 2).astype(np.float32)
    raw_contour = np.clip(0.55 - dist + 0.5 / S, 0, 1) * (1 - lake)
    blend(out, raw_contour * 0.55, (95, 95, 100))
    return out


# Grensen mellom ferdig og uferdig: en bølgete linje, med en myk kant.
wobble = noise(140, 2)
edge_x = 1230 + (wobble - 0.5) * 140 + (yy - H / 2) * 0.10
todo = np.clip((xx - edge_x) / 1.5 + 0.5, 0, 1)
work = np.asarray(finished).astype(np.float32)
# Til høyre ligger grunnlaget slik det vises mens man tegner: laserskyggen med det gamle kartet dempet oppå.
background = hillshade() * 0.55 + work * 0.45
work = work * (1 - todo[..., None]) + background * todo[..., None]
wip = Image.fromarray(work.clip(0, 255).astype(np.uint8))
wdraw = ImageDraw.Draw(wip)


def trace(x, y, level, steps, step=3.0, direction=1):
    """Følger høydekurven gjennom (x, y) i bildepiksler: et steg langs kurven, så tilbake til nivået."""
    pts = []
    for _ in range(steps):
        j, i = int(min(max(y * S, 0), h - 1)), int(min(max(x * S, 0), w - 1))
        g = np.array([gx[j, i], gy[j, i]], float) * S
        if np.linalg.norm(g) < 1e-7:
            break
        tangent = np.array([-g[1], g[0]]) / np.linalg.norm(g) * direction
        x, y = x + tangent[0] * step, y + tangent[1] * step
        j, i = int(min(max(y * S, 0), h - 1)), int(min(max(x * S, 0), w - 1))
        g = np.array([gx[j, i], gy[j, i]], float) * S
        x -= (height[j, i] - level) * g[0] / (g @ g)
        y -= (height[j, i] - level) * g[1] / (g @ g)
        if not (0 <= x < W and 0 <= y < H):
            break
        pts.append((x, y))
    return pts


# Kurven som tegnes nå: den følger en ekte kurve fra grensen og inn i laserskyggen.
seed = (1215.0, 250.0)
j, i = int(seed[1] * S), int(seed[0] * S)
level = round(height[j, i] / step) * step
x0, y0 = seed
for _ in range(20):  # flytt frøet ut på kurven
    j, i = int(y0 * S), int(x0 * S)
    g = np.array([gx[j, i], gy[j, i]], float) * S
    x0 -= (height[j, i] - level) * g[0] / (g @ g)
    y0 -= (height[j, i] - level) * g[1] / (g @ g)
def in_todo(p):
    return todo[int(min(p[1] * S, h - 1)), int(min(p[0] * S, w - 1))] > 0.5


back = []
for p in trace(x0, y0, level, 300, direction=1):  # til grensen mot det ferdige kartet
    back.append(p)
    if not in_todo(p):
        break
ahead = trace(x0, y0, level, 110, direction=-1)  # og et stykke inn i laserskyggen, der pennen står
done_part = back[::-1] + [(x0, y0)] + ahead
wdraw.line([(x * S, y * S) for x, y in done_part], fill=BROWN, width=round(1.4 * S), joint="curve")

# Punktene langs den nye kurven, og pennen som strekker seg mot neste punkt.
vertices = done_part[::12]
for x, y in vertices:
    r = 3.2 * S
    wdraw.rectangle([x * S - r, y * S - r, x * S + r, y * S + r], fill=WHITE, outline=EDIT, width=round(1.2 * S))
last = np.array(done_part[-1])
ahead_more = trace(last[0], last[1], level, 16, direction=-1)
pen = np.array(ahead_more[-1]) if ahead_more else last + (40, 10)
seg = 6.0
vec = pen - last
length = float(np.linalg.norm(vec))
for k in range(int(length // (seg * 1.7)) + 1):
    a = last + vec * min(k * seg * 1.7 / length, 1)
    b = last + vec * min((k * seg * 1.7 + seg) / length, 1)
    wdraw.line([tuple(a * S), tuple(b * S)], fill=EDIT, width=round(1.4 * S))
x, y = last
r = 4.6 * S
wdraw.rectangle([x * S - r, y * S - r, x * S + r, y * S + r], fill=EDIT)
# Pennen: et trådkors med en ring.
x, y = pen
for (ax, ay), (bx, by) in [((x - 16, y), (x - 6, y)), ((x + 6, y), (x + 16, y)), ((x, y - 16), (x, y - 6)), ((x, y + 6), (x, y + 16))]:
    wdraw.line([(ax * S, ay * S), (bx * S, by * S)], fill=EDIT, width=round(2.0 * S))
wdraw.ellipse([(x - 3) * S, (y - 3) * S, (x + 3) * S, (y + 3) * S], outline=EDIT, width=round(1.6 * S))


def save(image, out):
    image = image.resize((W, H), Image.LANCZOS)
    image.save(out, quality=88, optimize=True, progressive=True) if out.suffix == ".jpg" else image.save(out)
    print(out)


which = {"loype": course, "kart": wip}
if len(sys.argv) > 2:
    save(which[sys.argv[1]], Path(sys.argv[2]))
else:
    for name, image in which.items():
        save(image, ROOT / f"brand/bilder/{name}.jpg")
