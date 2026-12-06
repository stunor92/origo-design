#!/usr/bin/env bash
# Pakker ut Maven-mappa (vedlegget maven-repo.zip) fra den nyeste releasen som har den, til
# mappa Pages serverer (/tmp/origo-design-maven-repo).
#
# Overgang: biblioteket publiseres nå til GitHub Packages, og ingen ny release får vedlegget, så
# dette er alltid mappa fra 0.2.0. Den ligger under nettsiden til appene har byttet, og skriptet
# kan slettes da (med steget i release.yml).
#
# Med en tagg som argument hoppes den releasen over. Finnes ingen slik release, blir mappa tom.
set -euo pipefail

skip="${1:-}"
target=/tmp/origo-design-maven-repo
work="$(mktemp -d)"

rm -rf "$target"
mkdir -p "$target"

for tag in $(gh release list --exclude-drafts --limit 100 --json tagName --jq '.[].tagName'); do
    [ "$tag" = "$skip" ] && continue
    if gh release download "$tag" --pattern maven-repo.zip --dir "$work" 2>/dev/null; then
        unzip -q "$work/maven-repo.zip" -d "$target"
        rm -rf "$work"
        echo "Hentet tidligere versjoner fra $tag."
        exit 0
    fi
done

echo "Ingen tidligere release har maven-repo.zip; starter en tom mappe."
