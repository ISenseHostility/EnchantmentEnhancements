"""Tiny pixel-art toolkit used by generate.py.

Everything is drawn at a low "base" resolution and upscaled with
nearest-neighbour sampling, so every image keeps crisp, square pixels.
"""

from __future__ import annotations

import random

from PIL import Image

Color = tuple[int, int, int, int]


def hex_color(value: str, alpha: int = 255) -> Color:
    value = value.lstrip('#')
    return int(value[0:2], 16), int(value[2:4], 16), int(value[4:6], 16), alpha


def mix(a: Color, b: Color, t: float) -> Color:
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(4))  # type: ignore[return-value]


TRANSPARENT: Color = (0, 0, 0, 0)

# 4x4 Bayer matrix, used for dithered gradients.
BAYER4 = [
    [0, 8, 2, 10],
    [12, 4, 14, 6],
    [3, 11, 1, 9],
    [15, 7, 13, 5],
]


# --------------------------------------------------------------------------
# Fonts
# --------------------------------------------------------------------------

FONT_5X7 = {
    'A': ['.###.', '#...#', '#...#', '#####', '#...#', '#...#', '#...#'],
    'B': ['####.', '#...#', '#...#', '####.', '#...#', '#...#', '####.'],
    'C': ['.###.', '#...#', '#....', '#....', '#....', '#...#', '.###.'],
    'D': ['####.', '#...#', '#...#', '#...#', '#...#', '#...#', '####.'],
    'E': ['#####', '#....', '#....', '####.', '#....', '#....', '#####'],
    'F': ['#####', '#....', '#....', '####.', '#....', '#....', '#....'],
    'G': ['.###.', '#...#', '#....', '#.###', '#...#', '#...#', '.####'],
    'H': ['#...#', '#...#', '#...#', '#####', '#...#', '#...#', '#...#'],
    'I': ['###', '.#.', '.#.', '.#.', '.#.', '.#.', '###'],
    'J': ['..###', '...#.', '...#.', '...#.', '#..#.', '#..#.', '.##..'],
    'K': ['#...#', '#..#.', '#.#..', '##...', '#.#..', '#..#.', '#...#'],
    'L': ['#....', '#....', '#....', '#....', '#....', '#....', '#####'],
    'M': ['#...#', '##.##', '#.#.#', '#.#.#', '#...#', '#...#', '#...#'],
    'N': ['#...#', '##..#', '#.#.#', '#..##', '#...#', '#...#', '#...#'],
    'O': ['.###.', '#...#', '#...#', '#...#', '#...#', '#...#', '.###.'],
    'P': ['####.', '#...#', '#...#', '####.', '#....', '#....', '#....'],
    'Q': ['.###.', '#...#', '#...#', '#...#', '#.#.#', '#..#.', '.##.#'],
    'R': ['####.', '#...#', '#...#', '####.', '#.#..', '#..#.', '#...#'],
    'S': ['.####', '#....', '#....', '.###.', '....#', '....#', '####.'],
    'T': ['#####', '..#..', '..#..', '..#..', '..#..', '..#..', '..#..'],
    'U': ['#...#', '#...#', '#...#', '#...#', '#...#', '#...#', '.###.'],
    'V': ['#...#', '#...#', '#...#', '#...#', '#...#', '.#.#.', '..#..'],
    'W': ['#...#', '#...#', '#...#', '#.#.#', '#.#.#', '##.##', '#...#'],
    'X': ['#...#', '#...#', '.#.#.', '..#..', '.#.#.', '#...#', '#...#'],
    'Y': ['#...#', '#...#', '.#.#.', '..#..', '..#..', '..#..', '..#..'],
    'Z': ['#####', '....#', '...#.', '..#..', '.#...', '#....', '#####'],
    '0': ['.###.', '#...#', '#..##', '#.#.#', '##..#', '#...#', '.###.'],
    '1': ['.#.', '##.', '.#.', '.#.', '.#.', '.#.', '###'],
    '2': ['.###.', '#...#', '....#', '..##.', '.#...', '#....', '#####'],
    '3': ['####.', '....#', '....#', '.###.', '....#', '....#', '####.'],
    '4': ['...#.', '..##.', '.#.#.', '#..#.', '#####', '...#.', '...#.'],
    '5': ['#####', '#....', '####.', '....#', '....#', '#...#', '.###.'],
    '6': ['.###.', '#....', '#....', '####.', '#...#', '#...#', '.###.'],
    '7': ['#####', '....#', '...#.', '..#..', '..#..', '..#..', '..#..'],
    '8': ['.###.', '#...#', '#...#', '.###.', '#...#', '#...#', '.###.'],
    '9': ['.###.', '#...#', '#...#', '.####', '....#', '....#', '.###.'],
    '.': ['.', '.', '.', '.', '.', '.', '#'],
    ',': ['..', '..', '..', '..', '..', '.#', '#.'],
    ':': ['.', '.', '#', '.', '.', '#', '.'],
    '-': ['...', '...', '...', '###', '...', '...', '...'],
    '/': ['....#', '...#.', '...#.', '..#..', '.#...', '.#...', '#....'],
    '&': ['.##..', '#..#.', '#.#..', '.#...', '#.#.#', '#..#.', '.##.#'],
    "'": ['#', '#', '.', '.', '.', '.', '.'],
    '!': ['#', '#', '#', '#', '#', '.', '#'],
    '?': ['.###.', '#...#', '....#', '..##.', '..#..', '.....', '..#..'],
    '(': ['.#', '#.', '#.', '#.', '#.', '#.', '.#'],
    ')': ['#.', '.#', '.#', '.#', '.#', '.#', '#.'],
    '+': ['.....', '..#..', '..#..', '#####', '..#..', '..#..', '.....'],
    '*': ['.', '.', '.', '#', '.', '.', '.'],  # middle dot
    ' ': ['...', '...', '...', '...', '...', '...', '...'],
}

FONT_3X5 = {
    'A': ['.#.', '#.#', '###', '#.#', '#.#'],
    'B': ['##.', '#.#', '##.', '#.#', '##.'],
    'C': ['.##', '#..', '#..', '#..', '.##'],
    'D': ['##.', '#.#', '#.#', '#.#', '##.'],
    'E': ['###', '#..', '##.', '#..', '###'],
    'F': ['###', '#..', '##.', '#..', '#..'],
    'G': ['.##', '#..', '#.#', '#.#', '.##'],
    'H': ['#.#', '#.#', '###', '#.#', '#.#'],
    'I': ['###', '.#.', '.#.', '.#.', '###'],
    'J': ['..#', '..#', '..#', '#.#', '.#.'],
    'K': ['#.#', '#.#', '##.', '#.#', '#.#'],
    'L': ['#..', '#..', '#..', '#..', '###'],
    'M': ['#...#', '##.##', '#.#.#', '#...#', '#...#'],
    'N': ['#..#', '##.#', '#.##', '#..#', '#..#'],
    'O': ['.#.', '#.#', '#.#', '#.#', '.#.'],
    'P': ['##.', '#.#', '##.', '#..', '#..'],
    'Q': ['.#.', '#.#', '#.#', '##.', '.##'],
    'R': ['##.', '#.#', '##.', '#.#', '#.#'],
    'S': ['.##', '#..', '.#.', '..#', '##.'],
    'T': ['###', '.#.', '.#.', '.#.', '.#.'],
    'U': ['#.#', '#.#', '#.#', '#.#', '###'],
    'V': ['#.#', '#.#', '#.#', '#.#', '.#.'],
    'W': ['#...#', '#...#', '#.#.#', '##.##', '#...#'],
    'X': ['#.#', '#.#', '.#.', '#.#', '#.#'],
    'Y': ['#.#', '#.#', '.#.', '.#.', '.#.'],
    'Z': ['###', '..#', '.#.', '#..', '###'],
    '0': ['###', '#.#', '#.#', '#.#', '###'],
    '1': ['.#.', '##.', '.#.', '.#.', '###'],
    '2': ['##.', '..#', '.#.', '#..', '###'],
    '3': ['##.', '..#', '.#.', '..#', '##.'],
    '4': ['#.#', '#.#', '###', '..#', '..#'],
    '5': ['###', '#..', '##.', '..#', '##.'],
    '6': ['.##', '#..', '###', '#.#', '###'],
    '7': ['###', '..#', '.#.', '.#.', '.#.'],
    '8': ['###', '#.#', '###', '#.#', '###'],
    '9': ['###', '#.#', '###', '..#', '##.'],
    '.': ['.', '.', '.', '.', '#'],
    '-': ['...', '...', '###', '...', '...'],
    '*': ['.', '.', '#', '.', '.'],
    ' ': ['..', '..', '..', '..', '..'],
}


class Font:
    def __init__(self, glyphs: dict[str, list[str]], spacing: int = 1):
        self.glyphs = glyphs
        self.spacing = spacing
        self.height = len(next(iter(glyphs.values())))

    def glyph(self, char: str) -> list[str]:
        return self.glyphs.get(char.upper(), self.glyphs['?'] if '?' in self.glyphs else self.glyphs[' '])

    def width(self, text: str, scale: int = 1) -> int:
        if not text:
            return 0
        total = sum(len(self.glyph(c)[0]) for c in text) + self.spacing * (len(text) - 1)
        return total * scale

    def mask(self, text: str, scale: int = 1) -> Image.Image:
        """Returns an 'L' image: 255 where the text has ink."""
        image = Image.new('L', (max(1, self.width(text, scale)), self.height * scale), 0)
        x = 0
        for char in text:
            rows = self.glyph(char)
            for gy, row in enumerate(rows):
                for gx, cell in enumerate(row):
                    if cell == '#':
                        for sy in range(scale):
                            for sx in range(scale):
                                image.putpixel((x + gx * scale + sx, gy * scale + sy), 255)
            x += (len(rows[0]) + self.spacing) * scale
        return image


BIG = Font(FONT_5X7)
SMALL = Font(FONT_3X5)


# --------------------------------------------------------------------------
# Canvas
# --------------------------------------------------------------------------

class Canvas:
    def __init__(self, width: int, height: int, background: Color = TRANSPARENT):
        self.image = Image.new('RGBA', (width, height), background)
        self.width = width
        self.height = height

    def px(self, x: int, y: int, color: Color) -> None:
        if 0 <= x < self.width and 0 <= y < self.height:
            if color[3] == 255:
                self.image.putpixel((x, y), color)
            elif color[3] > 0:
                base = self.image.getpixel((x, y))
                a = color[3] / 255
                self.image.putpixel((x, y), (
                    round(base[0] * (1 - a) + color[0] * a),
                    round(base[1] * (1 - a) + color[1] * a),
                    round(base[2] * (1 - a) + color[2] * a),
                    max(base[3], color[3]),
                ))

    def get(self, x: int, y: int) -> Color:
        return self.image.getpixel((x, y))

    def rect(self, x: int, y: int, w: int, h: int, color: Color) -> None:
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                self.px(xx, yy, color)

    def hline(self, x: int, y: int, w: int, color: Color) -> None:
        self.rect(x, y, w, 1, color)

    def vline(self, x: int, y: int, h: int, color: Color) -> None:
        self.rect(x, y, 1, h, color)

    def line(self, x0: int, y0: int, x1: int, y1: int, color: Color) -> None:
        dx, dy = abs(x1 - x0), -abs(y1 - y0)
        sx, sy = (1 if x0 < x1 else -1), (1 if y0 < y1 else -1)
        err = dx + dy
        while True:
            self.px(x0, y0, color)
            if x0 == x1 and y0 == y1:
                break
            e2 = 2 * err
            if e2 >= dy:
                err += dy
                x0 += sx
            if e2 <= dx:
                err += dx
                y0 += sy

    def blit(self, sprite: Image.Image, x: int, y: int) -> None:
        for sy in range(sprite.height):
            for sx in range(sprite.width):
                color = sprite.getpixel((sx, sy))
                if color[3]:
                    self.px(x + sx, y + sy, color)

    def mask_fill(self, mask: Image.Image, x: int, y: int, color_at) -> None:
        """Paints every inked pixel of mask; color_at(mx, my) gives the colour."""
        for my in range(mask.height):
            for mx in range(mask.width):
                if mask.getpixel((mx, my)):
                    self.px(x + mx, y + my, color_at(mx, my))

    def vertical_gradient(self, x: int, y: int, w: int, h: int, stops: list[Color], dither: bool = True,
                          steps: int | None = None) -> None:
        """Banded, Bayer-dithered gradient: looks hand-pixelled instead of smooth."""
        bands = steps or (len(stops) - 1) * 3
        for yy in range(h):
            t = yy / max(1, h - 1)
            pos = t * bands
            band = int(pos)
            frac = pos - band
            for xx in range(w):
                threshold = (BAYER4[(y + yy) % 4][(x + xx) % 4] + 0.5) / 16
                level = band + (1 if dither and frac > threshold else 0)
                level = min(level, bands)
                self.px(x + xx, y + yy, sample_stops(stops, level / bands))

    def scaled(self, scale: int) -> Image.Image:
        return self.image.resize((self.width * scale, self.height * scale), Image.NEAREST)


def sample_stops(stops: list[Color], t: float) -> Color:
    if t <= 0:
        return stops[0]
    if t >= 1:
        return stops[-1]
    seg = t * (len(stops) - 1)
    i = int(seg)
    return mix(stops[i], stops[i + 1], seg - i)


def outline_mask(mask: Image.Image, diagonal: bool = True) -> Image.Image:
    """Grows a mask by one pixel; returns only the new ring."""
    w, h = mask.size
    out = Image.new('L', (w + 2, h + 2), 0)
    grown = Image.new('L', (w + 2, h + 2), 0)
    neighbours = [(-1, 0), (1, 0), (0, -1), (0, 1)]
    if diagonal:
        neighbours += [(-1, -1), (1, -1), (-1, 1), (1, 1)]
    for y in range(h):
        for x in range(w):
            if mask.getpixel((x, y)):
                for dx, dy in neighbours + [(0, 0)]:
                    grown.putpixel((x + 1 + dx, y + 1 + dy), 255)
    for y in range(h + 2):
        for x in range(w + 2):
            inside = 0 < x <= w and 0 < y <= h and mask.getpixel((x - 1, y - 1))
            if grown.getpixel((x, y)) and not inside:
                out.putpixel((x, y), 255)
    return out


def draw_text(canvas: Canvas, text: str, x: int, y: int, font: Font = BIG, scale: int = 1,
              fill=None, outline: Color | None = None, shadow: Color | None = None,
              shadow_offset: tuple[int, int] = (0, 1)) -> int:
    """Draws text with optional outline and drop shadow. Returns its width.

    fill is a colour or a callable (mx, my, mask_height) -> colour for gradients.
    """
    mask = font.mask(text, scale)
    color_at = (lambda mx, my: fill(mx, my, mask.height)) if callable(fill) else (lambda mx, my: fill)
    if shadow is not None:
        base = outline_mask(mask) if outline is not None else None
        sx, sy = shadow_offset
        if base is not None:
            canvas.mask_fill(base, x - 1 + sx, y - 1 + sy, lambda *_: shadow)
        canvas.mask_fill(mask, x + sx, y + sy, lambda *_: shadow)
    if outline is not None:
        canvas.mask_fill(outline_mask(mask), x - 1, y - 1, lambda *_: outline)
    canvas.mask_fill(mask, x, y, color_at)
    return mask.width


def sprite(rows: list[str], palette: dict[str, Color]) -> Image.Image:
    width = max(len(r) for r in rows)
    image = Image.new('RGBA', (width, len(rows)), TRANSPARENT)
    for y, row in enumerate(rows):
        for x, char in enumerate(row):
            if char not in ('.', ' '):
                image.putpixel((x, y), palette[char])
    return image


def recolor(image: Image.Image, mapping: dict[Color, Color]) -> Image.Image:
    out = image.copy()
    for y in range(out.height):
        for x in range(out.width):
            color = out.getpixel((x, y))
            if color in mapping:
                out.putpixel((x, y), mapping[color])
    return out


def mirror(image: Image.Image) -> Image.Image:
    return image.transpose(Image.FLIP_LEFT_RIGHT)


def rng(seed: int) -> random.Random:
    return random.Random(seed)
