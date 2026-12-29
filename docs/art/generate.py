"""Generates every image used by the README and the CurseForge page.

    python docs/art/generate.py

Requires Pillow. Writes to docs/images/ and refreshes the mod icon in
each version's common resources. The output is deterministic, so running
it again only changes files whose drawing code changed.

The icon, the banner and the headers move. They are drawn frame by frame,
and frame 0 is the still picture: it is the PNG, and the first frame of the
GIF. Don't delete those PNGs, older versions of the CurseForge page load them.
"""

from __future__ import annotations

import itertools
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
FRAME_MS = 80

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


def save_moving(draw, name: str, frames: int, scale: int = SCALE) -> None:
    """Saves name.png, which is frame 0, and name.gif, which is the whole loop."""
    pictures = [draw(frame) for frame in range(frames)]
    save(pictures[0], f'{name}.png', scale)
    save_gif(pictures, OUT / f'{name}.gif', scale, FRAME_MS)


def save_gif(frames: list[Image.Image], path: Path, scale: int, delay: int) -> None:
    """Saves RGBA images as an endless GIF, scaled up. All frames share one palette, or colours would flicker."""
    seen, still = {}, 0
    for f in frames:
        for count, c in f.getcolors(f.width * f.height):
            if c[3]:
                seen[c] = seen.get(c, 0) + count
        still = still or len(seen)
    # The colours of the still picture come first, because those have to stay as they are.
    first = {c: i for i, c in enumerate(seen)}
    palette, index = shared_palette(sorted(seen, key=lambda c: (first[c] >= still, -seen[c], c)), still)
    # 0 is see-through: the corners, and in later frames also whatever did not change.
    indexed = [[index.get(p, 0) for p in zip(*[iter(f.tobytes())] * 4)] for f in frames]
    out = []
    for i, pixels in enumerate(indexed):
        if i:
            pixels = [0 if p == before else p for p, before in zip(pixels, indexed[i - 1])]
        image = Image.frombytes('P', frames[i].size, bytes(pixels))
        image.putpalette([0, 0, 0] + [v for c in palette for v in c[:3]])
        out.append(image.resize((image.width * scale, image.height * scale), Image.NEAREST))
    out[0].save(path, save_all=True, append_images=out[1:], duration=delay, loop=0, transparency=0, disposal=1,
                optimize=False)


def shared_palette(colors: list[Color], still: int) -> tuple[list[Color], dict[Color, int]]:
    """At most 255 colours, and the entry (from 1) of each of the given ones. If there are more, colours after the
    first `still` share the entry of an earlier one that looks nearly the same."""
    for apart in itertools.count(0, 2):
        same, palette = {}, []
        for i, c in enumerate(colors):
            near = min(palette, key=lambda p: math.dist(p, c)) if apart and (i >= still or still > 255) else None
            if near and math.dist(near, c) <= apart:
                same[c] = near
            else:
                same[c] = c
                palette.append(c)
        if len(palette) < 256:
            palette.sort()
            return palette, {c: palette.index(near) + 1 for c, near in same.items()}


# --------------------------------------------------------------------------
# Shared scenery
# --------------------------------------------------------------------------

def blink(frame: int, frames: int, number: int) -> int:
    """How far out a star is: 0 is fully lit, 3 is gone. Each star goes out once per loop, never on frame 0."""
    age = frame - 1 - number * 7 % (frames - 7)
    return (1, 2, 3, 3, 2, 1)[age] if frame and 0 <= age < 6 else 0


def starfield(canvas: Canvas, seed: int, count: int, area: tuple[int, int, int, int],
              twinkles: int = 0, avoid=None, frame: int = 0, frames: int = 24) -> None:
    r = rng(seed)
    x0, y0, x1, y1 = area
    for i in range(count):
        x, y = r.randrange(x0, x1), r.randrange(y0, y1)
        if avoid and avoid(x, y):
            continue
        color = r.choice(STAR_COLORS)
        alpha = r.choice([110, 170, 255])
        canvas.px(x, y, color[:3] + (alpha - alpha * blink(frame, frames, i) // 3,))
    for i in range(twinkles):
        x, y = r.randrange(x0 + 2, x1 - 2), r.randrange(y0 + 2, y1 - 2)
        if avoid and avoid(x, y):
            continue
        twinkle(canvas, x, y, r.choice([1, 1, 2]) - blink(frame, frames, i * 2 + 1))


def twinkle(canvas: Canvas, x: int, y: int, size: int = 1, color: Color = hex_color('e9dcff')) -> None:
    """A star with four arms. Size 0 is only its middle, and less is nothing at all."""
    if size >= 0:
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


def open_book(width: int, page_height: int, curve: int, seed: int, shine: float | None = None,
              turning: float = 0) -> Image.Image:
    """An open book with glowing enchanted script, outlined.

    shine is the column where a light runs over the script. turning is how far (0 to 1) a page is on its way from
    right to left; the picture gets higher for it, so place the book by its lower edge.
    """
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
                    color = r.choice(script)
                    lit = shine is not None and 0 <= shine - xx - row // 3 < 4
                    c.px(xx, tops[xx] + row, hex_color('e6c8ff') if lit else color)
                x += run + r.randrange(1, 3)
    if turning:
        c = turning_page(c, spine, tops, page_height, turning)
        height = c.height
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


def turning_page(book: Canvas, spine: float, tops: list[int], page_height: int, turning: float) -> Canvas:
    """The book with a page halfway in the air, and with room above it for that page."""
    room = 10
    c = Canvas(book.width, book.height + room)
    c.blit(book.image, 0, room)
    reach, rise = math.cos(turning * math.pi), math.sin(turning * math.pi)
    paper, edge = (hex_color(c) for c in (('fffaf0', 'd9ccab') if turning < 0.5 else ('e6dbc0', 'b8a888')))
    length = int(spine) - 1
    for step in range(length * 3 + 1):
        along = step / 3
        x = int(spine + along * reach - (reach < 0))
        curl = math.sin(along / length * math.pi)
        top = round(tops[int(spine) - 1] - along * rise * 0.8 - curl * 1.5)
        for y in range(top, top + page_height - 1):
            c.px(x, y + room, edge if along > length - 1 or y in (top, top + page_height - 2) else paper)
    return c


def big_sword(length: int, shift: float = 0) -> Image.Image:
    """A vertical, point-down enchanted sword with a purple glint. The glint is `shift` pixels further down."""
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
            if color[3] and (y - x - int(shift)) % 9 in (0, 1, 2):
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


BANNER_FRAMES = 48


def flowing_runes(c: Canvas, frame: int) -> None:
    """Runes that rise from the book. In one loop each of them moves on to the place of the second one after it."""
    r = rng(99)
    places = []
    for i in range(14):
        t = i / 13
        x = int(36 + t * 44 + r.randrange(-3, 4))
        y = int(50 - t * 34 - math.sin(t * math.pi) * 8 + r.randrange(-3, 4))
        places.append((r.randrange(len(RUNES)), x, y, int(250 - t * 150)))
    # They come out of the pages, and fade away at the other end.
    places = [(4, 38, 58, 0), (7, 41, 54, 0)] + places + [(1, 85, 7, 0), (8, 90, 4, 0)]
    for i in range(len(places) - 2):
        way = i + frame / BANNER_FRAMES * 2
        t = way % 1
        (glyph, *start), (next_glyph, *end) = places[int(way)], places[int(way) + 1]
        x, y, alpha = (round(a + (b - a) * t) for a, b in zip(start, end))
        rune(c, glyph if t < 0.5 else next_glyph, x, y, hex_color('e9d6ff', alpha))


def make_banner(frame: int = 0) -> Image.Image:
    """The banner. Frame 0 is the still one, the others are only for banner.gif."""
    w, h = 320, 112
    turn = frame / BANNER_FRAMES * math.tau
    c = Canvas(w, h)
    c.vertical_gradient(0, 0, w, h, [hex_color('0c0619'), hex_color('1f0f3d'), hex_color('3d1d68'),
                                      hex_color('5a2a8a')], steps=9)
    glow(c, 160, 44, 74, hex_color('7c46c8'), 0.55, squash=0.55)
    title_box = (84, 8, 236, 92)

    def avoid(x, y):
        return title_box[0] <= x <= title_box[2] and title_box[1] <= y <= title_box[3]

    starfield(c, 3, 140, (0, 0, w, 80), twinkles=12, avoid=avoid, frame=frame, frames=BANNER_FRAMES)
    big_sparkle(c, 300, 12, SPARKLE[frame % 24])
    big_sparkle(c, 70, 9, SPARKLE[(frame + 9) % 24] - 1)
    big_sparkle(c, 248, 26, SPARKLE[(frame + 20) % 24] - 1)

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
        # A light runs around: to the right over the upper runes, and back over the lower ones.
        upper, lower = (max(0, 3 - abs(frame - lit)) / 3 for lit in (8 + i * 3, 41 - i * 3))
        rune(c, i + 2, rx, altar_y + 9, mix(rune_glow, hex_color('ffffff'), upper))
        rune(c, i + 5, rx, altar_y + 16, mix(hex_color('8f62d8'), hex_color('f1e2ff'), lower))
    for corner in (altar_x - 1, altar_x + 42):
        c.rect(corner, altar_y - 3, 5, 3, INK)
        c.rect(corner + 1, altar_y - 2, 3, 2, hex_color('7af0f5'))
        c.px(corner + 1, altar_y - 2, hex_color('e0ffff'))
    pulse = (1 - math.cos(turn * 2)) / 2
    glow(c, 41, 56, 22 + round(3 * pulse), hex_color('b884ff'), 0.55)
    # The book floats, a light runs over its script, and once per loop a page turns.
    book = open_book(30, 11, 4, 5, shine=frame * 1.5 - 4, turning=max(0, min(1, (frame - 27) / 9)) % 1)
    book = book.crop(book.getbbox())
    c.blit(book, 41 - book.width // 2, altar_y - 6 - book.height - round(1.4 * math.sin(turn)))
    flowing_runes(c, frame)

    # Right: sword in a stone.
    stone, stone_light, stone_dark = hex_color('6d6488'), hex_color('968bb4'), hex_color('453d5e')
    sx = 276
    glow(c, sx, 54, 24 + round(3 * pulse), hex_color('d070ff'), 0.4, squash=0.9)
    # Loose magic that rises along the blade.
    for i, dx in enumerate((-9, 8, -13, 11, -6, 14)):
        age = frame - 2 - i * 5
        if 0 <= age < 20:
            c.px(sx + dx + age // 5 % 2, 72 - age * 3 // 2, hex_color('f0c8ff', 255 - 10 * age))
    sword_img = big_sword(56, frame * 27 / BANNER_FRAMES)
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
    twinkle(c, sx - 12, 40, 2 - blink(frame, BANNER_FRAMES, 1))
    twinkle(c, sx + 13, 50, 1 - blink(frame, BANNER_FRAMES, 3))
    twinkle(c, sx + 9, 32, 1 - blink(frame, BANNER_FRAMES, 5))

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

HEADER_FRAMES = 24


def make_header(title: str, icon: Image.Image, seed: int, frame: int = 0) -> Image.Image:
    """A section header. Frame 0 is the still one, the others are only for the GIF."""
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

    starfield(c, seed, 70, (2, 2, w - 2, h - 2), twinkles=5, avoid=avoid, frame=frame, frames=HEADER_FRAMES)
    r = rng(seed * 7 + 1)
    x = text_end + 12
    while x < w - 26:
        alpha = max(60, 220 - int((x - text_end) * 0.9))
        # A wave of magic runs from the title to the sparkle: the runes hop and light up.
        lit = max(0, 3 - abs(frame - 3 - (x - text_end) * 15 // (w - text_end))) if frame else 0
        rune(c, r.randrange(len(RUNES)), x, r.randrange(8, 16) - (lit > 1),
             mix(hex_color('cfb2ff', alpha), hex_color('f6ecff'), lit / 4))
        x += r.randrange(9, 17)
    big_sparkle(c, w - 15, 13, {17: 4, 18: 5, 19: 5, 20: 4, 21: 4, 7: 2, 8: 2, 9: 2, 10: 2}.get(frame, 3))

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

    save_moving(make_icon, 'icon', ICON_FRAMES, 16)
    for target in ICON_TARGETS:
        if target.parent.exists():
            make_icon().resize((256, 256), Image.NEAREST).save(target, optimize=True)

    save_moving(make_banner, 'banner', BANNER_FRAMES)

    for i, (key, (title, icon_name)) in enumerate(HEADERS.items()):
        save_moving(lambda frame: make_header(title, sprites.moving_icon(icon_name, frame), 40 + i, frame),
                    f'headers/{key}', HEADER_FRAMES)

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
