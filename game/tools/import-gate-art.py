"""Turn the new school-gate art into the gate's inspection close-ups (closed and open).

Run from the repository root:  python game/tools/import-gate-art.py
Source (kept beside this script, not packed into the game):
  art-source/gate/gate_compare_source.png - comparison sheet sent by the team: old gate on the top row, new gate on
                                            the bottom row ("Mới - đóng" left, "Mới - mở" right), each on a flat
                                            dark panel colour
Writes only the files in OUTPUTS. Needs Pillow.
"""
import os
from collections import deque

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
SOURCE = os.path.join(HERE, "art-source", "gate", "gate_compare_source.png")
ASSETS = os.path.join(HERE, "..", "assets")
OUTPUTS = {
    "closed": "ui/inspection/gate_closed.png",
    "open": "ui/inspection/gate_open.png",
}
# The new-gate panels in the sheet (left, top, right, bottom). Both share the same frame, so the
# pillars of the open and closed gate line up exactly.
PANELS = {"closed": (10, 447, 1080, 813), "open": (1090, 447, 2160, 813)}
PANEL_BG = (44, 38, 34)
# Pixels this close to the panel colour and connected to it are the backdrop, not gate shading.
BG_TOLERANCE = 6
# Same canvas as the old close-ups, so the inspection frame keeps its size; the art is doubled with
# nearest-neighbour to stay pixel-sharp.
CANVAS = (2141, 734)
SCALE = 2


def backdrop_to_alpha(panel):
    """Clear the flat panel colour: everything matching it exactly, plus near matches touching it."""
    px = panel.load()
    w, h = panel.size

    def near(p):
        return sum(abs(p[i] - PANEL_BG[i]) for i in range(3)) <= BG_TOLERANCE

    queue = deque()
    for y in range(h):
        for x in range(w):
            if px[x, y][:3] == PANEL_BG:
                px[x, y] = (0, 0, 0, 0)
                queue.append((x, y))
    while queue:
        x, y = queue.popleft()
        for nx, ny in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
            if 0 <= nx < w and 0 <= ny < h and px[nx, ny][3] and near(px[nx, ny]):
                px[nx, ny] = (0, 0, 0, 0)
                queue.append((nx, ny))


def main():
    sheet = Image.open(SOURCE).convert("RGBA")
    crops = {}
    for name, box in PANELS.items():
        panel = sheet.crop(box)
        backdrop_to_alpha(panel)
        crops[name] = panel
    # One shared bounding box keeps the closed and open gate on the same pixels.
    boxes = [c.getchannel("A").getbbox() for c in crops.values()]
    left, top = min(b[0] for b in boxes), min(b[1] for b in boxes)
    right, bottom = max(b[2] for b in boxes), max(b[3] for b in boxes)
    for name, panel in crops.items():
        art = panel.crop((left, top, right, bottom))
        art = art.resize((art.width * SCALE, art.height * SCALE), Image.NEAREST)
        if art.width > CANVAS[0] or art.height > CANVAS[1]:
            raise SystemExit(f"Gate art {art.size} does not fit the {CANVAS} canvas")
        canvas = Image.new("RGBA", CANVAS, (0, 0, 0, 0))
        canvas.paste(art, ((CANVAS[0] - art.width) // 2, (CANVAS[1] - art.height) // 2))
        out = os.path.join(ASSETS, OUTPUTS[name])
        canvas.save(out, optimize=True)
        print(f"{OUTPUTS[name]}: {art.size} on {CANVAS}")


if __name__ == "__main__":
    main()
