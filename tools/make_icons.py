"""Builds the plugin's two icons from the game's own sprites, so every pixel is the game's.

icon.png (Plugin Hub list, README header): the Friends Chat tab sprite (cache sprite
904: two helmeted faces, one behind the other) at exactly 2x, nearest neighbour, with
a line of the follower's speech above it, drawn as the client draws overhead chat.

panel-icon.png (sidebar button, which RuneLite shows at 16x16): the Friends Chat rank
smiley (cache sprite 2825, 9x9) twice, in 904's layout: one behind, one in front.

The sprites come from the local game cache:
  cd tools/cache-dumper && gradlew runSpriteProbe --args="--out <dir> 904 2825"
  python tools/make_icons.py <dir>
"""
import base64
import json
import os
import sys

from PIL import Image

W, H, SCALE = 48, 72, 2
LINE = 'Ready!'
ROOT = os.path.join(os.path.dirname(__file__), '..')
FONTS = os.path.join(ROOT, 'src', 'main', 'resources', 'com', 'follower', 'fonts.json')
SPEECH = (255, 255, 0, 255)  # the plugin's default speech colour (FollowerConfig.speechColor)


def overhead(icon, text, centre, above):
    """The client's overhead chat: the game's bold 12 glyphs (dumped from the cache into
    fonts.json), a black copy one pixel straight down, then the text in the speech
    colour (GameFont.drawCenteredOverhead). Its lowest ink, descenders and the black
    copy included, ends a pixel clear of row `above`."""
    with open(FONTS) as f:
        font = next(x for x in json.load(f)['fonts'] if x['name'] == 'b12_full')
    width = sum(font['advances'][ord(c)] for c in text)
    if width > icon.width:
        sys.exit(f'"{text}" is {width} px wide; the icon is {icon.width}')
    left = min(max(centre - width // 2, 0), icon.width - width)
    ink_bottom = max(font['glyphs'][ord(c)]['oy'] + font['glyphs'][ord(c)]['h'] for c in text)
    baseline = above - 2 - (ink_bottom - font['ascent'])
    for dy, colour in ((1, (0, 0, 0, 255)), (0, SPEECH)):
        x = left
        for c in text:
            glyph = font['glyphs'][ord(c)]
            for i, ink in enumerate(base64.b64decode(glyph['mask'])):
                if ink:
                    icon.putpixel((x + glyph['ox'] + i % glyph['w'],
                                   baseline - font['ascent'] + dy + glyph['oy'] + i // glyph['w']), colour)
            x += font['advances'][ord(c)]


def hub(src, line=None):
    sprite = Image.open(src).convert('RGBA')
    sprite = sprite.resize((sprite.width * SCALE, sprite.height * SCALE), Image.NEAREST)
    icon = Image.new('RGBA', (W, H))
    top = H - sprite.height if line else (H - sprite.height) // 2
    icon.alpha_composite(sprite, ((W - sprite.width) // 2, top))
    if line:
        x0, y0, x1, _ = icon.getbbox()
        row = [x for x in range(x0, x1) if icon.getpixel((x, y0))[3]]
        overhead(icon, line, (row[0] + row[-1]) // 2, y0)
    return icon


# Where each rank smiley sits in the 16x16 sidebar icon, drawn in this order.
PANEL_LAYOUT = ((7, 0), (0, 7))


def panel(src):
    smiley = Image.open(src).convert('RGBA')
    icon = Image.new('RGBA', (16, 16))
    for at in PANEL_LAYOUT:
        icon.alpha_composite(smiley, at)
    return icon


if __name__ == '__main__':
    sprites = sys.argv[1]
    hub(os.path.join(sprites, '904_0.png'), LINE).save(os.path.join(ROOT, 'icon.png'))
    panel(os.path.join(sprites, '2825_0.png')).save(
        os.path.join(ROOT, 'src', 'main', 'resources', 'com', 'follower', 'panel-icon.png'))
