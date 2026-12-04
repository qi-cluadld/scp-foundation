#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Deterministic pixel-art asset generator for the SCP Foundation Forge mod.

Writes ONLY PNG textures and JSON resource files into
    <root>/src/main/resources/
and the mod logo at <root>/src/main/resources/logo.png.

Every texture is hand-painted with Pillow using a deterministic RNG (seed 1234)
so repeated runs produce byte-identical assets.  No anti-aliasing is used:
all art is drawn as integer pixels (block/item art 16x16, entity skins 64x64,
logo 512x512).

Run:
    python tools/gen_assets.py
After writing, the script verifies that every expected file exists, every PNG
loads with the expected dimensions, and every JSON file parses.  Exits non-zero
on any failure.
"""

import json
import math
import os
import random
import zlib

from PIL import Image, ImageDraw

# --------------------------------------------------------------------------
# Paths
# --------------------------------------------------------------------------
ROOT = r"D:\deepseek is mod\scp-foundation"
RES = os.path.join(ROOT, "src", "main", "resources")
ASSETS = os.path.join(RES, "assets", "scpfoundation")
TEX_BLOCK = os.path.join(ASSETS, "textures", "block")
TEX_ITEM = os.path.join(ASSETS, "textures", "item")
TEX_ENTITY = os.path.join(ASSETS, "textures", "entity")
BLOCKSTATES = os.path.join(ASSETS, "blockstates")
MODEL_BLOCK = os.path.join(ASSETS, "models", "block")
MODEL_ITEM = os.path.join(ASSETS, "models", "item")
LANG_DIR = os.path.join(ASSETS, "lang")

BASE_SEED = 1234


# --------------------------------------------------------------------------
# Generic helpers
# --------------------------------------------------------------------------
def rng_for(name):
    """Deterministic per-texture RNG (crc32 keeps it stable across processes)."""
    return random.Random(BASE_SEED * 1000003 + zlib.crc32(name.encode("utf-8")))


def clamp(v):
    v = int(v)
    if v < 0:
        return 0
    if v > 255:
        return 255
    return v


def rgb(c):
    return (clamp(c[0]), clamp(c[1]), clamp(c[2]))


def shade(c, factor):
    return (clamp(c[0] * factor), clamp(c[1] * factor), clamp(c[2] * factor))


def new_rgb(w=16, h=16, color=(0, 0, 0)):
    return Image.new("RGB", (w, h), rgb(color))


def new_rgba(w=16, h=16, color=(0, 0, 0, 0)):
    return Image.new("RGBA", (w, h), rgb(color) + (clamp(color[3]),))


def px(img, x, y, color):
    """Put one pixel, clipped to the image, alpha aware."""
    if x < 0 or y < 0 or x >= img.width or y >= img.height:
        return
    if img.mode == "RGBA":
        a = color[3] if len(color) > 3 else 255
        img.putpixel((x, y), (clamp(color[0]), clamp(color[1]), clamp(color[2]), clamp(a)))
    else:
        img.putpixel((x, y), (clamp(color[0]), clamp(color[1]), clamp(color[2])))


def noise_layer(img, rng, amount):
    """Add per-pixel grain to a whole image, preserving alpha."""
    load = img.load()
    for y in range(img.height):
        for x in range(img.width):
            p = load[x, y]
            n = rng.randint(-amount, amount)
            if len(p) == 4:
                load[x, y] = (clamp(p[0] + n), clamp(p[1] + n), clamp(p[2] + n), p[3])
            else:
                load[x, y] = (clamp(p[0] + n), clamp(p[1] + n), clamp(p[2] + n))


def fill_rect(img, x0, y0, x1, y1, color, rng=None, amount=0):
    """Fill a half-open rectangle with an opaque colour (optional per-pixel noise)."""
    for y in range(y0, y1):
        for x in range(x0, x1):
            c = color
            if rng is not None and amount:
                n = rng.randint(-amount, amount)
                c = (c[0] + n, c[1] + n, c[2] + n)
            px(img, x, y, c)


def fill_rect_rgba(img, x0, y0, x1, y1, color, rng=None, amount=0):
    """Fill a rectangle keeping the supplied alpha (used for glass / sprites)."""
    a = color[3] if len(color) > 3 else 255
    for y in range(y0, y1):
        for x in range(x0, x1):
            c = (color[0], color[1], color[2], a)
            if rng is not None and amount:
                n = rng.randint(-amount, amount)
                c = (c[0] + n, c[1] + n, c[2] + n, a)
            img.putpixel((x, y), (clamp(c[0]), clamp(c[1]), clamp(c[2]), clamp(c[3])))


def rect_outline(img, x0, y0, x1, y1, color):
    for x in range(x0, x1 + 1):
        px(img, x, y0, color)
        px(img, x, y1, color)
    for y in range(y0, y1 + 1):
        px(img, x0, y, color)
        px(img, x1, y, color)


def rivet(img, rng, x, y):
    """Tiny 3-pixel metal rivet with a light top and shadow underneath."""
    px(img, x, y, (236, 234, 226))
    px(img, x + 1, y, (188, 186, 178))
    px(img, x, y + 1, (120, 118, 111))


def scratch(img, x, y, length, dx, dy, color):
    for i in range(length):
        px(img, x + dx * i, y + dy * i, color)


def stamp(img, x0, y0, rows, color):
    """Stamp a string pattern; '#' is painted with colour, anything else skipped."""
    for dy, row in enumerate(rows):
        for dx, ch in enumerate(row):
            if ch == "#":
                px(img, x0 + dx, y0 + dy, color)


def save_png(img, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path, "PNG")


# --------------------------------------------------------------------------
# 3x5 pixel font and small emblems
# --------------------------------------------------------------------------
FONT3X5 = {
    "1": ["..#", ".##", "..#", "..#", "###"],
    "2": ["###", "..#", "###", "#..", "###"],
    "3": ["###", "..#", "###", "..#", "###"],
    "4": ["#.#", "#.#", "###", "..#", "..#"],
    "5": ["###", "#..", "###", "..#", "###"],
    "O": ["###", "#.#", "#.#", "#.#", "###"],
}

STAR = [
    "..#..",
    "#####",
    ".###.",
    ".#.#.",
    "#...#",
]

CLEARANCE_HEADER = {
    1: (118, 122, 130),
    2: (42, 92, 190),
    3: (42, 148, 72),
    4: (214, 130, 24),
    5: (198, 42, 48),
}


def draw_spiral(img, cx, cy, r0, r1, turns, color, tip=None, steps=90):
    """Plot a small clockwise spiral: reads as a stylised fox-tail swirl."""
    last = None
    for i in range(steps + 1):
        t = i / float(steps)
        ang = math.radians(110.0 + 360.0 * turns * t)
        r = r0 + (r1 - r0) * t
        x = int(round(cx + math.cos(ang) * r))
        y = int(round(cy + math.sin(ang) * r))
        px(img, x, y, color)
        last = (x, y)
    if tip is not None and last is not None:
        px(img, last[0], last[1], tip)
        px(img, last[0] + 1, last[1], tip)


# --------------------------------------------------------------------------
# Block textures (16x16)
# --------------------------------------------------------------------------
def tex_foundation_wall():
    rng = rng_for("foundation_wall")
    base = (197, 195, 186)
    img = new_rgb(16, 16, base)
    # four cast-concrete panels with slightly different tints
    panels = [
        (0, 0, 7, 7, (3, 3, 2)),
        (9, 0, 16, 7, (-3, -2, 1)),
        (0, 9, 7, 16, (0, -2, -1)),
        (9, 9, 16, 16, (-2, 0, 2)),
    ]
    for x0, y0, x1, y1, d in panels:
        fill_rect(img, x0, y0, x1, y1,
                  (base[0] + d[0], base[1] + d[1], base[2] + d[2]), rng, 4)
    # recessed 2px seams between the panels
    for y in range(16):
        px(img, 7, y, (148, 146, 138))
        px(img, 8, y, (129, 127, 120))
    for x in range(16):
        px(img, x, 7, (148, 146, 138))
        px(img, x, 8, (129, 127, 120))
    # outer bevel so adjacent blocks read as separate castings
    for x in range(16):
        px(img, x, 0, (224, 222, 213))
        px(img, x, 15, (163, 161, 153))
    for y in range(16):
        px(img, 0, y, (219, 217, 208))
        px(img, 15, y, (168, 166, 158))
    # bolts near the seams
    for x, y in ((2, 2), (5, 2), (10, 2), (13, 2),
                 (2, 5), (13, 5), (2, 10), (13, 10),
                 (2, 13), (5, 13), (10, 13), (13, 13)):
        rivet(img, rng, x, y)
    # scratches / chips
    for x, y, n, dx, dy in ((3, 11, 3, 1, 1), (12, 3, 2, -1, 1),
                            (4, 4, 2, 1, -1), (11, 12, 3, -1, 0),
                            (5, 5, 2, -1, 0)):
        scratch(img, x, y, n, dx, dy, (170, 168, 160))
    for _ in range(7):
        x = rng.randrange(1, 15)
        y = rng.randrange(1, 15)
        if x not in (7, 8) and y not in (7, 8):
            px(img, x, y, (158, 156, 148) if rng.random() < 0.5 else (226, 224, 215))
    return img


def tex_foundation_floor():
    rng = rng_for("foundation_floor")
    base = (112, 115, 119)
    img = new_rgb(16, 16, base)
    fill_rect(img, 0, 0, 16, 16, base, rng, 5)
    # subtle 8px tile seams (tile-continuous when blocks are placed side by side)
    for y in range(16):
        for x in range(16):
            if x in (7, 15) or y in (7, 15):
                p = img.getpixel((x, y))
                px(img, x, y, (p[0] * 0.92, p[1] * 0.92, p[2] * 0.94))
            elif x in (0, 8) or y in (0, 8):
                p = img.getpixel((x, y))
                px(img, x, y, (p[0] * 1.05, p[1] * 1.05, p[2] * 1.04))
    # a few darker stains and light scuffs
    for x, y, w, h in ((6, 5, 2, 2), (11, 10, 2, 1), (3, 12, 1, 2), (13, 3, 1, 1)):
        fill_rect(img, x, y, x + w, y + h, (88, 90, 94), rng, 4)
    for _ in range(10):
        x = rng.randrange(16)
        y = rng.randrange(16)
        px(img, x, y, (136, 139, 143) if rng.random() < 0.6 else (92, 94, 98))
    # oil sheen + tyre scuff
    for x in range(3, 10):
        p = img.getpixel((x, 8))
        px(img, x, 8, (p[0] + 4, p[1] + 5, p[2] + 6))
    for i in range(5):
        p = img.getpixel((3 + i, 13))
        px(img, 3 + i, 13, (p[0] * 0.93, p[1] * 0.93, p[2] * 0.94))
    return img


def tex_hazard_stripe():
    rng = rng_for("hazard_stripe")
    yellow = (212, 171, 34)
    black = (34, 33, 30)
    img = new_rgb(16, 16, black)
    for y in range(16):
        for x in range(16):
            band = ((x + y) // 4) % 2
            c = yellow if band == 0 else black
            n = rng.randint(-9, 9)
            px(img, x, y, (c[0] + n, c[1] + n, c[2] + n))
    # worn paint
    for _ in range(16):
        x = rng.randrange(16)
        y = rng.randrange(16)
        p = img.getpixel((x, y))
        if p[0] > 120:
            px(img, x, y, (p[0] * 0.72, p[1] * 0.70, p[2] * 0.58))
        else:
            px(img, x, y, (p[0] + 26, p[1] + 26, p[2] + 23))
    # bevelled block edge
    for x in range(16):
        p = img.getpixel((x, 0))
        px(img, x, 0, (p[0] * 1.12, p[1] * 1.12, p[2] * 1.10))
        p = img.getpixel((x, 15))
        px(img, x, 15, (p[0] * 0.78, p[1] * 0.78, p[2] * 0.78))
    for y in range(16):
        p = img.getpixel((0, y))
        px(img, 0, y, (p[0] * 1.08, p[1] * 1.08, p[2] * 1.06))
        p = img.getpixel((15, y))
        px(img, 15, y, (p[0] * 0.82, p[1] * 0.82, p[2] * 0.82))
    return img


def tex_containment_glass():
    rng = rng_for("containment_glass")
    img = new_rgba(16, 16, (174, 204, 208, 228))
    # faint tinted panes
    for y in range(2, 14):
        for x in range(2, 14):
            p = img.getpixel((x, y))
            n = rng.randint(-4, 4)
            img.putpixel((x, y), (clamp(p[0] + n), clamp(p[1] + n), clamp(p[2] + n), 228))
    for x in (5, 6, 9, 10):
        for y in range(3, 13):
            p = img.getpixel((x, y))
            img.putpixel((x, y), (clamp(p[0] - 8), clamp(p[1] - 8), clamp(p[2] - 6), 228))
    # bright diagonal highlights / reflections
    for i in range(7):
        img.putpixel((3 + i, 10 - i), (224, 242, 244, 240))
    for i in range(4):
        img.putpixel((4 + i, 13 - i), (198, 226, 230, 236))
    for i in range(3):
        img.putpixel((10 + i, 12 - i), (210, 236, 238, 232))
    # frame: 1px outer shell + 1px inner gasket
    frame_out = (50, 62, 68)
    frame_in = (84, 102, 108)
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            if edge <= 1:
                c = frame_out if edge == 0 else frame_in
                a = 255 if edge == 0 else 252
                n = rng.randint(-5, 5)
                img.putpixel((x, y), (clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n), a))
    # corner shine on the metal frame
    for x, y in ((1, 1), (2, 1), (1, 2), (13, 1), (14, 1), (14, 2)):
        p = img.getpixel((x, y))
        img.putpixel((x, y), (clamp(p[0] + 34), clamp(p[1] + 34), clamp(p[2] + 32), p[3]))
    # frame shadow at the bottom / right
    for x in range(16):
        for y in (14, 15):
            p = img.getpixel((x, y))
            img.putpixel((x, y), (clamp(p[0] - 18), clamp(p[1] - 18), clamp(p[2] - 18), p[3]))
    return img


def tex_site_lamp():
    rng = rng_for("site_lamp")
    housing = (62, 62, 64)
    img = new_rgb(16, 16, housing)
    fill_rect(img, 0, 0, 16, 16, housing, rng, 5)
    # pane frame ring (x or y == 3 / 12), warm from the lamp
    for y in range(3, 13):
        for x in range(3, 13):
            if x in (3, 12) or y in (3, 12):
                n = rng.randint(-3, 3)
                px(img, x, y, (74 + n, 70 + n, 56 + n))
    # bright lamp pane with a hot centre
    for y in range(4, 12):
        for x in range(4, 12):
            m = max(abs(x - 7.5), abs(y - 7.5))
            if m <= 0.6:
                c = (255, 255, 246)
            elif m <= 1.6:
                c = (255, 250, 214)
            elif m <= 2.6:
                c = (250, 226, 150)
            else:
                c = (236, 198, 92)
            n = rng.randint(-4, 4)
            px(img, x, y, (c[0] + n, c[1] + n, c[2] + n))
    # glass mullions across the pane
    for x in (7, 8):
        for y in range(4, 12):
            p = img.getpixel((x, y))
            px(img, x, y, (p[0] * 0.82, p[1] * 0.80, p[2] * 0.72))
    # bevel on the metal housing
    for x in range(16):
        p = img.getpixel((x, 0))
        px(img, x, 0, (p[0] * 1.4, p[1] * 1.4, p[2] * 1.38))
        p = img.getpixel((x, 15))
        px(img, x, 15, (p[0] * 0.6, p[1] * 0.6, p[2] * 0.62))
    for y in range(16):
        p = img.getpixel((0, y))
        px(img, 0, y, (p[0] * 1.3, p[1] * 1.3, p[2] * 1.28))
        p = img.getpixel((15, y))
        px(img, 15, y, (p[0] * 0.62, p[1] * 0.62, p[2] * 0.64))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        rivet(img, rng, x, y)
    return img


def tex_foundation_terminal():
    rng = rng_for("foundation_terminal")
    img = new_rgb(16, 16, (56, 58, 60))
    fill_rect(img, 0, 0, 16, 16, (56, 58, 60), rng, 5)
    # outer casing
    for x in range(16):
        px(img, x, 0, (34, 34, 36))
        px(img, x, 15, (30, 30, 32))
    for y in range(16):
        px(img, 0, y, (34, 34, 36))
        px(img, 15, y, (32, 32, 34))
    for x in range(1, 13):
        px(img, x, 1, (86, 88, 90))
    for y in range(2, 14):
        px(img, 1, y, (78, 80, 82))
    # CRT bezel + screen
    fill_rect(img, 2, 2, 14, 10, (38, 40, 42), rng, 3)
    fill_rect(img, 3, 3, 13, 9, (8, 30, 16), rng, 2)
    for y in range(3, 9):
        for x in range(3, 13):
            c = (9, 32, 17) if y % 2 == 0 else (5, 21, 11)
            n = rng.randint(-2, 2)
            px(img, x, y, (c[0] + n, c[1] + n, c[2] + n))
    # green phosphor text runs + cursor
    for x in range(4, 9):
        px(img, x, 4, (52, 206, 92))
    for x in (10, 11):
        px(img, x, 4, (44, 184, 82))
    for x in (4, 6):
        px(img, x, 5, (38, 168, 76))
    for x in range(4, 8):
        px(img, x, 6, (30, 138, 62))
    for x in range(4, 11):
        px(img, x, 7, (22, 104, 48))
    for x in range(4, 7):
        px(img, x, 8, (18, 84, 40))
    px(img, 12, 4, (140, 255, 170))
    px(img, 12, 5, (96, 220, 130))
    # status LED
    px(img, 13, 1, (90, 240, 120))
    px(img, 12, 1, (40, 120, 60))
    # buttons
    for x, y, c in ((3, 11, (176, 52, 52)), (6, 11, (186, 148, 40)), (9, 11, (58, 158, 72))):
        fill_rect(img, x, y, x + 2, y + 2, c)
        px(img, x, y, (c[0] + 40, c[1] + 40, c[2] + 40))
        px(img, x, y + 1, (c[0] // 2, c[1] // 2, c[2] // 2))
    # speaker slots
    for x in range(3, 14, 2):
        px(img, x, 13, (40, 42, 44))
        px(img, x + 1, 13, (72, 74, 76))
    return img


def tex_containment_pod():
    rng = rng_for("containment_pod")
    img = new_rgb(16, 16, (122, 125, 129))
    fill_rect(img, 0, 0, 16, 16, (122, 125, 129), rng, 5)
    # vertical lighting gradient
    for y in range(16):
        f = 1.0 - 0.20 * (y / 15.0)
        for x in range(16):
            p = img.getpixel((x, y))
            px(img, x, y, (p[0] * f, p[1] * f, p[2] * f))
    # casing bevel
    for x in range(16):
        px(img, x, 0, (150, 153, 157))
        px(img, x, 15, (64, 66, 70))
    for y in range(16):
        px(img, 0, y, (144, 147, 151))
        px(img, 15, y, (70, 72, 76))
    # lower band and panel seam
    fill_rect(img, 1, 12, 15, 14, (92, 94, 98), rng, 4)
    for x in range(1, 15):
        px(img, x, 11, (72, 74, 78))
        px(img, x, 12, (150, 152, 156))
    # rounded porthole window in a raised metal rim
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 6.0)
            if d <= 2.9:
                # dark glass with a little depth
                c = (24, 30, 36)
                n = rng.randint(-2, 2)
                px(img, x, y, (c[0] + n, c[1] + n, c[2] + n))
            elif d <= 4.0:
                # rim lit from the upper left
                if (x - 7.5) + (y - 6.0) < -0.5:
                    px(img, x, y, (188, 192, 196))
                else:
                    px(img, x, y, (118, 122, 126))
    # glass reflection streaks
    for x, y in ((6, 4), (7, 4), (6, 5)):
        px(img, x, y, (78, 104, 114))
    for x, y in ((9, 9), (8, 9), (9, 8)):
        px(img, x, y, (14, 18, 24))
    # rim bolts
    for x, y in ((3, 8), (12, 8), (7, 1)):
        px(img, x, y, (170, 174, 178))
        px(img, x, y + 1, (96, 98, 102))
    # red status light
    fill_rect(img, 11, 2, 13, 4, (48, 52, 56), rng, 3)
    fill_rect(img, 11, 2, 13, 3, (226, 48, 44), rng, 4)
    px(img, 11, 2, (255, 124, 112))
    for x, y in ((10, 2), (13, 2), (11, 1), (12, 1)):
        px(img, x, y, (120, 36, 34))
    # bolts
    for x, y in ((2, 2), (2, 9), (13, 9), (2, 13), (13, 13), (5, 13)):
        rivet(img, rng, x, y)
    # vent slots on the lower band
    for x in range(3, 9, 2):
        px(img, x, 13, (62, 64, 68))
    return img


# --------------------------------------------------------------------------
# Item textures (16x16)
# --------------------------------------------------------------------------
def tex_id_card(level):
    rng = rng_for("id_card_l%d" % level)
    img = new_rgba(16, 16, (0, 0, 0, 0))
    card = (234, 236, 239)
    border = (148, 150, 157)
    dark = (36, 40, 48)
    header = CLEARANCE_HEADER[level]
    # rounded card body
    fill_rect_rgba(img, 1, 2, 15, 14, card + (255,), rng, 3)
    for c in ((1, 2), (14, 2), (1, 13), (14, 13)):
        px(img, c[0], c[1], (0, 0, 0, 0))
    for x in range(2, 14):
        px(img, x, 2, border)
        px(img, x, 13, border)
    for y in range(3, 13):
        px(img, 1, y, border)
        px(img, 14, y, border)
    # coloured clearance header stripe
    fill_rect(img, 2, 3, 14, 5, header, rng, 5)
    for x in range(2, 14):
        px(img, x, 3, shade(header, 1.28))
        px(img, x, 4, shade(header, 0.82))
    # dark portrait photo square
    fill_rect(img, 2, 5, 6, 9, (46, 50, 58), rng, 4)
    fill_rect(img, 3, 6, 5, 8, (78, 84, 96), rng, 3)
    px(img, 3, 6, (108, 116, 130))
    # small printed text lines on the right
    for x in range(7, 10):
        px(img, x, 6, (150, 152, 158))
    for x in range(7, 9):
        px(img, x, 8, (150, 152, 158))
    # barcode of vertical dark bars
    for x in range(2, 9):
        if (x * 7 + level * 5) % 3 != 1:
            px(img, x, 10, dark)
            px(img, x, 11, dark)
    px(img, 2, 10, (90, 92, 100))
    # big clearance number (3x5 font) lower-right
    stamp(img, 10, 6, FONT3X5[str(level)], dark)
    # micro print + hologram dot
    for x in range(2, 6):
        px(img, x, 12, (160, 162, 168))
    px(img, 11, 12, (208, 60, 60))
    px(img, 12, 11, (208, 60, 60))
    return img


def tex_o5_card():
    rng = rng_for("o5_card")
    img = new_rgba(16, 16, (0, 0, 0, 0))
    card = (20, 20, 24)
    gold = (200, 170, 84)
    white = (240, 240, 236)
    fill_rect_rgba(img, 1, 1, 15, 15, card + (255,), rng, 4)
    for c in ((1, 1), (14, 1), (1, 14), (14, 14)):
        px(img, c[0], c[1], (0, 0, 0, 0))
    for x in range(2, 14):
        px(img, x, 1, gold)
        px(img, x, 14, gold)
    for y in range(2, 14):
        px(img, 1, y, gold)
        px(img, 14, y, gold)
    for x in range(2, 14):
        px(img, x, 2, (230, 228, 218))
    # white circle-with-arrows emblem
    cx, cy, r = 7.5, 6.0, 2.6
    gaps = (90, 210, 330)
    for y in range(2, 13):
        for x in range(2, 13):
            d = math.hypot(x - cx, y - cy)
            if abs(d - r) <= 0.62:
                ang = (math.degrees(math.atan2(y - cy, x - cx)) + 360.0) % 360.0
                if any(abs(((ang - a + 180.0) % 360.0) - 180.0) < 24.0 for a in gaps):
                    continue
                px(img, x, y, white)
    for a in gaps:
        rad = math.radians(a)
        px(img, int(round(cx + math.cos(rad) * (r + 1.6))),
           int(round(cy + math.sin(rad) * (r + 1.6))), white)
        for da in (-20, 20):
            rad2 = math.radians(a + da)
            px(img, int(round(cx + math.cos(rad2) * (r + 0.8))),
               int(round(cy + math.sin(rad2) * (r + 0.8))), white)
    # "O5" in pixels
    stamp(img, 4, 9, FONT3X5["O"], white)
    stamp(img, 8, 9, FONT3X5["5"], white)
    # gold corner accents
    px(img, 2, 2, shade(gold, 1.3))
    px(img, 13, 2, shade(gold, 1.3))
    px(img, 2, 13, shade(gold, 0.8))
    px(img, 13, 13, shade(gold, 0.8))
    return img


def tex_mtf_badge(commander=False):
    name = "mtf_commander_badge" if commander else "mtf_operative_badge"
    rng = rng_for(name)
    img = new_rgba(16, 16, (0, 0, 0, 0))
    base = (26, 30, 40) if commander else (20, 28, 44)
    trim = (204, 172, 84) if commander else (54, 84, 136)
    stripe = (52, 60, 110) if commander else (46, 78, 142)
    orange = (222, 118, 32)
    orange_hi = (244, 152, 62)
    fill_rect_rgba(img, 1, 1, 15, 15, base + (255,), rng, 4)
    for c in ((1, 1), (14, 1), (1, 14), (14, 14)):
        px(img, c[0], c[1], (0, 0, 0, 0))
    for x in range(2, 14):
        px(img, x, 1, trim)
        px(img, x, 14, trim)
    for y in range(2, 14):
        px(img, 1, y, trim)
        px(img, 14, y, trim)
    px(img, 2, 2, shade(trim, 1.25))
    px(img, 13, 2, shade(trim, 1.25))
    px(img, 2, 13, shade(trim, 0.8))
    px(img, 13, 13, shade(trim, 0.8))
    # unit stripe
    fill_rect(img, 2, 3, 14, 5, stripe, rng, 4)
    for x in range(3, 13):
        px(img, x, 3, shade(stripe, 1.28))
    # nine-tailed fox hint: orange tail swirl
    if commander:
        draw_spiral(img, 10.9, 8.6, 0.6, 2.8, 1.35, orange, tip=orange_hi)
        stamp(img, 3, 8, STAR, (238, 210, 132))
    else:
        draw_spiral(img, 9.8, 8.4, 0.6, 3.1, 1.45, orange, tip=orange_hi)
        for x in range(4, 9):
            px(img, x, 12, (90, 110, 150))
    return img


def tex_anomaly_detector():
    rng = rng_for("anomaly_detector")
    img = new_rgba(16, 16, (0, 0, 0, 0))
    body = (118, 122, 126)
    body_hi = (158, 162, 166)
    body_lo = (84, 88, 92)
    edge = (48, 52, 56)
    # chassis
    rect_outline(img, 2, 4, 13, 13, edge)
    fill_rect_rgba(img, 3, 5, 13, 13, body + (255,), rng, 4)
    for x in range(4, 12):
        px(img, x, 5, body_hi)
        px(img, x, 12, body_lo)
    for y in range(6, 12):
        px(img, 3, y, body_hi)
        px(img, 12, y, body_lo)
    # short antenna
    px(img, 12, 3, (120, 124, 128))
    px(img, 13, 2, (150, 154, 158))
    px(img, 13, 1, (210, 70, 60))
    # scanner screen
    rect_outline(img, 4, 6, 10, 8, (18, 22, 24))
    fill_rect_rgba(img, 5, 6, 10, 8, (10, 30, 18, 255), rng, 2)
    for wx, wy in ((5, 7), (6, 7), (7, 6), (8, 7), (9, 7)):
        px(img, wx, wy, (64, 232, 116))
    px(img, 9, 6, (224, 74, 58))
    # buttons
    fill_rect_rgba(img, 4, 9, 6, 10, (64, 168, 82, 255), rng, 3)
    px(img, 4, 9, (110, 220, 130))
    fill_rect_rgba(img, 7, 9, 9, 10, (188, 120, 44, 255), rng, 3)
    px(img, 7, 9, (226, 160, 70))
    # grip with ridges
    fill_rect_rgba(img, 10, 9, 12, 12, (92, 96, 100, 255), rng, 3)
    for y in (10, 11):
        px(img, 10, y, (60, 64, 68))
        px(img, 11, y, (60, 64, 68))
    # speaker vents
    for x in (4, 6, 8):
        px(img, x, 11, (60, 64, 68))
    return img


# --------------------------------------------------------------------------
# Entity skins (64x64, vanilla player-model layout)
# --------------------------------------------------------------------------
BASE_UV = {
    "head": (0, 0),
    "body": (16, 16),
    "rarm": (40, 16),
    "larm": (32, 48),
    "rleg": (0, 16),
    "lleg": (16, 48),
}

OVERLAY_UV = {
    "head": (32, 0),
    "body": (16, 32),
    "rarm": (40, 32),
    "larm": (48, 48),
    "rleg": (0, 32),
    "lleg": (0, 48),
}


def fill_uv(img, rng, u, v, w, h, color, noise=5):
    """Fill one UV face with noise plus a subtle voxel bevel."""
    fill_rect(img, u, v, u + w, v + h, color, rng, noise)
    if w >= 3 and h >= 3:
        hi = shade(color, 1.13)
        hi2 = shade(color, 1.06)
        lo = shade(color, 0.86)
        for x in range(u + 1, u + w - 1):
            px(img, x, v, hi)
            px(img, x, v + h - 1, lo)
        for y in range(v + 1, v + h - 1):
            px(img, u, y, hi2)
            px(img, u + w - 1, y, lo)


def paint_box(img, rng, u, v, w, h, d, color,
              fr=1.0, bk=0.86, sd=0.92, tp=1.14, bt=0.72, noise=5):
    """Paint the standard 6-face box UV of a player-model part."""
    fill_uv(img, rng, u + d, v, w, d, shade(color, tp), noise)              # top
    fill_uv(img, rng, u + d + w, v, w, d, shade(color, bt), noise)          # bottom
    fill_uv(img, rng, u, v + d, d, h, shade(color, sd), noise)              # right
    fill_uv(img, rng, u + d, v + d, w, h, shade(color, fr), noise)          # front
    fill_uv(img, rng, u + d + w, v + d, d, h, shade(color, sd), noise)      # left
    fill_uv(img, rng, u + d + w + d, v + d, w, h, shade(color, bk), noise)  # back


def paint_guard_figure(img, rng, uv):
    hx, hy = uv["head"]
    bx, by = uv["body"]
    rax, ray = uv["rarm"]
    lax, lay = uv["larm"]
    rlx, rly = uv["rleg"]
    llx, lly = uv["lleg"]

    uniform = (198, 202, 209)
    uniform2 = (172, 176, 185)
    helmet = (130, 134, 142)
    helmet_dk = (86, 90, 98)
    skin = (222, 184, 160)
    skin_dk = (192, 154, 134)
    vest = (33, 33, 38)
    vest_hi = (58, 58, 66)
    belt = (32, 32, 38)
    pants = (50, 54, 72)
    boot = (22, 22, 27)
    blue = (54, 88, 150)

    # ---- head + helmet ----
    paint_box(img, rng, hx, hy, 8, 8, 8, helmet, fr=0.98, bk=0.85, sd=0.9, tp=1.16, bt=0.7, noise=4)
    fill_rect(img, hx, hy + 10, hx + 8, hy + 12, helmet_dk, rng, 3)
    fill_rect(img, hx + 16, hy + 10, hx + 24, hy + 12, helmet_dk, rng, 3)
    fill_rect(img, hx + 24, hy + 10, hx + 32, hy + 12, helmet_dk, rng, 3)
    for yy in range(hy, hy + 8):
        px(img, hx + 11, yy, shade(helmet, 0.84))
        px(img, hx + 12, yy, shade(helmet, 1.1))
    # face (front region)
    fill_rect(img, hx + 8, hy + 8, hx + 16, hy + 16, skin, rng, 3)
    fill_rect(img, hx + 8, hy + 8, hx + 16, hy + 10, helmet, rng, 2)
    fill_rect(img, hx + 8, hy + 9, hx + 16, hy + 10, shade(helmet, 0.76))
    fill_rect(img, hx + 8, hy + 10, hx + 16, hy + 11, shade(skin, 0.7))
    px(img, hx + 10, hy + 11, (40, 46, 60))
    px(img, hx + 13, hy + 11, (40, 46, 60))
    px(img, hx + 11, hy + 12, skin_dk)
    px(img, hx + 12, hy + 12, skin_dk)
    fill_rect(img, hx + 11, hy + 13, hx + 13, hy + 14, (128, 84, 78))
    fill_rect(img, hx + 8, hy + 14, hx + 16, hy + 15, shade(skin, 0.9))
    px(img, hx + 8, hy + 11, skin_dk)
    px(img, hx + 15, hy + 11, skin_dk)

    # ---- torso ----
    paint_box(img, rng, bx, by, 8, 12, 4, uniform, fr=1.0, bk=0.86, sd=0.93, tp=1.1, bt=0.7, noise=4)
    fx, fy = bx + 4, by + 4
    fill_rect(img, fx + 2, fy, fx + 6, fy + 1, (52, 62, 84), rng, 2)  # collar
    fill_rect(img, fx, fy + 1, fx + 8, fy + 9, vest, rng, 3)
    for x in range(fx, fx + 8):
        px(img, x, fy + 1, vest_hi)
    fill_rect(img, fx, fy + 4, fx + 8, fy + 6, (18, 18, 23), rng, 2)  # chest band
    for x in range(fx + 1, fx + 7, 2):
        px(img, x, fy + 4, (176, 180, 188))
    for x in range(fx + 2, fx + 7, 2):
        px(img, x, fy + 5, (104, 108, 116))
    for y in range(fy + 2, fy + 8):
        px(img, fx + 3, y, (70, 70, 78))  # zipper
    fill_rect(img, fx, fy + 9, fx + 8, fy + 11, belt, rng, 2)
    fill_rect(img, fx + 3, fy + 9, fx + 5, fy + 11, (174, 142, 60))
    fill_rect(img, fx, fy + 11, fx + 8, fy + 12, uniform2)
    # back: vest with a light band
    bkx, bky = bx + 16, by + 4
    fill_rect(img, bkx, bky + 1, bkx + 8, bky + 9, vest, rng, 3)
    for x in range(bkx + 1, bkx + 7, 2):
        px(img, x, bky + 3, (146, 150, 158))
    fill_rect(img, bkx, bky + 9, bkx + 8, bky + 11, belt, rng, 2)
    fill_rect(img, bkx, bky + 11, bkx + 8, bky + 12, uniform2)
    # shoulders seen from above + blue pads
    tx, ty = bx + 4, by
    fill_rect(img, tx, ty, tx + 8, ty + 4, uniform, rng, 3)
    fill_rect(img, tx, ty, tx + 2, ty + 4, blue, rng, 3)
    fill_rect(img, tx + 6, ty, tx + 8, ty + 4, blue, rng, 3)
    # side faces
    fill_rect(img, bx, by + 5, bx + 4, by + 14, uniform2, rng, 3)
    fill_rect(img, bx + 3, by + 5, bx + 4, by + 14, vest)
    fill_rect(img, bx + 12, by + 5, bx + 16, by + 14, uniform2, rng, 3)
    fill_rect(img, bx + 12, by + 5, bx + 13, by + 14, vest)

    # ---- arms ----
    for ax, ay in ((rax, ray), (lax, lay)):
        paint_box(img, rng, ax, ay, 4, 12, 4, uniform,
                  fr=0.98, bk=0.9, sd=0.94, tp=1.08, bt=0.68, noise=4)
        afx, afy = ax + 4, ay + 4
        fill_rect(img, afx, afy, afx + 4, afy + 2, blue, rng, 3)
        fill_rect(img, afx, afy + 2, afx + 4, afy + 8, uniform, rng, 3)
        fill_rect(img, afx, afy + 8, afx + 4, afy + 10, blue, rng, 3)
        fill_rect(img, afx, afy + 10, afx + 4, afy + 12, skin, rng, 3)
        for x in range(afx, afx + 4, 2):
            px(img, x, afy + 11, skin_dk)
        fill_rect(img, ax + 4, ay, ax + 8, ay + 4, blue, rng, 3)
        fill_rect(img, ax, ay + 4, ax + 4, ay + 6, blue, rng, 3)

    # ---- legs ----
    for lx, ly in ((rlx, rly), (llx, lly)):
        paint_box(img, rng, lx, ly, 4, 12, 4, pants,
                  fr=0.98, bk=0.9, sd=0.92, tp=1.06, bt=0.66, noise=4)
        lfx, lfy = lx + 4, ly + 4
        fill_rect(img, lfx, lfy + 6, lfx + 4, lfy + 9, (64, 68, 88), rng, 3)
        fill_rect(img, lfx, lfy + 9, lfx + 4, lfy + 11, boot, rng, 3)
        fill_rect(img, lfx, lfy + 11, lfx + 4, lfy + 12, (14, 14, 17))
        fill_rect(img, lx + 4, ly, lx + 8, ly + 4, pants, rng, 3)


def tex_foundation_guard():
    rng = rng_for("foundation_guard")
    img = Image.new("RGBA", (64, 64), (188, 192, 199, 255))
    noise_layer(img, rng, 3)
    paint_guard_figure(img, rng, BASE_UV)
    paint_guard_figure(img, rng, OVERLAY_UV)
    return img


def paint_mtf_figure(img, rng, uv):
    hx, hy = uv["head"]
    bx, by = uv["body"]
    rax, ray = uv["rarm"]
    lax, lay = uv["larm"]
    rlx, rly = uv["rleg"]
    llx, lly = uv["lleg"]

    uniform = (50, 52, 57)
    uniform2 = (42, 44, 49)
    helmet = (30, 40, 68)
    helmet_hi = (44, 58, 92)
    visor = (16, 24, 40)
    mask = (62, 65, 70)
    mask_dk = (44, 47, 52)
    orange = (208, 112, 30)
    orange_hi = (238, 148, 56)
    vest = (26, 28, 33)
    belt = (22, 22, 27)
    boot = (18, 18, 22)
    glove = (30, 30, 35)

    # ---- head + helmet ----
    paint_box(img, rng, hx, hy, 8, 8, 8, helmet, fr=1.02, bk=0.84, sd=0.92, tp=1.18, bt=0.7, noise=4)
    for yy in range(hy, hy + 8):
        px(img, hx + 12, yy, helmet_hi)
    fill_rect(img, hx + 8, hy + 8, hx + 16, hy + 16, helmet, rng, 2)
    fill_rect(img, hx + 8, hy + 8, hx + 16, hy + 10, shade(helmet, 0.8), rng, 2)
    fill_rect(img, hx + 8, hy + 10, hx + 16, hy + 12, visor, rng, 2)
    px(img, hx + 10, hy + 10, orange_hi)
    px(img, hx + 13, hy + 10, orange_hi)
    px(img, hx + 10, hy + 11, (180, 90, 24))
    px(img, hx + 13, hy + 11, (180, 90, 24))
    fill_rect(img, hx + 8, hy + 12, hx + 16, hy + 15, mask, rng, 3)
    fill_rect(img, hx + 8, hy + 12, hx + 16, hy + 13, mask_dk)
    fill_rect(img, hx + 11, hy + 13, hx + 13, hy + 15, mask_dk)
    px(img, hx + 9, hy + 14, (36, 38, 42))
    px(img, hx + 14, hy + 14, (36, 38, 42))
    fill_rect(img, hx + 8, hy + 15, hx + 16, hy + 16, shade(helmet, 0.9))

    # ---- torso ----
    paint_box(img, rng, bx, by, 8, 12, 4, uniform, fr=1.0, bk=0.86, sd=0.93, tp=1.1, bt=0.7, noise=4)
    fx, fy = bx + 4, by + 4
    fill_rect(img, fx, fy, fx + 8, fy + 9, vest, rng, 3)
    for x in range(fx, fx + 8):
        px(img, x, fy, shade(vest, 1.5))
    for px0, py0 in ((fx + 1, fy + 4), (fx + 5, fy + 4)):
        fill_rect(img, px0, py0, px0 + 2, py0 + 3, (40, 42, 47), rng, 2)
        px(img, px0, py0, (60, 62, 68))
        px(img, px0 + 1, py0 + 2, (24, 24, 28))
    fill_rect(img, fx + 1, fy + 1, fx + 3, fy + 3, (34, 44, 66), rng, 2)
    px(img, fx + 2, fy + 2, (110, 200, 130))
    fill_rect(img, fx, fy + 9, fx + 8, fy + 11, belt, rng, 2)
    fill_rect(img, fx + 5, fy + 9, fx + 7, fy + 11, (46, 46, 52))
    fill_rect(img, fx, fy + 11, fx + 8, fy + 12, uniform2)
    # back: vest + small field pack
    bkx, bky = bx + 16, by + 4
    fill_rect(img, bkx, bky, bkx + 8, bky + 10, vest, rng, 3)
    fill_rect(img, bkx + 2, bky + 2, bkx + 6, bky + 7, (34, 36, 41), rng, 3)
    px(img, bkx + 3, bky + 3, (54, 56, 62))
    for x in range(bkx + 2, bkx + 6):
        px(img, x, bky + 6, (24, 24, 28))
    fill_rect(img, bkx, bky + 10, bkx + 8, bky + 12, belt, rng, 2)
    # shoulders / sides
    tx, ty = bx + 4, by
    fill_rect(img, tx, ty, tx + 8, ty + 4, uniform, rng, 3)
    fill_rect(img, tx, ty, tx + 2, ty + 3, orange, rng, 3)
    fill_rect(img, tx + 6, ty, tx + 8, ty + 3, orange, rng, 3)
    fill_rect(img, bx, by + 4, bx + 4, by + 16, uniform2, rng, 3)
    fill_rect(img, bx + 12, by + 4, bx + 16, by + 16, uniform2, rng, 3)

    # ---- arms ----
    for ax, ay in ((rax, ray), (lax, lay)):
        paint_box(img, rng, ax, ay, 4, 12, 4, uniform,
                  fr=0.98, bk=0.9, sd=0.94, tp=1.08, bt=0.68, noise=4)
        afx, afy = ax + 4, ay + 4
        fill_rect(img, afx, afy, afx + 4, afy + 3, orange, rng, 3)
        fill_rect(img, afx, afy + 3, afx + 4, afy + 9, uniform, rng, 3)
        fill_rect(img, afx, afy + 9, afx + 4, afy + 10, mask_dk)
        fill_rect(img, afx, afy + 10, afx + 4, afy + 12, glove, rng, 3)
        fill_rect(img, ax + 4, ay, ax + 8, ay + 4, orange, rng, 3)
        fill_rect(img, ax, ay + 4, ax + 4, ay + 6, orange, rng, 3)
        fill_rect(img, ax + 8, ay + 4, ax + 12, ay + 6, orange, rng, 3)

    # ---- legs ----
    for lx, ly in ((rlx, rly), (llx, lly)):
        paint_box(img, rng, lx, ly, 4, 12, 4, uniform,
                  fr=0.98, bk=0.9, sd=0.92, tp=1.06, bt=0.66, noise=4)
        lfx, lfy = lx + 4, ly + 4
        fill_rect(img, lfx, lfy + 4, lfx + 4, lfy + 7, (38, 40, 45), rng, 3)
        fill_rect(img, lfx, lfy + 7, lfx + 4, lfy + 9, (30, 32, 37), rng, 3)
        fill_rect(img, lfx, lfy + 9, lfx + 4, lfy + 11, boot, rng, 3)
        fill_rect(img, lfx, lfy + 11, lfx + 4, lfy + 12, (12, 12, 15))
        fill_rect(img, lx + 4, ly, lx + 8, ly + 4, uniform, rng, 3)


def tex_mtf_operative():
    rng = rng_for("mtf_operative")
    img = Image.new("RGBA", (64, 64), (44, 46, 51, 255))
    noise_layer(img, rng, 3)
    paint_mtf_figure(img, rng, BASE_UV)
    paint_mtf_figure(img, rng, OVERLAY_UV)
    return img


def paint_173_figure(img, rng, uv):
    hx, hy = uv["head"]
    bx, by = uv["body"]
    rax, ray = uv["rarm"]
    lax, lay = uv["larm"]
    rlx, rly = uv["rleg"]
    llx, lly = uv["lleg"]

    concrete = (150, 151, 147)
    concrete_lo = (120, 121, 117)
    concrete_hi = (172, 173, 168)
    rust = (112, 78, 54)
    rust_hi = (140, 96, 64)

    # ---- head (flat concrete, no face) ----
    paint_box(img, rng, hx, hy, 8, 8, 8, concrete,
              fr=1.02, bk=0.9, sd=0.95, tp=1.12, bt=0.78, noise=6)
    fill_rect(img, hx + 8, hy + 8, hx + 16, hy + 16, concrete, rng, 6)
    for x in range(hx + 8, hx + 16):
        px(img, x, hy + 8, shade(concrete, 0.9))
    px(img, hx + 12, hy + 9, concrete_lo)
    px(img, hx + 12, hy + 10, concrete_lo)
    px(img, hx + 11, hy + 11, concrete_lo)
    px(img, hx + 12, hy + 12, concrete_lo)
    px(img, hx + 13, hy + 13, concrete_lo)
    for x, y in ((hx + 9, hy + 13), (hx + 14, hy + 9), (hx + 10, hy + 15)):
        px(img, x, y, concrete_hi)
    # rust seeping out of the neck
    for sx, ln in ((hx + 5, 3), (hx + 10, 4)):
        for i in range(ln):
            px(img, sx, hy + 14 - i, rust if i % 2 == 0 else rust_hi)

    # ---- torso ----
    paint_box(img, rng, bx, by, 8, 12, 4, concrete,
              fr=1.0, bk=0.9, sd=0.94, tp=1.1, bt=0.76, noise=6)
    fx, fy = bx + 4, by + 4
    # neck / shoulder rust streaks
    for sx, ln in ((fx + 2, 5), (fx + 5, 7), (fx + 7, 4)):
        for i in range(ln):
            px(img, sx, fy + i, rust if i % 2 == 0 else rust_hi)
    # cracks and chips
    for sx, sy, ln in ((fx + 1, fy + 7, 3), (fx + 6, fy + 5, 2)):
        for i in range(ln):
            px(img, sx + (i % 2), sy + i, (104, 105, 101))
    px(img, fx + 4, fy + 8, concrete_hi)
    px(img, fx + 3, fy + 10, concrete_lo)
    # back with a long crack
    bkx, bky = bx + 16, by + 4
    for i in range(8):
        px(img, bkx + 2 + (i % 2), bky + 1 + i, (104, 105, 101))
    for i in range(3):
        px(img, bkx + 6, bky + 5 + i, concrete_lo)
    # sides / top
    fill_rect(img, bx, by + 4, bx + 4, by + 16, shade(concrete, 0.94), rng, 6)
    fill_rect(img, bx + 12, by + 4, bx + 16, by + 16, shade(concrete, 0.94), rng, 6)

    # ---- arms with rust rebar streaks ----
    for ax, ay in ((rax, ray), (lax, lay)):
        paint_box(img, rng, ax, ay, 4, 12, 4, concrete,
                  fr=0.98, bk=0.92, sd=0.94, tp=1.08, bt=0.74, noise=6)
        afx, afy = ax + 4, ay + 4
        for sx, y0, y1 in ((afx + 1, 4, 10), (afx + 3, 2, 7)):
            for y in range(afy + y0, afy + y1):
                px(img, sx, y, rust if (y - afy) % 3 else rust_hi)
        px(img, afx + 2, afy + 9, concrete_lo)
        fill_rect(img, afx, afy + 9, afx + 4, afy + 12, shade(concrete, 0.96), rng, 5)
        px(img, ax + 2, ay + 10, concrete_lo)

    # ---- legs ----
    for lx, ly in ((rlx, rly), (llx, lly)):
        paint_box(img, rng, lx, ly, 4, 12, 4, concrete,
                  fr=0.98, bk=0.92, sd=0.93, tp=1.06, bt=0.72, noise=6)
        lfx, lfy = lx + 4, ly + 4
        px(img, lfx + 1, lfy + 5, (104, 105, 101))
        px(img, lfx + 2, lfy + 6, (104, 105, 101))
        px(img, lfx + 1, lfy + 7, concrete_lo)
        fill_rect(img, lfx, lfy + 10, lfx + 4, lfy + 12, shade(concrete, 0.9), rng, 5)
        fill_rect(img, lx + 4, ly, lx + 8, ly + 4, concrete, rng, 5)


def tex_scp_173():
    rng = rng_for("scp_173")
    img = Image.new("RGBA", (64, 64), (146, 147, 143, 255))
    noise_layer(img, rng, 4)
    paint_173_figure(img, rng, BASE_UV)
    paint_173_figure(img, rng, OVERLAY_UV)
    return img


# --------------------------------------------------------------------------
# Mod logo (512x512 RGBA)
# --------------------------------------------------------------------------
def make_logo():
    size = 512
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    cx = cy = size // 2
    # black disc
    draw.ellipse([cx - 244, cy - 244, cx + 244, cy + 244], fill=(12, 12, 14, 255))
    # subtle metal ring
    draw.ellipse([cx - 226, cy - 226, cx + 226, cy + 226], outline=(56, 56, 60, 255), width=6)

    def pt(r, deg):
        a = math.radians(deg)
        return (cx + r * math.cos(a), cy + r * math.sin(a))

    # simple radial three-wedge / three-arrow emblem (not the trademarked logo)
    for k in range(3):
        a0 = -90.0 + k * 120.0
        outer = [pt(196, a0 + t) for t in range(-26, 27, 4)]
        inner = [pt(64, a0 + t) for t in range(26, -27, -4)]
        draw.polygon(outer + inner, fill=(238, 238, 236, 255))
    # centre ring + hub
    draw.ellipse([cx - 40, cy - 40, cx + 40, cy + 40], fill=(12, 12, 14, 255),
                 outline=(238, 238, 236, 255), width=12)
    draw.ellipse([cx - 15, cy - 15, cx + 15, cy + 15], fill=(238, 238, 236, 255))
    return img


# --------------------------------------------------------------------------
# JSON resources
# --------------------------------------------------------------------------
BLOCKS = [
    # name, en, zh
    ("foundation_wall", "Foundation Wall", "基金会加固墙"),
    ("foundation_floor", "Foundation Floor", "基金会地板"),
    ("hazard_stripe", "Hazard Stripe", "危险警示带"),
    ("containment_glass", "Containment Glass", "收容玻璃"),
    ("site_lamp", "Site Lamp", "站点灯"),
    ("foundation_terminal", "Foundation Terminal", "基金会终端"),
    ("containment_pod", "Containment Pod", "收容舱"),
]

ITEMS = [
    ("id_card_l1", "Level 1 ID Card", "1级身份牌"),
    ("id_card_l2", "Level 2 ID Card", "2级身份牌"),
    ("id_card_l3", "Level 3 ID Card", "3级身份牌"),
    ("id_card_l4", "Level 4 ID Card", "4级身份牌"),
    ("id_card_l5", "Level 5 ID Card", "5级身份牌"),
    ("o5_card", "O5 Council Card", "O5议会身份牌"),
    ("mtf_operative_badge", "MTF Operative Badge", "机动特遣队队员徽章"),
    ("mtf_commander_badge", "MTF Commander Badge", "机动特遣队指挥官徽章"),
    ("anomaly_detector", "Anomaly Detector", "异常探测器"),
]

SPAWN_EGGS = [
    ("foundation_guard_spawn_egg", "Foundation Guard Spawn Egg", "基金会安保刷怪蛋"),
    ("mtf_operative_spawn_egg", "MTF Operative Spawn Egg", "机动特遣队刷怪蛋"),
    ("scp_173_spawn_egg", "SCP-173 Spawn Egg", "SCP-173 刷怪蛋"),
]

ENTITIES = [
    ("foundation_guard", "Foundation Guard", "基金会安保"),
    ("mtf_operative", "MTF Operative", "机动特遣队队员"),
    ("scp_173", "SCP-173", "SCP-173"),
]

MESSAGES = [
    ("tooltip.scpfoundation.clearance", "Clearance Level: %s", "权限等级：%s"),
    ("message.scpfoundation.salute", "Foundation security salutes you.", "基金会安保向你敬礼。"),
    ("message.scpfoundation.salute_mtf", "Nine-Tailed Fox renders honours.", "九尾狐特遣队向你致意。"),
    ("message.scpfoundation.clearance_denied", "ACCESS DENIED. Clearance Level %s required.", "权限不足：需要 %s 级权限。"),
    ("message.scpfoundation.squad_deployed", "MTF Epsilon-11 dispatched: %s Foundation personnel and %s operatives.", "已派遣 Epsilon-11：%s 名安保持卫、%s 名特遣队员。"),
    ("message.scpfoundation.squad_backrooms", "Nine-Tailed Fox has entered the Backrooms (%s).", "九尾狐特遣队已进入后室（%s）。"),
    ("message.scpfoundation.squad_no_backrooms", "No Backrooms signature found; squad patrols the site.", "未检测到后室信号，队伍就地巡逻。"),
    ("message.scpfoundation.site_built", "Containment site constructed at %s.", "收容区已在 %s 建成。"),
    ("message.scpfoundation.scan_header", "=== Foundation anomaly scan ===", "=== 基金会异常扫描 ==="),
    ("message.scpfoundation.scan_backrooms_loaded", "Backrooms signature: DETECTED (thebackrooms loaded)", "后室信号：已检测（thebackrooms 已加载）"),
    ("message.scpfoundation.scan_backrooms_missing", "Backrooms signature: none (thebackrooms not installed)", "后室信号：无（未安装 thebackrooms）"),
    ("message.scpfoundation.scan_dimension", "Current dimension: %s", "当前维度：%s"),
    ("message.scpfoundation.scan_clearance", "Operator clearance: Level %s", "操作员权限：%s 级"),
    ("message.scpfoundation.scan_anomalies", "Anomalies within %s blocks: %s", "附近 %s 格内异常实体：%s"),
    ("message.scpfoundation.scan_clear", "No anomalies in range.", "范围内无异常。"),
    ("message.scpfoundation.scan_in_backrooms", "WARNING: you are standing inside the Backrooms.", "警告：你正身处后室内部。"),
    ("message.scpfoundation.pod_opened", "A containment pod has opened.", "一处收容舱已开启。"),
]


def build_lang(lang):
    """Build the complete lang dictionary for 'en' or 'zh'."""
    en = lang == "en"
    d = {"itemGroup.scpfoundation": "SCP Foundation" if en else "SCP基金会"}
    for name, en_name, zh_name in BLOCKS:
        d["block.scpfoundation." + name] = en_name if en else zh_name
    for name, en_name, zh_name in ITEMS:
        d["item.scpfoundation." + name] = en_name if en else zh_name
    for name, en_name, zh_name in SPAWN_EGGS:
        d["item.scpfoundation." + name] = en_name if en else zh_name
    for name, en_name, zh_name in ENTITIES:
        d["entity.scpfoundation." + name] = en_name if en else zh_name
    for key, en_msg, zh_msg in MESSAGES:
        d[key] = en_msg if en else zh_msg
    return d


def write_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(obj, fh, indent=2, ensure_ascii=False)
        fh.write("\n")
    return (path, obj)


def blockstate_json(name):
    return {"variants": {"": {"model": "scpfoundation:block/" + name}}}


def block_model_json(name):
    model = {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": "scpfoundation:block/" + name},
    }
    if name == "containment_glass":
        model["render_type"] = "minecraft:cutout"
    return model


def block_item_model_json(name):
    return {"parent": "scpfoundation:block/" + name}


def generated_item_model_json(name):
    return {"parent": "item/generated", "textures": {"layer0": "scpfoundation:item/" + name}}


def spawn_egg_model_json():
    return {"parent": "minecraft:item/template_spawn_egg"}


# --------------------------------------------------------------------------
# Generation + verification
# --------------------------------------------------------------------------
def generate():
    png_files = []   # (path, Image)
    json_files = []  # (path, obj)

    block_painters = [
        ("foundation_wall", tex_foundation_wall),
        ("foundation_floor", tex_foundation_floor),
        ("hazard_stripe", tex_hazard_stripe),
        ("containment_glass", tex_containment_glass),
        ("site_lamp", tex_site_lamp),
        ("foundation_terminal", tex_foundation_terminal),
        ("containment_pod", tex_containment_pod),
    ]
    for name, painter in block_painters:
        png_files.append((os.path.join(TEX_BLOCK, name + ".png"), painter()))

    for level in range(1, 6):
        png_files.append((os.path.join(TEX_ITEM, "id_card_l%d.png" % level), tex_id_card(level)))
    png_files.append((os.path.join(TEX_ITEM, "o5_card.png"), tex_o5_card()))
    png_files.append((os.path.join(TEX_ITEM, "mtf_operative_badge.png"), tex_mtf_badge(False)))
    png_files.append((os.path.join(TEX_ITEM, "mtf_commander_badge.png"), tex_mtf_badge(True)))
    png_files.append((os.path.join(TEX_ITEM, "anomaly_detector.png"), tex_anomaly_detector()))

    entity_painters = [
        ("foundation_guard", tex_foundation_guard),
        ("mtf_operative", tex_mtf_operative),
        ("scp_173", tex_scp_173),
    ]
    for name, painter in entity_painters:
        png_files.append((os.path.join(TEX_ENTITY, name + ".png"), painter()))

    png_files.append((os.path.join(RES, "logo.png"), make_logo()))

    # ---- blockstates / models ----
    for name, _en, _zh in BLOCKS:
        json_files.append(write_json(os.path.join(BLOCKSTATES, name + ".json"), blockstate_json(name)))
        json_files.append(write_json(os.path.join(MODEL_BLOCK, name + ".json"), block_model_json(name)))
        json_files.append(write_json(os.path.join(MODEL_ITEM, name + ".json"), block_item_model_json(name)))
    for name, _en, _zh in ITEMS:
        json_files.append(write_json(os.path.join(MODEL_ITEM, name + ".json"),
                                     generated_item_model_json(name)))
    for name, _en, _zh in SPAWN_EGGS:
        json_files.append(write_json(os.path.join(MODEL_ITEM, name + ".json"), spawn_egg_model_json()))

    # ---- lang ----
    lang_en = build_lang("en")
    lang_zh = build_lang("zh")
    json_files.append(write_json(os.path.join(LANG_DIR, "en_us.json"), lang_en))
    json_files.append(write_json(os.path.join(LANG_DIR, "zh_cn.json"), lang_zh))

    # ---- save PNGs ----
    saved_pngs = []
    for path, img in png_files:
        save_png(img, path)
        saved_pngs.append(path)

    return saved_pngs, json_files, lang_en, lang_zh


def verify(saved_pngs, json_files, lang_en, lang_zh):
    failures = []
    png_sizes = {}
    for name, _en, _zh in BLOCKS:
        png_sizes[os.path.join(TEX_BLOCK, name + ".png")] = (16, 16)
    for name, _en, _zh in ITEMS:
        png_sizes[os.path.join(TEX_ITEM, name + ".png")] = (16, 16)
    for name, _en, _zh in ENTITIES:
        png_sizes[os.path.join(TEX_ENTITY, name + ".png")] = (64, 64)
    png_sizes[os.path.join(RES, "logo.png")] = (512, 512)
    expected_pngs = list(png_sizes.keys())

    loaded = 0
    for path in expected_pngs:
        if not os.path.isfile(path):
            failures.append("MISSING PNG: " + path)
            continue
        try:
            with Image.open(path) as im:
                im.load()
                size = png_sizes[path]
                if im.size != size:
                    failures.append("BAD PNG SIZE: %s is %s, expected %s"
                                    % (path, im.size, size))
                    continue
                if im.mode not in ("RGB", "RGBA"):
                    failures.append("BAD PNG MODE: %s is %s" % (path, im.mode))
                    continue
            loaded += 1
        except Exception as exc:  # pragma: no cover - diagnostic path
            failures.append("UNLOADABLE PNG: %s (%s)" % (path, exc))

    # every generated PNG must be among the expected ones
    for path in saved_pngs:
        if path not in png_sizes:
            failures.append("UNEXPECTED PNG: " + path)

    # JSON existence + parse + exact content check
    loaded_json = 0
    for path, obj in json_files:
        if not os.path.isfile(path):
            failures.append("MISSING JSON: " + path)
            continue
        try:
            with open(path, "r", encoding="utf-8") as fh:
                on_disk = json.load(fh)
        except Exception as exc:
            failures.append("UNPARSEABLE JSON: %s (%s)" % (path, exc))
            continue
        if on_disk != obj:
            failures.append("CONTENT MISMATCH: " + path)
            continue
        loaded_json += 1

    # exact lang key checks against the specification
    required_keys = set(lang_en.keys())
    if set(lang_zh.keys()) != required_keys:
        failures.append("zh_cn.json key set differs from en_us.json")
    if len(required_keys) != 40:
        failures.append("unexpected lang key count: %d (expected 40)" % len(required_keys))
    for key in required_keys:
        if not lang_en[key] or not lang_zh[key]:
            failures.append("EMPTY LANG VALUE: " + key)

    # no blocks or items missing from lang
    for name, _en, _zh in BLOCKS:
        if ("block.scpfoundation." + name) not in required_keys:
            failures.append("missing block lang key: " + name)
    for name, _en, _zh in ITEMS + SPAWN_EGGS:
        if ("item.scpfoundation." + name) not in required_keys:
            failures.append("missing item lang key: " + name)

    print("")
    print("=== asset verification ===")
    print("PNG files verified : %d / %d" % (loaded, len(expected_pngs)))
    print("JSON files verified: %d / %d" % (loaded_json, len(json_files)))
    print("lang keys          : %d (en) / %d (zh)" % (len(lang_en), len(lang_zh)))
    if failures:
        print("")
        print("FAILURES (%d):" % len(failures))
        for failure in failures:
            print("  - " + failure)
        return False
    print("All expected files exist, all PNGs load, all JSON parses. OK")
    return True


def main():
    for directory in (TEX_BLOCK, TEX_ITEM, TEX_ENTITY, BLOCKSTATES,
                      MODEL_BLOCK, MODEL_ITEM, LANG_DIR):
        os.makedirs(directory, exist_ok=True)

    saved_pngs, json_files, lang_en, lang_zh = generate()

    print("=== SCP Foundation asset generator ===")
    print("textures: %d PNG" % len(saved_pngs))
    print("resources: %d JSON" % len(json_files))
    for path in saved_pngs:
        print("  png  " + os.path.relpath(path, ROOT))
    for path, _obj in json_files:
        print("  json " + os.path.relpath(path, ROOT))

    ok = verify(saved_pngs, json_files, lang_en, lang_zh)
    return 0 if ok else 1


if __name__ == "__main__":
    raise SystemExit(main())
