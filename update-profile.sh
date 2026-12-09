#!/usr/bin/env bash
# Brings a CurseForge profile of The Eternal Blade up to date with this repository, so you don't
# have to export and re-import the pack after every change.
#
#   ./update-profile.sh [--no-pull] [--no-build] [profile folder]
#
# The profile folder defaults to ~/Documents/curseforge/minecraft/Instances/The Eternal Blade.
# Close the game first. The script:
#   1. pulls the latest pack with git (skip with --no-pull)
#   2. builds the companion mod in mod/ and copies its jar into the profile (skip with --no-build)
#   3. downloads the pack's mods and shader packs that the profile is missing, or has a different
#      version of, from CurseForge's download server, and checks each file's hash
#   4. moves mod jars that aren't in the pack into the profile's mods-removed/ folder
#   5. copies the pack's own files (config/, kubegroovy/) into the profile. A file is copied only
#      when the pack changed it since the last run, so a setting you change in game stays until
#      the pack changes that same file. Files the pack no longer has are deleted.
# A mod you disabled in CurseForge (its file ends in .disabled) stays disabled.
# It can't change the profile's Minecraft or NeoForge version: when pack.toml changes those,
# re-import the pack instead.

set -euo pipefail

die() { printf 'update-profile: %s\n' "$*" >&2; exit 1; }
sha1() { shasum -a 1 "$1" | cut -d' ' -f1; }
sha256() { shasum -a 256 "$1" | cut -d' ' -f1; }
# The value of `key = "value"` in a .pw.toml file.
val() { sed -n "s/^$1 = \"\(.*\)\"\$/\1/p" "$2" | head -n 1; }
# Percent-encodes the characters in the pack's file names that a URL can't carry as they are.
urlencode() { printf '%s' "$1" | sed -e 's/%/%25/g' -e 's/ /%20/g' -e 's/+/%2B/g' -e 's/(/%28/g' -e 's/)/%29/g'; }

pull=1 build=1 profile=
for arg in "$@"; do
    case "$arg" in
        --no-pull) pull=0 ;;
        --no-build) build=0 ;;
        -h|--help) sed -n '2,20s/^# \{0,1\}//p' "$0"; exit 0 ;;
        -*) die "unknown option $arg (see --help)" ;;
        *) profile=$arg ;;
    esac
done
profile=${profile:-"$HOME/Documents/curseforge/minecraft/Instances/The Eternal Blade"}
repo=$(cd "$(dirname "$0")" && pwd)
cd "$repo"

[ -d "$profile/mods" ] || die "no profile at \"$profile\" (it has no mods folder). Import the pack in CurseForge first, or give the profile's folder."

if [ "$pull" = 1 ]; then
    echo "Pulling the latest pack..."
    git pull --ff-only --quiet || die "git pull failed. Commit or stash your changes, or run with --no-pull."
fi

want_neo=$(sed -n 's/^neoforge = "\(.*\)"$/\1/p' pack.toml)
if [ -f "$profile/minecraftinstance.json" ]; then
    have_neo=$(grep -o '"neoforge-[0-9.]*"' "$profile/minecraftinstance.json" | head -n 1 | tr -d '"')
    if [ -n "$have_neo" ] && [ "$have_neo" != "neoforge-$want_neo" ]; then
        echo "Warning: the profile runs $have_neo but the pack needs NeoForge $want_neo. Re-import the pack to change it."
    fi
fi

tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

# The companion mod
companion=
if [ "$build" = 1 ]; then
    echo "Building the companion mod..."
    (cd mod && ./gradlew build --quiet) || die "the companion mod didn't build (see above), or run with --no-build."
fi
for f in mod/build/libs/eternalblade-*.jar; do
    case "$f" in *-sources.jar|*-javadoc.jar) continue ;; esac
    [ -f "$f" ] && companion=$f
done
if [ -n "$companion" ]; then
    name=$(basename "$companion")
    if ! cmp -s "$companion" "$profile/mods/$name"; then
        cp "$companion" "$profile/mods/$name"
        echo "  copied $name"
    fi
else
    echo "Warning: no companion mod jar in mod/build/libs, so it wasn't copied."
fi

# Mods and shader packs
echo "Checking mods and shader packs..."
downloaded=0 kept_disabled=0
for meta in mods/*.pw.toml shaderpacks/*.pw.toml; do
    [ "$(val side "$meta")" = server ] && continue
    file=$(val filename "$meta")
    dir=$(dirname "$meta")
    echo "$dir/$file" >> "$tmp/wanted"
    dest="$profile/$dir/$file"
    if [ -e "$dest.disabled" ]; then
        echo "  left disabled: $file"
        kept_disabled=$((kept_disabled + 1))
        continue
    fi
    hash=$(val hash "$meta")
    [ -f "$dest" ] && [ "$(sha1 "$dest")" = "$hash" ] && continue
    id=$(sed -n 's/^file-id = \([0-9]*\)$/\1/p' "$meta")
    [ -n "$id" ] || die "$meta has no CurseForge file id"
    echo "  downloading $file"
    mkdir -p "$profile/$dir"
    curl -fsSL --retry 3 -o "$tmp/download" "https://edge.forgecdn.net/files/$((id / 1000))/$((id % 1000))/$(urlencode "$file")" \
        || die "couldn't download $file"
    [ "$(sha1 "$tmp/download")" = "$hash" ] || die "$file downloaded with the wrong hash"
    mv "$tmp/download" "$dest"
    downloaded=$((downloaded + 1))
done

# Mod jars the pack doesn't have
moved=0
removed_dir="$profile/mods-removed/$(date +%Y-%m-%d_%H%M%S)"
for f in "$profile"/mods/*.jar "$profile"/mods/*.jar.disabled; do
    [ -e "$f" ] || continue
    name=$(basename "$f")
    base=${name%.disabled}
    grep -qxF "mods/$base" "$tmp/wanted" && continue
    case "$base" in
        eternalblade-*.jar) [ -z "$companion" ] || [ "$base" = "$(basename "$companion")" ] && continue ;;
    esac
    mkdir -p "$removed_dir"
    mv "$f" "$removed_dir/"
    echo "  moved out $name"
    moved=$((moved + 1))
done

# The pack's own files. The state file records each file's hash as last copied.
echo "Checking config files..."
state="$profile/.eternal-blade-files"
touch "$state"
: > "$tmp/state"
copied=0 deleted=0
awk '
    function flush() { if (file != "" && !meta) print file }
    /^\[\[files\]\]/ { flush(); file = ""; meta = 0; next }
    /^file = "/ { file = $0; sub(/^file = "/, "", file); sub(/"$/, "", file) }
    /^metafile = true/ { meta = 1 }
    END { flush() }
' index.toml > "$tmp/files"
while IFS= read -r path; do
    [ -f "$path" ] || die "index.toml lists $path but it isn't in the repository; run packwiz refresh"
    line="$(sha256 "$path") $path"
    echo "$line" >> "$tmp/state"
    if grep -qxF "$line" "$state" && [ -f "$profile/$path" ]; then
        continue
    fi
    if ! cmp -s "$path" "$profile/$path"; then
        mkdir -p "$(dirname "$profile/$path")"
        cp "$path" "$profile/$path"
        echo "  copied $path"
        copied=$((copied + 1))
    fi
done < "$tmp/files"
while IFS= read -r line; do
    path=${line#* }
    grep -qxF "$path" "$tmp/files" && continue
    if [ -f "$profile/$path" ]; then
        rm "$profile/$path"
        echo "  deleted $path"
        deleted=$((deleted + 1))
    fi
done < "$state"
cp "$tmp/state" "$state"

echo "Done: $downloaded downloaded, $moved moved out, $copied config files copied, $deleted deleted."
[ "$moved" = 0 ] || echo "Mods taken out are in $removed_dir; delete that folder once the game runs fine."
[ "$kept_disabled" = 0 ] || echo "$kept_disabled of the pack's mods are disabled in the profile and were left that way; enable them in CurseForge if you want them."
