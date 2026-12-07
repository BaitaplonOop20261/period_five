"""Placeholder art and sound for the C2 hallucinated fire (PROPOSED in ASSET_SPEC; replace with final art).

Run from the repository root:  python game/tools/make-fire-art.py
Writes only the files listed in OUTPUTS below. The fire cabinet and extinguisher come from
team-supplied art instead: see import-fire-props.py. Deterministic (fixed seeds), so re-running gives identical files.
Needs Pillow. Sounds use only the standard library.
"""
import math
import os
import random
import struct
import wave

from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "assets")
OUTPUTS = {
    "fire_small": "effects/fire_small.png",
    "fire_large": "effects/fire_large.png",
    "smoke": "effects/smoke.png",
    "sfx_fire": "audio/sfx/sfx_fire_crackle.wav",
    "sfx_spray": "audio/sfx/sfx_extinguisher_spray.wav",
}
# Heat 0..36 mapped to a warm palette; 0 stays transparent.
PALETTE = [(0, 0, 0, 0)] + [
    (min(255, 60 + i * 9), max(0, min(255, (i - 8) * 11)), max(0, min(255, (i - 26) * 22)), min(255, 90 + i * 6))
    for i in range(1, 37)
]


def out(key):
    path = os.path.join(ROOT, OUTPUTS[key])
    os.makedirs(os.path.dirname(path), exist_ok=True)
    return path


def fire_sheet(width, height, frames, seed):
    """Classic cellular fire: heat rises from a bottom row and cools at random; a taper keeps a flame shape."""
    rng = random.Random(seed)
    peak = int(height * 0.9)
    heat = [[0] * width for _ in range(height)]
    sheet = Image.new("RGBA", (width * frames, height), (0, 0, 0, 0))

    def step():
        for x in range(width):
            taper = 1 - abs(x + 0.5 - width / 2) / (width / 2)
            heat[height - 1][x] = int(peak * (0.4 + 0.6 * taper)) if rng.random() < 0.85 else int(peak * 0.3)
        for y in range(height - 1):
            for x in range(width):
                src = heat[y + 1][x]
                dst = min(width - 1, max(0, x + rng.randint(-1, 1)))
                heat[y][dst] = max(0, src - rng.choice((0, 1, 1, 2)))

    for _ in range(height * 2):
        step()
    for f in range(frames):
        for _ in range(3):
            step()
        for y in range(height):
            for x in range(width):
                taper = 1 - abs(x + 0.5 - width / 2) / (width / 2)
                h = heat[y][x]
                # Narrow tongues: the edges need more heat to show at all.
                if h > peak * (0.12 + (1 - taper) * 0.35):
                    sheet.putpixel((f * width + x, y), PALETTE[min(36, h * 36 // peak)])
    return sheet


def smoke_sheet(size, frames, seed):
    """Soft grey puffs (one per frame) built from overlapping dithered blobs; drawn tinted and faded in game."""
    rng = random.Random(seed)
    sheet = Image.new("RGBA", (size * frames, size), (0, 0, 0, 0))
    for f in range(frames):
        blobs = [(size / 2 + rng.uniform(-5, 5), size / 2 + rng.uniform(-4, 4), rng.uniform(6, size / 2.6)) for _ in range(6)]
        for y in range(size):
            for x in range(size):
                density = 0.0
                for bx, by, r in blobs:
                    dist = math.hypot(x + 0.5 - bx, y + 0.5 - by) / r
                    density = max(density, 1 - dist)
                if density <= 0:
                    continue
                # Ordered 2x2 dither on the thin edge keeps the puff pixel-crisp.
                if density < 0.25 and (x + y) % 2:
                    continue
                shade = int(150 + 60 * density)
                sheet.putpixel((f * size + x, y), (shade, shade - 4, shade - 8, int(min(1, density * 1.8) * 200)))
    return sheet


def write_wav(key, samples):
    with wave.open(out(key), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(44100)
        w.writeframes(b"".join(struct.pack("<h", max(-32767, min(32767, int(s * 32767)))) for s in samples))


def crackle(seconds=3.0, seed=7):
    rng = random.Random(seed)
    n = int(44100 * seconds)
    low = 0.0
    data = []
    for i in range(n):
        low += (rng.uniform(-1, 1) - low) * 0.02
        pop = rng.uniform(-1, 1) * (0.9 if rng.random() < 0.0009 else 0)
        fade = min(1, i / 2205, (n - i) / 2205)
        data.append((low * 0.35 + pop) * 0.5 * fade)
    return data


def spray(seconds=1.2, seed=11):
    rng = random.Random(seed)
    n = int(44100 * seconds)
    prev = 0.0
    data = []
    for i in range(n):
        white = rng.uniform(-1, 1)
        hiss = white - prev * 0.6
        prev = white
        env = min(1, i / 1500) * min(1, (n - i) / 6000)
        data.append(hiss * 0.28 * env)
    return data


if __name__ == "__main__":
    fire_sheet(24, 36, 6, 304).save(out("fire_small"))
    fire_sheet(80, 72, 6, 2015).save(out("fire_large"))
    smoke_sheet(32, 4, 91).save(out("smoke"))
    write_wav("sfx_fire", crackle())
    write_wav("sfx_spray", spray())
    for path in OUTPUTS.values():
        print(path)
