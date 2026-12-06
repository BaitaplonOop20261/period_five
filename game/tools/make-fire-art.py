"""Placeholder art and sound for the C2 hallucinated fire (PROPOSED in ASSET_SPEC; replace with final art).

Run from the repository root:  python game/tools/make-fire-art.py
Writes only the files listed in OUTPUTS below. Deterministic (fixed seeds), so re-running gives identical files.
Needs Pillow. Sounds use only the standard library.
"""
import math
import os
import random
import struct
import wave

from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "assets")
OUTPUTS = {
    "fire_small": "effects/fire_small.png",
    "fire_large": "effects/fire_large.png",
    "cabinet": "sprites/props/fire_cabinet.png",
    "cabinet_empty": "sprites/props/fire_cabinet_empty.png",
    "inspection": "ui/inspection/fire_cabinet.png",
    "inspection_empty": "ui/inspection/fire_cabinet_empty.png",
    "extinguisher": "sprites/props/extinguisher.png",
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


def cabinet(empty):
    """Wall fire cabinet seen from the front: red box, glass door, extinguisher (or empty hook) inside."""
    img = Image.new("RGBA", (24, 34), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 23, 33], fill=(96, 18, 16, 255))
    d.rectangle([1, 1, 22, 32], fill=(176, 34, 28, 255))
    d.rectangle([3, 4, 20, 29], fill=(48, 40, 38, 255))
    if empty:
        d.rectangle([10, 7, 13, 8], fill=(150, 150, 150, 255))
    else:
        d.rectangle([8, 9, 15, 27], fill=(200, 30, 26, 255))
        d.rectangle([9, 6, 13, 8], fill=(30, 30, 30, 255))
        d.rectangle([10, 13, 13, 17], fill=(236, 220, 180, 255))
        d.line([(15, 9), (17, 13), (17, 22)], fill=(30, 30, 30, 255))
    d.line([(4, 5), (8, 5)], fill=(200, 220, 230, 160))
    d.rectangle([7, 30, 16, 31], fill=(240, 232, 210, 255))
    return img


def inspection(empty):
    small = cabinet(empty)
    big = Image.new("RGBA", (480, 320), (40, 34, 30, 255))
    d = ImageDraw.Draw(big)
    d.rectangle([0, 230, 480, 320], fill=(58, 70, 62, 255))
    for x in range(0, 480, 24):
        d.line([(x, 230), (x, 320)], fill=(46, 56, 50, 255))
    big.alpha_composite(small.resize((24 * 8, 34 * 8), Image.NEAREST), (144, 22))
    return big


def extinguisher():
    img = Image.new("RGBA", (20, 40), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([3, 10, 16, 39], radius=4, fill=(196, 32, 26, 255))
    d.rectangle([5, 16, 14, 25], fill=(236, 220, 180, 255))
    d.rectangle([7, 5, 12, 9], fill=(30, 30, 30, 255))
    d.rectangle([6, 2, 15, 4], fill=(60, 60, 60, 255))
    d.rectangle([12, 5, 13, 6], fill=(220, 200, 40, 255))
    return img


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
    cabinet(False).save(out("cabinet"))
    cabinet(True).save(out("cabinet_empty"))
    inspection(False).save(out("inspection"))
    inspection(True).save(out("inspection_empty"))
    extinguisher().save(out("extinguisher"))
    write_wav("sfx_fire", crackle())
    write_wav("sfx_spray", spray())
    for path in OUTPUTS.values():
        print(path)
