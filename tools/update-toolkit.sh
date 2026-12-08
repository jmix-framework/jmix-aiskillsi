#!/usr/bin/env bash
# Refreshes the copy of the Jmix agent toolkit (github.com/jmix-framework/jmix-agent-toolkit) that the add-on
# carries and serves itself (jmix.aiskillsi.source=APP). For every branch it writes, into
# jmix-aiskillsi/src/main/resources/io/jmix/aiskillsi/toolkit/<branch>/:
#   jmix-agent-toolkit-<branch>.tar.gz|zip   the branch as GitHub's codeload serves it (one jmix-agent-toolkit-<branch>
#                                            top folder: the installers look for "jmix-agent-toolkit-*")
#   install.sh, install.ps1                  the branch's installers, unchanged: the add-on points their archive
#                                            download at itself when it serves them
# and records the commits in toolkit.properties. Run it before a release, check the diff in, then run the tests:
# they fail if an installer no longer has the lines the add-on rewrites.
#
#   tools/update-toolkit.sh [branch...]      default: v3 v2; needs internet, curl, git, tar, zip
#   TOOLKIT_OUT=/srv/jmix-toolkit tools/update-toolkit.sh
#                                            the same into a directory for jmix.aiskillsi.toolkit-dir
set -euo pipefail
ROOT=$(cd "$(dirname "$(readlink -f "$0")")/.." && pwd)
OUT=$(realpath -m "${TOOLKIT_OUT:-$ROOT/jmix-aiskillsi/src/main/resources/io/jmix/aiskillsi/toolkit}")
REPO=jmix-framework/jmix-agent-toolkit
BRANCHES=("${@:-v3 v2}")
read -r -a BRANCHES <<< "${BRANCHES[*]}"

fetch() { curl -fsSL --retry 3 --retry-delay 2 --connect-timeout 30 -o "$2" "$1"; }

work=$(mktemp -d); trap 'rm -rf "$work"' EXIT
mkdir -p "$OUT.tmp"
{
    echo "# Written by tools/update-toolkit.sh: the toolkit branches the add-on carries"
    echo "branches=$(IFS=,; echo "${BRANCHES[*]}")"
    echo "fetched=$(date -u +%Y-%m-%dT%H:%M:%SZ)"
} > "$OUT.tmp/toolkit.properties"
for b in "${BRANCHES[@]}"; do
    sha=$(git ls-remote "https://github.com/$REPO.git" "refs/heads/$b" | cut -f1)
    [[ -n $sha ]] || { echo "branch $b not found in $REPO" >&2; exit 1; }
    d=$OUT.tmp/$b; mkdir -p "$d"
    # that commit (not the branch head, which may move while we fetch), repacked under the branch's folder name
    fetch "https://codeload.github.com/$REPO/tar.gz/$sha" "$work/$b.tar.gz"
    mkdir -p "$work/$b"; tar -xzf "$work/$b.tar.gz" -C "$work/$b"
    mv "$work/$b"/jmix-agent-toolkit-* "$work/$b/jmix-agent-toolkit-$b"
    tar --sort=name --owner=0 --group=0 --numeric-owner --mtime='2000-01-01 00:00Z' \
        -czf "$d/jmix-agent-toolkit-$b.tar.gz" -C "$work/$b" "jmix-agent-toolkit-$b"
    (cd "$work/$b" && zip -qrX "$d/jmix-agent-toolkit-$b.zip" "jmix-agent-toolkit-$b")
    cp "$work/$b/jmix-agent-toolkit-$b/install.sh" "$work/$b/jmix-agent-toolkit-$b/install.ps1" "$d/"
    skills=$(find "$work/$b/jmix-agent-toolkit-$b/skills" -mindepth 1 -maxdepth 1 -type d | wc -l)
    { echo "$b.commit=$sha"; echo "$b.skills=$skills"; } >> "$OUT.tmp/toolkit.properties"
    echo "$b ${sha:0:10} $skills skills"
done
rm -rf "$OUT"; mv "$OUT.tmp" "$OUT"
echo "updated $OUT"
