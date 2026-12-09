"""Checks the shipped icons.

  python tools/check_icons.py <sprite-dir>   (holding 904_0.png and 2825_0.png, see make_icons.py)

icon.png (Plugin Hub list, README): at most 48x72, alpha all-or-nothing, and it holds
the game's sprite 904 at exactly 2x nearest neighbour, pixel for pixel: no redrawn,
smoothed or recoloured pixel. Anything else in it may only be overhead text (speech
yellow and its black copy). panel-icon.png (sidebar): 16x16, alpha all-or-nothing, and
exactly the game's rank smiley (sprite 2825) at each place in make_icons.PANEL_LAYOUT.
Prints one line per icon and exits 1 on any failure.
"""
import os
import sys

from PIL import Image

from make_icons import PANEL_LAYOUT

ROOT = os.path.join(os.path.dirname(__file__), '..')
HUB = os.path.join(ROOT, 'icon.png')
PANEL = os.path.join(ROOT, 'src', 'main', 'resources', 'com', 'follower', 'panel-icon.png')
TEXT = {(255, 255, 0, 255), (0, 0, 0, 255)}
SCALE = 2


def alpha_problems(im):
    partial = {a for _, (_, _, _, a) in im.getcolors(1 << 16)} - {0, 255}
    return [f'partial alpha {sorted(partial)[:3]}'] if partial else []


def sprite_offset(icon, sprite):
    """Where the 2x sprite sits in the icon: the first placement whose pixels all match."""
    big = sprite.resize((sprite.width * SCALE, sprite.height * SCALE), Image.NEAREST)
    want = [(x, y, big.getpixel((x, y))) for y in range(big.height) for x in range(big.width)]
    for oy in range(icon.height - big.height + 1):
        for ox in range(icon.width - big.width + 1):
            if all(icon.getpixel((ox + x, oy + y)) == p or (p[3] == 0 and icon.getpixel((ox + x, oy + y)) in TEXT)
                   for x, y, p in want):
                return ox, oy, big
    return None


def check_hub(sprite):
    icon = Image.open(HUB).convert('RGBA')
    problems = alpha_problems(icon)
    if icon.width > 48 or icon.height > 72:
        problems.append(f'size {icon.width}x{icon.height}, limit 48x72')
    found = sprite_offset(icon, sprite)
    if not found:
        problems.append('sprite 904 at exact 2x not found (pixels redrawn, smoothed or moved)')
    else:
        ox, oy, big = found
        stray = sum(1 for y in range(icon.height) for x in range(icon.width)
                    if icon.getpixel((x, y))[3] and icon.getpixel((x, y)) not in TEXT
                    and not (ox <= x < ox + big.width and oy <= y < oy + big.height
                             and big.getpixel((x - ox, y - oy))[3]))
        if stray:
            problems.append(f'{stray} pixels that are neither sprite 904 nor overhead text')
    where = f', sprite 904 2x at {found[:2]}' if found else ''
    return f'icon.png: {icon.width}x{icon.height}{where}: ' + ('; '.join(problems) or 'OK'), not problems


def check_panel(smiley):
    icon = Image.open(PANEL).convert('RGBA')
    problems = alpha_problems(icon)
    if icon.size != (16, 16):
        problems.append(f'size {icon.width}x{icon.height}, must be 16x16')
    else:
        want = Image.new('RGBA', (16, 16))
        for at in PANEL_LAYOUT:
            want.alpha_composite(smiley, at)
        off = sum(1 for y in range(16) for x in range(16) if icon.getpixel((x, y)) != want.getpixel((x, y)))
        if off:
            problems.append(f'{off} pixels differ from two rank smileys (sprite 2825)')
    return f'panel-icon.png: {icon.width}x{icon.height}: ' + ('; '.join(problems) or 'OK'), not problems


def main():
    sprite = Image.open(os.path.join(sys.argv[1], '904_0.png')).convert('RGBA')
    smiley = Image.open(os.path.join(sys.argv[1], '2825_0.png')).convert('RGBA')
    ok = True
    for line, good in (check_hub(sprite), check_panel(smiley)):
        print(line)
        ok &= good
    sys.exit(0 if ok else 1)


if __name__ == '__main__':
    main()
