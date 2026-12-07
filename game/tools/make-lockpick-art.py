"""Placeholder art for the C4-04 lock-picking minigame (TẠM — replace with final art, same size and anchor).

Run from the repository root:  python game/tools/make-lockpick-art.py
Writes only the files listed in OUTPUTS below, drawn pixel by pixel so re-running gives identical files.
Sizes and anchors are recorded in ASSET_SPEC/01_ASSET_MASTER_LIST.md ("Mini game phá khóa: asset tạm").
Needs Pillow.
"""
import os

from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "assets")
OUTPUTS = {
    "screwdriver": "ui/lockpick/screwdriver.png",
    "hairpin": "ui/lockpick/hairpin.png",
    "hairpin_box": "sprites/props/hairpin_box.png",
    "inspection_drawer": "ui/inspection/guard_drawer.png",
    "inspection_cabinet": "ui/inspection/guard_cabinet.png",
    "inspection_hairpin_box": "ui/inspection/hairpin_box.png",
}
# Close-ups are cut from the guard room map (source pixels, left/top/right/bottom) and enlarged, so they match it.
MAP = "maps/guard_room.png"
CLOSE_UPS = {
    "inspection_drawer": (360, 180, 460, 340),
    "inspection_cabinet": (1262, 108, 1380, 312),
    "inspection_hairpin_box": (1318, 530, 1418, 670),
}
CLOSE_UP_SCALE = 4
# Where the hairpin tin sits on the side table, in map pixels (world 594,197 10x7 at 640/1448).
TIN_ON_MAP = (1344, 624, 23, 16)

OUTLINE = (26, 20, 18, 255)
STEEL_DARK = (92, 96, 102, 255)
STEEL = (150, 156, 162, 255)
STEEL_LIGHT = (205, 210, 214, 255)
HANDLE_DARK = (120, 74, 30, 255)
HANDLE = (184, 122, 48, 255)
HANDLE_LIGHT = (226, 170, 86, 255)
PIN_DARK = (34, 32, 36, 255)
PIN = (70, 68, 76, 255)
PIN_LIGHT = (128, 126, 136, 255)
TIN_DARK = (82, 46, 52, 255)
TIN = (150, 70, 78, 255)
TIN_LIGHT = (204, 118, 120, 255)
LABEL = (232, 220, 190, 255)


def out(key):
    path = os.path.join(ROOT, OUTPUTS[key])
    os.makedirs(os.path.dirname(path), exist_ok=True)
    return path


def rect(img, x0, y0, x1, y1, color):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            img.putpixel((x, y), color)


def screwdriver():
    """64x12, lying horizontally: amber handle on the left, flat blade tip on the right (the tension wrench)."""
    img = Image.new("RGBA", (64, 12), (0, 0, 0, 0))
    # Handle with grip ridges.
    rect(img, 1, 1, 24, 10, OUTLINE)
    rect(img, 2, 2, 23, 9, HANDLE)
    rect(img, 2, 2, 23, 3, HANDLE_LIGHT)
    rect(img, 2, 8, 23, 9, HANDLE_DARK)
    for x in (6, 10, 14, 18):
        rect(img, x, 4, x, 7, HANDLE_DARK)
    # Ferrule and shaft.
    rect(img, 25, 3, 28, 8, OUTLINE)
    rect(img, 25, 4, 27, 7, STEEL_DARK)
    rect(img, 29, 4, 58, 7, OUTLINE)
    rect(img, 29, 5, 58, 6, STEEL)
    rect(img, 29, 5, 58, 5, STEEL_LIGHT)
    # Flat tip, slightly wider.
    rect(img, 58, 3, 62, 8, OUTLINE)
    rect(img, 59, 4, 61, 7, STEEL)
    rect(img, 59, 4, 61, 4, STEEL_LIGHT)
    img.save(out("screwdriver"))


def hairpin():
    """96x16: a straightened black hairpin, the right end bent up into a small hook that lifts the pins.
    Anchor: the hook tip is at (93, 1); the view places that point under the selected pin."""
    img = Image.new("RGBA", (96, 16), (0, 0, 0, 0))
    # Rounded loop end on the left (where the two legs of the pin meet).
    rect(img, 0, 9, 7, 15, OUTLINE)
    rect(img, 1, 10, 6, 14, PIN)
    rect(img, 3, 11, 5, 13, (0, 0, 0, 0))
    # Straight leg.
    rect(img, 6, 11, 90, 14, OUTLINE)
    rect(img, 6, 12, 90, 13, PIN)
    rect(img, 6, 12, 90, 12, PIN_LIGHT)
    # Small wave where it was bent straight.
    rect(img, 30, 10, 36, 11, OUTLINE)
    rect(img, 31, 11, 35, 11, PIN_DARK)
    # Hook bent upwards.
    rect(img, 89, 1, 94, 14, OUTLINE)
    rect(img, 90, 2, 93, 13, PIN)
    rect(img, 90, 2, 90, 13, PIN_LIGHT)
    img.save(out("hairpin"))


def hairpin_box():
    """20x14 small red tin with an open lid and a few hairpins sticking out; drawn on the guard room side table."""
    img = Image.new("RGBA", (20, 14), (0, 0, 0, 0))
    # Hairpins poking out of the tin.
    for x, top in ((5, 0), (8, 1), (11, 0), (14, 2)):
        rect(img, x - 1, top, x + 1, 6, OUTLINE)
        rect(img, x, top + 1, x, 6, PIN_LIGHT)
    # Tin body.
    rect(img, 1, 5, 18, 13, OUTLINE)
    rect(img, 2, 6, 17, 12, TIN)
    rect(img, 2, 6, 17, 7, TIN_LIGHT)
    rect(img, 2, 11, 17, 12, TIN_DARK)
    # Paper label.
    rect(img, 6, 8, 13, 10, LABEL)
    img.save(out("hairpin_box"))


def close_ups():
    """TẠM: enlarged crops of the map; the tin is pasted onto the side table so the close-up shows it."""
    source = Image.open(os.path.join(ROOT, MAP)).convert("RGBA")
    tin = Image.open(out("hairpin_box")).resize(TIN_ON_MAP[2:], Image.NEAREST)
    with_tin = source.copy()
    with_tin.alpha_composite(tin, TIN_ON_MAP[:2])
    for key, box in CLOSE_UPS.items():
        image = with_tin if key == "inspection_hairpin_box" else source
        crop = image.crop(box)
        crop.resize((crop.width * CLOSE_UP_SCALE, crop.height * CLOSE_UP_SCALE), Image.NEAREST).save(out(key))


if __name__ == "__main__":
    screwdriver()
    hairpin()
    hairpin_box()
    close_ups()
    for key, path in OUTPUTS.items():
        print("wrote", path)
