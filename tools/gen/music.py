"""The pack's music: each track in tools/gen/music/ becomes an Ogg Vorbis file in the companion mod
(assets/eternalblade/sounds/music/<name>.ogg), the format Minecraft plays.

Each is brought to the same loudness first, -20 LUFS with peaks under -2 dBTP: between vanilla's menu
music (about -21 to -25 LUFS) and its game music (about -13 to -18), so a track doesn't jump out next to
vanilla's. Music generators and streaming services master louder (theme.mp3 came at -16). The
loudness is measured on a first pass and applied exactly on the second (ffmpeg's loudnorm).

The tracks, and where they play (client/ThemeMusic):
- theme: the main theme, "Blocks at Dusk". The title screen and every other menu, the legend's telling
  (client/IntroScreen) and the ending (client/fold/EndingScreen).

usage: python3 -I tools/gen/music.py <pack dir>   (needs ffmpeg with libvorbis)
"""
import json, os, subprocess, sys

TARGET_LUFS, TARGET_PEAK, TARGET_RANGE = -20.0, -2.0, 11.0
QUALITY = 4  # Vorbis quality: about 128 kbps


def measure(path):
    out = subprocess.run(["ffmpeg", "-hide_banner", "-nostats", "-i", path, "-af",
                          f"loudnorm=I={TARGET_LUFS}:TP={TARGET_PEAK}:LRA={TARGET_RANGE}:print_format=json",
                          "-f", "null", "-"], capture_output=True, text=True, check=True).stderr
    return json.loads(out[out.rindex("{"):out.rindex("}") + 1])


def convert(source, target):
    m = measure(source)
    loudnorm = (f"loudnorm=I={TARGET_LUFS}:TP={TARGET_PEAK}:LRA={TARGET_RANGE}"
                f":measured_I={m['input_i']}:measured_TP={m['input_tp']}:measured_LRA={m['input_lra']}"
                f":measured_thresh={m['input_thresh']}:offset={m['target_offset']}:linear=true")
    # Only the audio: a download can carry its cover art as a picture stream, which an .ogg can't hold.
    subprocess.run(["ffmpeg", "-hide_banner", "-nostats", "-loglevel", "error", "-y", "-i", source, "-map", "0:a:0", "-af", loudnorm,
                    "-ar", "44100", "-c:a", "libvorbis", "-q:a", str(QUALITY), "-map_metadata", "-1", target],
                   check=True)
    print(f"{os.path.basename(target)}: {m['input_i']} LUFS -> {TARGET_LUFS}")


def main(pack):
    sources = os.path.join(pack, "tools", "gen", "music")
    out = os.path.join(pack, "mod", "src", "main", "resources", "assets", "eternalblade", "sounds", "music")
    os.makedirs(out, exist_ok=True)
    for name in sorted(os.listdir(sources)):
        stem, ext = os.path.splitext(name)
        if ext.lower() in (".mp3", ".wav", ".flac", ".ogg"):
            convert(os.path.join(sources, name), os.path.join(out, stem + ".ogg"))


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else ".")
