"""Les deux images de l'addon : python3 tools/dessins.py (numpy et pillow).

puffs.png : seize bouffees, chacune faite de quelques lobes ronds poses les uns sur les autres.
            rouge et vert : l'orientation du lobe ; bleu : sa hauteur ; alpha : l'ordre dans lequel
            la bouffee se troue en se dissipant (0 : hors du dessin).
palette.png : huit tons par ligne, du plus sombre au plus clair. Les lignes 0 a 6 sont les feux,
              dans l'ordre de render/Fire.java, 8 la fumee, 9 l'eau et la vapeur, 10 la cendre.

On peut aussi retoucher palette.png a la main : le jeu la relit avec F3+T.
"""
import numpy as np
from PIL import Image

SIDE = 64
OUT = "src/main/resources/assets/ondedechoc/textures/effect/"

PALETTE = {
    0: "3A1712 6E1F10 A8300F DB5413 F58A1F FFC23D FFE98A FFFBE3",   # feu
    1: "0E2A14 17501C 238026 45B52F 86DB3A C6F25C EEFCA0 FDFFE8",   # balefire
    2: "2A1036 51185F 86268C C23EAD EE6CC0 FF9FD6 FFD3EE FFF6FD",   # antimatiere
    3: "0F2238 1A3F66 2A679B 4795C9 7DBFE6 B0DDF5 DAF1FC F7FDFF",   # froid
    4: "12060A 2C0A12 56101B 8A1A22 C22D2D E85A48 FF9E86 FFE3D6",   # digamma
    5: "06302F 0B5650 128A7C 22BFA5 5CE6C8 9CFAE0 D3FFF1 F7FFFC",   # schrabidium
    6: "0E1B40 17347A 2557BD 3F86EE 78B4FF B0D6FF DCEEFF FBFDFF",   # solinium, IEM
    8: "14100F 231C1A 352B27 4B3F39 655750 82736A A09187 BDB0A5",   # fumee
    9: "5C7C93 7E9DB1 A1BCCB C2D6E0 DCE8EE EEF5F8 F9FCFD FFFFFF",   # eau, vapeur
    10: "1B1918 2B2826 3C3835 4E4945 625C57 78716B 8F8880 A8A198",  # cendre
}


def lobes(rng):
    out = [(0.0, 0.0, 0.0, 0.60)]
    count = rng.integers(5, 8)
    first = rng.uniform(0, 6.283)
    for i in range(count):
        a = first + i * 6.283 / count + rng.uniform(-.22, .22)
        d = rng.uniform(.44, .60)
        out.append((np.cos(a) * d, np.sin(a) * d, rng.uniform(-.08, .10), rng.uniform(.30, .46)))
    for _ in range(rng.integers(1, 4)):
        a = rng.uniform(0, 6.283)
        d = rng.uniform(.10, .34)
        out.append((np.cos(a) * d, np.sin(a) * d, rng.uniform(.16, .30), rng.uniform(.32, .46)))
    # le dessin tient dans sa case, avec une marge
    reach = max(max(abs(x), abs(y)) + r for x, y, _, r in out) / 0.93
    return [(x / reach, y / reach, z / reach, r / reach) for x, y, z, r in out]


def puff(rng):
    y, x = np.mgrid[0:SIDE, 0:SIDE]
    u = (x + .5) / SIDE * 2 - 1
    v = 1 - (y + .5) / SIDE * 2
    top = np.full((SIDE, SIDE), -9.0)
    nx = np.zeros((SIDE, SIDE))
    ny = np.zeros((SIDE, SIDE))
    for cx, cy, cz, r in lobes(rng):
        d2 = (u - cx) ** 2 + (v - cy) ** 2
        z = np.where(d2 < r * r, cz + np.sqrt(np.maximum(r * r - d2, 0)), -9)
        above = z > top
        top = np.where(above, z, top)
        nx = np.where(above, (u - cx) / r, nx)
        ny = np.where(above, (v - cy) / r, ny)
    inside = top > -5
    height = np.where(inside, np.clip((top + .05) / .80, 0, 1), 0)
    # des trous ronds s'ouvrent pres du centre ; les bords partent en dernier
    order = np.full((SIDE, SIDE), 9.0)
    for _ in range(4):
        hx, hy, hr = rng.uniform(-.45, .45), rng.uniform(-.55, .15), rng.uniform(.55, 1.0)
        order = np.minimum(order, np.sqrt((u - hx) ** 2 + (v - hy) ** 2) / hr)
    order = order + .30 * (height - .5) + .25 * v
    low, high = order[inside].min(), order[inside].max()
    order = np.where(inside, .06 + .94 * (order - low) / (high - low), 0)
    return np.stack([nx * .5 + .5, ny * .5 + .5, height, order], -1)


def main():
    rng = np.random.default_rng(11)
    sheet = np.zeros((SIDE * 4, SIDE * 4, 4))
    for k in range(16):
        sheet[k // 4 * SIDE:(k // 4 + 1) * SIDE, k % 4 * SIDE:(k % 4 + 1) * SIDE] = puff(rng)
    Image.fromarray((sheet * 255 + .5).astype("uint8"), "RGBA").save(OUT + "puffs.png", optimize=True)

    palette = Image.new("RGBA", (8, 16), (255, 0, 255, 255))
    for row, tones in PALETTE.items():
        for i, tone in enumerate(tones.split()):
            palette.putpixel((i, row), tuple(int(tone[c:c + 2], 16) for c in (0, 2, 4)) + (255,))
    palette.save(OUT + "palette.png", optimize=True)


if __name__ == "__main__":
    main()
