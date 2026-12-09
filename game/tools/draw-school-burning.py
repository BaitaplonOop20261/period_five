"""Vẽ nền 'trường đang cháy' cho cảnh C-05 (kết thúc C) từ ui/menu.png, giữ nguyên kích thước 1672x941.

Chạy từ thư mục gốc repository (cần numpy và Pillow):
  python game/tools/draw-school-burning.py game/assets/ui/menu.png game/assets/ui/school-burning.png
Hiệu ứng (khói, lửa trong từng ô cửa theo phối cảnh, muội, tàn lửa) vẽ ở lưới 3-4px rồi phóng Nearest để giữ
chất pixel art. Chữ tiêu đề của ảnh menu được xóa. Ngẫu nhiên có seed cố định nên chạy lại cho cùng ảnh.
Tọa độ cửa sổ 304 trùng WINDOW trong EndingCEpilogueView."""
import sys, numpy as np
from PIL import Image, ImageFilter

src, dst = sys.argv[1], sys.argv[2]
rng = np.random.default_rng(304)
base = np.asarray(Image.open(src).convert('RGB')).astype(np.float32) / 255
H, W, _ = base.shape
S = 4
h, w = (H + S - 1) // S, (W + S - 1) // S
yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
BAYER = (np.array([[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]) + .5) / 16
bayer = np.tile(BAYER, (h // 4 + 1, w // 4 + 1))[:h, :w]

def up(a):
    return np.kron(a, np.ones((S, S)) if a.ndim == 2 else np.ones((S, S, 1)))[:H, :W]

def quant(a, levels, dither=.2):  # lượng tử, dither nhẹ: dải màu pixel art thay vì gradient mịn
    return np.floor(a * levels + .5 + (bayer - .5) * dither) / levels

def vnoise(cell, seed):
    r = np.random.default_rng(seed)
    g = r.random((int(h / cell) + 3, int(w / cell) + 3)).astype(np.float32)
    im = Image.fromarray(g, 'F').resize((int(w / cell + 3) * 8, int(h / cell + 3) * 8), Image.BICUBIC)
    a = np.asarray(im)
    return a[(yy / cell * 8).astype(int), (xx / cell * 8).astype(int)]

def fbm(cell, octaves, seed):
    out, amp, tot = 0, 1, 0
    for o in range(octaves):
        out = out + amp * vnoise(cell / 2 ** o, seed + o); tot += amp; amp *= .5
    return out / tot

# Cửa sổ 304 (pixel gốc, trùng WINDOW trong EndingCEpilogueView).
WX0, WY0, WX1, WY1 = 1418, 290, 1489, 368
wx, wy = (WX0 + WX1) / 2 / S, (WY0 + WY1) / 2 / S

def slope_at(y):
    # Mặt tiền lùi về bên trái: mép trên/dưới ô cửa nghiêng, càng lên cao càng dốc (đo theo lan can, cửa 304).
    return -.125 + (y - 290) * .00024
def quad(x0, y0, x1, y1):
    """Từ khung chữ nhật bao ngoài -> hình bình hành (mép trái/phải thẳng đứng, mép trên/dưới nghiêng)."""
    k0, k1 = slope_at(y0), slope_at(y1)
    xc = (x0 + x1) / 2
    t = y0 + abs(k0) * (x1 - x0) / 2; b = y1 - abs(k1) * (x1 - x0) / 2
    return x0, x1, xc, t, b, k0, k1
def inside_quad(X, Y, q, pad=0):
    x0, x1, xc, t, b, k0, k1 = q
    return (X >= x0 - pad) & (X < x1 + pad) & (Y >= t + k0 * (X - xc) - pad) & (Y < b + k1 * (X - xc) + pad)

# --- 1) Xóa chữ tiêu đề ở vùng trái: thay bằng màu tối của tán cây xung quanh.
img = base.copy()
lum = img.mean(2)
mask = np.zeros((H, W), bool); mask[70:390, 60:565] = True
mask &= lum > .22
mask = np.asarray(Image.fromarray(mask.astype(np.uint8) * 255).filter(ImageFilter.MaxFilter(11))) > 0
keep = (~mask).astype(np.float32)
blur = lambda a, r: np.asarray(Image.fromarray((np.clip(a, 0, 1) * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(r))) / 255
num = np.stack([blur(img[..., c] * keep, 18) for c in range(3)], -1)
den = blur(keep, 18)[..., None]
img = np.where(mask[..., None], np.clip(num / np.maximum(den, 1e-3), 0, .12), img)

# --- 2) Trời sập tối: giảm sáng, đẩy tông sang đỏ tím.
img = img ** 1.2 * np.array([.62, .42, .43])

# --- 3) Ánh lửa hắt lên mặt tiền (mượt, có dither), mạnh nhất quanh 304.
building = np.clip((xx - 150) / 30, 0, 1)
glow = 1.0 * np.exp(-np.hypot(xx - wx, (yy - wy) * 1.3) / 40)
for gx_, gy_, k in [(1251, 359, .7), (1645, 295, .55), (1067, 385, .55), (867, 415, .5), (711, 430, .4),
                    (1470, 514, .6), (1252, 530, .55), (1042, 541, .5), (867, 553, .45), (713, 566, .35),
                    (1470, 686, .45), (1252, 681, .42), (1042, 686, .38), (867, 691, .32)]:
    glow += k * np.exp(-np.hypot(xx - gx_ / S, (yy - gy_ / S) * 1.3) / 24)
glow += .25 * building * np.clip((yy - 55) / 20, 0, 1) * np.clip((200 - yy) / 30, 0, 1)  # cả mặt tiền hắt đỏ
glow = quant(np.clip(glow * .7, 0, 1) ** 1.3, 9)
img += up(glow)[..., None] * np.array([.62, .22, .05])

# --- 4+5) Lửa: các lưỡi lửa vẽ theo dải nhiệt (lõi vàng nhạt -> vàng -> cam -> viền đỏ), lưới 3px.
# Đáy lửa nằm trong khung cửa, lưỡi lửa trào lên tường và liếm mái, hơi ngả trái theo gió.
F = 3
gh_, gw_ = (H + F - 1) // F, (W + F - 1) // F
gy, gx = np.mgrid[0:gh_, 0:gw_].astype(np.float32)
jag = np.random.default_rng(5).random((gh_, gw_)) * .07
pal = np.array([[.50, .07, .02], [.86, .22, .04], [1, .50, .09], [1, .78, .26], [1, .95, .66]])
cuts = [.05, .28, .5, .7, .86]
def flame_field(x0, y0, x1, y1, tall, n, seed, lean=.22):
    r = np.random.default_rng(seed)
    top = y0 / F; bottom = y1 / F
    field = np.zeros((gh_, gw_))
    # Phần lửa trong ô cửa: cháy đều, nóng nhất ở đáy.
    q = quad(x0, y0, x1, y1)
    _, _, xc0, qt, qb, k0, k1 = q
    X, Y = gx * F + F / 2, gy * F + F / 2
    inwin = inside_quad(X, Y, q)
    topline = qt + k0 * (X - xc0)  # mép trên nghiêng của ô cửa tại từng cột
    field[inwin] = (.55 + .45 * (Y - topline) / (qb - qt))[inwin]
    for i in range(n):
        cx = (x0 + (x1 - x0) * (i + .5) / n) / F + r.normal(0, 1.2)
        hgt = tall / F * r.uniform(.55, 1.0) * (1.15 if 0 < i < n - 1 else .8)
        w0 = (x1 - x0) / F / n * r.uniform(1.3, 1.7)
        ph, fr, amp = r.uniform(0, 6.3), r.uniform(.18, .3), r.uniform(.6, 1.6)
        rise = (topline + (qb - qt) * .45) / F - gy  # lưỡi lửa bắt đầu từ giữa ô cửa, theo mép nghiêng
        t = np.clip(rise / hgt, 0, 1)
        xc = cx - lean * np.maximum(rise, 0) + amp * np.sin(rise * fr + ph) * t
        wd = w0 * (1 - t) ** .6 * (1 + .25 * np.sin(rise * .5 + ph)) + .01
        heat = np.clip(1 - np.abs(gx - xc) / wd, 0, 1) ** .7 * (1 - .5 * t) * (rise > 0) * (rise < hgt)
        field = np.maximum(field, heat)
    outside = ((X < x0 - 6) | (X >= x1 + 6) | ~inside_quad(X, Y, q, 3)) & (Y > topline - 4)
    field[outside] = 0  # không bò ra tường hai bên dưới mép trên ô cửa
    return np.clip(field - jag, 0, 1)
def paint_flames(field, power):
    global img
    f = field * power
    idx = np.zeros(f.shape, int) - 1
    for k, c in enumerate(cuts): idx[f > c] = k
    col = pal[np.maximum(idx, 0)]
    big = lambda a: np.kron(a, np.ones((F, F)) if a.ndim == 2 else np.ones((F, F, 1)))[:H, :W]
    paint = big((idx >= 0).astype(float)) > 0
    # Tán cây đứng trước mặt tiền (góc phải và góc trái dưới) vẫn che lửa.
    Yp, Xp = np.mgrid[0:H, 0:W]
    trees = ((Xp > 1560) & (Yp > 420)) | ((Xp < 780) & (Yp > 500))
    leaf = trees & (base[..., 1] > base[..., 0] * .92)
    leaf = np.asarray(Image.fromarray(leaf.astype(np.uint8) * 255).filter(ImageFilter.MaxFilter(3))) > 0
    img = np.where((paint & ~leaf)[..., None], big(col), img)
def window_bars(x0, y0, x1, y1, thresh):
    """Song cửa / nan chớp tối vẫn hiện trước lửa trong ô cửa."""
    Yw, Xw = slice(y0, y1), slice(x0, min(x1, W))
    Yg, Xg = np.mgrid[Yw, Xw]
    inq = inside_quad(Xg, Yg, quad(x0, y0, x1, y1))
    l = base[Yw, Xw].mean(2)
    lo, hi = np.percentile(l[inq], 15), np.percentile(l[inq], 85)
    bars = (np.clip((l - lo) / (hi - lo + 1e-3), 0, 1) < thresh) & inq
    Yp, Xp = Yg, Xg
    trees = ((Xp > 1560) & (Yp > 420)) | ((Xp < 780) & (Yp > 500))
    bars &= ~(trees & (base[Yw, Xw, 1] > base[Yw, Xw, 0] * .92))
    img[Yw, Xw][bars] = img[Yw, Xw][bars] * .2 + np.array([.10, .03, .02])
# Các ô cửa trên mặt tiền (pixel gốc): (x0, y0, x1, y1, độ cao lửa, số lưỡi, sức cháy).
# Tầng ba cháy mạnh nhất (bắt đầu từ 304), tầng hai cháy lan, tầng một mới bén lửa.
WINDOWS = [
    (WX0, WY0, WX1, WY1, 120, 3, 1.05), (1200, 322, 1302, 396, 85, 3, .98), (1617, 258, 1672, 332, 70, 2, .95),
    (1040, 360, 1095, 410, 60, 2, .92), (830, 390, 905, 440, 55, 2, .9), (682, 410, 740, 450, 40, 2, .85),
    (1410, 478, 1530, 550, 55, 3, .92), (1620, 470, 1672, 540, 45, 2, .9), (1200, 500, 1305, 560, 45, 3, .88),
    (990, 512, 1095, 570, 38, 3, .85), (830, 527, 905, 580, 30, 2, .8), (682, 542, 745, 590, 22, 2, .75),
    (1410, 652, 1530, 720, 30, 3, .82), (1200, 652, 1305, 710, 26, 3, .8), (990, 652, 1095, 720, 22, 3, .76),
    (830, 662, 905, 720, 16, 2, .72), (682, 672, 745, 720, 12, 2, .66), (1615, 645, 1672, 712, 26, 2, .8),
]
Yall, Xall = np.mgrid[0:H, 0:W]
TREES = ((Xall > 1560) & (Yall > 420)) | ((Xall < 780) & (Yall > 500))
LEAF = TREES & (base[..., 1] > base[..., 0] * .92)
LEAF = np.asarray(Image.fromarray(LEAF.astype(np.uint8) * 255).filter(ImageFilter.MaxFilter(3))) > 0
bigF = lambda a: np.kron(a, np.ones((F, F)) if a.ndim == 2 else np.ones((F, F, 1)))[:H, :W]
fire_n = bigF(np.asarray(Image.fromarray((np.random.default_rng(77).random((gh_, gw_)) * 255).astype(np.uint8))
               .filter(ImageFilter.GaussianBlur(1.6))) / 255)
def lerp_pal(v):
    v = np.clip(v, 0, .999) * (len(pal) - 1)
    i = np.floor(v).astype(int); f = (v - i)[..., None]
    return pal[i] * (1 - f) + pal[np.minimum(i + 1, len(pal) - 1)] * f
def window_room(x0, y0, x1, y1, power, smoke_frac):
    """Trong phòng đang cháy: phần dưới rực lửa không đều, trên trần là lớp khói đen dày cuộn xuống."""
    global img
    q = quad(x0, y0, x1, y1)
    _, _, xc0, qt, qb, k0, k1 = q
    m = inside_quad(Xall, Yall, q) & ~LEAF
    top = qt + k0 * (Xall - xc0)
    t = (Yall - top) / (qb - qt)                    # 0 ở mép trên, 1 ở mép dưới
    heat = (.35 + .75 * t + .55 * (fire_n - .5)) * power
    col = lerp_pal(quant_full(heat, 7))
    wave = smoke_frac + .12 * np.sin(Xall * .09 + y0) + .1 * (fire_n - .5)
    sm = np.clip((wave - t) / .12, 0, 1)[..., None]  # lớp khói trên trần, mép gợn
    smokec = np.array([.09, .05, .045]) + col * .18
    out = col * (1 - sm) + smokec * sm
    img[m] = out[m]
def quant_full(a, levels):
    return np.round(a * levels) / levels
def soot(x0, y0, x1, y1, k):
    """Vệt muội đen loang hình quạt trên đầu ô cửa."""
    global img
    q = quad(x0, y0, x1, y1); xc, qt = q[2], q[3]
    wdt = (x1 - x0) / 2
    up_ = qt - Yall
    fan = np.exp(-((Xall - xc + up_ * .25) / (wdt * (1 + up_ / 70))) ** 2) * np.exp(-np.maximum(up_, 0) / 55) * (up_ > -2)
    fan = quant_full(fan * k, 5)
    img *= (1 - .55 * fan)[..., None]
def tongues_out(x0, y0, x1, y1, tall, n, seed, power):
    """Lưỡi lửa thoát ra từ mép trên ô cửa, ngả trái theo gió; viền ngoài trong suốt dần, không có nét viền cứng."""
    global img
    r = np.random.default_rng(seed)
    q = quad(x0, y0, x1, y1); _, _, xc0, qt, qb, k0, _ = q
    X, Y = gx * F + F / 2, gy * F + F / 2
    topline = qt + k0 * (X - xc0)
    field = np.zeros((gh_, gw_))
    for i in range(n):
        cx = (x0 + (x1 - x0) * (i + .5) / n) / F + r.normal(0, 1)
        hgt = tall / F * r.uniform(.5, 1.0)
        w0 = (x1 - x0) / F / n * r.uniform(.9, 1.3)
        ph, fr, amp = r.uniform(0, 6.3), r.uniform(.2, .35), r.uniform(.8, 2)
        rise = (topline + 6) / F - gy
        tt = np.clip(rise / hgt, 0, 1)
        xc = cx - .3 * np.maximum(rise, 0) + amp * np.sin(rise * fr + ph) * tt
        wd = w0 * (1 - tt) ** .8 * (1 + .3 * np.sin(rise * .6 + ph)) + .01
        heat = np.clip(1 - np.abs(gx - xc) / wd, 0, 1) ** .6 * (1 - .6 * tt) * (rise > 0) * (rise < hgt)
        field = np.maximum(field, heat)
    field[(X < x0 - 4) | (X > x1 + 4)] *= (Y < topline - 2)[(X < x0 - 4) | (X > x1 + 4)]
    f = np.clip(field * power - jag * .6, 0, 1)
    alpha = bigF(np.clip((f - .08) / .25, 0, 1))
    alpha = quant_full(alpha, 3)[..., None] * (~LEAF)[..., None]
    col = bigF(lerp_pal(quant_full(f * 1.1, 6)))
    img = img * (1 - alpha) + col * alpha
def window_plume(x0, y0, x1, y1, k, tall, seed):
    """Khói đen tràn ra từ đầu ô cửa, bốc lên và dạt trái."""
    q = quad(x0, y0, x1, y1); xc, qt = q[2] / S, q[3] / S
    n = fbm(5, 4, seed)
    up_ = qt - yy
    along = np.clip(up_ / (tall / S), 0, 1)
    centre = xc - along ** 1.2 * tall / S * .6 + (n - .5) * 6
    wdt = (x1 - x0) / S * .35 + along * tall / S * .35
    p = np.exp(-((xx - centre) / wdt) ** 2) * (up_ > -1) * (1 - along) ** .7
    return np.clip(p * (.5 + n) * k, 0, .85)

for i, (x0, y0, x1, y1, tall, n, power) in enumerate(WINDOWS):
    soot(x0, y0, x1, y1, power)
for i, (x0, y0, x1, y1, tall, n, power) in enumerate(WINDOWS):
    floor_ = 3 if y1 < 460 else (2 if y1 < 600 else 1)
    window_room(x0, y0, x1, y1, power, {3: .22, 2: .32, 1: .45}[floor_])
    window_bars(x0, y0, x1, y1, .32 if i == 0 else .45)
# Khói từ các ô cửa, vẽ ở lưới 4px.
wsm = np.zeros((h, w))
for i, (x0, y0, x1, y1, tall, n, power) in enumerate(WINDOWS):
    wsm = np.maximum(wsm, window_plume(x0, y0, x1, y1, power * .9, 70 + tall * .6, 200 + i))
wsm = quant(wsm, 6)
_wn = fbm(14, 5, 21)
wcol = np.stack([.07 + .05 * _wn, .045 + .03 * _wn, .04 + .03 * _wn], -1)
Wm = up(wsm)[..., None] * (~LEAF)[..., None]
img = img * (1 - Wm) + up(wcol) * Wm
# Lưỡi lửa vẽ sau khói để giữ màu rực; khói phủ lên phần ngọn qua lớp khói trời ở bước 6.
for i, (x0, y0, x1, y1, tall, n, power) in enumerate(WINDOWS):
    if tall >= 30:
        tongues_out(x0, y0, x1, y1, tall, n, 100 + i, power)
# Ánh lửa toả quanh vùng sáng (bloom), pixel hoá ở lưới 4px.
bright = np.clip((img.mean(2) - .45) * 2, 0, 1)
small = np.asarray(Image.fromarray((bright * 255).astype(np.uint8)).resize((w, h), Image.BOX)) / 255
bloom = np.asarray(Image.fromarray((small * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(6))) / 255
img += up(quant(np.clip(bloom * 1.6, 0, 1), 8))[..., None] * np.array([.55, .2, .04])

# --- 6) Khói đặc: cột chính trên 304 dạt sang trái, thêm cột nhỏ, rồi loang thành mây khói che trời.
warp = fbm(20, 3, 30)
n1, n2 = fbm(14, 5, 21), fbm(30, 4, 22)
def plume(cx, base_y, drift, spread, seed):
    along = np.clip((base_y - yy) / base_y, 0, 1)
    centre = cx - along ** 1.3 * drift + (warp - .5) * 40 * along
    width = 6 + along * spread
    p = np.exp(-((xx - centre) / width) ** 2) * (yy < base_y)
    return np.clip(p * (.6 + .9 * fbm(12, 5, seed)) - .2, 0, 1), along
p1, a1 = plume(wx + 2, WY0 / S - 18, 190, 70, 41)
p2, _ = plume(312, 70, 120, 35, 42)
p3, _ = plume(414, 52, 80, 25, 43)
p4, _ = plume(266, 88, 110, 40, 44)   # trên các phòng tầng ba bên trái
p5, _ = plume(216, 96, 90, 32, 45)
p6, _ = plume(355, 72, 140, 45, 46)
sky = np.clip((.66 - yy / h) * 1.6, 0, 1) * np.clip((n2 - .25) * 2.2, 0, 1)
smoke = np.clip(np.maximum.reduce([p1 * 1.15, p2, p3, p4, p5, p6, sky * .8]), 0, .95)
smoke = quant(smoke, 7)
shade = .05 + .13 * n1
scol = np.stack([shade * 1.15, shade * .9, shade * .92], -1)
# Đáy khói được lửa rọi đỏ cam, càng lên cao càng xám.
lit = np.clip(1 - (WY0 / S - yy) / 45, 0, 1) * np.clip((xx - 150) / 40, 0, 1)
lit = lit ** 1.5  # mượt, tránh vạch ngang trên trời
scol = scol + lit[..., None] * np.array([.55, .18, .04])
Sm = up(smoke)[..., None]
img = img * (1 - Sm) + up(scol) * Sm

# --- 7) Trời đỏ quạch phía sau khói, ánh lửa phản lên mây.
skyglow = quant(np.clip(1 - np.hypot(xx - wx, (yy - wy) * .8) / 220, 0, 1) ** 1.6, 5) * np.clip((80 - yy) / 30, 0, 1)
img += up(skyglow)[..., None] * np.array([.22, .06, .01]) * (1 - Sm)

# --- 8) Tàn lửa bay theo khói.
for _ in range(190):
    t = rng.random() ** .7
    ey = (WY0 / S - 6) * (1 - t * .97)
    ex = rng.uniform(170, w) - t ** 1.3 * 120 + rng.normal(0, 4 + 40 * t)
    if 0 <= ey < h and 0 <= ex < w:
        c = [1, .9, .45] if rng.random() < .35 else [1, .52, .12]
        Y, X = int(ey) * S, int(ex) * S
        img[Y:Y + S, X:X + S] = c

out = (np.clip(img, 0, 1) * 255).astype(np.uint8)
Image.fromarray(out).save(dst)
print('saved', dst, out.shape)
