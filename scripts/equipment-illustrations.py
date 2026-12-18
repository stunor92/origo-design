#!/usr/bin/env python3
"""
Tegner illustrasjonene av utstyret — eScan2, skriveren, ETS mini og maskinene de kobles til — fra én kilde.

Samme tegning blir to filer:
  - SVG med forklarende tekst til OriGos hjelpesider: brand/illustrasjoner/utstyr/<navn>.svg
    OriGo henter dem fra versjonen den bruker, med scripts/origo-design-help-images.py der.
  - vektortegning uten tekst til appene, en for lyst og en for mørkt tema:
    design/composeResources/drawable/equipment_<navn>.xml og equipment_<navn>_dark.xml
    `EquipmentIllustration` velger den som passer temaet. Teksten i appen er Compose-strenger, så den kan
    oversettes.

Fargene er designsystemets (Color.kt og Theme.kt), lyst og mørkt tema.
Endrer du utstyret, endrer du tegningene her og kjører skriptet igjen:

    python3 scripts/equipment-illustrations.py

Skriptet bruker bare standardbiblioteket.
"""
from __future__ import annotations

import math
import os
import sys
from dataclasses import dataclass, field

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
HELP_DIR = os.path.join(ROOT, "brand/illustrasjoner/utstyr")
DRAWABLE_DIR = os.path.join(ROOT, "design/composeResources/drawable")

# Appens farger. Venstre lyst tema, høyre mørkt.
PALETTE = {
    "bg": ("#F6E5D9", "#231B13"),  # surfaceContainerHigh
    "card": ("#FFFFFF", "#2E251C"),
    "ink": ("#3A2A1E", "#F1DDCE"),
    "muted": ("#8C7B6E", "#A89383"),
    "bumper": ("#D81B1E", "#D81B1E"),  # red
    "bumper_dark": ("#A21511", "#8E120F"),  # darkErrorRed
    "face": ("#F2C94C", "#E3B93C"),  # lightAlertYellow
    "lcd": ("#4C5541", "#3C4434"),
    "lcd_text": ("#D3DFB0", "#C3CFA0"),
    "key": ("#FFF7DC", "#FFF0C6"),
    "key_ink": ("#5A4632", "#5A4632"),
    "led": ("#DDE7EF", "#C9D5DE"),
    "orange": ("#FF812B", "#FF812B"),  # lightOrange
    "orange_dark": ("#B85614", "#FF9A55"),  # darkOrange
    "green": ("#45A24E", "#5CC266"),  # successGreen
    "device": ("#3B3A40", "#5B5A62"),
    "device_light": ("#C9C3BE", "#7A7680"),
    "screen": ("#FBEDE4", "#FBEDE4"),  # surfaceContainer (appen i lyst tema på skjermen)
    "white": ("#FFFFFF", "#FFFFFF"),
    "bar": ("#E7D3C4", "#E7D3C4"),
    "cable": ("#5B4A3E", "#CDB8A6"),
    "plug": ("#2A2522", "#9C948E"),
    "printer": ("#4A4950", "#6B6A73"),
    "printer_top": ("#605F68", "#83828B"),
    "paper": ("#FFFFFF", "#FFFFFF"),
    "paper_line": ("#B9AFA8", "#B9AFA8"),
    "port": ("#1E1C1B", "#1E1C1B"),
    "port_inner": ("#77706B", "#77706B"),
    "ets_case": ("#E6B323", "#D9A71C"),
    "ets_panel": ("#F5CF45", "#EBC33C"),
    "ets_lcd": ("#C2E2CD", "#B2D4BE"),
    "ets_lcd_text": ("#24402F", "#24402F"),
    "led_off": ("#6E6A60", "#6E6A60"),
}

FONT = "system-ui, -apple-system, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif"
MONO = "'DejaVu Sans Mono', Menlo, Consolas, monospace"


def f(v: float) -> str:
    s = f"{v:.2f}".rstrip("0").rstrip(".")
    return "0" if s == "-0" else s


# ---------------------------------------------------------------------------------------------
# Figurer. Alt blir en sti, så det samme kan skrives både som SVG og som Android-vektortegning.
# ---------------------------------------------------------------------------------------------


def rrect(x, y, w, h, r) -> str:
    r = min(r, w / 2, h / 2)
    if r <= 0:
        return f"M{f(x)},{f(y)}H{f(x + w)}V{f(y + h)}H{f(x)}Z"
    return (
        f"M{f(x + r)},{f(y)}H{f(x + w - r)}A{f(r)},{f(r)} 0 0 1 {f(x + w)},{f(y + r)}"
        f"V{f(y + h - r)}A{f(r)},{f(r)} 0 0 1 {f(x + w - r)},{f(y + h)}"
        f"H{f(x + r)}A{f(r)},{f(r)} 0 0 1 {f(x)},{f(y + h - r)}"
        f"V{f(y + r)}A{f(r)},{f(r)} 0 0 1 {f(x + r)},{f(y)}Z"
    )


def circle(cx, cy, r) -> str:
    return (
        f"M{f(cx - r)},{f(cy)}A{f(r)},{f(r)} 0 1 1 {f(cx + r)},{f(cy)}"
        f"A{f(r)},{f(r)} 0 1 1 {f(cx - r)},{f(cy)}Z"
    )


def arc(cx, cy, r, start_deg, end_deg) -> str:
    a0, a1 = math.radians(start_deg), math.radians(end_deg)
    x0, y0 = cx + r * math.cos(a0), cy + r * math.sin(a0)
    x1, y1 = cx + r * math.cos(a1), cy + r * math.sin(a1)
    large = 1 if abs(end_deg - start_deg) > 180 else 0
    sweep = 1 if end_deg > start_deg else 0
    return f"M{f(x0)},{f(y0)}A{f(r)},{f(r)} 0 {large} {sweep} {f(x1)},{f(y1)}"


@dataclass
class Shape:
    d: str
    fill: str | None = None
    stroke: str | None = None
    width: float = 0.0
    # Bare i appens tegning: streker som står for tekst SVG-en skriver ut.
    vector_only: bool = False


@dataclass
class Label:
    x: float
    y: float
    text: str
    anchor: str = "middle"
    size: float = 13
    weight: int = 500
    color: str = "ink"
    mono: bool = False


@dataclass
class Group:
    tx: float = 0
    ty: float = 0
    s: float = 1
    items: list = field(default_factory=list)

    def add(self, d, fill=None, stroke=None, width=0.0, vector_only=False):
        self.items.append(Shape(d, fill, stroke, width, vector_only))
        return self

    def group(self, tx=0, ty=0, s=1) -> "Group":
        g = Group(tx, ty, s)
        self.items.append(g)
        return g

    def label(self, *args, **kwargs):
        self.items.append(Label(*args, **kwargs))
        return self


@dataclass
class Art:
    name: str
    width: int
    height: int
    root: Group
    help_only: bool = False
    app_only: bool = False


# ---------------------------------------------------------------------------------------------
# Utstyret
# ---------------------------------------------------------------------------------------------


def ring(g: Group, x, y, w, h, r, pad=3.0):
    g.add(rrect(x - pad, y - pad, w + 2 * pad, h + 2 * pad, r + pad), stroke="orange", width=2.6)


def escan_front(g: Group, highlight: str | None = None):
    """eScan2 forfra, 90 × 150: rød gummi, gul front, skjerm og tastatur. Portene er i toppen."""
    g.add(rrect(0, 0, 90, 150, 18), fill="bumper")
    g.add(rrect(7, 8, 76, 134, 12), fill="face")
    g.add(rrect(13, 15, 10, 8, 2), fill="led")
    g.add(rrect(28, 14, 47, 31, 3), fill="lcd")
    for i, w in enumerate((30, 38, 22)):
        g.add(rrect(32, 19 + i * 8, w, 3.4, 1.4), fill="lcd_text")
    keys = {"clear": (14, 51, 20, 14), "scan": (50, 50, 26, 16)}
    for name, (x, y, w, h) in keys.items():
        g.add(rrect(x, y, w, h, 4), fill="key", stroke="key_ink", width=1)
    digits = (("7", "8", "9"), ("4", "5", "6"), ("1", "2", "3"), ("", "0", ""))
    for row in range(4):
        for col in range(3):
            x, y = 14 + col * 22, 72 + row * 16
            g.add(rrect(x, y, 18, 11, 3.5), fill="key", stroke="key_ink", width=1)
            keys[f"k{row}{col}"] = (x, y, 18, 11)
            if digits[row][col]:
                g.label(x + 5.5, y + 8.4, digits[row][col], size=7.5, weight=700, color="key_ink")
    # Pilene på 8, 4, 6 og 2 (til høyre for tallet), låsen på 7 og haken på Enter. Tallene og
    # navnene på tastene er tekst, så de står bare i hjelpesidas SVG.
    arrow = "orange_dark"
    g.add("M50,74.5L50,80M48,76.5L50,74.5L52,76.5", stroke=arrow, width=1.3)  # 8 (opp)
    g.add("M50,106.5L50,112M48,110L50,112L52,110", stroke=arrow, width=1.3)  # 2 (ned)
    g.add("M24,93.5H29.5M26,91.5L24,93.5L26,95.5", stroke=arrow, width=1.3)  # 4 (venstre)
    g.add("M66,93.5H71.5M69.5,91.5L71.5,93.5L69.5,95.5", stroke=arrow, width=1.3)  # 6 (høyre)
    g.add(rrect(24, 76.5, 5.5, 4, 1), fill="key_ink")  # 7 (lås)
    g.add("M25,76.5V75A1.75,1.75 0 0 1 28.5,75V76.5", stroke="key_ink", width=0.9)
    g.add("M63.5,125.5L65.5,127.5L69.5,123", stroke="key_ink", width=1.3)  # Enter
    g.label(23, 127.8, "Menu", size=6.2, weight=700, color="key_ink")
    g.label(24, 60.6, "Clear", size=6.6, weight=700, color="key_ink")
    g.label(63, 61, "Scan", size=8, weight=700, color="key_ink")
    keys["enter"] = keys["k32"]
    keys["menu"] = keys["k30"]
    keys["seven"] = keys["k00"]
    if highlight:
        for name in highlight.split(","):
            x, y, w, h = keys[name]
            ring(g, x, y, w, h, 4)
    return keys


def escan_end(g: Group, highlight: str | None = None):
    """Toppen av eScan2, 150 × 60: serieport (RJ11), USB og strekkodeslissen."""
    g.add(rrect(0, 0, 150, 60, 14), fill="bumper")
    g.add(rrect(8, 8, 134, 44, 8), fill="bumper_dark")
    # RJ11
    g.add(rrect(20, 16, 26, 26, 3), fill="port")
    g.add(rrect(27, 34, 12, 6, 1), fill="port_inner")
    for i in range(6):
        g.add(rrect(25 + i * 3, 19, 1.4, 6, 0.5), fill="port_inner")
    # USB-B
    g.add("M62,22L67,17H81L86,22V41H62Z", fill="port")
    g.add(rrect(67, 26, 14, 9, 1.5), fill="port_inner")
    # Strekkode og QR
    g.add(rrect(100, 25, 36, 10, 3), fill="port")
    g.add(circle(118, 30, 9), fill="port")
    spots = {"rj11": (20, 16, 26, 26), "usb": (62, 17, 24, 24), "slot": (100, 21, 36, 18)}
    if highlight:
        for name in highlight.split(","):
            x, y, w, h = spots[name]
            ring(g, x, y, w, h, 4)
    return spots


def app_screen(g: Group, x, y, w, h, dots=True):
    """Arrangørappen på en skjerm: oransje topp og to kort med grønn prikk."""
    g.add(rrect(x, y, w, h, 3), fill="screen")
    g.add(f"M{f(x)},{f(y + 3)}A3,3 0 0 1 {f(x + 3)},{f(y)}H{f(x + w - 3)}A3,3 0 0 1 {f(x + w)},{f(y + 3)}"
          f"V{f(y + 10)}H{f(x)}Z", fill="orange_dark")
    cw = w - 10
    for i, ch in enumerate((h * 0.26, h * 0.26)):
        cy = y + 14 + i * (ch + 4)
        g.add(rrect(x + 5, cy, cw, ch, 2.5), fill="white")
        if dots:
            g.add(circle(x + 11, cy + ch / 2, 2.4), fill="green")
        g.add(rrect(x + 17, cy + ch / 2 - 1.6, cw * 0.5, 3.2, 1.6), fill="bar")


def laptop(g: Group):
    """Bærbar PC, 120 × 80."""
    g.add(rrect(12, 0, 96, 66, 6), fill="device")
    app_screen(g, 17, 5, 86, 56)
    g.add("M0,68H120L113,79H7Z", fill="device_light")
    g.add(rrect(50, 69.5, 20, 2.5, 1.2), fill="device")


def tablet(g: Group):
    """Android-nettbrett liggende, 112 × 76. USB-porten er på venstre kortside."""
    g.add(rrect(0, 0, 112, 76, 10), fill="device")
    app_screen(g, 7, 7, 98, 62)
    g.add(rrect(-1.5, 33, 3, 10, 1), fill="plug")


def phone(g: Group):
    """Telefon stående, 56 × 100: iPhone med arrangørappen."""
    g.add(rrect(0, 0, 56, 100, 10), fill="device")
    app_screen(g, 5, 9, 46, 82)


def printer(g: Group, slip=True):
    """Kvitteringsskriver, 70 × 56, med lapp ut av toppen."""
    if slip:
        g.add("M22,14V-14L25,-17L28,-14L31,-17L34,-14L37,-17L40,-14L43,-17L46,-14L48,-16V14Z", fill="paper",
              stroke="paper_line", width=0.8)
        for i, w in enumerate((18, 14, 20, 12)):
            g.add(rrect(26, -9 + i * 5, w, 1.8, 0.9), fill="paper_line")
    g.add(rrect(0, 10, 70, 46, 10), fill="printer")
    g.add(rrect(5, 14, 60, 11, 4), fill="printer_top")
    g.add(rrect(18, 12.5, 34, 2.5, 1.2), fill="port")
    g.add(circle(57, 44, 3.4), fill="orange")
    g.add(circle(47, 44, 2), fill="green")


def epson_printer(g: Group, slip=True):
    """Epson TM-P20II stående, 52 × 70, med lappen ut av toppen. Lokket med papirrullen er øverst, og
    av/på-tasten, «Feed» og lampene står foran."""
    if slip:
        g.add("M11,12V-16L14,-19L17,-16L20,-19L23,-16L26,-19L29,-16L32,-19L35,-16L38,-19L41,-16V12Z", fill="paper",
              stroke="paper_line", width=0.8)
        for i, w in enumerate((20, 15, 22, 13)):
            g.add(rrect(15, -11 + i * 5, w, 1.8, 0.9), fill="paper_line")
    g.add(rrect(0, 8, 52, 62, 9), fill="printer")
    g.add(rrect(4, 11, 44, 24, 6), fill="printer_top")
    g.add(rrect(8, 9.5, 36, 3, 1.4), fill="port")
    g.add(rrect(18, 31, 16, 3, 1.4), fill="device_light")
    g.add(circle(14, 49, 4.2), fill="orange")
    g.add(rrect(27, 45, 15, 8, 3), fill="printer_top")
    g.add(circle(11, 61, 1.8), fill="green")
    g.add(circle(17, 61, 1.8), fill="led_off")
    g.add(circle(23, 61, 1.8), fill="led_off")


def bluetooth(g: Group, cx, cy, r=9):
    g.add(circle(cx, cy, r), fill="orange")
    k = r / 9
    pts = [(-3.2, -3.6), (3.2, 2.4), (0, 5.4), (0, -5.4), (3.2, -2.4), (-3.2, 3.6)]
    d = "M" + "L".join(f"{f(cx + px * k)},{f(cy + py * k)}" for px, py in pts)
    g.add(d, stroke="white", width=1.6 * k)


def waves(g: Group, cx, cy, side: int):
    """Radiobølger ut fra (cx, cy); side 1 = mot høyre, -1 = mot venstre."""
    base = 0 if side > 0 else 180
    for r in (6, 11, 16):
        g.add(arc(cx, cy, r, base - 38, base + 38), stroke="orange", width=2.2)


def cable(g: Group, d: str):
    g.add(d, stroke="cable", width=3.2)


def plug(g: Group, x, y, w=8, h=12):
    g.add(rrect(x - w / 2, y - h / 2, w, h, 2), fill="plug")


def battery(g: Group, x, y):
    g.add(rrect(x, y, 30, 16, 3), stroke="ink", width=1.8)
    g.add(rrect(x + 30.5, y + 5, 3, 6, 1), fill="ink")
    for i in range(4):
        g.add(rrect(x + 3.5 + i * 6.5, y + 3.5, 4.5, 9, 1), fill="green")


# ---------------------------------------------------------------------------------------------
# Bildene
# ---------------------------------------------------------------------------------------------


def scene_bg(g: Group, w, h):
    g.add(rrect(0, 0, w, h, 16), fill="bg")


def art_escan_power() -> Art:
    g = Group()
    scene_bg(g, 320, 170)
    e = g.group(105, 10, 1)
    escan_front(e, highlight="clear")
    battery(g, 238, 62)
    g.label(98, 64, "«Clear/ON»", anchor="end", weight=600)
    g.label(98, 82, "slår på", anchor="end", color="muted")
    g.label(255, 100, "16 timer", weight=600)
    g.label(255, 118, "lades på 5 t", color="muted")
    return Art("escan-pa", 320, 170, g)


def art_escan_ports() -> Art:
    g = Group()
    scene_bg(g, 320, 150)
    e = g.group(85, 32, 1)
    escan_end(e, highlight="usb")
    g.label(118, 118, "Serieport", weight=600)
    g.label(118, 134, "seriell skriver", color="muted")
    g.label(159, 22, "USB: PC, telefon og lading", weight=600, color="orange_dark")
    g.label(205, 118, "Strekkode", weight=600)
    g.label(205, 134, "og QR", color="muted")
    g.add("M118,105V80", stroke="muted", width=1)
    g.add("M205,105V80", stroke="muted", width=1)
    return Art("escan-porter", 320, 150, g, help_only=True)


def art_connect_computer(with_printer=True, name="pc") -> Art:
    w = 400 if with_printer else 320
    g = Group()
    scene_bg(g, w, 180)
    e = g.group(22, 20, 0.92)
    escan_front(e)
    lap = g.group(150 if with_printer else 180, 62, 1.05)
    laptop(lap)
    usb_x = 22 + 45 * 0.92
    lap_x = (150 if with_printer else 180) + 2
    cable(g, f"M{f(usb_x)},20C{f(usb_x)},2 {f(lap_x - 40)},6 {f(lap_x - 18)},40S{f(lap_x - 8)},120 {f(lap_x)},126")
    plug(g, usb_x, 22, 10, 8)
    plug(g, lap_x, 126, 6, 9)
    if with_printer:
        p = g.group(300, 92, 1.1)
        printer(p)
        px = 300 + 35 * 1.1
        lr = 150 + 118 * 1.05
        cable(g, f"M{f(px)},{f(92 + 56 * 1.1)}C{f(px)},170 {f(lr + 4)},168 {f(lr)},126")
        plug(g, lr, 126, 6, 9)
        g.label(px, 26, "Skriver", weight=600)
        g.label(px, 42, "USB-kabel", color="muted")
    g.label(64, 168, "eScan2", weight=600)
    g.label(lap_x + 50, 30, "USB-kabel", color="muted")
    return Art(name, w, 180, g)


def art_connect_android(with_printer=True, name="android") -> Art:
    w = 400 if with_printer else 320
    g = Group()
    scene_bg(g, w, 180)
    e = g.group(22, 20, 0.92)
    escan_front(e)
    tx, ty = (156, 70) if with_printer else (186, 70)
    t = g.group(tx, ty, 1)
    tablet(t)
    usb_x = 22 + 45 * 0.92
    # Kabelen fra toppen av eScan (USB-B) rett i ladeporten (USB-C) på nettbrettets kortside, uten adapter.
    ax, ay = tx - 6, ty + 38
    cable(g, f"M{f(usb_x)},20C{f(usb_x)},-2 {f(ax - 30)},0 {f(ax - 22)},50S{f(ax - 14)},{f(ay)} {f(ax)},{f(ay)}")
    plug(g, usb_x, 22, 10, 8)
    plug(g, ax, ay, 9, 6)
    if with_printer:
        p = g.group(312, 92, 1.05)
        printer(p)
        waves(g, 306, 121, -1)
        g.label(349, 30, "Skriver", weight=600)
        g.label(349, 46, "Bluetooth", color="muted")
    g.label(64, 168, "eScan2", weight=600)
    g.label(ax + 50, 166, "USB-C rett i ladeporten", color="muted")
    return Art(name, w, 180, g)


def art_printer_usb() -> Art:
    g = Group()
    scene_bg(g, 320, 150)
    p = g.group(34, 50, 1.2)
    printer(p)
    lap = g.group(180, 40, 1.05)
    laptop(lap)
    px = 34 + 35 * 1.2
    cable(g, f"M{f(px)},{f(50 + 56 * 1.2)}C{f(px)},150 {f(170)},146 {f(182)},106")
    plug(g, 182, 106, 6, 9)
    return Art("skriver-usb", 320, 150, g, app_only=True)


def art_printer_bluetooth() -> Art:
    g = Group()
    scene_bg(g, 320, 150)
    p = g.group(34, 50, 1.2)
    printer(p)
    waves(g, 132, 92, 1)
    bluetooth(g, 160, 92)
    t = g.group(190, 38, 1)
    tablet(t)
    return Art("skriver-bluetooth", 320, 150, g, app_only=True)


def art_printer_epson() -> Art:
    """Epson-skriveren over Bluetooth til en iPhone, slik iPhone og iPad skriver ut."""
    g = Group()
    scene_bg(g, 320, 150)
    p = g.group(62, 34, 1.4)
    epson_printer(p)
    waves(g, 150, 84, 1)
    bluetooth(g, 178, 84)
    waves(g, 206, 84, -1)
    t = g.group(220, 25, 1)
    phone(t)
    return Art("skriver-epson", 320, 150, g, app_only=True)


def art_escan_printer() -> Art:
    g = Group()
    scene_bg(g, 320, 170)
    e = g.group(40, 10, 1)
    escan_front(e)
    waves(g, 140, 85, 1)
    bluetooth(g, 168, 85)
    waves(g, 196, 85, -1)
    p = g.group(206, 74, 1.25)
    printer(p)
    g.label(250, 24, "EPR3", weight=600)
    g.label(250, 40, "eScan sin lapp", color="muted")
    return Art("escan-skriver", 320, 170, g)


def art_escan_codes() -> Art:
    """To eScan, hver med sin kode: med samme kode får de hverandres avlesninger."""
    g = Group()
    scene_bg(g, 320, 180)
    for x, tag in ((44, "orange"), (190, "green")):
        e = g.group(x, 8, 0.95)
        escan_front(e)
        # Et merke i hver sin farge ved skjermen, så de to skilles også uten tekst.
        g.add(circle(x + 80, 20, 7), fill=tag)
    # «Ikke lik»: to streker med en skråstrek over, mellom de to.
    g.add("M146,84H174M146,96H174", stroke="orange_dark", width=3)
    g.add("M166,74L154,106", stroke="orange_dark", width=3)
    g.label(87, 170, "Kode A (250)", weight=600)
    g.label(233, 170, "Kode B (251)", weight=600)
    return Art("escan-koder", 320, 180, g)


def art_escan_keys() -> Art:
    """eScan2 forfra med tastene som trengs. Bare til hjelpesida — teksten er det viktige."""
    g = Group()
    W, H, X, Y, S = 460, 236, 170, 17, 1.35
    scene_bg(g, W, H)
    e = g.group(X, Y, S)
    k = escan_front(e, highlight="clear,scan,seven,k11,menu,enter")

    def callout(name, side, line1, line2, y):
        x, ky, w, h = k[name]
        ky = Y + (ky + h / 2) * S
        if side < 0:
            edge = X + (x - 4) * S
            g.add(f"M{f(edge)},{f(ky)}H{f(X - 8)}L{f(X - 20)},{f(y)}H{f(X - 26)}", stroke="muted", width=1)
            g.label(X - 30, y + 4, line1, anchor="end", weight=600)
            g.label(X - 30, y + 20, line2, anchor="end", color="muted", size=12)
        else:
            edge = X + (x + w + 4) * S
            right = X + 90 * S
            g.add(f"M{f(edge)},{f(ky)}H{f(right + 8)}L{f(right + 20)},{f(y)}H{f(right + 26)}", stroke="muted", width=1)
            g.label(right + 30, y + 4, line1, anchor="start", weight=600)
            g.label(right + 30, y + 20, line2, anchor="start", color="muted", size=12)

    callout("clear", -1, "Clear/ON", "på og av · tilbake", 66)
    callout("seven", -1, "Hold 7 i 2 s", "låser opp tastene", 124)
    callout("menu", -1, "Menu", "inn i menyen", 186)
    callout("scan", 1, "Scan", "emiTag og strekkode", 64)
    callout("k11", 1, "2 4 6 8", "piltaster i menyen", 124)
    callout("enter", 1, "Enter ✓", "velger", 186)
    return Art("escan-taster", W, H, g, help_only=True)


def lcd(g: Group, x, y, lines, highlight_line=None, w=150, h=78):
    g.add(rrect(x, y, w, h, 8), fill="bumper")
    g.add(rrect(x + 5, y + 5, w - 10, h - 10, 5), fill="lcd")
    for i, text in enumerate(lines):
        ly = y + 20 + i * 15
        if highlight_line == i:
            g.add(rrect(x + 9, ly - 11, w - 18, 14, 2), fill="lcd_text")
            g.label(x + 13, ly, text, anchor="start", size=11.5, weight=600, color="lcd", mono=True)
        else:
            g.label(x + 13, ly, text, anchor="start", size=11.5, weight=500, color="lcd_text", mono=True)


def key_chip(g: Group, cx, cy, text):
    w = 12 + 7.2 * len(text)
    g.add(rrect(cx - w / 2, cy - 11, w, 22, 6), fill="key", stroke="key_ink", width=1)
    g.label(cx, cy + 4.5, text, size=12, weight=600, color="key_ink")


def arrow_right(g: Group, x0, x1, y):
    g.add(f"M{f(x0)},{f(y)}H{f(x1)}M{f(x1 - 5)},{f(y - 4)}L{f(x1)},{f(y)}L{f(x1 - 5)},{f(y + 4)}", stroke="orange_dark", width=1.8)


def grid_cell(i, xs, ys):
    """Rute i for en menyvei i to kolonner, så tegningen kan leses på en telefon."""
    return xs[i % 2], ys[i // 2]


def escan_receipt_screen(g: Group, x, y):
    """Driftsbildet i eScan: klokka, kvitteringssymbolet (skriveren er på) og batteriet øverst."""
    g.add(rrect(x, y, 150, 78, 8), fill="bumper")
    g.add(rrect(x + 5, y + 5, 140, 68, 5), fill="lcd")
    g.label(x + 13, y + 20, "12:34:56", anchor="start", size=11.5, color="lcd_text", mono=True)
    # Kvitteringssymbolet: en lapp med tekstlinjer og takket nederkant.
    ix, iy = x + 95, y + 9
    g.add(f"M{f(ix)},{f(iy)}H{f(ix + 11)}V{f(iy + 13)}L{f(ix + 9.2)},{f(iy + 11.5)}L{f(ix + 7.3)},{f(iy + 13)}"
          f"L{f(ix + 5.5)},{f(iy + 11.5)}L{f(ix + 3.7)},{f(iy + 13)}L{f(ix + 1.8)},{f(iy + 11.5)}L{f(ix)},{f(iy + 13)}Z",
          fill="lcd_text")
    for i, lw in enumerate((7, 5, 7)):
        g.add(rrect(ix + 2, iy + 2.5 + i * 3, lw, 1.3, 0.5), fill="lcd")
    bx = x + 115
    g.add(rrect(bx, iy + 1, 20, 10, 2), stroke="lcd_text", width=1.2)
    g.add(rrect(bx + 2.5, iy + 3.5, 13, 5, 1), fill="lcd_text")
    g.add(rrect(bx + 20.5, iy + 4, 2, 4, 0.5), fill="lcd_text")
    g.label(x + 13, y + 38, "Brikke: 503806", anchor="start", size=11.5, color="lcd_text", mono=True)
    ring(g, ix, iy, 11, 13, 2, pad=3)


def art_escan_printer_menu() -> Art:
    """Menyveien i eScan til den trådløse skriveren: Menu → Innstillinger → Skriver → Les/Scan."""
    g = Group()
    W, H = 372, 468
    scene_bg(g, W, H)
    xs, ys = (16, 206), (34, 178, 322)
    titles = ["1  Åpne innstillingene", "2  Velg «Skriver»", "3  Velg «Trådløs»",
              "4  Velg «Les/Scan»", "5  Velg skriveren", "6  Kvitteringen øverst"]
    screens = [
        (["2 Kode", "3 Deltakere", "4 Informasjon", "5 Innstillinger"], 3),
        (["5.1 Still klokke", "5.2 ACK", "5.3 Skriver", "5.4 Lagre alt"], 2),
        (["Skriver:", "  Av", "  Seriell", "> Trådløs"], 3),
        (["Skriver", "Les/Scan", "Navn", ""], 1),
        (["Søker ...", "> EPR3-1234", "", ""], 1),
    ]
    for i, title in enumerate(titles):
        x, y = grid_cell(i, xs, ys)
        g.label(x, y - 10, title, anchor="start", weight=600)
        if i < len(screens):
            lines, hl = screens[i]
            lcd(g, x, y, lines, highlight_line=hl)
        else:
            escan_receipt_screen(g, x, y)
        if i % 2 == 0:
            arrow_right(g, x + 155, xs[1] - 5, y + 39)
    x, y = grid_cell(0, xs, ys)
    key_chip(g, x + 40, y + 96, "Menu")
    key_chip(g, x + 106, y + 96, "2 ↓")
    for i in (1, 2):
        x, y = grid_cell(i, xs, ys)
        key_chip(g, x + 75, y + 96, "Enter ✓")
    x, y = grid_cell(3, xs, ys)
    g.label(x + 75, y + 100, "Slå på skriveren først", size=12, color="muted")
    g.label(W / 2, H - 28, "Piltastene 2 og 8 blar, «Enter» velger,", size=12, color="muted")
    g.label(W / 2, H - 11, "«Menu» går ett steg tilbake.", size=12, color="muted")
    return Art("escan-skriver-meny", W, H, g, help_only=True)


def art_escan_ble() -> Art:
    """eScan over Bluetooth til telefonen, uten kabel."""
    g = Group()
    scene_bg(g, 320, 170)
    e = g.group(40, 10, 1)
    escan_front(e)
    waves(g, 140, 85, 1)
    bluetooth(g, 168, 85)
    waves(g, 196, 85, -1)
    p = g.group(222, 35, 1)
    phone(p)
    return Art("escan-ble", 320, 170, g)


def art_escan_ble_menu() -> Art:
    """Menyveien i eScan til Bluetooth: Menu → Innstillinger → BLE → På."""
    g = Group()
    W, H = 372, 324
    scene_bg(g, W, H)
    xs, ys = (16, 206), (34, 178)
    titles = ["1  Åpne innstillingene", "2  Velg «BLE»", "3  Trykk «På»"]
    screens = [
        (["2 Kode", "3 Deltakere", "4 Informasjon", "5 Innstillinger"], 3),
        (["5.3 Skriver", "5.4 Lagre alt", "…", "5.9 BLE"], 3),
        (["BLE:", "  Av", "> På", ""], 2),
    ]
    for i, title in enumerate(titles):
        x, y = grid_cell(i, xs, ys)
        g.label(x, y - 10, title, anchor="start", weight=600)
        lines, hl = screens[i]
        lcd(g, x, y, lines, highlight_line=hl)
        if i % 2 == 0 and i + 1 < len(titles):
            arrow_right(g, x + 155, xs[1] - 5, y + 39)
    x, y = grid_cell(0, xs, ys)
    key_chip(g, x + 40, y + 96, "Menu")
    key_chip(g, x + 106, y + 96, "2 ↓")
    for i in (1, 2):
        x, y = grid_cell(i, xs, ys)
        key_chip(g, x + 75, y + 96, "Enter ✓")
    x, y = grid_cell(3, xs, ys)
    bluetooth(g, x + 75, y + 22, r=14)
    g.label(x + 75, y + 60, "Mister appen leseren:", size=12, color="muted")
    g.label(x + 75, y + 76, "trykk «På» igjen,", size=12, color="muted")
    g.label(x + 75, y + 92, "også om det er huket av.", size=12, color="muted")
    return Art("escan-ble-meny", W, H, g, help_only=True)


# ---------------------------------------------------------------------------------------------
# ETS mini — livestasjonen (mellomtid). Samme menyer som ETS2.
# ---------------------------------------------------------------------------------------------


def ets_lcd_lines(g: Group, x, y, w, h, lines, size=7.0):
    """Tekst i ETS-skjermen: som tekst i SVG-en, som streker i appens tegning."""
    for i, text in enumerate(lines):
        if not text:
            continue
        ly = y + 9 + i * (size + 4)
        left, _, right = text.partition("|")
        g.label(x + 4, ly, left, anchor="start", size=size, weight=600, color="ets_lcd_text", mono=True)
        if right:
            g.label(x + w - 4, ly, right, anchor="end", size=size, weight=600, color="ets_lcd_text", mono=True)


def ets_front(g: Group, lines=("C=70  M=0  4G", "", "11:31:13"), highlight: str | None = None, bars=True):
    """ETS mini forfra, 240 × 112: skjerm med tre taster på hver side, tastatur og tre lamper."""
    g.add(rrect(0, 0, 240, 112, 14), fill="ets_case")
    g.add(rrect(6, 6, 228, 100, 10), fill="ets_panel")
    keys = {}
    # Skjermen med rød ramme
    g.add(rrect(38, 14, 78, 56, 5), fill="bumper")
    g.add(rrect(42, 18, 70, 48, 3), fill="ets_lcd")
    keys["display"] = (38, 14, 78, 56)
    if bars:
        for i, text in enumerate(lines):
            if text:
                g.add(rrect(46, 22 + i * 11, min(62, 3.4 * len(text.replace("|", " "))), 3.4, 1.4), fill="ets_lcd_text",
                      vector_only=True)
    ets_lcd_lines(g, 42, 18, 70, 48, lines)
    # Menytastene ved skjermen
    for side, x in (("l", 16), ("r", 122)):
        for row in range(3):
            y = 18 + row * 17
            g.add(rrect(x, y, 14, 12, 3), fill="key", stroke="key_ink", width=1)
            keys[f"sk_{side}{row}"] = (x, y, 14, 12)
    # Tastaturet: 5 × 3
    names = (("MENU", "7", "8", "9", "ON"), ("Clear", "4", "5", "6", ","), ("0", "1", "2", "3", "OK"))
    for row in range(3):
        for col in range(5):
            x, y = 144 + col * 17.5, 16 + row * 18
            g.add(rrect(x, y, 15, 14, 3), fill="key", stroke="key_ink", width=1)
            name = names[row][col]
            keys[f"k{row}{col}"] = (x, y, 15, 14)
            if name == "OK":
                g.add(f"M{f(x + 4)},{f(y + 7.5)}L{f(x + 6.5)},{f(y + 10)}L{f(x + 11)},{f(y + 4.5)}", stroke="key_ink", width=1.3)
            else:
                g.label(x + 7.5, y + 9.6, name, size=5.2 if len(name) > 2 else 7, weight=700, color="key_ink")
    keys["menu"] = keys["k00"]
    keys["onoff"] = keys["k04"]
    keys["clear"] = keys["k10"]
    keys["enter"] = keys["k24"]
    # Lampene: Battery, Charge, Loop
    for i, (name, color_name) in enumerate((("Battery", "green"), ("Charge", "led_off"), ("Loop", "green"))):
        cx = 158 + i * 30
        g.add(circle(cx, 82, 4), fill=color_name)
        g.label(cx, 96, name, size=6, weight=600, color="key_ink")
    keys["leds"] = (150, 76, 76, 24)
    if highlight:
        for name in highlight.split(","):
            x, y, w, h = keys[name]
            ring(g, x, y, w, h, 4)
    return keys


def art_ets_mini() -> Art:
    g = Group()
    scene_bg(g, 320, 170)
    e = g.group(40, 20, 1)
    ets_front(e, highlight="onoff")
    g.label(160, 158, "«On/Off» slår på", size=12, color="muted")
    return Art("ets-mini", 320, 170, g)


def art_ets_clock() -> Art:
    g = Group()
    scene_bg(g, 320, 170)
    e = g.group(40, 20, 1)
    ets_front(e, lines=("Ny klokke=", "11:31:13", ""), highlight="enter")
    g.label(160, 158, "Tast tida · «Enter» på sekundet", size=12, color="muted")
    return Art("ets-klokke", 320, 170, g)


def art_ets_code() -> Art:
    g = Group()
    scene_bg(g, 320, 170)
    e = g.group(40, 20, 1)
    ets_front(e, lines=("Ny Kode=070", "<Mellom|Start>", "<Mål 1l."), highlight="sk_l1")
    g.label(160, 158, "Postens kode, eller «Mellom» (70)", size=12, color="muted")
    return Art("ets-kode", 320, 170, g)


def art_ets_modem() -> Art:
    g = Group()
    scene_bg(g, 320, 170)
    e = g.group(40, 20, 1)
    ets_front(e, lines=("C=70  M=0  4G", "", "11:31:13"), highlight="display")
    g.label(160, 158, "«4G» i skjermen: stasjonen er på nett", size=12, color="muted")
    return Art("ets-modem", 320, 170, g)


def ets_screen(g: Group, x, y, lines, highlight_line=None, w=196, h=82):
    """Bare skjermen med de tre tastene på hver side — til menyveien på hjelpesida."""
    g.add(rrect(x, y, w, h, 8), fill="ets_panel")
    g.add(rrect(x + 22, y + 6, w - 44, h - 12, 5), fill="bumper")
    g.add(rrect(x + 26, y + 10, w - 52, h - 20, 3), fill="ets_lcd")
    for side, kx in (("l", x + 5), ("r", x + w - 17)):
        for row in range(3):
            g.add(rrect(kx, y + 12 + row * 21, 12, 14, 3), fill="key", stroke="key_ink", width=1)
    for i, text in enumerate(lines):
        if not text:
            continue
        ly = y + 23 + i * 21
        left, _, right = text.partition("|")
        if highlight_line == i:
            g.add(rrect(x + 28, ly - 10, w - 56, 13, 2), fill="ets_lcd_text")
            col = "ets_lcd"
        else:
            col = "ets_lcd_text"
        g.label(x + 30, ly, left, anchor="start", size=9.5, weight=600, color=col, mono=True)
        if right:
            g.label(x + w - 30, ly, right, anchor="end", size=9.5, weight=600, color=col, mono=True)


def ring_softkey(g: Group, x, y, side: str, row: int, w=196):
    kx = x + 5 if side == "l" else x + w - 17
    ring(g, kx, y + 12 + row * 21, 12, 14, 3, pad=2.5)


def art_ets_menu() -> Art:
    """Menyveien i ETS mini (og ETS2): still klokka, still koden, sjekk modemet."""
    g = Group()
    W, H = 448, 476
    scene_bg(g, W, H)
    xs, ys = (14, 238), (36, 182, 328)
    main = ["<Still klok|Kode>", "<Nytt løp|Innstill.>", "<Info"]
    steps = [
        ("1  «Menu» → «Still klok»", main, ("l", 0)),
        ("2  Tast tida, så «Enter»", ["Ny klokke=", "11:31:13", ""], None),
        ("3  «Menu» → «Kode»", main, ("r", 0)),
        ("4  Velg eller tast koden", ["Ny Kode= 070|Straffer.>", "<Mellom|Start>", "<Mål 1l."], ("l", 1)),
        ("5  «Nytt løp» før løpet", main, ("l", 1)),
        ("6  Sjekk koden og «4G»", ["C=70 M=0 4G", "", "11:31:13"], None),
    ]
    for i, (title, lines, key) in enumerate(steps):
        x, y = grid_cell(i, xs, ys)
        g.label(x, y - 10, title, anchor="start", weight=600)
        ets_screen(g, x, y, lines)
        if key:
            ring_softkey(g, x, y, *key)
        if i % 2 == 0:
            arrow_right(g, x + 200, xs[1] - 4, y + 41)
    x, y = grid_cell(1, xs, ys)
    key_chip(g, x + 98, y + 100, "Enter ✓")
    x, y = grid_cell(3, xs, ys)
    g.label(x + 98, y + 104, "Start 0 · Mellom 70 · Mål 90", size=12, color="muted")
    x, y = grid_cell(5, xs, ys)
    g.add(rrect(x + 27, y + 12, 120, 15, 3), stroke="orange", width=2.4)
    g.label(x + 98, y + 104, "Mangler «4G»: slå på modemet", size=12, color="muted")
    g.label(W / 2, H - 10, "Tastene ved skjermen velger det som står ved siden av.", size=12, color="muted")
    return Art("ets-meny", W, H, g, help_only=True)

ARTS = [
    art_escan_power(),
    art_escan_ports(),
    art_connect_computer(),
    art_connect_android(),
    art_printer_usb(),
    art_printer_bluetooth(),
    art_printer_epson(),
    art_escan_printer(),
    art_escan_codes(),
    art_escan_keys(),
    art_escan_printer_menu(),
    art_escan_ble(),
    art_escan_ble_menu(),
    art_ets_mini(),
    art_ets_clock(),
    art_ets_code(),
    art_ets_modem(),
    art_ets_menu(),
]


# ---------------------------------------------------------------------------------------------
# Skriving
# ---------------------------------------------------------------------------------------------


def color(token: str | None, dark: bool) -> str | None:
    if token is None:
        return None
    light_value, dark_value = PALETTE[token]
    return dark_value if dark else light_value


def esc(text: str) -> str:
    return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def to_svg(art: Art) -> str:
    out = [
        f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {art.width} {art.height}" '
        f'width="{art.width * 2}" height="{art.height * 2}" role="img">'
    ]

    def walk(g: Group, indent: str):
        for item in g.items:
            if isinstance(item, Group):
                out.append(f'{indent}<g transform="translate({f(item.tx)} {f(item.ty)}) scale({f(item.s)})">')
                walk(item, indent + "  ")
                out.append(f"{indent}</g>")
            elif isinstance(item, Shape):
                if item.vector_only:
                    continue
                attrs = [f'd="{item.d}"']
                attrs.append(f'fill="{color(item.fill, False)}"' if item.fill else 'fill="none"')
                if item.stroke:
                    attrs.append(
                        f'stroke="{color(item.stroke, False)}" stroke-width="{f(item.width)}" '
                        'stroke-linecap="round" stroke-linejoin="round"'
                    )
                out.append(f"{indent}<path {' '.join(attrs)}/>")
            elif isinstance(item, Label):
                family = MONO if item.mono else FONT
                out.append(
                    f'{indent}<text x="{f(item.x)}" y="{f(item.y)}" text-anchor="{item.anchor}" '
                    f'font-family="{family}" font-size="{f(item.size)}" font-weight="{item.weight}" '
                    f'fill="{color(item.color, False)}">{esc(item.text)}</text>'
                )

    walk(art.root, "  ")
    out.append("</svg>")
    return "\n".join(out) + "\n"


def to_vector(art: Art, dark: bool) -> str:
    a = "android:"
    out = [
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
        f'    {a}width="{art.width}dp"',
        f'    {a}height="{art.height}dp"',
        f'    {a}viewportWidth="{art.width}"',
        f'    {a}viewportHeight="{art.height}">',
        "    <!-- Generert av scripts/equipment-illustrations.py. Endre tegningen der, ikke her. -->",
    ]

    def walk(g: Group, indent: str):
        for item in g.items:
            if isinstance(item, Group):
                out.append(
                    f'{indent}<group {a}translateX="{f(item.tx)}" {a}translateY="{f(item.ty)}" '
                    f'{a}scaleX="{f(item.s)}" {a}scaleY="{f(item.s)}">'
                )
                walk(item, indent + "    ")
                out.append(f"{indent}</group>")
            elif isinstance(item, Shape):
                attrs = [f'{a}pathData="{item.d}"']
                if item.fill:
                    attrs.append(f'{a}fillColor="{color(item.fill, dark)}"')
                if item.stroke:
                    attrs.append(f'{a}strokeColor="{color(item.stroke, dark)}"')
                    attrs.append(f'{a}strokeWidth="{f(item.width)}"')
                    attrs.append(f'{a}strokeLineCap="round"')
                    attrs.append(f'{a}strokeLineJoin="round"')
                out.append(f"{indent}<path " + f"\n{indent}    ".join(attrs) + " />")
            # Tekst hører ikke hjemme i en vektortegning: appen skriver den med Compose-strenger.

    walk(art.root, "    ")
    out.append("</vector>")
    return "\n".join(out) + "\n"


def drawable_name(art: Art, dark: bool) -> str:
    return "equipment_" + art.name.replace("-", "_") + ("_dark" if dark else "") + ".xml"


def main() -> int:
    os.makedirs(HELP_DIR, exist_ok=True)
    for art in ARTS:
        if not art.app_only:
            with open(os.path.join(HELP_DIR, art.name + ".svg"), "w", encoding="utf-8") as fh:
                fh.write(to_svg(art))
        if not art.help_only:
            for dark in (False, True):
                with open(os.path.join(DRAWABLE_DIR, drawable_name(art, dark)), "w", encoding="utf-8") as fh:
                    fh.write(to_vector(art, dark))
    print(f"Skrev {len(ARTS)} illustrasjoner.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
