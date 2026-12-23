"""The pack's own sound effects, worked out from scratch (sines, noise and envelopes: no recordings, and nothing taken
from another mod or from the game), as mono Ogg Vorbis files in the companion mod
(assets/eternalblade/sounds/<name>.ogg). Mono, since Minecraft only fades and places a sound by distance if it is.

- shield_hit1 to 4: a hit on the Eternal Armor's shield (armor/EternalShield): a thump, a tone that dives as the field
  gives and takes it, a ripple of static running off it, and a faint glassy ring after. Four takes, one
  picked at random for each hit, so blows in a row don't sound stamped out. They're all but the same pitch, since the
  game plays them lower the less charge the shield has left.

usage: python3 -I tools/gen/sounds.py <pack dir>   (needs numpy, and ffmpeg with libvorbis)
"""
import os, subprocess, sys

import numpy as np

RATE = 44100
PEAK = 10 ** (-1 / 20)


def seconds(length):
    return np.arange(int(RATE * length)) / RATE


def swept(freq):
    """A sine whose frequency follows the array freq."""
    return np.sin(2 * np.pi * np.cumsum(freq) / RATE)


def band(noise, center, width):
    """Noise through a resonant band whose middle follows the array center (a state-variable filter)."""
    out, low, mid = np.empty_like(noise), 0.0, 0.0
    f = 2 * np.sin(np.pi * np.minimum(center, RATE / 7) / RATE)
    for i, x in enumerate(noise):
        low += f[i] * mid
        high = x - low - width * mid
        mid += f[i] * high
        out[i] = mid
    return out


def ring(rng, t, partials, decay):
    """A glassy ring: partials that aren't multiples of one another, the higher ones dying first."""
    out = np.zeros_like(t)
    for ratio, level in partials:
        out += level * np.sin(2 * np.pi * ratio * t + rng.uniform(0, 2 * np.pi)) * np.exp(-t / (decay * (1000 / ratio) ** 0.5))
    return out


def room(rng, dry, amount, decay):
    """A short tail, as of a small hard space."""
    t = seconds(decay * 4)
    tail = rng.standard_normal(len(t)) * np.exp(-t / decay) * np.minimum(1, t / 0.004)
    size = len(dry) + len(tail)
    wet = np.fft.irfft(np.fft.rfft(dry, size) * np.fft.rfft(tail, size), size)[: len(dry)]
    return dry + wet * amount * np.abs(dry).max() / np.abs(wet).max()


def shield_hit(take):
    rng = np.random.default_rng(1200 + take)
    t = seconds(0.6)
    lean = [1.0, 1.012, 0.988, 1.005][take]  # each take sits a hair higher or lower
    # The thump of the blow itself.
    thump = swept(52 + 95 * np.exp(-t / 0.022)) * np.exp(-t / 0.06)
    # The field: a tone diving from where it was struck to its hum, two voices a hair apart, driven until it buzzes.
    dive = lean * (185 + 620 * np.exp(-t / 0.036)) * (1 + 0.012 * np.sin(2 * np.pi * 23 * t))
    field = np.tanh(2.6 * (swept(dive) + 0.8 * swept(dive * 1.011) + 0.35 * swept(dive * 2.02))) * np.exp(-t / 0.104)
    field *= 0.72 + 0.28 * np.sin(2 * np.pi * np.cumsum(58 - 30 * np.minimum(1, t / 0.32)) / RATE)
    # Static running off it, falling and stuttering slower as it goes.
    flutter = 0.5 + 0.5 * np.sin(2 * np.pi * np.cumsum(57 * np.exp(-t / 0.28) + 11) / RATE + take)
    static = band(rng.standard_normal(len(t)), lean * (900 + 3900 * np.exp(-t / 0.096)), 0.35) * flutter ** 2 * np.exp(-t / 0.12)
    # The ring it leaves, high and quiet.
    glass = ring(rng, t, [(lean * f, a) for f, a in ((1318, 1.0), (2093, 0.7), (3136, 0.45), (4310, 0.3))], 0.19) * np.minimum(1, t / 0.006)
    crack = rng.standard_normal(len(t)) * np.exp(-t / 0.0035)
    mix = 0.50 * thump + 0.50 * field + 1.15 * static / np.abs(static).max() + 0.17 * glass + 0.35 * crack
    return room(rng, mix, 0.16, 0.056)


def write(path, sound):
    """Pressed a little, for loudness, then eased in and out so neither end clicks, at the same peak for every file."""
    sound = sound - sound.mean()
    sound = np.tanh(2.2 * sound / np.abs(sound).max())
    rise, fall = int(RATE * 0.0007), int(RATE * 0.06)
    sound[:rise] *= np.linspace(0, 1, rise)
    sound[-fall:] *= np.linspace(1, 0, fall) ** 2
    pcm = (sound * PEAK / np.abs(sound).max() * 32767).astype("<i2").tobytes()
    # bitexact: no random serial number, so a file made again from the same numbers comes out the same.
    subprocess.run(["ffmpeg", "-hide_banner", "-nostats", "-loglevel", "error", "-y", "-f", "s16le", "-ar", str(RATE), "-ac", "1", "-i", "-",
                    "-c:a", "libvorbis", "-q:a", "5", "-map_metadata", "-1", "-flags:a", "+bitexact", "-fflags", "+bitexact", path],
                   input=pcm, check=True)
    print(os.path.basename(path))


def main(pack):
    out = os.path.join(pack, "mod", "src", "main", "resources", "assets", "eternalblade", "sounds")
    for take in range(4):
        write(os.path.join(out, f"shield_hit{take + 1}.ogg"), shield_hit(take))


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else ".")
