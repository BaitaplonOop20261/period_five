"""Turn the team-supplied extinguisher and fire-cabinet art into the game's prop/inspection textures.

Run from the repository root:  python game/tools/import-fire-props.py
Sources (kept beside this script, not packed into the game):
  art-source/fire/extinguisher_source.png  - extinguisher without its hose, on a transparent background
                                            (the fire-extinguish minigame draws the hose itself)
  art-source/fire/fire_cabinet_source.jpg  - wall cabinet with the extinguisher, on black
  art-source/fire/fire_cabinet_closed_inspection_source.png - closed glass cabinet with the extinguisher, on black
  art-source/fire/fire_cabinet_open_inspection_source.png   - same cabinet, door open (only in the fire hallucination)
Writes only the files in OUTPUTS. Needs Pillow.
"""
import os

from PIL import Image, ImageChops, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
SOURCE = os.path.join(HERE, "art-source", "fire")
ASSETS = os.path.join(HERE, "..", "assets")
OUTPUTS = {
    "cabinet": "sprites/props/fire_cabinet.png",
    "cabinet_empty": "sprites/props/fire_cabinet_empty.png",
    "inspection": "ui/inspection/fire_cabinet.png",
    "inspection_open": "ui/inspection/fire_cabinet_open.png",
    "inspection_empty": "ui/inspection/fire_cabinet_empty.png",
    "extinguisher": "sprites/props/extinguisher.png",
}
# The cabinet in fire_cabinet_source.jpg (left, top, right, bottom); everything outside is black backdrop.
CABINET_BOX = (412, 320, 796, 957)
# Inside the glass door, relative to CABINET_BOX: the extinguisher and its hose sit here.
INTERIOR = (0.15, 0.085, 0.82, 0.915)
SPRITE_SIZE = (30, 50)          # world units; story-world.json fire.cabinet uses the same size
EXTINGUISHER_HEIGHT = 76        # drawn 1:1 beside the fire-extinguish close-up; width keeps the art's ratio


def out(key):
    path = os.path.join(ASSETS, OUTPUTS[key])
    os.makedirs(os.path.dirname(path), exist_ok=True)
    return path


def cabinet_art():
    return Image.open(os.path.join(SOURCE, "fire_cabinet_source.jpg")).convert("RGBA").crop(CABINET_BOX)


def empty_cabinet(full):
    """Same cabinet with the extinguisher gone: dark back panel, the glass streaks and an empty hook."""
    img = full.copy()
    w, h = img.size
    left, top, right, bottom = (int(INTERIOR[0] * w), int(INTERIOR[1] * h), int(INTERIOR[2] * w), int(INTERIOR[3] * h))
    d = ImageDraw.Draw(img, "RGBA")
    d.rectangle([left, top, right, bottom], fill=(24, 24, 27, 255))
    # Back-panel shading so the box does not read as a flat hole.
    d.rectangle([left, top, left + (right - left) // 8, bottom], fill=(34, 34, 38, 255))
    d.rectangle([left, bottom - (bottom - top) // 14, right, bottom], fill=(40, 40, 44, 255))
    # Empty wall hook where the extinguisher hung.
    cx = (left + right) // 2
    d.rectangle([cx - 30, top + 60, cx + 30, top + 74], fill=(120, 120, 126, 255))
    d.rectangle([cx - 30, top + 74, cx - 18, top + 96], fill=(96, 96, 102, 255))
    d.rectangle([cx + 18, top + 74, cx + 30, top + 96], fill=(96, 96, 102, 255))
    # 45° reflections on the glass, as in the full cabinet, clipped to the door.
    glass = Image.new("RGBA", img.size, (0, 0, 0, 0))
    g = ImageDraw.Draw(glass)
    rise = bottom - top
    for start, band, alpha in ((left - 40, 46, 48), (left + 120, 26, 34)):
        g.polygon([(start, bottom), (start + band, bottom), (start + band + rise, top), (start + rise, top)],
                  fill=(200, 200, 210, alpha))
    mask = Image.new("L", img.size, 0)
    ImageDraw.Draw(mask).rectangle([left, top, right, bottom], fill=255)
    clipped = Image.new("RGBA", img.size, (0, 0, 0, 0))
    clipped.paste(glass, (0, 0), mask)
    img.alpha_composite(clipped)
    return img


def sprite(art):
    return art.resize(SPRITE_SIZE, Image.LANCZOS)


# The hallway wall behind fire.cabinet, in world units (bottom-left origin, 1536 x 480 world on hallway.png):
# the pillar the cabinet hangs on, with a strip of door frame and tiled wall either side.
WALL_WORLD = (1060, 232, 1156, 330)
WORLD_SIZE = (1536, 480)
OUTLINE = (26, 20, 18, 255)


def inspection(art):
    """Close-up in the style of the other inspections: the hallway wall panel, a dark outline, transparent margin."""
    hallway = Image.open(os.path.join(ASSETS, "maps", "hallway.png")).convert("RGBA")
    sx, sy = hallway.width / WORLD_SIZE[0], hallway.height / WORLD_SIZE[1]
    left, bottom, right, top = WALL_WORLD
    wall = hallway.crop((round(left * sx), round((WORLD_SIZE[1] - top) * sy),
                         round(right * sx), round((WORLD_SIZE[1] - bottom) * sy)))
    scale = 3
    wall = wall.resize((wall.width * scale, wall.height * scale), Image.NEAREST)
    # The cabinet is shown larger than on the map, centred on the pillar, standing on the tiled dado.
    height = round(wall.height * .74)
    width = round(art.width * height / art.height)
    pillar = (1108 - left) / (right - left) * wall.width
    wall.alpha_composite(art.resize((width, height), Image.LANCZOS),
                         (round(pillar - width / 2), round(wall.height * .07)))
    border, margin = 6, 10
    panel = Image.new("RGBA", (wall.width + 2 * (border + margin), wall.height + 2 * (border + margin)), (0, 0, 0, 0))
    ImageDraw.Draw(panel).rectangle([margin, margin, panel.width - margin - 1, panel.height - margin - 1], fill=OUTLINE)
    panel.alpha_composite(wall, (margin + border, margin + border))
    return panel


# Close-ups shown on E while the extinguisher still hangs in the cabinet, cut out like inspection/crate.png:
# open while the hallway burns, closed once the fire turns out to be a hallucination.
BACKDROP_DARK = 14      # the black backdrop (brightest channel below this); the door glass is as dark but framed
CUTOUT_MARGIN = 12


def cabinet_inspection(source):
    """Clear the black backdrop reachable from the image edge; the framed black glass stays opaque."""
    art = Image.open(os.path.join(SOURCE, source)).convert("RGB")
    w, h = art.size
    r, g, b = art.split()
    dark = ImageChops.lighter(ImageChops.lighter(r, g), b).point(lambda v: 1 if v < BACKDROP_DARK else 0).tobytes()
    keep = bytearray([255]) * (w * h)
    stack = [i for i in range(w * h) if (i < w or i >= w * (h - 1) or i % w in (0, w - 1)) and dark[i]]
    for i in stack:
        keep[i] = 0
    while stack:
        i = stack.pop()
        x = i % w
        for j, inside in ((i - 1, x > 0), (i + 1, x < w - 1), (i - w, i >= w), (i + w, i < w * (h - 1))):
            if inside and keep[j] and dark[j]:
                keep[j] = 0
                stack.append(j)
    mask = Image.frombytes("L", (w, h), bytes(keep))
    cut = art.convert("RGBA")
    cut.putalpha(mask)
    cut = cut.crop(mask.getbbox())
    panel = Image.new("RGBA", (cut.width + 2 * CUTOUT_MARGIN, cut.height + 2 * CUTOUT_MARGIN), (0, 0, 0, 0))
    panel.alpha_composite(cut, (CUTOUT_MARGIN, CUTOUT_MARGIN))
    return panel


def extinguisher():
    art = Image.open(os.path.join(SOURCE, "extinguisher_source.png")).convert("RGBA")
    art = art.crop(art.getbbox())
    width = round(art.width * EXTINGUISHER_HEIGHT / art.height)
    return art.resize((width, EXTINGUISHER_HEIGHT), Image.LANCZOS)


if __name__ == "__main__":
    full = cabinet_art()
    empty = empty_cabinet(full)
    sprite(full).save(out("cabinet"))
    sprite(empty).save(out("cabinet_empty"))
    cabinet_inspection("fire_cabinet_closed_inspection_source.png").save(out("inspection"))
    cabinet_inspection("fire_cabinet_open_inspection_source.png").save(out("inspection_open"))
    inspection(empty).save(out("inspection_empty"))
    extinguisher().save(out("extinguisher"))
    for path in OUTPUTS.values():
        print(path)
