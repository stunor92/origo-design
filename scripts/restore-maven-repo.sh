#!/usr/bin/env bash
# Pakker ut Maven-mappa (vedlegget maven-repo.zip) fra den nyeste releasen som har
# den, til ./maven-repo. Med en tagg som argument hoppes den releasen over: det er
# releasen som publiseres nå, og den har ikke fått vedlegget ennå.
#
# Finnes ingen slik release (første versjon), blir mappa tom, og publiseringen
# starter den.
set -euo pipefail

skip="${1:-}"
repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$repo_root"

rm -rf maven-repo maven-repo.zip
mkdir -p maven-repo

for tag in $(gh release list --exclude-drafts --limit 100 --json tagName --jq '.[].tagName'); do
    [ "$tag" = "$skip" ] && continue
    if gh release download "$tag" --pattern maven-repo.zip --dir . 2>/dev/null; then
        unzip -q maven-repo.zip -d maven-repo
        rm maven-repo.zip
        echo "Hentet tidligere versjoner fra $tag."
        exit 0
    fi
done

echo "Ingen tidligere release har maven-repo.zip; starter en tom mappe."
