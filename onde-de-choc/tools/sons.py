#!/usr/bin/env python3
"""Fabrique les sons de l'addon : du bruit filtre, des balayages graves et de l'echo.

    python3 tools/sons.py            ecrit src/main/resources/assets/ondedechoc/sounds/*.ogg

Il faut numpy et ffmpeg. Le tirage est fixe : relancer le script redonne les memes sons.
"""
import subprocess
import sys
from pathlib import Path

import numpy as np

RATE = 44100
OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/ondedechoc/sounds"


def times(seconds):
    return np.arange(int(seconds * RATE)) / RATE


def band(rng, seconds, low, high):
    """Du bruit limite a une bande, aux bords adoucis, de force 1."""
    count = int(seconds * RATE)
    spectrum = np.fft.rfft(rng.standard_normal(count))
    freq = np.fft.rfftfreq(count, 1 / RATE)
    shape = 1 / (1 + (low / np.maximum(freq, 1e-3)) ** 6) / (1 + (freq / high) ** 6)
    sound = np.fft.irfft(spectrum * shape, count)
    return sound / (np.std(sound) + 1e-9)


def body(rng, seconds, layers):
    """Chaque bande s'eteint a son rythme : les aigus d'abord, les graves en dernier."""
    t = times(seconds)
    total = np.zeros_like(t)
    for low, high, gain, fall in layers:
        total += band(rng, seconds, low, high) * gain * np.exp(-t / fall)
    return total


def sweep(seconds, start, end, bend, fall):
    t = times(seconds)
    freq = end + (start - end) * np.exp(-t / bend)
    return np.sin(2 * np.pi * np.cumsum(freq) / RATE) * np.exp(-t / fall)


def echo(rng, dry, seconds, high, amount):
    """Une queue de reverberation : du bruit qui s'eteint, assourdi."""
    t = times(seconds)
    tail = band(rng, seconds, 30, high) * np.exp(-t / (seconds / 4.5)) * np.minimum(t / 0.02, 1)
    size = len(dry) + len(tail)
    wet = np.fft.irfft(np.fft.rfft(dry, size) * np.fft.rfft(tail, size), size)
    wet /= np.max(np.abs(wet)) + 1e-9
    out = np.zeros(size)
    out[: len(dry)] += dry
    return out + wet * amount * np.max(np.abs(dry))


def patter(rng, seconds, start, end, count, low, high):
    """Des gravats qui retombent."""
    total = np.zeros(int(seconds * RATE))
    for at in start + (end - start) * rng.power(0.8, count):
        length = rng.uniform(0.006, 0.03)
        grain = band(rng, 0.06, low, high)[: int(0.06 * RATE)] * np.exp(-times(0.06) / length)
        first = int(at * RATE)
        last = min(first + len(grain), len(total))
        total[first:last] += grain[: last - first] * rng.uniform(0.2, 1) * (1 - (at - start) / (end - start) * 0.6)
    return total


def slow(rng, seconds, low, high, depth):
    """Une ondulation lente, pour qu'un grondement roule au lieu de souffler."""
    wave = band(rng, seconds, low, high)
    return np.clip(1 + depth * wave, 0.05, None)


def attack(sound, seconds):
    n = int(seconds * RATE)
    sound[:n] *= np.linspace(0, 1, n)
    return sound


def write(name, sound, peak=0.94, drive=1.0, cut=None):
    if cut:
        sound = sound[: int(cut * RATE)]
    sound = np.tanh(sound / (np.max(np.abs(sound)) + 1e-9) * drive) / np.tanh(drive)
    fade = min(int(0.35 * RATE), len(sound) // 4)
    sound[-fade:] *= np.linspace(1, 0, fade) ** 2
    data = (np.clip(sound * peak, -1, 1) * 32767).astype("<i2").tobytes()
    OUT.mkdir(parents=True, exist_ok=True)
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "s16le", "-ar", str(RATE), "-ac", "1", "-i", "-",
                    "-c:a", "libvorbis", "-q:a", "4", "-map_metadata", "-1", str(OUT / f"{name}.ogg")], input=data, check=True)
    level = 20 * np.log10(np.sqrt(np.mean(sound ** 2)) + 1e-9)
    print(f"{name:14s} {len(sound) / RATE:5.1f} s  {level:6.1f} dB  {(OUT / (name + '.ogg')).stat().st_size // 1024} Ko")


def near(index):
    rng = np.random.default_rng(100 + index)
    pitch = [1.0, 0.86, 1.14][index]
    dry = body(rng, 2.4, [(22, 60, 1.2, 0.50), (60, 150, 1.1, 0.30), (150, 420, 0.8, 0.16), (420, 1300, 0.55, 0.085),
                          (1300, 5000, 0.42, 0.040), (5000, 14000, 0.30, 0.016)])
    dry += 2.6 * sweep(2.4, 105 * pitch, 31 * pitch, 0.075, 0.42)
    dry = attack(dry, 0.002)
    full = echo(rng, dry, 1.8, 900, 0.22)
    full[: int(2.4 * RATE)] += 0.16 * patter(rng, 2.4, 0.35, 2.3, 60, 900, 5200)
    write(f"proche{index + 1}", full, drive=2.3, cut=3.0)


def far(index):
    rng = np.random.default_rng(200 + index)
    dry = body(rng, 1.6, [(20, 55, 1.3, 0.60), (55, 130, 1.0, 0.38), (130, 330, 0.45, 0.18)])
    dry += 1.6 * sweep(1.6, 70, 28, 0.12, 0.55)
    dry = attack(dry, 0.012)
    total = np.zeros(int(6 * RATE))
    total[: len(dry)] += dry
    for k in range(9):
        # l'echo des collines : chaque renvoi est plus sourd que le precedent
        at = int((0.16 + 0.26 * k + rng.uniform(0, 0.22)) * RATE)
        copy = body(rng, 1.4, [(20, 60, 1.0, 0.5), (60, 150 - k * 8, 0.6, 0.35)]) * 0.42 * 0.74 ** k
        copy = attack(copy, 0.05)
        total[at: at + len(copy)] += copy[: len(total) - at]
    write(f"loin{index + 1}", echo(rng, total, 2.6, 260, 0.20), drive=1.5, cut=5.2)


def nuke():
    rng = np.random.default_rng(300)
    seconds = 11
    t = times(seconds)
    dry = body(rng, seconds, [(17, 48, 1.5, 3.1), (48, 115, 1.25, 1.9), (115, 300, 0.8, 1.0), (300, 900, 0.55, 0.42),
                              (900, 3200, 0.42, 0.16), (3200, 11000, 0.34, 0.055)])
    dry *= 0.45 + 0.55 * slow(rng, seconds, 1.5, 7, 0.45)
    dry += 3.4 * sweep(seconds, 88, 21, 0.20, 1.5)
    # la seconde secousse : l'air revient
    back = body(rng, 5, [(17, 60, 1.2, 1.4), (60, 220, 0.8, 0.7), (220, 900, 0.35, 0.25)])
    at = int(0.52 * RATE)
    dry[at: at + len(back)] += 0.8 * attack(back, 0.04)
    dry += 0.10 * patter(rng, seconds, 1.0, 6.5, 160, 500, 3500)
    write("souffle", echo(rng, attack(dry, 0.0015), 3.5, 420, 0.24), drive=2.6, cut=11)
    seconds = 17
    t = times(seconds)
    roar = band(rng, seconds, 17, 70) * 1.2 + band(rng, seconds, 60, 170) * 0.55 + band(rng, seconds, 170, 620) * 0.14
    roar *= slow(rng, seconds, 0.6, 5, 0.40) * np.minimum(t / 1.1, 1) * np.exp(-t / 7.5)
    write("grondement", roar, drive=1.5)


def energy():
    rng = np.random.default_rng(400)
    seconds = 2.6
    t = times(seconds)
    rise = np.minimum(t / seconds, 1) ** 1.6
    freq = 70 + 520 * rise ** 1.5
    phase = 2 * np.pi * np.cumsum(freq) / RATE
    hum = np.sin(phase + 1.8 * np.sin(phase * 0.503)) + 0.5 * np.sin(phase * 2.01 + 1.1 * np.sin(phase * 1.49))
    crackle = band(rng, seconds, 1800, 9000) * (band(rng, seconds, 8, 38) > 1.1) * 0.8
    write("charge", (hum * 0.9 + crackle + band(rng, seconds, 200, 1500) * 0.35 * rise) * (0.12 + 0.88 * rise) * np.minimum(t / 0.05, 1), drive=1.4)
    seconds = 3.2
    t = times(seconds)
    dry = body(rng, seconds, [(20, 60, 1.2, 0.8), (60, 160, 1.0, 0.5), (160, 600, 0.6, 0.2), (600, 4000, 0.5, 0.08), (4000, 13000, 0.4, 0.05)])
    dry += 2.4 * sweep(seconds, 160, 27, 0.10, 0.7)
    for k, ratio in enumerate((1.0, 1.47, 2.09, 2.76, 3.52)):
        dry += 0.34 / (k + 1) * np.sin(2 * np.pi * 233 * ratio * t + k) * np.exp(-t / (1.1 - 0.15 * k))
    write("decharge", echo(rng, attack(dry, 0.002), 2.4, 1500, 0.26), drive=2.1, cut=3.6)


if __name__ == "__main__":
    for i in range(3):
        near(i)
    for i in range(2):
        far(i)
    nuke()
    energy()
    sys.exit(0)
