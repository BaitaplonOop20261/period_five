"""Builds documents/register_name_linh.png from the handwriting already painted in documents/register_open.png.

The register page has no font file behind it, so "Linh" is assembled from its own strokes: the "L" of
"Phạm Khánh Ly" (row 29) and the "inh" of "Trần Nhật Minh" (row 30). Paper and ruled lines are removed;
the result is the page's ink colour on a transparent background, aligned so that row 30's ruled line
sits ART_LINE pixels below the top of the image (RegisterNameView uses the same value).

Run from the repository root:  python game/tools/make-register-name.py
Needs Pillow and NumPy.
"""
from pathlib import Path

import numpy as np
from PIL import Image

ASSETS = Path(__file__).resolve().parent.parent / "assets" / "documents"
SOURCE = ASSETS / "register_open.png"
TARGET = ASSETS / "register_name_linh.png"

# Ink is darker than the paper (~215) and the ruled lines (~170); the ramp keeps anti-aliased edges.
INK_FROM, INK_RANGE = 150.0, 70.0
# Source pixels (top-left origin).
L_SEED = (300, 111)            # a pixel on the "L" of "Ly"
INH_SEED = (293, 136)          # a pixel on "Minh", joined M+inh stroke
DOT_SEED = (296, 123)          # the dot of that "i"
INH_CUT = 291                  # "inh" starts here; the M ends to the left
ROW_SHIFT = 23                 # row 29 -> row 30 (one ruled line down)
JOIN_X = 306                   # where the L's tail ends; the i's lead-in starts there
ORIGIN = (291, 115)            # top-left of the output, in row 30 coordinates
SIZE = (50, 27)
ROW30_LINE = 139               # ruled line under row 30
NAME_COLUMN = (133, 90, 334, 230)  # names only, not the cover; its darkest pixels give the pen colour
CORE_INK = 60.0


def component(mask, seed):
    """Pixels 8-connected to seed inside mask."""
    height, width = mask.shape
    x, y = seed
    if not mask[y, x]:
        raise SystemExit(f"Seed {seed} is not on ink")
    found = np.zeros_like(mask)
    stack = [(x, y)]
    found[y, x] = True
    while stack:
        cx, cy = stack.pop()
        for dy in (-1, 0, 1):
            for dx in (-1, 0, 1):
                nx, ny = cx + dx, cy + dy
                if 0 <= nx < width and 0 <= ny < height and mask[ny, nx] and not found[ny, nx]:
                    found[ny, nx] = True
                    stack.append((nx, ny))
    return found


def grow(mask):
    """One pixel around the stroke, so its soft edge comes along."""
    grown = mask.copy()
    grown[1:, :] |= mask[:-1, :]
    grown[:-1, :] |= mask[1:, :]
    grown[:, 1:] |= mask[:, :-1]
    grown[:, :-1] |= mask[:, 1:]
    return grown


def main():
    rgb = np.asarray(Image.open(SOURCE).convert("RGB")).astype(float)
    luminance = rgb @ np.array([0.299, 0.587, 0.114])
    alpha = np.clip((INK_FROM - luminance) / INK_RANGE, 0, 1)
    ink = alpha > 0.15
    names = luminance[NAME_COLUMN[1]:NAME_COLUMN[3], NAME_COLUMN[0]:NAME_COLUMN[2]]
    ink_colour = rgb[NAME_COLUMN[1]:NAME_COLUMN[3], NAME_COLUMN[0]:NAME_COLUMN[2]][names < CORE_INK].mean(axis=0)

    letter_l = grow(component(ink, L_SEED)) & (alpha > 0)
    inh = component(ink, INH_SEED) | component(ink, DOT_SEED)
    inh[:, :INH_CUT] = False
    inh = grow(inh) & (alpha > 0)
    inh[:, :INH_CUT] = False

    out = np.zeros((SIZE[1], SIZE[0]), dtype=float)

    def paste(mask, dx, dy):
        ys, xs = np.nonzero(mask)
        for x, y in zip(xs, ys):
            tx, ty = x + dx - ORIGIN[0], y + dy - ORIGIN[1]
            if not (0 <= tx < SIZE[0] and 0 <= ty < SIZE[1]):
                raise SystemExit(f"Stroke outside output at {x},{y}")
            out[ty, tx] = max(out[ty, tx], alpha[y, x])

    paste(letter_l, 0, ROW_SHIFT)
    paste(inh, JOIN_X - INH_CUT, 0)

    image = np.zeros((SIZE[1], SIZE[0], 4), dtype=np.uint8)
    image[..., :3] = np.round(ink_colour).astype(np.uint8)
    image[..., 3] = np.round(out * 255).astype(np.uint8)
    Image.fromarray(image).save(TARGET)
    print(f"Wrote {TARGET.name} {SIZE[0]}x{SIZE[1]}, ruled line {ROW30_LINE - ORIGIN[1]} px below the top")


if __name__ == "__main__":
    main()
