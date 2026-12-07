"""Turn the team-supplied guard-room close-ups into the inspection textures shown on E.

Run from the repository root:  python game/tools/import-guard-closeups.py
Sources (kept beside this script, not packed into the game), already cut out on a transparent background:
  art-source/guard/guard_drawer_source.png   - open desk drawer: logbook, pen, screws, screwdriver
  art-source/guard/guard_cabinet_source.png  - grey filing cabinet with a potted plant
  art-source/guard/hairpin_box_source.png    - open red tin of hairpins
Writes only the files in OUTPUTS, keeping the asset IDs inspection.guard_drawer / guard_cabinet / hairpin_box.
Needs Pillow.
"""
import os

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
SOURCE = os.path.join(HERE, "art-source", "guard")
ASSETS = os.path.join(HERE, "..", "assets")
OUTPUTS = {
    "guard_drawer_source.png": "ui/inspection/guard_drawer.png",
    "guard_cabinet_source.png": "ui/inspection/guard_cabinet.png",
    "hairpin_box_source.png": "ui/inspection/hairpin_box.png",
}
SOLID_FROM = 248   # the sources store the art at alpha 250-253; snap it to opaque so it does not show the room through
MARGIN = 12        # transparent border, as in inspection/crate.png


def close_up(name):
    art = Image.open(os.path.join(SOURCE, name)).convert("RGBA")
    alpha = art.getchannel("A").point(lambda a: 255 if a >= SOLID_FROM else a)
    art.putalpha(alpha)
    art = art.crop(alpha.getbbox())
    panel = Image.new("RGBA", (art.width + 2 * MARGIN, art.height + 2 * MARGIN), (0, 0, 0, 0))
    panel.alpha_composite(art, (MARGIN, MARGIN))
    return panel


if __name__ == "__main__":
    for name, path in OUTPUTS.items():
        close_up(name).save(os.path.join(ASSETS, path))
        print("wrote", path)
