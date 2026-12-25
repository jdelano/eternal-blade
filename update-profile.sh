#!/usr/bin/env bash
# Brings a CurseForge profile of The Eternal Blade up to date with this repository, so you don't
# have to export and re-import the pack after every change.
#
#   ./update-profile.sh [--no-pull] [--no-build] [profile folder]
#
# With no folder given, it looks through CurseForge's profiles for ones with the companion mod, whatever
# they're called, and asks which to update if there's more than one. They're in
# ~/Documents/curseforge/minecraft/Instances, or on Windows (run it in Git Bash) in
# ~/curseforge/minecraft/Instances.
# Close the game first. The script:
#   1. pulls the latest pack with git, and fetches the downloads branch of Iron Vault and Storms
#      (skip both with --no-pull; it then uses what it fetched last time)
#   2. builds the companion mod in mod/ (skip with --no-build) and copies its jar into the profile,
#      along with the newest Iron Vault and Storms jars from those downloads branches. Those jars
#      take the place of the ones the pack lists on CurseForge.
#   3. downloads the pack's other mods and its shader packs that the profile is missing, or has a
#      different version of, from CurseForge's download server, and checks each file's hash
#   4. moves mod jars that aren't in the pack, and older copies of the mods above, into the
#      profile's mods-removed/ folder
#   5. copies the pack's own files (config/, kubegroovy/) into the profile. A file is copied only
#      when the pack changed it since the last run, so a setting you change in game stays until
#      the pack changes that same file. Files the pack no longer has are deleted.
# A mod you disabled in CurseForge (its file ends in .disabled) stays disabled.
# It can't change the profile's Minecraft or NeoForge version: when pack.toml changes those,
# re-import the pack instead.

set -euo pipefail

# Repositories next to this one on GitHub whose downloads branch holds built jars named
# <repository>-<version>.jar. The newest version of each goes into the profile.
own_repos="ironvault storms"

die() { printf 'update-profile: %s\n' "$*" >&2; exit 1; }
# macOS has shasum; Git Bash on Windows may only have sha1sum and sha256sum.
if command -v shasum >/dev/null 2>&1; then
    sha1() { shasum -a 1 "$1" | cut -d' ' -f1; }
    sha256() { shasum -a 256 "$1" | cut -d' ' -f1; }
else
    sha1() { sha1sum "$1" | cut -d' ' -f1; }
    sha256() { sha256sum "$1" | cut -d' ' -f1; }
fi
# The value of `key = "value"` in a .pw.toml file.
val() { sed -n "s/^$1 = \"\(.*\)\"\$/\1/p" "$2" | head -n 1; }
# Percent-encodes the characters in the pack's file names that a URL can't carry as they are.
urlencode() { printf '%s' "$1" | sed -e 's/%/%25/g' -e 's/ /%20/g' -e 's/+/%2B/g' -e 's/(/%28/g' -e 's/)/%29/g'; }
# The jar in folder $1 named $2<version>.jar with the highest version. A release beats its
# pre-releases (0.5.0 beats 0.5.0-beta.13), and numbers compare as numbers (beta.13 beats beta.7).
newest_jar() {
    [ -d "$1" ] || return 0
    ls "$1" | grep -E "^$2[0-9][^/]*\.jar\$" | awk -v p="$2" '{
        v = substr($0, length(p) + 1); sub(/\.jar$/, "", v)
        core = v; pre = ""
        i = index(v, "-"); if (i) { core = substr(v, 1, i - 1); pre = substr(v, i + 1) }
        n = split(core, c, "."); key = ""
        for (k = 1; k <= 4; k++) key = key sprintf("%09d.", (k <= n ? c[k] + 0 : 0))
        if (pre == "") key = key "~"
        else {
            m = split(pre, q, "."); key = key "-"
            for (k = 1; k <= m; k++) key = key (q[k] ~ /^[0-9]+$/ ? sprintf("%09d", q[k]) : q[k]) "."
        }
        print key "\t" $0
    }' | LC_ALL=C sort | tail -n 1 | cut -f 2 || true
}

pull=1 build=1 profile=
for arg in "$@"; do
    case "$arg" in
        --no-pull) pull=0 ;;
        --no-build) build=0 ;;
        -h|--help) awk 'NR == 1 { next } /^#/ { sub(/^# ?/, ""); print; next } { exit }' "$0"; exit 0 ;;
        -*) die "unknown option $arg (see --help)" ;;
        *) profile=$arg ;;
    esac
done
if [ -z "$profile" ]; then
    # CurseForge keeps profiles under Documents on a Mac and directly under the home folder on Windows. A second
    # install of the pack gets a folder of another name, so go by the companion mod's jar, not the folder's name.
    profiles=() count=0
    for dir in "$HOME/Documents/curseforge/minecraft/Instances"/*/ "$HOME/curseforge/minecraft/Instances"/*/; do
        dir=${dir%/}
        for jar in "$dir"/mods/eternalblade-*.jar "$dir"/mods/eternalblade-*.jar.disabled; do
            if [ -e "$jar" ]; then
                profiles[count]=$dir
                count=$((count + 1))
                break
            fi
        done
    done
    if [ "$count" = 0 ]; then
        die "no Eternal Blade profile found in CurseForge's folder. Import the pack in CurseForge first, or give the profile's folder: ./update-profile.sh \"<folder>\""
    elif [ "$count" = 1 ]; then
        profile=${profiles[0]}
    else
        echo "There's more than one Eternal Blade profile:"
        for ((i = 0; i < count; i++)); do
            played=$(date -r "${profiles[i]}/logs/latest.log" '+last played %Y-%m-%d %H:%M' 2>/dev/null || echo "never played")
            echo "  $((i + 1)). $(basename "${profiles[i]}") ($played)"
        done
        [ -t 0 ] || die "give the folder of the one to update: ./update-profile.sh \"${profiles[0]}\""
        read -r -p "Which one should be updated? [1-$count] " choice || choice=
        case "$choice" in
            ""|*[!0-9]*) die "that isn't one of the numbers, so nothing was changed." ;;
        esac
        [ "$choice" -ge 1 ] && [ "$choice" -le "$count" ] || die "that isn't one of the numbers, so nothing was changed."
        profile=${profiles[10#$choice - 1]}
    fi
fi
repo=$(cd "$(dirname "$0")" && pwd)
cd "$repo"

[ -d "$profile/mods" ] || die "no profile at \"$profile\" (it has no mods folder). Import the pack in CurseForge first, or give the profile's folder."
echo "Updating the profile in $profile"

if [ "$pull" = 1 ]; then
    echo "Pulling the latest pack..."
    git pull --ff-only --quiet || die "git pull failed. Commit or stash your changes, or run with --no-pull."
fi

want_neo=$(sed -n 's/^neoforge = "\(.*\)"$/\1/p' pack.toml)
if [ -f "$profile/minecraftinstance.json" ]; then
    have_neo=$(grep -o '"neoforge-[0-9.]*"' "$profile/minecraftinstance.json" | head -n 1 | tr -d '"' || true)
    if [ -n "$have_neo" ] && [ "$have_neo" != "neoforge-$want_neo" ]; then
        echo "Warning: the profile runs $have_neo but the pack needs NeoForge $want_neo. Re-import the pack to change it."
    fi
fi

tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

# Your own mods. Each line of $tmp/own is "<jar name prefix><tab><jar to install>"; an empty jar
# means none was found this time, and then the profile keeps the copy it has.
kept_disabled=0
if [ "$build" = 1 ]; then
    echo "Building the companion mod..."
    (cd mod && ./gradlew build --quiet) || die "the companion mod didn't build (see above), or run with --no-build."
fi
# The newest version built: a jar from before the last version bump stays in mod/build/libs.
companion=$(newest_jar mod/build/libs eternalblade-)
[ -z "$companion" ] || companion=$repo/mod/build/libs/$companion
[ -n "$companion" ] || echo "Warning: no companion mod jar in mod/build/libs, so it wasn't copied."
printf 'eternalblade-\t%s\n' "$companion" > "$tmp/own"

cache="${XDG_CACHE_HOME:-$HOME/.cache}/eternal-blade"
origin=$(git remote get-url origin 2>/dev/null || true)
owner_url=${origin%.git}
owner_url=${owner_url%/eternal-blade}
[ -n "$origin" ] && [ "$owner_url" != "${origin%.git}" ] || owner_url=https://github.com/jdelano
for name in $own_repos; do
    dir="$cache/$name"
    if [ "$pull" = 1 ]; then
        echo "Fetching the newest $name jars..."
        if [ -d "$dir/.git" ]; then
            git -C "$dir" fetch --quiet --depth 1 origin downloads && git -C "$dir" reset --quiet --hard FETCH_HEAD
        else
            mkdir -p "$cache" && git clone --quiet --depth 1 --branch downloads "$owner_url/$name.git" "$dir"
        fi || echo "Warning: couldn't fetch the downloads branch of $name; using what was fetched before, if anything."
    fi
    jar=$(newest_jar "$dir" "$name-")
    [ -n "$jar" ] || echo "Warning: no $name jar found, so the profile keeps the one it has."
    printf '%s-\t%s\n' "$name" "${jar:+$dir/$jar}" >> "$tmp/own"
done

# The jar to install in place of pack file $1, if it's one of your own mods with a jar this time.
own_jar_for() { awk -F '\t' -v f="$1" 'index(f, $1) == 1 && $2 != "" { print $2; exit }' "$tmp/own"; }

echo "Copying your own mods..."
while IFS="$(printf '\t')" read -r prefix src; do
    [ -n "$src" ] || continue
    name=$(basename "$src")
    if [ -e "$profile/mods/$name.disabled" ]; then
        echo "  left disabled: $name"
        kept_disabled=$((kept_disabled + 1))
        continue
    fi
    if ! cmp -s "$src" "$profile/mods/$name"; then
        cp "$src" "$profile/mods/$name"
        echo "  copied $name"
    fi
done < "$tmp/own"

# The pack's mods and shader packs
echo "Checking mods and shader packs..."
downloaded=0
: > "$tmp/wanted"
for meta in mods/*.pw.toml shaderpacks/*.pw.toml; do
    [ "$(val side "$meta")" = server ] && continue
    file=$(val filename "$meta")
    dir=$(dirname "$meta")
    [ "$dir" = mods ] && [ -n "$(own_jar_for "$file")" ] && continue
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

# Mod jars that aren't in the pack, and older copies of your own mods
moved=0
removed_dir="$profile/mods-removed/$(date +%Y-%m-%d_%H%M%S)"
for f in "$profile"/mods/*.jar "$profile"/mods/*.jar.disabled; do
    [ -e "$f" ] || continue
    name=$(basename "$f")
    base=${name%.disabled}
    grep -qxF "mods/$base" "$tmp/wanted" && continue
    own=$(awk -F '\t' -v f="$base" 'index(f, $1) == 1 { print ($2 == "" ? "keep" : $2); exit }' "$tmp/own")
    case "$own" in
        "") ;;
        keep) continue ;;
        *) [ "$base" = "$(basename "$own")" ] && continue ;;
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
