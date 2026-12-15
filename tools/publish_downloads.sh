#!/usr/bin/env bash
# Builds Eternal Blade Core and publishes its jar to the repository's `downloads` branch.
#
#   tools/publish_downloads.sh "One line on what's new"
#
# The version comes from mod_version in mod/gradle.properties: bump it first, and give the version its notes in
# mod/CHANGELOG.md. The jar is added to the branch next to the older ones, with a row in the branch's README, and
# pushed. A version already on the branch is never overwritten. Your working tree is left alone: the branch is checked
# out in a temporary git worktree. The branch keeps every version; git stores each new jar as its difference from the
# last, so a version costs the repository kilobytes unless the music or art changed.
#
# Extra arguments for Gradle can go in $GRADLE_ARGS (such as --offline). Lines in $RELEASE_COMMIT_TRAILER, if set,
# end the commit message.
set -euo pipefail

notes="${1:-}"
if [[ -z "$notes" ]]; then
    echo "usage: $0 \"one line on what's new\"" >&2
    exit 2
fi
if [[ "$notes" == *"|"* || "$notes" == *$'\n'* ]]; then
    echo "the notes go in one row of a table, so they can't contain '|' or a line break" >&2
    exit 2
fi

root="$(git rev-parse --show-toplevel)"
cd "$root"
prop() { sed -n "s/^$1=//p" mod/gradle.properties | tr -d '\r'; }
version="$(prop mod_version)"
mc="$(prop minecraft_version)"
neo="$(prop neo_version)"
jar_name="eternalblade-${version}.jar"
branch=downloads

if ! grep -qE "^## ${version//./\\.}( |\$)" mod/CHANGELOG.md; then
    echo "mod/CHANGELOG.md has no entry for ${version}: add one first" >&2
    exit 1
fi
if ! git diff --quiet HEAD -- mod; then
    echo "warning: the jar is built from uncommitted changes" >&2
fi

# The repository's address on GitHub, for the README's links.
origin="$(git remote get-url origin)"
slug="$(printf '%s\n' "${origin%.git}" | sed -E 's#^.*[/:]([^/:]+/[^/]+)$#\1#')"
site="https://github.com/${slug}"

(cd mod && ./gradlew build ${GRADLE_ARGS:-})
jar="mod/build/libs/${jar_name}"
[[ -f "$jar" ]] || { echo "the build did not produce $jar" >&2; exit 1; }

worktree="$(mktemp -d)"
cleanup() { git worktree remove --force "$worktree" >/dev/null 2>&1 || rm -rf "$worktree"; }
trap cleanup EXIT

if git fetch origin "$branch" 2>/dev/null; then
    git worktree add --force -B "$branch" "$worktree" FETCH_HEAD
else
    echo "creating the $branch branch"
    rmdir "$worktree"
    git worktree add --orphan -b "$branch" "$worktree"
fi

if [[ -f "$worktree/$jar_name" ]]; then
    echo "$jar_name is already on $branch; bump mod_version in mod/gradle.properties first" >&2
    exit 1
fi
cp "$jar" "$worktree/$jar_name"

readme="$worktree/README.md"
if [[ ! -f "$readme" ]]; then
    cat > "$readme" <<EOF
# Eternal Blade Core downloads

Ready-to-use jars of Eternal Blade Core, the companion mod of [The Eternal Blade](${site}) modpack. This branch holds
only the jars: the source is on \`main\`, and each version's full notes are in
[mod/CHANGELOG.md](${site}/blob/main/mod/CHANGELOG.md).

## Installing

1. Click the jar you want in the table below. The newest version is at the top, and the link downloads it.
2. Put it in the \`mods\` folder of your copy of the pack (in the CurseForge app: the pack's **...** menu, then
   **Open Folder**), and delete any older \`eternalblade-*.jar\` there. With two copies the game won't start.
3. Everyone who plays together, the host included, needs the same version.

## Versions

| Version | Minecraft | NeoForge | What's new | Jar |
|---|---|---|---|---|
EOF
fi

row="| ${version} | ${mc} | ${neo} | ${notes} | [${jar_name}](${site}/raw/${branch}/${jar_name}) |"
# Newest first: the new row goes right under the table's header.
awk -v row="$row" '{ print } /^\|---/ && !done { print row; done = 1 }' "$readme" > "$readme.new"
mv "$readme.new" "$readme"

git -C "$worktree" add "$jar_name" README.md
message=(-m "Eternal Blade Core ${version} for Minecraft ${mc}" -m "$notes")
if [[ -n "${RELEASE_COMMIT_TRAILER:-}" ]]; then
    message+=(-m "$RELEASE_COMMIT_TRAILER")
fi
git -C "$worktree" commit -q "${message[@]}"
pushed=0
for attempt in 1 2 3 4; do
    if git -C "$worktree" push -q -u origin "$branch"; then
        pushed=1
        break
    fi
    sleep $((attempt * 2))
done
if (( ! pushed )); then
    echo "the push failed; the commit is on the local $branch branch" >&2
    exit 1
fi
echo "published $jar_name to $branch: ${site}/raw/${branch}/${jar_name}"
