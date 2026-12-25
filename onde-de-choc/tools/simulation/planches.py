"""Range les images brutes de camera.cpp en planches JPEG que le jeu sait lire.

planches.py <images brutes> <dossier> <images par cote> <largeur du cadre> <bas du cadre>

La largeur et le bas du cadre sont en rayons de l'explosion. Trois variables d'environnement :
CELLS   cellules du calcul par rayon (obligatoire)
FLOU    flou des flammes, en pixels : les plus froides gardent des stries de la largeur d'une cellule
NAPPE   efface la nappe de poussiere couchee autour d'un champignon : de cote, ce n'est qu'un trait
"""
import json
import os
import sys

import numpy as np
from PIL import Image

C2 = 10.06  # constante de Planck pour 650 nm et 2200 K : la meme que dans film.fsh
CELLS = float(os.environ["CELLS"])
BLUR = float(os.environ.get("FLOU", 0))
FLAT = bool(os.environ.get("NAPPE"))
QUALITY = 90

# les canaux d'un pixel brut
RIGHT, ABOVE, FRONT, LEFT, BELOW, BEHIND, ALPHA, GLOW, MOVE_X, MOVE_Y, EARTH = range(11)

raw, out, side = sys.argv[1], sys.argv[2], int(sys.argv[3])
wide, low = float(sys.argv[4]), float(sys.argv[5])

with open(raw, "rb") as f:
    count, width, height, channels = (int(v) for v in np.fromfile(f, "i4", 4))
    f.seek(16 + 4 * count * width * height * channels)
    times = np.fromfile(f, "f4", count)
    scales = np.fromfile(f, "f4", count)
images = np.memmap(raw, "f4", "r", offset=16, shape=(count, height, width, channels))
if count > side * side:
    sys.exit(f"{count} images ne tiennent pas dans une planche de {side} par {side}")
if times[0] > 0.2:
    times = times - times[0]


def smooth(a, b, v):
    t = np.clip((v - a) / (b - a), 0, 1)
    return t * t * (3 - 2 * t)


def keep(i):
    """Ce qu'il faut garder de chaque pixel : tout, sauf la nappe couchee loin de la tige."""
    if not FLAT:
        return 1.0
    frame = wide * scales[i]
    x = np.abs((np.arange(width) + 0.5) / width - 0.5) * frame
    y = (1 - (np.arange(height) + 0.5) / height) * frame + low * scales[i]
    return 1 - smooth(0.7, 1.7, x)[None, :] * (1 - smooth(0.10, 0.45, y))[:, None]


def blur(a):
    if BLUR <= 0:
        return a
    reach = int(3 * BLUR + 1)
    kernel = np.exp(-0.5 * (np.arange(-reach, reach + 1) / BLUR) ** 2)
    kernel /= kernel.sum()
    for axis in (0, 1):
        a = sum(kernel[j + reach] * np.roll(a, j, axis) for j in range(-reach, reach + 1))
    return a


def heat(i):
    """La temperature qui donnerait cette lumiere, de 0 (660 K) a 1 (2420 K)."""
    light = np.maximum(blur(np.array(images[i][..., GLOW])), 1e-9)
    return np.clip((C2 / (C2 - np.log(light)) - 0.30) / 0.80, 0, 1)


def lit(channel):
    """La fumee eclairee d'un cote, en racine carree pour garder les ombres."""
    return lambda i: np.sqrt(np.clip(images[i][..., channel] * keep(i), 0, 1))


def moved(channel):
    """Le chemin fait jusqu'a l'image suivante, en largeurs de cadre."""
    wait = np.append(np.diff(times), times[-1] - times[-2])
    return lambda i: np.clip(images[i][..., channel] * wait[i] / (CELLS * wide * scales[i]), -0.15, 0.15)


def sheet(draw, shrink=1):
    w = width // shrink
    page = np.zeros((side * w, side * w), "f4")
    for i in range(count):
        a = draw(i)
        if shrink > 1:
            a = a[: height // shrink * shrink, : w * shrink].reshape(height // shrink, shrink, w, shrink).mean((1, 3))
        y, x = i // side * w, i % side * w
        page[y : y + a.shape[0], x : x + w] = a
    return page


def save(name, page, quality=QUALITY):
    Image.fromarray((np.clip(page, 0, 1) * 255 + 0.5).astype("u1"), "L").save(f"{out}/{name}.jpg", quality=quality, optimize=True)


os.makedirs(out, exist_ok=True)
save("opacite", sheet(lambda i: images[i][..., ALPHA] * keep(i)))
save("chaleur", sheet(heat))
save("haut", sheet(lit(ABOVE)))
save("face", sheet(lit(FRONT)))
for name, channel in (("droite", RIGHT), ("gauche", LEFT), ("bas", BELOW), ("dos", BEHIND)):
    save(name, sheet(lit(channel), 2))
across, up = sheet(moved(MOVE_X), 4), sheet(moved(MOVE_Y), 4)
most = float(np.percentile(np.abs(np.stack([across, up])), 99.9)) + 1e-6
save("vers_x", across / most * 0.5 + 0.5, 95)
save("vers_y", up / most * 0.5 + 0.5, 95)
save("sol", sheet(lambda i: images[i][..., EARTH], 4), 85)

with open(f"{out}/film.json", "w") as f:
    json.dump({
        "cote": side, "large": wide, "bas": low, "mouvement": round(most, 5),
        "temps": [round(float(t), 4) for t in times], "echelles": [round(float(s), 4) for s in scales],
    }, f)
print(count, "images de", width, "x", height, ":", sum(os.path.getsize(f"{out}/{n}") for n in os.listdir(out)) // 1024, "Ko")
