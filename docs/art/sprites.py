"""Hand-placed sprites for the README / mod page artwork.

Icons are drawn without an outline: finish() adds the dark outline and
centres them on a 16x16 tile. Digits in a sprite are "overlay" pixels
(sparks, motion lines) that are painted after the outline, so they stay thin.
"""

from __future__ import annotations

import math

from PIL import Image

from pixelart import TRANSPARENT, hex_color, mix, outline_mask, sprite, recolor

PALETTE = {
    'k': hex_color('1b1024'),  # outline
    'w': hex_color('ffffff'),
    'W': hex_color('d9d3e6'),
    'g': hex_color('9b93ad'),
    'G': hex_color('5d556e'),
    'd': hex_color('3a3348'),
    'r': hex_color('e04848'),
    'R': hex_color('9a2433'),
    'p': hex_color('ff9a9a'),
    'o': hex_color('f39a2b'),
    'O': hex_color('b05a1c'),
    'y': hex_color('ffd94a'),
    'Y': hex_color('d19a1f'),
    'l': hex_color('fff3b0'),
    'n': hex_color('5ccb5c'),
    'N': hex_color('2e8040'),
    'm': hex_color('b4ec6a'),
    'b': hex_color('4b8df0'),
    'B': hex_color('2c4fa3'),
    'c': hex_color('8ff0f5'),
    'C': hex_color('2fb0c2'),
    'i': hex_color('dff8ff'),
    'v': hex_color('a166f0'),
    'V': hex_color('5e2fa3'),
    'u': hex_color('d9bcff'),
    'U': hex_color('f070e0'),
    'e': hex_color('9a6430'),
    'E': hex_color('5e3b1c'),
    't': hex_color('dcb47c'),
    's': hex_color('f2ead4'),
    'S': hex_color('c9bc9c'),
    # overlay colours (no outline)
    '1': hex_color('c8bde0'),
    '2': hex_color('8ff0f5'),
    '3': hex_color('ffd94a'),
    '4': hex_color('f39a2b'),
    '5': hex_color('ffffff'),
    '6': hex_color('f070e0'),
}
OUTLINE = PALETTE['k']


def finish(rows: list[str], size: int = 16) -> Image.Image:
    """Outlines a sprite (digits excluded) and centres it on a size x size tile."""
    width = max(len(r) for r in rows)
    rows = [r.ljust(width, '.') for r in rows]
    body_rows = [''.join('.' if ch.isdigit() else ch for ch in r) for r in rows]
    overlay_rows = [''.join(ch if ch.isdigit() else '.' for ch in r) for r in rows]
    body = sprite(body_rows, PALETTE)
    overlay = sprite(overlay_rows, PALETTE)

    alpha = body.getchannel('A').point(lambda a: 255 if a else 0)
    ring = outline_mask(alpha)
    outlined = Image.new('RGBA', (width + 2, len(rows) + 2), TRANSPARENT)
    for y in range(ring.height):
        for x in range(ring.width):
            if ring.getpixel((x, y)):
                outlined.putpixel((x, y), OUTLINE)
    outlined.alpha_composite(body, (1, 1))
    outlined.alpha_composite(overlay, (1, 1))

    bbox = outlined.getbbox()
    cropped = outlined.crop(bbox)
    tile = Image.new('RGBA', (size, size), TRANSPARENT)
    tile.alpha_composite(cropped, ((size - cropped.width) // 2, (size - cropped.height + 1) // 2))
    return tile


def grid(width: int, height: int) -> list[list[str]]:
    return [['.'] * width for _ in range(height)]


def rows_of(cells: list[list[str]]) -> list[str]:
    return [''.join(r) for r in cells]


# --------------------------------------------------------------------------
# Enchantment icons
# --------------------------------------------------------------------------

def skull() -> list[str]:
    return [
        '...wwssssss...',
        '.wwsssssssssS.',
        '.wssssssssssS.',
        '.ssssssssssSS.',
        '.skkkksskkkkS.',
        '.skkkksskkkkS.',
        '.sskksssskkSS.',
        '.ssssskksssSS.',
        '..ssssssssSS..',
        '..ssssssssSS..',
        '...sksksksS...',
        '...SSSSSSSS...',
    ]


def cracked_heart() -> list[str]:
    return [
        '.rrr.....rrr.',
        'rpprrr.rrrrrR',
        'rpwrrrkrrrrrR',
        'rprrrrrkrrrRR',
        'rrrrrrkrrrrRR',
        '.rrrrrrkrrRR.',
        '..rrrrkrrRR..',
        '...rrrrrRR...',
        '....rrrRR....',
        '.....rRR.....',
        '......R......',
    ]


def heart() -> list[str]:
    return [row.replace('k', 'r') for row in cracked_heart()]


def boot() -> list[str]:
    return [
        '....ttttt.....',
        '....eeeeE.....',
        '....eeeeE..11.',
        '....eeeeE.....',
        '....eeeeE.111.',
        '....eeeeE.....',
        '...eeeeeE..11.',
        '..eeeteeE.....',
        '.eeeeeeeE.111.',
        'eeeeeeeeE.....',
        'EEEEEEEEE.....',
    ]


def slimeball() -> list[str]:
    return [
        '...1..1..1....',
        '...1..1..1....',
        '......1.......',
        '..............',
        '.....nnnn.....',
        '....mmnnnn....',
        '...mwmnnnnN...',
        '...mmnnnnnN...',
        '...nnnnnnnN...',
        '...nnnnnnNN...',
        '....nnnNNN....',
        '.....NNNN.....',
    ]


def hourglass() -> list[str]:
    half = [
        'EEEEE',
        'ttttt',
        '.ciii',
        '.ciyy',
        '..cyy',
        '...cy',
        '....y',
        '...ci',
        '..ciy',
        '.ciyy',
        '.cyyy',
        'ttttt',
        'EEEEE',
    ]
    return [row + row[::-1] for row in half]


def explosive_arrow() -> list[str]:
    return [
        '..4.....3..4..',
        '......3.yo....',
        '..4...oyyyo.3.',
        '.....oyllly...',
        '...3.yllwlyo4.',
        '.....oylllyo..',
        '.....Wgoyyo.3.',
        '....eWg..o....',
        '...e.g....4...',
        '..e...........',
        '.e............',
        'WW............',
        'gW............',
    ]


def snowflake() -> list[str]:
    cells = grid(13, 13)
    c = 6
    for d in range(1, 7):
        for dx, dy in ((0, 1), (0, -1), (1, 0), (-1, 0)):
            cells[c + dy * d][c + dx * d] = 'i' if d == 6 else 'c'
    for d in range(1, 5):
        for dx, dy in ((1, 1), (1, -1), (-1, 1), (-1, -1)):
            cells[c + dy * d][c + dx * d] = 'C' if d < 4 else 'c'
    for d, spread in ((4, 1),):
        for dx, dy in ((0, 1), (0, -1), (1, 0), (-1, 0)):
            bx, by = c + dx * d, c + dy * d
            for s in (-spread, spread):
                cells[by + dx * s + dy][bx + dy * s + dx] = 'c'
    cells[c][c] = 'w'
    return rows_of(cells)


def magic_shield() -> list[str]:
    return [
        'uuuuuuuuuuuuV',
        'uvvvvvvvvvvvV',
        'uvvvvvyvvvvvV',
        'uvvvvvlvvvvvV',
        'uvvvvylyvvvvV',
        'uvvyylwlyyvvV',
        'uvvvvylyvvvvV',
        'uvvvvvlvvvvvV',
        '.uvvvvyvvvvV.',
        '..uvvvvvvvV..',
        '...uvvvvvV...',
        '....uvvvV....',
        '.....uvV.....',
        '......V......',
    ]


def lightning() -> list[str]:
    return [
        '.....lyyyy',
        '....lyyyY.',
        '...lyyyY..',
        '..lyyyY...',
        '.lyyyyyyyY',
        'lyyyyyyyY.',
        '....lyyY..',
        '...lyyY...',
        '...lyY....',
        '..lyY.....',
        '..yY......',
        '.yY.......',
    ]


def mirror() -> list[str]:
    return [
        '....yyyy....',
        '..yyiiiiyy..',
        '.yiiwiiiccY.',
        '.yiwiicccCY.',
        'yiwiiccccCCY',
        'yiiicccwcCCY',
        'yiiccwccCCCY',
        'yiicwccCCCCY',
        'yicccccCCCCY',
        'yccccCCCCCCY',
        '.YccCCCCCCY.',
        '.YcCCCCCCCY.',
        '..YYCCCCYY..',
        '....YYYY....',
    ]


def ghost() -> list[str]:
    return [
        '...wwwwww.....',
        '..wwwwwwwW..2.',
        '.wwwwwwwwwW.2.',
        '.wwkkwwkkwW...',
        '.wwkkwwkkwW.2.',
        '.wwwwwwwwwW...',
        '.wwwwkkwwwW...',
        '.wwwkWWkwwW...',
        '.wwwwkkwwwW...',
        '.wwwwwwwwWW...',
        '.wwwwwwwwWW...',
        '.wW.wwW.wWW...',
        '.W...W...W....',
    ]


def sickle() -> list[str]:
    cells = grid(14, 14)
    for y in range(14):
        for x in range(14):
            outer = (x - 7.0) ** 2 + (y - 7.5) ** 2 <= 6.5 ** 2
            inner = (x - 7.8) ** 2 + (y - 9.2) ** 2 <= 5.4 ** 2
            if outer and not inner and y <= 8 and x >= 2:
                edge = (x - 7.0) ** 2 + (y - 7.5) ** 2 >= 5.6 ** 2
                cells[y][x] = 'W' if edge else 'g'
    cells[8][13] = '.'
    for y, x in ((8, 2), (9, 2), (10, 1), (11, 1), (12, 0), (13, 0)):
        cells[y][x] = 'e'
        cells[y][x + 1] = 'E'
    cells[8][2] = 'G'
    cells[8][3] = 'G'
    return rows_of(cells)


def bomb() -> list[str]:
    cells = grid(14, 14)
    cx, cy, r = 5.5, 8.5, 5.2
    for y in range(14):
        for x in range(12):
            d = math.hypot(x - cx, y - cy)
            if d <= r:
                if math.hypot(x - 3.5, y - 6.5) < 1.3:
                    cells[y][x] = 'W'
                elif math.hypot(x - 4.0, y - 7.0) < 2.6:
                    cells[y][x] = 'g'
                elif x + y > cx + cy + 3:
                    cells[y][x] = 'd'
                else:
                    cells[y][x] = 'G'
    for x in range(4, 8):
        cells[3][x] = 'g'
    cells[2][7] = 'e'
    cells[1][8] = 'e'
    cells[0][9] = '3'
    cells[0][11] = '4'
    cells[1][10] = '3'
    cells[0][13] = '3'
    cells[2][12] = '4'
    return rows_of(cells)


def eye_fading() -> list[str]:
    return [
        '....wwwww....',
        '..wwwwwwwww..',
        '.wwwwvvvwwww.',
        'wwwwvVkVvwwww',
        'wwwwvkkkvwwww',
        'wwwwvVkVvwwww',
        '.wwwwvvvwwww.',
        '..wwwwwwwww..',
        '....wwwww....',
    ]


def flame() -> list[str]:
    return [
        '....o.......',
        '....oo......',
        '...ooo...o..',
        '...oyoo..oo.',
        '..ooyyoo.oo.',
        '.rooyyyooooo',
        '.roylllyooor',
        'rroylwlyoorr',
        'rooyllllyoor',
        'rooylllllyor',
        '.rooyyyyyoor',
        '..rroooooor.',
        '....rrrrr...',
    ]


def gold_ingot() -> list[str]:
    return [
        '..........3...',
        '.........353..',
        '....llllll3...',
        '...lwlllllll..',
        '..YYYYYYYYYY..',
        '.yyyyyyyyyyyY.',
        '.ylyyyyyyyyyY.',
        'yyyyyyyyyyyyYY',
        'OOOOOOOOOOOOOO',
    ]


def rusty_gear() -> list[str]:
    cells = grid(14, 14)
    cx = cy = 6.5
    for y in range(14):
        for x in range(14):
            dx, dy = x - cx, y - cy
            d = math.hypot(dx, dy)
            angle = math.atan2(dy, dx)
            tooth = (math.cos(angle * 8) > 0.35) and d <= 6.8
            if (d <= 5.0 or tooth) and d > 1.6:
                shade = dx + dy
                cells[y][x] = 'o' if shade < -2 else ('O' if shade < 3 else 'E')
    for x, y in ((4, 3), (9, 5), (3, 8), (8, 9), (10, 8), (5, 10)):
        if cells[y][x] != '.':
            cells[y][x] = 'e'
    return rows_of(cells)


def weight() -> list[str]:
    return [
        '...gggggg...',
        '..g......G..',
        '..g......G..',
        '..gG....dG..',
        '.WWggggggGd.',
        'WggggggggGGd',
        'WgWWgggggGGd',
        'WgWggggggGGd',
        'WggggggggGGd',
        'gggggggggGdd',
        '.gGGGGGGGdd.',
        '..dddddddd..',
    ]


def furnace() -> list[str]:
    return [
        'WWWWWWWWWWWW',
        'WgggggggggGG',
        'WgGddddddGGG',
        'WgGddddddGGG',
        'WgggggggggGG',
        'WGGGGGGGGGGG',
        'WggkkkkkkgGG',
        'WgkkkokkkkGG',
        'WgkkookokkGG',
        'WgkoyyookkGG',
        'WgkoylyyokGG',
        'GGGGGGGGGGGG',
    ]


def axe() -> list[str]:
    return [
        '......WW......',
        '.....WWWW.....',
        '....WWWggW.t..',
        '...WWWggggte..',
        '...WWgggGte...',
        '...WgggGte....',
        '....WGGteG....',
        '.....GteGGG...',
        '.....te.GG....',
        '....te........',
        '...te.........',
        '..te..........',
        '.te...........',
        '.E............',
    ]


def deflecting_shield() -> list[str]:
    return [
        '......WWWWWWW.',
        '......WttettG.',
        '.....3WttettG.',
        '..W...WttettG.',
        '.Wg..3WteWtgG.',
        'WWeeteWtWWggG.',
        '.Wg..3WtWWggG.',
        '..W...WteggtG.',
        '.....3WttettG.',
        '......WttettG.',
        '......WttettG.',
        '.......WtetG..',
        '........WtG...',
        '.........G....',
    ]


def glowing_mob() -> list[str]:
    return [
        '..3333333333..',
        '.3kkkkkkkkkk3.',
        '3kmnnnnnnnnNk3',
        '3knnnnnnnnnNk3',
        '3knddnnnnddNk3',
        '3knddnnnnddNk3',
        '3knnnnddnnnNk3',
        '3knnnddddnnNk3',
        '3knnnddddnnNk3',
        '3knnndnndnnNk3',
        '3kNNNNNNNNNNk3',
        '.3kkkkkkkkkk3.',
        '..3333333333..',
    ]


def rooted_boot() -> list[str]:
    return [
        '.....WWWWW...',
        '.....WgggG...',
        '.....WgggG...',
        '.....WgggG...',
        '.....WgggG...',
        '....WWgggG...',
        '..WWWggggG...',
        '.WWgggWggG...',
        '.WggggggGG...',
        '.dddddddddd..',
        '..N.n..N.n...',
        '.n..N.n..NN..',
        'N..n..N.....n',
    ]


def butter() -> list[str]:
    return [
        '...llllllllll.',
        '..llllllllllY.',
        '.llllllllllYY.',
        'yyyyyyyyyyyYY.',
        'yywwwwwyyyyYY.',
        'yybbbbbyyyyY..',
        'yywwwwwyyyyy..',
        'yyyyyyyyyyyy..',
        '.yY.yy..yY....',
        '.y...y..y.....',
        '.....y........',
        '..............',
        '.y............',
    ]


def wanted_poster() -> list[str]:
    return [
        'ttssssRssssS.',
        'tsssssRsssssS',
        'tsrrrrrrrrrsS',
        'tsssssssssssS',
        'tsssnnnnnsssS',
        'tssnnnnnnnssS',
        'tssnkknkknssS',
        'tssnnnknnnssS',
        'tsssnkkknsssS',
        'tsssssssssssS',
        'tseeeseeeeesS',
        'tsssssssssssS',
        'tsseeeeessssS',
        '.SSSSSSSSSSS.',
    ]


# --------------------------------------------------------------------------
# Section and badge icons
# --------------------------------------------------------------------------

def closed_book() -> list[str]:
    return [
        '..vvvvvvvvvvV.',
        '.vuuuuuuuuuvV.',
        '.vuvvvvvvvvvV.',
        '.vuvvvyvvvvvV.',
        '.vuvvylyvvvvV.',
        '.vuvvvyvvvvvV.',
        '.vuvvvvvvvvvV.',
        '.vuvvvvvvvvvV.',
        '.vuvvvvvvvvvV.',
        '.vuVVVVVVVVVV.',
        '.vwsssssssssS.',
        '..VVVVVVVVVVV.',
    ]


def sparkle(reach: int = 9) -> list[str]:
    """`reach` cuts off its arms."""
    rows = [
        '......y......',
        '......y......',
        '.....yly.....',
        '.....yly.....',
        '....ylwly....',
        '..yylwwwlyy..',
        'yyllwwwwwlly3',
        '..yylwwwlyy..',
        '....ylwly....',
        '.....yly.....',
        '.....yly.....',
        '......y......',
        '......y......',
    ]
    return [''.join(ch if abs(x - 6) + abs(y - 6) <= reach else '.' for x, ch in enumerate(row))
            for y, row in enumerate(rows)]


def sword(shift: int = 0) -> list[str]:
    """Diagonal sword, handle bottom-left, with an enchantment glint that is `shift` pixels further up."""
    cells = grid(14, 14)
    for i in range(9):
        x, y = 4 + i, 9 - i
        cells[y][x] = 'W'
        cells[y][x + 1 if x + 1 < 14 else x] = 'g'
        if y + 1 < 14:
            cells[y + 1][x] = 'g'
            if x + 1 < 14:
                cells[y + 1][x + 1] = 'G'
    cells[0][13] = 'W'
    for i in range(5):
        cells[8 + i - 2][2 + i] = 'Y' if i in (0, 4) else 'y'
    for i in range(3):
        cells[11 + i - 1][2 - i + 1] = 'e'
    cells[13][0] = 'Y'
    for y in range(14):
        for x in range(14):
            if cells[y][x] in 'Wg' and (x - y - shift) % 5 in (0, 1):
                cells[y][x] = 'u' if cells[y][x] == 'W' else 'v'
    return rows_of(cells)


def anvil() -> list[str]:
    return [
        'WWWWWWWWWWWWW.',
        'gggggggggggggg',
        '.GGGGGGGGGGGGd',
        '....GgggggGd..',
        '.....gGGGGd...',
        '.....gGGGGd...',
        '....GgGGGGGd..',
        '..GggGGGGGGGd.',
        '..GgGGGGGGGGd.',
        '..dddddddddddd',
    ]


def download_box(color: str = 'n', shade: str = 'N', drop: bool = False) -> list[str]:
    """An arrow above a tray. After its drop the arrow is one pixel lower, in the tray."""
    rows = [
        '.....aaaa.....',
        '.....aaaA.....',
        '.....aaaA.....',
        '.....aaaA.....',
        '..aaaaaaaAAA..',
        '...aaaaaaAA...',
        '....aaaaAA....',
        '.....aaAA.....',
        '......AA......',
        'gg..........gg',
        'gW..........Wg',
        'gWWWWWWWWWWWWg',
        'gggggggggggggg',
    ]
    if drop:
        rows = ['.' * 14] + rows[:8] + ['gg....AA....gg'] + rows[10:]
    return [r.replace('a', color).replace('A', shade) for r in rows]


def puzzle() -> list[str]:
    return [
        '....mmm......',
        '...mnnnN.....',
        '...mnnnN.....',
        'mmmmnnnnnnnN.',
        'mnnnnnnnnnnN.',
        'mnnnnnnnnnnnm',
        '..nnnnnnnnnnN',
        '..nnnnnnnnnnN',
        'mnnnnnnnnnnNN',
        'mnnnnnnnnnnN.',
        'mnnnnnnnnnnN.',
        'NNNNNNNNNNNN.',
    ]


def code_brackets(apart: int = 0) -> list[str]:
    """A window with </> in it. `apart` moves the brackets away from the slash."""
    cells = grid(13, 11)
    for y in range(11):
        for x in range(13):
            edge = x in (0, 12) or y in (0, 10)
            cells[y][x] = ('W' if x == 0 or y == 0 else 'G') if edge else 'd'
    for x, y in ((4, 3), (3, 4), (2, 5), (3, 6), (4, 7)):
        cells[y][x - apart] = 'i' if apart else 'c'
    for x, y in ((8, 3), (9, 4), (10, 5), (9, 6), (8, 7)):
        cells[y][x + apart] = 'i' if apart else 'c'
    for x, y in ((7, 2), (7, 3), (6, 4), (6, 5), (6, 6), (5, 7), (5, 8)):
        cells[y][x] = 'w'
    return rows_of(cells)


def scroll() -> list[str]:
    return [
        '.tttttttttt...',
        'tsssssssssst..',
        'ttsSSSSSSSsS..',
        '.tsssssssssS..',
        '.tsSSSSSSsS...',
        '.tssssssssS...',
        '.tsSSSSSSSsS..',
        '.tssssssssssS.',
        '.tsSSSSsssrrS.',
        '..tsssssssrRt.',
        '..tttttttttttt',
    ]


def spool() -> list[str]:
    return [
        '.eeeeeeeeee.',
        'tttttttttttE',
        '.EEEEEEEEEE.',
        '..ssssssss..',
        '..SSSSSSSS..',
        '..ssssssssss',
        '..SSSSSSSS.s',
        '..ssssssss..',
        '..SSSSSSSS..',
        '.eeeeeeeeee.',
        'tttttttttttE',
        '.EEEEEEEEEE.',
    ]


def balm_jar() -> list[str]:
    return [
        '.....mn.......',
        '....mnN.......',
        '..nnnnnnnnN...',
        '..NNNNNNNNN...',
        '.WwwwwwwwwwG..',
        '.wiiiiiiiiiG..',
        '.wiyyyyyyyiG..',
        '.wiyllllyyiG..',
        '.wiyyyyyyyiG..',
        '.wiiiiiiiiiG..',
        '..GGGGGGGGG...',
    ]


# Palette for 'T' in spool (darker thread stripes).
PALETTE['T'] = hex_color('b08a5a')


def cursed_skull() -> Image.Image:
    base = finish(skull())
    return recolor(base, {
        PALETTE['w']: hex_color('e4c8ff'),
        PALETTE['s']: hex_color('b38ae6'),
        PALETTE['S']: hex_color('7a4fc0'),
        PALETTE['k']: hex_color('1b1024'),
    })


def neoforge_anvil() -> Image.Image:
    return recolor(finish(anvil()), {
        PALETTE['W']: hex_color('ffd0a0'),
        PALETTE['g']: hex_color('f39a2b'),
        PALETTE['G']: hex_color('b05a1c'),
        PALETTE['d']: hex_color('6e3412'),
    })


def fading_eye() -> Image.Image:
    eye = finish(eye_fading())
    out = eye.copy()
    for y in range(out.height):
        for x in range(out.width):
            if x >= 10 and (x + y) % 2 == 0:
                out.putpixel((x, y), TRANSPARENT)
            if x >= 13 and (x + y) % 4 != 1:
                out.putpixel((x, y), TRANSPARENT)
    return out


ENCHANTMENT_ICONS = {
    'beheading': lambda: finish(skull()),
    'berserker': lambda: finish(cracked_heart()),
    'deflection': lambda: finish(deflecting_shield()),
    'dodge': lambda: finish(boot()),
    'dropper': lambda: finish(slimeball()),
    'enduring': lambda: finish(hourglass()),
    'explosive_tip': lambda: finish(explosive_arrow()),
    'freeze': lambda: finish(snowflake()),
    'magic_protection': lambda: finish(magic_shield()),
    'paralysis': lambda: finish(lightning()),
    'reflection': lambda: finish(mirror()),
    'scared': lambda: finish(ghost()),
    'sense': lambda: finish(glowing_mob()),
    'sickle': lambda: finish(sickle()),
    'smelting': lambda: finish(furnace()),
    'surefooted': lambda: finish(rooted_boot()),
    'timber': lambda: finish(axe()),
    'butterfingers': lambda: finish(butter()),
    'detonation': lambda: finish(bomb()),
    'fading': fading_eye,
    'ignition': lambda: finish(flame()),
    'midas': lambda: finish(gold_ingot()),
    'notoriety': lambda: finish(wanted_poster()),
    'rusting': lambda: finish(rusty_gear()),
    'weighing': lambda: finish(weight()),
}

SECTION_ICONS = {
    'book': lambda: finish(closed_book()),
    'sparkle': lambda: finish(sparkle()),
    'sword': lambda: finish(sword()),
    'cursed_skull': cursed_skull,
    'anvil': lambda: finish(anvil()),
    'download': lambda: finish(download_box()),
    'puzzle': lambda: finish(puzzle()),
    'code': lambda: finish(code_brackets()),
    'scroll': lambda: finish(scroll()),
    'heart': lambda: finish(heart()),
    'spool': lambda: finish(spool()),
    'neoforge_anvil': neoforge_anvil,
    'balm': lambda: finish(balm_jar()),
    'download_orange': lambda: finish(download_box('o', 'O')),
}


# --------------------------------------------------------------------------
# Section icons that move
# --------------------------------------------------------------------------

def shine(tile: Image.Image, at: int) -> Image.Image:
    """A shine from the top left. `at` is where it is, counted in pixels along both sides."""
    out = tile.copy()
    for y in range(tile.height):
        for x in range(tile.width):
            color = tile.getpixel((x, y))
            if color[3] and color != OUTLINE and 0 <= at - x - y < 3:
                out.putpixel((x, y), mix(color, PALETTE['w'], (0.4, 0.8, 0.4)[at - x - y]))
    return out


def shifted(tile: Image.Image, dx: int, dy: int) -> Image.Image:
    out = Image.new('RGBA', tile.size, TRANSPARENT)
    out.paste(tile, (dx, dy))
    return out


def moving_icon(name: str, frame: int) -> Image.Image:
    """The icon of a section header on this frame of 24. Each one moves in its own way, and frame 0 is SECTION_ICONS."""
    tile = SECTION_ICONS[name]()
    beat = frame % 12

    def dots(points, *colors: str) -> None:
        """Loose pixels on top of the icon, as (x, y, age): they take the next colour every other frame."""
        for x, y, age in points:
            if 0 <= age < 2 * len(colors) and 0 <= x < 16 and 0 <= y < 16:
                tile.putpixel((x, y), PALETTE[colors[age // 2]])

    if name == 'book':  # the star on its cover flares up, and a shine runs over it
        tile = shine(tile, frame * 2 - 20)
        reach = {3: 1, 4: 2, 5: 2, 6: 2, 7: 1}.get(frame, 0)
        for d in range(1, reach + 1):
            dots([(7 + dx * d, 6 + dy * d, 0) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))], 'l' if d < 2 else 'y')
    elif name == 'sparkle':  # it shrinks, and flares up again
        reach = {4: 5, 5: 4, 6: 3, 7: 2, 8: 2, 9: 3, 10: 4, 11: 5}.get(frame, 9)
        if reach < 9:
            tile = shifted(finish(sparkle(reach)), 1, 0)
        dots([(8 + dx * d, 8 + dy * d, frame - 9 - d) for d in range(3, 7) for dx in (1, -1) for dy in (1, -1)],
             'w', 'y')
    elif name == 'sword':  # the glint runs along the blade
        tile = finish(sword(frame * 10 // 24))
        dots([(14, 1, frame - 12)] + [(x, y, frame - 14) for x, y in ((13, 1), (15, 1), (14, 0), (14, 2))], 'w', 'u')
    elif name == 'cursed_skull':  # its eyes light up, and it chatters its teeth
        if frame in (8, 9, 12, 13, 16, 17):
            tile.paste(tile.crop((0, 12, 16, 15)), (0, 13))
            tile.paste(OUTLINE, (3, 12, 13, 13))
        glow = {4: 'V', 5: 'v', 19: 'v', 20: 'V'}.get(frame, 'U' if 5 < frame < 19 else None)
        if glow:
            dots([(x, 7, 0) for x in (4, 5, 10, 11)], glow)
    elif name == 'anvil':  # sparks fly from two blows
        age = beat - 4
        dots([(x + way * age, 2 - (0, 1, 2, 2, 1, 1)[age % 6], age) for x, way in ((5, -1), (7, 0), (9, 1))],
             'w', 'y', 'o')
        if age in (0, 1):
            tile.paste(PALETTE['w' if age else 'l'], (4, 3, 11, 4))
    elif name == 'download':
        if beat in (5, 6, 7):
            tile = shifted(finish(download_box(drop=True)), 0, 1)
    elif name == 'puzzle':  # it is lifted out, clicks back into place and shines
        if 2 <= frame < 8:
            tile = shifted(tile, 1, -1)
        tile = shine(tile, frame * 2 - 18)
    elif name == 'code':
        tile = finish(code_brackets(1 if beat in (4, 5, 6) else 0))
    elif name == 'scroll':  # its lines are written again
        written = (frame - 3) * 2
        for line, y in enumerate((5, 7, 9, 11)):
            for x in range(4, 11):
                if frame > 1 and tile.getpixel((x, y)) == PALETTE['S'] and line * 8 + x - 4 >= written:
                    tile.putpixel((x, y), PALETTE['s'])
    return tile
