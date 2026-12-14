#!/usr/bin/env python3
"""Tegner hovedbildene til OriGo Løype, Kart, Arrangør og Arkiv: et oppdiktet orienteringskart.

    loype.jpg  OriGo Løype: kartet med en løype i løypelilla (course-brand), slik løypetrykket står på
               et o-kart.
    kart.jpg   OriGo Kart: det samme kartet under arbeid. Til venstre er det ferdig tegnet, til høyre er det
               grunnlaget: laserskyggen og grunnkurvene med det gamle kartet dempet oppå, og en høydekurve er halvveis tegnet, med punktene og
               pennen i merkefargen til OriGo Kart (maps-brand).
    arrangor.jpg  OriGo Arrangør: løpsdagen på det samme kartet. Alle løypene står tynt i løypelilla, og det
               arrangøren legger til er i mose (organiser-brand): arenaen med teltene ved målet, merkingen
               fra arenaen til start og et sperret område.
    arkiv.jpg  OriGo Arkiv: klubbens papirer på kartet, som er dempet mot petrol: en mappe i petrol
               (drive-brand), et møtereferat, en innbydelse og løypetrykket. Teksten er grå streker.

Terrenget finnes ikke. Høydekurvene, vegetasjonen, vannet og stiene er laget av støy med et fast
frø, så bildene blir like hver gang og ingen har rettighetene til et ekte kart. Fargene er
ISOM-kartets. Motivet ligger til høyre, der skogsbildet har posten, så teksten til venstre aldri
står oppå det.

Trenger numpy og Pillow.

    scripts/draw-map.py                  # skriver alle fire til brand/bilder/
    scripts/draw-map.py loype /tmp/x.png
    scripts/draw-map.py kart /tmp/x.png  # eller arrangor, arkiv
"""
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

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


# ------------------------------------------------------------------ arrangor.jpg

# Løpsdagen sett fra arrangøren: alle løypene tynt i løypelilla, og det arrangøren legger til i mose:
# arenaen med teltene, merkingen fra arenaen til start og sperret område.
MOSS = (94, 127, 27)  # organiser-brand
MOSS_FILL = (214, 226, 186)
event = finished.copy().convert("RGBA")
layer = Image.new("RGBA", event.size, (0, 0, 0, 0))
ldraw = ImageDraw.Draw(layer)

ev_start = (975, 120)
ev_finish = (1165, 488)
last = (1075, 360)  # alle løypene har samme siste post
courses = [
    [(1150, 170), (1330, 105), (1480, 215), (1330, 335), last],
    [(960, 265), last],
    [(1075, 225), (1235, 205), last],
]
thin, ring_e = 2.2, 18
faded = COURSE + (140,)
seen = set()
for legs in courses:
    path = [ev_start] + legs + [ev_finish]
    for i, (a, b) in enumerate(zip(path, path[1:])):
        ra = tri + 6 if i == 0 else ring_e + 3
        rb = ring + 9 if b == ev_finish else ring_e + 3
        ldraw.line(shorten(a, b, ra, rb), fill=faded, width=round(thin * S))
    for x, y in legs:
        if (x, y) in seen:
            continue
        seen.add((x, y))
        ldraw.ellipse([(x - ring_e) * S, (y - ring_e) * S, (x + ring_e) * S, (y + ring_e) * S], outline=faded, width=round(thin * S))
d = np.array(courses[0][0], float) - np.array(ev_start, float)
ang = np.arctan2(d[1], d[0])
corners = [(ev_start[0] + tri * np.cos(ang + k * 2 * np.pi / 3), ev_start[1] + tri * np.sin(ang + k * 2 * np.pi / 3)) for k in range(3)]
ldraw.polygon([(x * S, y * S) for x, y in corners], outline=COURSE, width=round(stroke * S))
for r in (ring - 6, ring + 2):
    x, y = ev_finish
    ldraw.ellipse([(x - r) * S, (y - r) * S, (x + r) * S, (y + r) * S], outline=COURSE, width=round(stroke * S))

# Arenaen: et inngjerdet felt ved siden av målet, med teltene langs kanten og målfållen inn fra målet.
arena = [(1215, 430), (1410, 410), (1432, 525), (1236, 552)]
ldraw.polygon([(x * S, y * S) for x, y in arena], fill=MOSS_FILL + (200,))
ldraw.line([(x * S, y * S) for x, y in arena + [arena[0]]], fill=MOSS, width=round(2.6 * S), joint="curve")
for k in range(4):  # teltene
    cx, cy = 1272 + k * 38, 447 - k * 4.0
    ldraw.rectangle([(cx - 12) * S, (cy - 9) * S, (cx + 12) * S, (cy + 9) * S], fill=MOSS)
for off in (-7, 7):  # målfållen
    ldraw.line([((ev_finish[0] + 27) * S, (ev_finish[1] + off) * S), (1226 * S, (ev_finish[1] - 2 + off) * S)], fill=MOSS, width=round(2.0 * S))
event = Image.alpha_composite(event, layer)
edraw = ImageDraw.Draw(event)


def dotted(points, r, gap, color):
    line = spline(points)
    carry = 0.0
    for a, b in zip(line, line[1:]):
        length = float(np.linalg.norm(b - a))
        t = carry
        while t < length:
            x, y = a + (b - a) * (t / length)
            edraw.ellipse([(x - r) * S, (y - r) * S, (x + r) * S, (y + r) * S], fill=color)
            t += gap
        carry = t - length


# Merkingen fra arenaen til start: bånd i mose langs stien, prikket.
dotted([(1395, 405), (1415, 330), (1420, 272), (1310, 290), (1200, 300), (1090, 245), (1010, 218), (985, 160)], 3.0, 11, MOSS)

# Sperret område: skravert i mose.
blocked = [(1480, 40), (1585, 28), (1595, 140), (1492, 152)]
mask = Image.new("L", event.size, 0)
ImageDraw.Draw(mask).polygon([(x * S, y * S) for x, y in blocked], fill=255)
hatch = Image.new("RGBA", event.size, (0, 0, 0, 0))
hdraw = ImageDraw.Draw(hatch)
for k in range(-30, 30):
    x0 = 1440 + k * 12
    hdraw.line([(x0 * S, 0), ((x0 + 200) * S, 200 * S)], fill=MOSS + (255,), width=round(1.8 * S))
hatch.putalpha(Image.fromarray(np.minimum(np.asarray(hatch.getchannel("A")), np.asarray(mask))))
event = Image.alpha_composite(event, hatch)
ImageDraw.Draw(event).line([(x * S, y * S) for x, y in blocked + [blocked[0]]], fill=MOSS, width=round(2.4 * S))
organiser = event.convert("RGB")


# ------------------------------------------------------------------ arkiv.jpg

# Klubbens papirer på kartet: en mappe i petrol, et møtereferat, en innbydelse og løypetrykket. Teksten er
# grå streker, så bildet ikke har noe som må oversettes.
PETROL = (4, 141, 164)  # drive-brand
PETROL_DEEP = (1, 76, 90)
INK = (60, 64, 68)
LINE = (196, 202, 206)
desk = np.asarray(finished).astype(np.float32)
tint = np.array((226, 244, 248), np.float32)  # surface-drive
desk = desk * 0.42 + tint * 0.58
archive = Image.fromarray(desk.clip(0, 255).astype(np.uint8)).convert("RGBA")


def text_lines(d, x, y, width, rows, gap=17, seed=0):
    r = np.random.default_rng(seed)
    for k in range(rows):
        frac = 1.0 if k < rows - 1 else 0.55
        frac *= r.uniform(0.82, 1.0) if k % 4 else 1.0
        d.rounded_rectangle([x * S, (y + k * gap) * S, (x + width * frac) * S, (y + k * gap + 5) * S], radius=2.5 * S, fill=LINE)


def sheet(width, height, paint):
    im = Image.new("RGBA", (round(width * S), round(height * S)), WHITE + (255,))
    paint(ImageDraw.Draw(im), im, width, height)
    return im


def place(base, im, center, angle):
    rot = im.rotate(angle, resample=Image.BICUBIC, expand=True)
    alpha = rot.getchannel("A")
    shadow = Image.new("RGBA", rot.size, (1, 40, 48, 0))
    shadow.putalpha(alpha.point(lambda a: a * 0.22).filter(ImageFilter.GaussianBlur(7 * S)))
    x = round(center[0] * S - rot.width / 2)
    y = round(center[1] * S - rot.height / 2)
    base.alpha_composite(shadow, (x + round(3 * S), y + round(6 * S))) if x >= 0 else None
    base.alpha_composite(rot, (x, y))


def folder_paint(d, im, wdt, hgt):
    d.rectangle([0, 0, im.width, im.height], fill=PETROL)
    d.rectangle([0, 0, im.width, 34 * S], fill=PETROL_DEEP)


folder = Image.new("RGBA", (round(560 * S), round(420 * S)), (0, 0, 0, 0))
fd = ImageDraw.Draw(folder)
fd.rounded_rectangle([0, 0, 190 * S, 60 * S], radius=10 * S, fill=PETROL_DEEP)
fd.rounded_rectangle([0, 34 * S, 560 * S, 420 * S], radius=10 * S, fill=PETROL_DEEP)
fd.rounded_rectangle([0, 52 * S, 560 * S, 420 * S], radius=10 * S, fill=PETROL)


def minutes(d, im, wdt, hgt):
    d.rounded_rectangle([28 * S, 34 * S, 190 * S, 46 * S], radius=6 * S, fill=INK)
    text_lines(d, 28, 66, wdt - 56, 3, seed=1)
    for block, top in enumerate((128, 240, 352)):
        d.ellipse([28 * S, top * S, 40 * S, (top + 12) * S], fill=PETROL)
        text_lines(d, 52, top + 3, wdt - 80, 5 if block < 2 else 4, seed=2 + block)


def invitation(d, im, wdt, hgt):
    d.rectangle([0, 0, im.width, 120 * S], fill=PETROL)
    # Postflagget: et kvadrat delt på skrå.
    x0, y0, side = 28, 34, 52
    d.rectangle([x0 * S, y0 * S, (x0 + side) * S, (y0 + side) * S], fill=WHITE)
    d.polygon([((x0 + side) * S, y0 * S), ((x0 + side) * S, (y0 + side) * S), (x0 * S, (y0 + side) * S)], fill=(170, 222, 232))
    d.rounded_rectangle([96 * S, 46 * S, 230 * S, 58 * S], radius=6 * S, fill=WHITE)
    d.rounded_rectangle([96 * S, 68 * S, 180 * S, 76 * S], radius=4 * S, fill=(170, 222, 232))
    text_lines(d, 26, 148, wdt - 52, 4, seed=7)
    # Et lite kartutsnitt med arenaen.
    crop = finished.crop((1150 * S, 330 * S, 1450 * S, 530 * S)).resize((round((wdt - 52) * S), round(120 * S)), Image.LANCZOS)
    im.paste(crop, (round(26 * S), round(236 * S)))
    text_lines(d, 26, 376, wdt - 52, 3, seed=8)


def course_print(d, im, wdt, hgt):
    m = 16
    crop = course.crop((880 * S, 80 * S, 1460 * S, 560 * S)).resize((round((wdt - 2 * m) * S), round((hgt - 2 * m) * S)), Image.LANCZOS)
    im.paste(crop, (round(m * S), round(m * S)))


place(archive, folder, (1250, 420), 3)
place(archive, sheet(310, 438, course_print), (1400, 318), 7)
place(archive, sheet(300, 424, minutes), (1000, 360), -6)
place(archive, sheet(300, 424, invitation), (1205, 300), -1.5)
drive = archive.convert("RGB")


def save(image, out):
    image = image.resize((W, H), Image.LANCZOS)
    image.save(out, quality=88, optimize=True, progressive=True) if out.suffix == ".jpg" else image.save(out)
    print(out)


which = {"loype": course, "kart": wip, "arrangor": organiser, "arkiv": drive}
if len(sys.argv) > 2:
    save(which[sys.argv[1]], Path(sys.argv[2]))
else:
    for name, image in which.items():
        save(image, ROOT / f"brand/bilder/{name}.jpg")
