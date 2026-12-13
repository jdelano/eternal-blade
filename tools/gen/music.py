"""The pack's music: each track in tools/gen/music/ becomes an Ogg Vorbis file in the companion mod
(assets/eternalblade/sounds/music/<name>.ogg), the format Minecraft plays.

Each is brought to the same loudness first, -20 LUFS with peaks under -2 dBTP: between vanilla's menu
music (about -21 to -25 LUFS) and its game music (about -13 to -18), so a track doesn't jump out next to
vanilla's. Music generators and streaming services master louder (theme.mp3 came at -16). The
loudness is measured on a first pass and applied exactly on the second (ffmpeg's loudnorm).

The tracks, and where they play (client/ThemeMusic):
- theme: the main theme, "Blocks at Dusk". The title screen and every other menu, and the legend's telling
  (client/IntroScreen).
- halcyon: Halcyon's tune, "Islands at Dusk", the main theme's melody slower and lonelier. While in Halcyon.
- entropy: the fight with Entropy, "Cracked Violet Stone". In the Fold while Entropy's bar is up, over and over.
- ending: the ending, "The Final Homecoming", the theme at its fullest. Under the closing text (client/fold/EndingScreen).
- vault: the sting, six seconds, the first time a vault's door opens in a world (block/VaultDoorBlock).
- journal: the sting, seven seconds, the first time a player gets each Meridian journal (story/Stings).
- mining: the mining dimension's track.
- day, night, underground: the overworld's own, mixed in with vanilla's game music by where the player is.
- entropy2: the fight's second half, once the crystals have lit again at half Entropy's body.
- fold: the Fold outside the fight.
- ada: Ada's theme, from her cell opening until the player leaves the Fold.
- relic, blade: the stings when a Relic is made and when the Eternal Forge finishes the Blade (story/Stings).
- breach, maelstrom, archive: a Breach held open, the Maelstrom while its heart beats, Dov Arkell's Archive (story/MusicPlaces).

usage: python3 -I tools/gen/music.py <pack dir> [--all]   (needs ffmpeg with libvorbis)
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
        if ext.lower() not in (".mp3", ".wav", ".flac", ".ogg"):
            continue
        source, target = os.path.join(sources, name), os.path.join(out, stem + ".ogg")
        # The encoder stamps every file with a random serial number, so a track converted again changes even when
        # its sound doesn't: leave alone any whose .ogg is newer than its source (--all converts them anyway).
        if "--all" not in sys.argv and os.path.exists(target) and os.path.getmtime(target) >= os.path.getmtime(source):
            print(f"{stem}.ogg: up to date")
            continue
        convert(source, target)


if __name__ == "__main__":
    main(next((a for a in sys.argv[1:] if not a.startswith("--")), "."))
