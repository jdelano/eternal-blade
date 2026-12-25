#!/usr/bin/env python3
"""Sets the pack's version everywhere it's written down, so the game always shows the real one:

    pack.toml                                                       what the CurseForge zip is called and says it is
    config/fancymenu/customization/eternal_blade_title_screen.txt   the title screen's top left corner
    config/bcc-common.json                                          Better Compatibility Checker: crash reports, and
                                                                    the server list's "same version as you" mark

    python3 tools/set_version.py 1.0.3     sets it (then run packwiz refresh)
    python3 tools/set_version.py           says what each file has, and fails if they differ
"""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PACK = ROOT / "pack.toml"
TITLE = ROOT / "config/fancymenu/customization/eternal_blade_title_screen.txt"
CHECKER = ROOT / "config/bcc-common.json"

NAME = "The Eternal Blade"
VERSION = r"\d+\.\d+\.\d+"
# The one line of each text file that holds the version: what's before it, the version, what's after.
LINES = {
    PACK: re.compile(rf'^(version = ")({VERSION})(")$', re.M),
    TITLE: re.compile(rf"^(  source = {NAME} )({VERSION})()$", re.M),
}


def read(path):
    if path == CHECKER:
        return json.loads(path.read_text())["modpackVersion"]["value"]
    found = LINES[path].findall(path.read_text())
    if len(found) != 1:
        sys.exit(f"{path.relative_to(ROOT)}: expected one version line, found {len(found)}")
    return found[0][1]


def write(path, version):
    if path == CHECKER:
        config = json.loads(path.read_text())
        config["modpackVersion"]["value"] = version
        text = json.dumps(config, indent=2) + "\n"
    else:
        read(path)
        text = LINES[path].sub(rf"\g<1>{version}\g<3>", path.read_text())
    path.write_text(text, newline="\n")


def main():
    if len(sys.argv) > 2:
        sys.exit(__doc__)
    files = (PACK, TITLE, CHECKER)
    if len(sys.argv) == 2:
        version = sys.argv[1]
        if not re.fullmatch(VERSION, version):
            sys.exit(f"Not a version like 1.0.3: {version}")
        for path in files:
            write(path, version)
    versions = {path: read(path) for path in files}
    for path, version in versions.items():
        print(f"{version}  {path.relative_to(ROOT)}")
    if len(set(versions.values())) > 1:
        sys.exit("The versions differ: run tools/set_version.py with the right one.")


if __name__ == "__main__":
    main()
