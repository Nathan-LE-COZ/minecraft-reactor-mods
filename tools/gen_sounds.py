#!/usr/bin/env python3
"""Sons synthétisés du mod (aucun échantillon externe) : numpy → WAV → OGG Vorbis (ffmpeg, libvorbis).

Usage : python3 tools/gen_sounds.py      Sortie : src/main/resources/assets/newreactors/sounds/**.ogg
Déterministe (graine fixe). Mono 44,1 kHz, comme les sons vanilla.
"""
import os
import subprocess
import tempfile
import wave

import numpy as np

SR = 44100
OUT = os.path.join(os.path.dirname(__file__), "..", "src/main/resources/assets/newreactors/sounds")
rng = np.random.default_rng(1102)


def t(sec):
    return np.arange(int(SR * sec)) / SR


def lowpass(x, cutoff):
    """Passe-bas 1er ordre, appliqué 2 fois (pente plus douce que le bruit blanc brut)."""
    a = np.exp(-2 * np.pi * cutoff / SR)
    for _ in range(2):
        y = np.empty_like(x)
        acc = 0.0
        for i, v in enumerate(x):
            acc = (1 - a) * v + a * acc
            y[i] = acc
        x = y
    return x


def fade(x, fin=0.01, fout=0.05):
    n_in, n_out = int(SR * fin), int(SR * fout)
    env = np.ones_like(x)
    if n_in:
        env[:n_in] = np.linspace(0, 1, n_in)
    if n_out:
        env[-n_out:] = np.linspace(1, 0, n_out)
    return x * env


def save(name, x, peak=0.85):
    x = x / (np.max(np.abs(x)) + 1e-9) * peak
    path = os.path.join(OUT, name + ".ogg")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tmp:
        wav = tmp.name
    with wave.open(wav, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes((x * 32767).astype("<i2").tobytes())
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", wav, "-c:a", "libvorbis", "-q:a", "4", path],
                   check=True)
    os.remove(wav)
    print(f"{name}.ogg  {len(x) / SR:.2f} s")


def geiger_click(seed):
    r = np.random.default_rng(seed)
    tt = t(0.035)
    burst = r.standard_normal(len(tt)) * np.exp(-tt / 0.0025)        # claquement du tube
    ring = np.sin(2 * np.pi * (2600 + 400 * seed) * tt) * np.exp(-tt / 0.006)  # résonance du boîtier
    x = burst + 0.6 * ring
    x[1:] -= 0.85 * x[:-1].copy()                                     # passe-haut : son sec
    return fade(x, 0.0, 0.01)


def alarm():
    out = []
    for f in (880.0, 660.0):                                          # bitonal, comme une sirène d'installation
        tt = t(0.45)
        tone = sum(np.sin(2 * np.pi * f * k * tt) / k for k in (1, 3, 5))   # carré adouci
        out.append(fade(tone, 0.01, 0.04))
        out.append(np.zeros(int(SR * 0.05)))
    return np.concatenate(out)


def turbine():
    tt = t(2.0)
    hum = sum(np.sin(2 * np.pi * 100 * k * tt + k) / k ** 1.3 for k in range(1, 7))   # alternance 100 Hz
    whine = 0.12 * np.sin(2 * np.pi * 1850 * tt) * (1 + 0.2 * np.sin(2 * np.pi * 3 * tt))  # aubes
    air = 0.6 * lowpass(rng.standard_normal(len(tt)), 900)            # souffle de vapeur
    return fade(hum * 0.5 + whine + air, 0.15, 0.15)                  # joué toutes les 2 s : fondus enchaînés


def crusher():
    tt = t(1.5)
    rumble = 0.8 * lowpass(rng.standard_normal(len(tt)), 160) + 0.4 * np.sin(2 * np.pi * 55 * tt)
    x = rumble.copy()
    for start in np.sort(rng.uniform(0.05, 1.35, 9)):                 # chocs de cailloux dans les mâchoires
        i = int(start * SR)
        n = int(SR * rng.uniform(0.03, 0.09))
        seg = rng.standard_normal(n) * np.exp(-np.arange(n) / (SR * 0.02)) * rng.uniform(0.6, 1.4)
        x[i:i + n] += seg[: len(x) - i]
    gear = 0.25 * np.sign(np.sin(2 * np.pi * 18 * tt)) * lowpass(rng.standard_normal(len(tt)), 2500)
    return fade(x + gear, 0.08, 0.15)


def main():
    for i in range(3):
        save(f"item/geiger_click{i + 1}", geiger_click(i))
    save("block/reactor_alarm", alarm())
    save("block/turbine_run", turbine(), peak=0.7)
    save("block/crusher_run", crusher(), peak=0.75)


if __name__ == "__main__":
    main()
