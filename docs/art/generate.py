"""Generates every image used by the README and the CurseForge page.

    python docs/art/generate.py

Requires Pillow. Writes to docs/images/ and refreshes the mod icon in
each version's common resources. The output is deterministic, so running
it again only changes files whose drawing code changed.
"""

from __future__ import annotations

import math
from pathlib import Path

from PIL import Image

from pixelart import (BIG, SMALL, TRANSPARENT, BAYER4, Canvas, Color, draw_text, hex_color, mix,
                      outline_mask, rng, sample_stops)
import sprites

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / 'docs' / 'images'
ICON_TARGETS = [ROOT / v / 'common' / 'src' / 'main' / 'resources' / 'enchantment_enhancements.png'
                for v in ('1.20.1', '1.21.1', '26.x')]

SCALE = 4

INK = hex_color('140a24')
SHADOW = hex_color('0a0514')
CREAM_TOP = hex_color('fff8e0')
CREAM_BOTTOM = hex_color('f3cf86')
LAVENDER_TOP = hex_color('f1e2ff')
LAVENDER_BOTTOM = hex_color('b07cf2')
STAR_COLORS = [hex_color('ffffff'), hex_color('e4d4ff'), hex_color('fff1b8'), hex_color('bfa6f0')]

RUNES = [
    ['.#.', '#.#', '.#.', '.#.', '#.#'],
    ['#..', '##.', '#.#', '#..', '#..'],
    ['###', '..#', '.#.', '#..', '###'],
    ['#.#', '#.#', '.#.', '#.#', '#.#'],
    ['.##', '#..', '.#.', '..#', '##.'],
    ['#.#', '.#.', '###', '.#.', '#.#'],
    ['##.', '..#', '.#.', '#..', '.##'],
    ['.#.', '###', '.#.', '#.#', '.#.'],
    ['#.#', '###', '#.#', '..#', '..#'],
    ['###', '#.#', '#..', '#..', '#..'],
]


def gradient_fill(top: Color, bottom: Color):
    def fill(mx: int, my: int, height: int) -> Color:
        t = my / max(1, height - 1)
        # Quantise to 4 bands so the gradient stays pixel-y.
        return mix(top, bottom, round(t * 3) / 3)
    return fill


def save(image: Image.Image, name: str, scale: int = SCALE) -> None:
    path = OUT / name
    path.parent.mkdir(parents=True, exist_ok=True)
    image.resize((image.width * scale, image.height * scale), Image.NEAREST).save(path, optimize=True)


def save_gif(frames: list[Image.Image], path: Path, scale: int, delay: int) -> None:
    """Saves RGBA images as an endless GIF, scaled up, in exactly the colours they have."""
    colors = sorted({c for f in frames for _, c in f.getcolors(f.width * f.height) if c[3]})
    if len(colors) > 255:
        raise ValueError(f'{len(colors)} colours do not fit in a GIF')
    # 0 is see-through: the corners, and in later frames also whatever did not change.
    index = {c: i + 1 for i, c in enumerate(colors)}
    indexed = [[index.get(p, 0) for p in zip(*[iter(f.tobytes())] * 4)] for f in frames]
    out = []
    for i, pixels in enumerate(indexed):
        if i:
            pixels = [0 if p == before else p for p, before in zip(pixels, indexed[i - 1])]
        image = Image.frombytes('P', frames[i].size, bytes(pixels))
        image.putpalette([0, 0, 0] + [v for c in colors for v in c[:3]])
        out.append(image.resize((image.width * scale, image.height * scale), Image.NEAREST))
    out[0].save(path, save_all=True, append_images=out[1:], duration=delay, loop=0, transparency=0, disposal=1,
                optimize=False)


# --------------------------------------------------------------------------
# Shared scenery
# --------------------------------------------------------------------------

def starfield(canvas: Canvas, seed: int, count: int, area: tuple[int, int, int, int],
              twinkles: int = 0, avoid=None) -> None:
    r = rng(seed)
    x0, y0, x1, y1 = area
    for _ in range(count):
        x, y = r.randrange(x0, x1), r.randrange(y0, y1)
        if avoid and avoid(x, y):
            continue
        color = r.choice(STAR_COLORS)
        canvas.px(x, y, color[:3] + (r.choice([110, 170, 255]),))
    for _ in range(twinkles):
        x, y = r.randrange(x0 + 2, x1 - 2), r.randrange(y0 + 2, y1 - 2)
        if avoid and avoid(x, y):
            continue
        twinkle(canvas, x, y, r.choice([1, 1, 2]))


def twinkle(canvas: Canvas, x: int, y: int, size: int = 1, color: Color = hex_color('e9dcff')) -> None:
    canvas.px(x, y, hex_color('ffffff'))
    for d in range(1, size + 1):
        alpha = 255 if d < size else 150
        for dx, dy in ((d, 0), (-d, 0), (0, d), (0, -d)):
            canvas.px(x + dx, y + dy, color[:3] + (alpha,))


def big_sparkle(canvas: Canvas, x: int, y: int, arm: int = 3) -> None:
    canvas.px(x, y, hex_color('ffffff'))
    for d in range(1, arm + 1):
        color = hex_color('fff3b0') if d == 1 else hex_color('ffd94a', 230 if d < arm else 150)
        for dx, dy in ((d, 0), (-d, 0), (0, d), (0, -d)):
            canvas.px(x + dx, y + dy, color)
    for dx, dy in ((1, 1), (-1, 1), (1, -1), (-1, -1)):
        canvas.px(x + dx, y + dy, hex_color('ffd94a', 120))


def rune(canvas: Canvas, index: int, x: int, y: int, color: Color) -> None:
    for gy, row in enumerate(RUNES[index % len(RUNES)]):
        for gx, cell in enumerate(row):
            if cell == '#':
                canvas.px(x + gx, y + gy, color)


def glow(canvas: Canvas, cx: float, cy: float, radius: float, color: Color, strength: float = 0.45,
         squash: float = 1.0, dither: bool = True) -> None:
    """Radial glow in three hard-edged rings, dithered between rings by default."""
    for y in range(max(0, int(cy - radius)), min(canvas.height, int(cy + radius) + 1)):
        for x in range(max(0, int(cx - radius / squash)), min(canvas.width, int(cx + radius / squash) + 1)):
            d = math.hypot((x - cx) * squash, y - cy) / radius
            if d >= 1:
                continue
            amount = (1 - d) * strength
            threshold = (BAYER4[y % 4][x % 4] + 0.5) / 16 if dither else 0.5
            level = math.floor(amount * 3 + threshold) / 3
            if level > 0:
                base = canvas.get(x, y)
                canvas.px(x, y, mix(base, color[:3] + (base[3],), min(1.0, level)))


def open_book(width: int, page_height: int, curve: int, seed: int) -> Image.Image:
    """An open book with glowing enchanted script, outlined."""
    r = rng(seed)
    height = page_height + curve + 4
    c = Canvas(width, height)
    spine = width / 2
    tops = []
    for x in range(width):
        d = abs(x + 0.5 - spine) / spine
        tops.append(round(curve * (1 - d) ** 1.6))
    paper = hex_color('f4ecd6')
    paper_shade = hex_color('d9ccab')
    cover = hex_color('7b3fc4')
    cover_dark = hex_color('4d2386')
    script = [hex_color('9d63f0'), hex_color('7a46d0'), hex_color('c48cff')]
    for x in range(width):
        top = tops[x]
        near_spine = abs(x + 0.5 - spine) < 1.0
        edge = x in (0, width - 1)
        for y in range(top, top + page_height):
            color = paper_shade if near_spine or edge else paper
            if y == top and not near_spine:
                color = hex_color('fffaf0')
            c.px(x, y, color)
        for y in range(top + page_height, top + page_height + 2):
            c.px(x, y, cover if y == top + page_height else cover_dark)
    # Enchanted script: short runs on every other row.
    for page in (range(2, int(spine) - 2), range(int(spine) + 2, width - 2)):
        xs = list(page)
        for row in range(3, page_height - 2, 2):
            x = xs[0] + r.randrange(0, 2)
            while x < xs[-1]:
                run = r.randrange(1, 4)
                for xx in range(x, min(x + run, xs[-1] + 1)):
                    c.px(xx, tops[xx] + row, r.choice(script))
                x += run + r.randrange(1, 3)
    # Outline.
    alpha = c.image.getchannel('A').point(lambda a: 255 if a else 0)
    ring = outline_mask(alpha)
    out = Image.new('RGBA', (width + 2, height + 2), TRANSPARENT)
    for y in range(ring.height):
        for x in range(ring.width):
            if ring.getpixel((x, y)):
                out.putpixel((x, y), INK)
    out.alpha_composite(c.image, (1, 1))
    return out


def big_sword(length: int) -> Image.Image:
    """A vertical, point-down enchanted sword with a purple glint."""
    width = 13
    height = length
    c = Canvas(width, height)
    mid = width // 2
    steel_light, steel, steel_dark = hex_color('f1eefa'), hex_color('b9b2cc'), hex_color('7b7392')
    glint = hex_color('d070ff')
    gold, gold_dark = hex_color('ffd24a'), hex_color('b9821c')
    grip, grip_dark = hex_color('7a4a26'), hex_color('4c2c14')
    gem = hex_color('9c5cff')
    # Pommel and grip.
    c.rect(mid - 1, 0, 3, 3, gold)
    c.px(mid - 1, 0, hex_color('fff2b0'))
    c.px(mid, 1, gem)
    for y in range(3, 9):
        c.px(mid - 1, y, grip if y % 2 else grip_dark)
        c.px(mid, y, grip_dark if y % 2 else grip)
        c.px(mid + 1, y, grip_dark)
    # Cross guard.
    c.rect(0, 9, width, 2, gold)
    c.hline(0, 10, width, gold_dark)
    c.px(mid, 9, gem)
    c.px(0, 9, gold_dark)
    c.px(width - 1, 9, gold_dark)
    # Blade.
    blade_end = height - 1
    for y in range(11, blade_end):
        taper = y >= blade_end - 3
        if taper:
            span = blade_end - y - 1
            for x in range(mid - span, mid + span + 1):
                c.px(x, y, steel_light if x < mid else steel)
            continue
        c.px(mid - 2, y, steel_light)
        c.px(mid - 1, y, steel_light)
        c.px(mid, y, steel_dark)
        c.px(mid + 1, y, steel)
        c.px(mid + 2, y, steel_dark)
    c.px(mid, blade_end, steel)
    # Enchantment glint: diagonal bands across the blade.
    for y in range(11, height):
        for x in range(width):
            color = c.get(x, y)
            if color[3] and (y - x) % 9 in (0, 1, 2):
                c.px(x, y, mix(color, glint, 0.55))
    alpha = c.image.getchannel('A').point(lambda a: 255 if a else 0)
    ring = outline_mask(alpha)
    out = Image.new('RGBA', (width + 2, height + 2), TRANSPARENT)
    for y in range(ring.height):
        for x in range(ring.width):
            if ring.getpixel((x, y)):
                out.putpixel((x, y), INK)
    out.alpha_composite(c.image, (1, 1))
    return out


def bookshelf_row(canvas: Canvas, y: int, width: int, seed: int, tint: Color, tint_amount: float) -> None:
    r = rng(seed)
    wood, wood_dark, wood_light = hex_color('8a5a2c'), hex_color('5a3618'), hex_color('b07a40')
    spines = [hex_color(h) for h in ('8f2f3a', '2f5f8f', '3f7f3f', '7f5f2f', '6f3f8f', 'a07030', '2f6f6f')]
    for tile in range(0, width, 16):
        for x in range(tile, min(tile + 16, width)):
            canvas.px(x, y, wood_light)
            canvas.px(x, y + 1, wood)
            canvas.px(x, y + 7, wood)
            canvas.px(x, y + 8, wood_light)
            canvas.px(x, y + 15, wood_dark)
        for shelf_top in (y + 2, y + 9):
            x = tile + 1
            while x < tile + 15:
                w = r.choice([2, 2, 3])
                h = r.choice([4, 5, 5, 5])
                color = r.choice(spines)
                for xx in range(x, min(x + w, tile + 15)):
                    for yy in range(shelf_top + (5 - h), shelf_top + 5):
                        canvas.px(xx, yy, color if xx != x else mix(color, hex_color('ffffff'), 0.25))
                x += w
            for yy in range(shelf_top, shelf_top + 5):
                canvas.px(tile, yy, wood_dark)
                canvas.px(tile + 15, yy, wood_dark)
    for yy in range(y, y + 16):
        for x in range(width):
            base = canvas.get(x, yy)
            canvas.px(x, yy, mix(base, tint[:3] + (255,), tint_amount))


# --------------------------------------------------------------------------
# Icon
# --------------------------------------------------------------------------

ICON_FRAMES = 24
# How long the arms of the big sparkle are in each frame.
SPARKLE = [3] * 4 + [4] * 5 + [3] * 3 + [2] * 5 + [3] * 7
SCRIPT = [hex_color('9d63f0'), hex_color('7a46d0'), hex_color('c48cff')]


def rising_runes(c: Canvas, frame: int, low: tuple[int, int, int], high: tuple[int, int, int]) -> None:
    """One rune floats from low to high (glyph, x, y) and turns into the other glyph, just when the next one arrives."""
    t = frame / ICON_FRAMES
    if t < 0.5:
        rune(c, high[0], high[1], high[2] - round(t * 6), hex_color('eadbff', 150 - 25 * int(t * 12)))
    if t > 0.6:
        rune(c, low[0], low[1], low[2] + round((1 - t) * 10), hex_color('eadbff', 50 * int((t - 0.6) * 12.5)))
    rune(c, low[0] if t < 0.5 else high[0], round(low[1] + (high[1] - low[1]) * t), round(low[2] + (high[2] - low[2]) * t),
         hex_color('eadbff', 255 - 15 * int(t * 7)))


def make_icon(frame: int = 0) -> Image.Image:
    """The icon. Frame 0 is the still one, the others are only for icon.gif."""
    size = 32
    pulse = (1 - math.cos(frame / ICON_FRAMES * math.tau)) / 2
    c = Canvas(size, size)
    c.vertical_gradient(1, 1, size - 2, size - 2,
                        [hex_color('120926'), hex_color('2a1450'), hex_color('4e2588')], steps=5)
    glow(c, 16, 15, 12, hex_color('a670f0'), 0.5 + 0.2 * pulse, dither=False)
    sky = c.image.copy()
    starfield(c, 7, 9, (3, 3, 29, 12))
    twinkle(c, 5, 6, 1)
    twinkle(c, 26, 5, 1)
    stars = [(x, y) for y in range(size) for x in range(size) if c.get(x, y) != sky.getpixel((x, y))]
    for i, (x, y) in enumerate(stars):
        # The two larger stars go out as a whole, the rest one by one.
        phase = 4 if abs(x - 5) + abs(y - 6) < 2 else 15 if abs(x - 26) + abs(y - 5) < 2 else i * 7
        if frame and (frame - phase) % ICON_FRAMES < 5:
            c.image.putpixel((x, y), sky.getpixel((x, y)))
    book = open_book(24, 8, 3, 11)
    book = book.crop(book.getbbox())
    # A shine runs over the script, from left to right.
    for y in range(book.height):
        for x in range(book.width):
            if frame and book.getpixel((x, y)) in SCRIPT and 0 <= frame * 2 - 4 - x - y // 3 < 4:
                book.putpixel((x, y), hex_color('e6c8ff'))
    c.blit(book, (size - book.width) // 2, size - 4 - book.height)
    rising_runes(c, frame, (1, 7, 10), (4, 10, 4))
    rising_runes(c, frame, (7, 22, 10), (2, 19, 3))
    big_sparkle(c, 16, 9, SPARKLE[frame])
    # Frame: outline, gold rim, inner shadow.
    gold, gold_dark, gold_light = hex_color('e8b54a'), hex_color('9a6a1e'), hex_color('fff0a8')
    for i in range(size):
        for (x, y) in ((i, 0), (i, size - 1), (0, i), (size - 1, i)):
            c.px(x, y, INK)
    for i in range(1, size - 1):
        c.px(i, 1, gold_light)
        c.px(1, i, gold)
        c.px(i, size - 2, gold_dark)
        c.px(size - 2, i, gold_dark)
    c.px(1, 1, gold_light)
    for i in range(2, size - 2):
        c.px(i, 2, hex_color('0d0619', 160))
        c.px(2, i, hex_color('0d0619', 110))
    # Cut corners.
    for x, y in ((0, 0), (1, 0), (0, 1), (size - 1, 0), (size - 2, 0), (size - 1, 1),
                 (0, size - 1), (1, size - 1), (0, size - 2), (size - 1, size - 1), (size - 2, size - 1),
                 (size - 1, size - 2)):
        c.image.putpixel((x, y), TRANSPARENT)
    for x, y in ((1, 1), (size - 2, 1), (1, size - 2), (size - 2, size - 2)):
        c.image.putpixel((x, y), INK)
    return c.image


# --------------------------------------------------------------------------
# Banner
# --------------------------------------------------------------------------

def chip(canvas: Canvas, x: int, y: int, text: str, fill: Color, text_color: Color, dark: Color) -> int:
    width = BIG.width(text) + 8
    canvas.rect(x + 1, y, width - 2, 11, INK)
    canvas.rect(x, y + 1, width, 9, INK)
    canvas.rect(x + 1, y + 1, width - 2, 9, fill)
    canvas.hline(x + 1, y + 1, width - 2, mix(fill, hex_color('ffffff'), 0.35))
    canvas.hline(x + 1, y + 9, width - 2, dark)
    draw_text(canvas, text, x + 4, y + 2, fill=text_color)
    return width


def make_banner() -> Image.Image:
    w, h = 320, 112
    c = Canvas(w, h)
    c.vertical_gradient(0, 0, w, h, [hex_color('0c0619'), hex_color('1f0f3d'), hex_color('3d1d68'),
                                      hex_color('5a2a8a')], steps=9)
    glow(c, 160, 44, 74, hex_color('7c46c8'), 0.55, squash=0.55)
    title_box = (84, 8, 236, 92)

    def avoid(x, y):
        return title_box[0] <= x <= title_box[2] and title_box[1] <= y <= title_box[3]

    starfield(c, 3, 140, (0, 0, w, 80), twinkles=12, avoid=avoid)
    big_sparkle(c, 300, 12, 3)
    big_sparkle(c, 70, 9, 2)
    big_sparkle(c, 248, 26, 2)

    # Floor of bookshelves.
    bookshelf_row(c, h - 16, w, 21, hex_color('1a0c30'), 0.55)
    for x in range(w):
        c.px(x, h - 17, hex_color('0a0514', 200))

    # Left: rune altar with a floating book.
    altar_x, altar_y = 18, 72
    obsidian, obsidian_light, obsidian_dark = hex_color('2a1d44'), hex_color('4a3772'), hex_color('150d26')
    rune_glow = hex_color('c99cff')
    # Body (inset) first, then the cloth-covered top slab over it.
    c.rect(altar_x + 1, altar_y + 4, 44, 20, INK)
    c.rect(altar_x + 2, altar_y + 5, 42, 18, obsidian)
    c.vline(altar_x + 2, altar_y + 5, 18, obsidian_light)
    c.vline(altar_x + 43, altar_y + 5, 18, obsidian_dark)
    c.rect(altar_x - 1, altar_y - 1, 48, 7, INK)
    c.rect(altar_x, altar_y, 46, 5, hex_color('8a2a3a'))
    c.hline(altar_x, altar_y, 46, hex_color('c24456'))
    c.hline(altar_x, altar_y + 4, 46, hex_color('5a1626'))
    for i, rx in enumerate(range(altar_x + 6, altar_x + 42, 6)):
        rune(c, i + 2, rx, altar_y + 9, rune_glow)
        rune(c, i + 5, rx, altar_y + 16, hex_color('8f62d8'))
    for corner in (altar_x - 1, altar_x + 42):
        c.rect(corner, altar_y - 3, 5, 3, INK)
        c.rect(corner + 1, altar_y - 2, 3, 2, hex_color('7af0f5'))
        c.px(corner + 1, altar_y - 2, hex_color('e0ffff'))
    glow(c, 41, 56, 22, hex_color('b884ff'), 0.55)
    book = open_book(30, 11, 4, 5)
    book = book.crop(book.getbbox())
    c.blit(book, 41 - book.width // 2, altar_y - 6 - book.height)
    r = rng(99)
    for i in range(14):
        t = i / 13
        x = int(36 + t * 44 + r.randrange(-3, 4))
        y = int(50 - t * 34 - math.sin(t * math.pi) * 8 + r.randrange(-3, 4))
        rune(c, r.randrange(len(RUNES)), x, y, hex_color('e9d6ff', int(250 - t * 150)))

    # Right: sword in a stone.
    stone, stone_light, stone_dark = hex_color('6d6488'), hex_color('968bb4'), hex_color('453d5e')
    sx = 276
    glow(c, sx, 54, 24, hex_color('d070ff'), 0.4, squash=0.9)
    sword_img = big_sword(56)
    c.blit(sword_img, sx - sword_img.width // 2, 28)
    rock = [(-15, 4), (-13, 2), (-10, 1), (-6, 0), (6, 0), (10, 1), (13, 2), (15, 4)]
    base_y = h - 17
    top_y = 80
    for dx in range(-16, 17):
        row = 0
        for (ax, ay), (bx, by) in zip(rock, rock[1:]):
            if ax <= dx <= bx:
                row = ay + (by - ay) * (dx - ax) / max(1, bx - ax)
        if dx < -15 or dx > 15:
            continue
        y0 = top_y + int(round(row))
        for y in range(y0, base_y):
            color = stone
            if y == y0:
                color = stone_light
            elif dx > 6 or y > base_y - 3:
                color = stone_dark
            elif (dx * 7 + y * 3) % 11 == 0:
                color = stone_light
            c.px(sx + dx, y, color)
        c.px(sx + dx, y0 - 1, INK)
    for y in range(top_y + 3, base_y):
        c.px(sx - 16, y, INK)
        c.px(sx + 16, y, INK)
    for dx in range(-3, 4):
        c.px(sx + dx, top_y - 1, INK)
    twinkle(c, sx - 12, 40, 2)
    twinkle(c, sx + 13, 50, 1)
    twinkle(c, sx + 9, 32, 1)

    # Title.
    line1, line2 = 'ENCHANTMENT', 'ENHANCEMENTS'
    for text, y, top, bottom in ((line1, 10, CREAM_TOP, CREAM_BOTTOM), (line2, 31, LAVENDER_TOP, LAVENDER_BOTTOM)):
        x = (w - BIG.width(text, 2)) // 2
        draw_text(c, text, x, y, scale=2, fill=gradient_fill(top, bottom), outline=INK, shadow=SHADOW,
                  shadow_offset=(0, 2))

    # Subtitle: "25 NEW ENCHANTMENTS & CURSES" with the number in gold.
    parts = [('25', hex_color('ffd94a')), (' NEW ENCHANTMENTS & CURSES', hex_color('ffffff'))]
    total = BIG.width(''.join(p for p, _ in parts))
    x = (w - total) // 2
    for text, color in parts:
        draw_text(c, text, x, 54, fill=color, outline=INK)
        x += BIG.width(text) + BIG.spacing

    # Loader chips.
    chips = [('FABRIC', hex_color('dbc79a'), hex_color('2a1f14'), hex_color('9a8258')),
             ('FORGE', hex_color('5d6780'), hex_color('ffffff'), hex_color('353b4c')),
             ('NEOFORGE', hex_color('e57a2c'), hex_color('ffffff'), hex_color('94420f'))]
    total = sum(BIG.width(t) + 8 for t, *_ in chips) + 4 * (len(chips) - 1)
    x = (w - total) // 2
    for text, fill, text_color, dark in chips:
        x += chip(c, x, 66, text, fill, text_color, dark) + 4

    version = 'MINECRAFT 1.20.1 * 1.21.1 * 26.1-26.4.1'
    draw_text(c, version, (w - SMALL.width(version)) // 2, 82, font=SMALL, fill=hex_color('e4d4ff'),
              outline=INK)

    # Dark outline around the whole banner.
    for x in range(w):
        c.image.putpixel((x, 0), INK)
        c.image.putpixel((x, h - 1), INK)
    for y in range(h):
        c.image.putpixel((0, y), INK)
        c.image.putpixel((w - 1, y), INK)
    return c.image


# --------------------------------------------------------------------------
# Section headers
# --------------------------------------------------------------------------

def make_header(title: str, icon: Image.Image, seed: int) -> Image.Image:
    w, h = 320, 28
    c = Canvas(w, h)
    c.vertical_gradient(1, 1, w - 2, h - 2, [hex_color('35195e'), hex_color('241040'), hex_color('180a2e')],
                        steps=4)
    # Outline with cut corners.
    for x in range(2, w - 2):
        c.px(x, 0, INK)
        c.px(x, h - 1, INK)
    for y in range(2, h - 2):
        c.px(0, y, INK)
        c.px(w - 1, y, INK)
    for x, y in ((1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2)):
        c.image.putpixel((x, y), INK)
    c.hline(2, 1, w - 4, hex_color('6a43a8'))
    c.hline(2, h - 2, w - 4, hex_color('0f0620'))
    c.vline(1, 2, h - 4, hex_color('4f2e85'))
    c.vline(w - 2, 2, h - 4, hex_color('12082a'))

    text_width = BIG.width(title, 2)
    text_end = 32 + text_width

    def avoid(x, y):
        return x < text_end + 6

    starfield(c, seed, 70, (2, 2, w - 2, h - 2), twinkles=5, avoid=avoid)
    r = rng(seed * 7 + 1)
    x = text_end + 12
    while x < w - 26:
        alpha = max(60, 220 - int((x - text_end) * 0.9))
        rune(c, r.randrange(len(RUNES)), x, r.randrange(8, 16), hex_color('cfb2ff', alpha))
        x += r.randrange(9, 17)
    big_sparkle(c, w - 15, 13, 3)

    # Icon frame.
    c.rect(5, 3, 22, 22, INK)
    c.rect(6, 4, 20, 20, hex_color('120824'))
    c.hline(6, 4, 20, hex_color('9b7ad8'))
    c.vline(6, 4, 20, hex_color('9b7ad8'))
    c.hline(6, 23, 20, hex_color('4a2c80'))
    c.vline(25, 4, 20, hex_color('4a2c80'))
    c.blit(icon, 8, 6)

    draw_text(c, title, 32, 7, scale=2, fill=gradient_fill(CREAM_TOP, hex_color('dcc4ff')), outline=INK,
              shadow=SHADOW, shadow_offset=(0, 1))
    return c.image


# --------------------------------------------------------------------------
# Badges and pills
# --------------------------------------------------------------------------

def rounded_box(c: Canvas, x: int, y: int, w: int, h: int) -> None:
    """Dark outline with cut corners; the caller fills the inside."""
    c.rect(x + 1, y, w - 2, h, INK)
    c.rect(x, y + 1, w, h - 2, INK)


def make_badge(label: str, name: str, icon: Image.Image, fill: Color, dark: Color, text: Color,
               label_color: Color) -> Image.Image:
    content = max(SMALL.width(label), BIG.width(name))
    w, h = 22 + 5 + content + 5, 22
    c = Canvas(w, h)
    rounded_box(c, 0, 0, w, h)
    # Icon well.
    c.rect(1, 1, 20, 20, dark)
    c.hline(1, 1, 20, mix(dark, hex_color('ffffff'), 0.2))
    c.blit(icon, 3, 3)
    c.vline(21, 1, 20, INK)
    # Text area.
    c.rect(22, 1, w - 23, 20, fill)
    c.hline(22, 1, w - 23, mix(fill, hex_color('ffffff'), 0.4))
    c.hline(22, 20, w - 23, mix(fill, dark, 0.6))
    c.vline(w - 2, 2, 18, mix(fill, dark, 0.35))
    draw_text(c, label, 27, 4, font=SMALL, fill=label_color)
    shadow = mix(fill, dark, 0.8) if text[0] > 128 else None
    draw_text(c, name, 27, 11, fill=text, shadow=shadow, shadow_offset=(0, 1))
    return c.image


def make_pill(label: str, value: str, fill: Color, dark: Color, text: Color) -> Image.Image:
    lw, vw = BIG.width(label), BIG.width(value)
    w, h = 5 + lw + 5 + 1 + 5 + vw + 5 + 2, 15
    c = Canvas(w, h)
    rounded_box(c, 0, 0, w, h)
    split = 1 + 5 + lw + 5
    c.rect(1, 1, split - 1, h - 2, hex_color('2a1c3e'))
    c.hline(1, 1, split - 1, hex_color('4a3866'))
    c.vline(split, 1, h - 2, INK)
    c.rect(split + 1, 1, w - split - 2, h - 2, fill)
    c.hline(split + 1, 1, w - split - 2, mix(fill, hex_color('ffffff'), 0.4))
    c.hline(split + 1, h - 2, w - split - 2, mix(fill, dark, 0.6))
    draw_text(c, label, 6, 4, fill=hex_color('e4d4ff'))
    shadow = mix(fill, dark, 0.8) if text[0] > 128 else None
    draw_text(c, value, split + 6, 4, fill=text, shadow=shadow, shadow_offset=(0, 1))
    return c.image


BADGES = {
    'runs_on_fabric': ('RUNS ON', 'FABRIC', 'spool', 'dbc79a', '8a7350', '2a1f14', '6a5638'),
    'runs_on_forge': ('RUNS ON', 'FORGE', 'anvil', '5d6780', '2e3344', 'ffffff', 'c8cde0'),
    'runs_on_neoforge': ('RUNS ON', 'NEOFORGE', 'neoforge_anvil', 'e57a2c', '8a3e12', 'ffffff', 'ffe0c8'),
    'requires_balm': ('REQUIRES', 'BALM', 'balm', '4fae6e', '245c38', 'ffffff', 'd8f5e0'),
    'requires_fabric_api': ('REQUIRES ON FABRIC', 'FABRIC API', 'spool', 'c9b48a', '7a6440', '2a1f14',
                            '5e4c30'),
    'source_github': ('SOURCE ON', 'GITHUB', 'code', '3d4250', '1c1e26', 'ffffff', 'b8bcc8'),
    'download_curseforge': ('DOWNLOAD ON', 'CURSEFORGE', 'download_orange', 'eb6a32', '8f3414', 'ffffff',
                            'ffdccc'),
}

PILLS = {
    'minecraft': ('MINECRAFT', '1.20.1 * 1.21.1 * 26.1-26.4.1', '5ab552', '2c6a28', 'ffffff'),
    'loaders': ('LOADERS', 'FABRIC * FORGE * NEOFORGE', 'f0c040', '9a7414', '2a1f08'),
    'license': ('LICENSE', 'MIT', 'a070e8', '5a2fa0', 'ffffff'),
    'side': ('SIDE', 'CLIENT & SERVER', '45a8d0', '1f5f7f', 'ffffff'),
    'lts': ('LTS', '1.20.1 * 1.21.1 * 26.1 * 26.4', 'f39a2b', '8f4f10', 'ffffff'),
}

HEADERS = {
    'about': ('ABOUT', 'book'),
    'features': ('FEATURES', 'sparkle'),
    'enchantments': ('ENCHANTMENTS', 'sword'),
    'curses': ('CURSES', 'cursed_skull'),
    'whats_new': ("WHAT'S NEW", 'anvil'),
    'download': ('DOWNLOAD', 'download'),
    'versions': ('SUPPORTED VERSIONS', 'puzzle'),
    'building': ('BUILDING', 'code'),
    'license': ('LICENSE', 'scroll'),
    # New headers go last: each header's pattern is seeded by its position.
    'data_packs': ('DATA PACKS & MODS', 'puzzle'),
}


def main() -> None:
    OUT.mkdir(parents=True, exist_ok=True)

    icon = make_icon()
    save(icon, 'icon.png', 16)
    save_gif([make_icon(i) for i in range(ICON_FRAMES)], OUT / 'icon.gif', 16, 80)
    for target in ICON_TARGETS:
        if target.parent.exists():
            icon.resize((256, 256), Image.NEAREST).save(target, optimize=True)

    save(make_banner(), 'banner.png')

    for i, (key, (title, icon_name)) in enumerate(HEADERS.items()):
        save(make_header(title, sprites.SECTION_ICONS[icon_name](), 40 + i), f'headers/{key}.png')

    for key, (label, name, icon_name, fill, dark, text, label_color) in BADGES.items():
        image = make_badge(label, name, sprites.SECTION_ICONS[icon_name](), hex_color(fill), hex_color(dark),
                           hex_color(text), hex_color(label_color))
        save(image, f'badges/{key}.png')

    for key, (label, value, fill, dark, text) in PILLS.items():
        save(make_pill(label, value, hex_color(fill), hex_color(dark), hex_color(text)), f'badges/pill_{key}.png')

    for key, factory in sprites.ENCHANTMENT_ICONS.items():
        save(factory(), f'enchantments/{key}.png')

    print(f'Wrote images to {OUT.relative_to(ROOT)}')


if __name__ == '__main__':
    main()
