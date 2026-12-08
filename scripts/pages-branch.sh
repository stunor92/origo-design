#!/usr/bin/env bash
# Skriver til gh-pages-branchen, som GitHub Pages serverer («Deploy from a branch»). Hver push hit får
# GitHub til å bygge og publisere siden på nytt. Branchen har:
#
#   /                       siste release
#   next/                   main, slik neste release blir
#   v/<versjon>/            siste release i forrige major (før 1.0: forrige minor), når det finnes en
#   pr-preview/pr-<nummer>/ forhåndsvisningen av en pull request
#   versions.json           {"release": …, "previous": …}, som versjonsvelgeren i site/site.js leser
#
#   scripts/pages-branch.sh put <mappe> <undermappe>    mappa blir undermappa (next, pr-preview/pr-<n>)
#   scripts/pages-branch.sh remove <undermappe>
#   scripts/pages-branch.sh prune [<nummer> …]          fjerner forhåndsvisningene av alle andre PR-er
#   scripts/pages-branch.sh release <mappe> <versjon>   mappa blir roten; er versjonen en ny major,
#                                                       flyttes den forrige roten til v/<versjon>/
#
# Branchen holdes på én commit, som byttes ut hver gang: bildene i hver versjon og forhåndsvisning
# ville ellers blitt liggende i historikken for alltid. Workflowene som skriver, står i samme
# concurrency-gruppe (gh-pages), så to skrivinger aldri overkjører hverandre. Skriver
# changed=true|false til $GITHUB_OUTPUT når den er satt.
set -euo pipefail

branch=gh-pages
cmd=${1:?put, remove eller release}
work=$(mktemp -d)
trap 'git worktree remove --force "$work" >/dev/null 2>&1 || true' EXIT

if git fetch --quiet --depth 1 origin "$branch" 2>/dev/null; then
  git worktree add --quiet --detach "$work" FETCH_HEAD
  before=$(git -C "$work" rev-parse HEAD^{tree})
else
  git worktree add --quiet --detach "$work"
  git -C "$work" rm -rfq --ignore-unmatch .
  before=none
fi

# Det som ligger i roten og hører til releasen der, ikke til next/, v/ eller forhåndsvisningene.
root_files() {
  find "$work" -mindepth 1 -maxdepth 1 ! -name .git ! -name .nojekyll ! -name versions.json \
    ! -name next ! -name v ! -name pr-preview
}

# Versjoner i samme major bytter ut hverandre; før 1.0 er minor det release-please bumper ved
# breaking changes, så 0.14.x og 0.15.x er hver sin.
major() {
  local ma mi
  IFS=. read -r ma mi _ <<< "$1"
  if [ "$ma" = 0 ]; then echo "0.$mi"; else echo "$ma"; fi
}

case "$cmd" in
  put)
    src=$(cd "${2:?mappe}" && pwd)
    dest=${3:?undermappe}
    rm -rf "${work:?}/$dest"
    mkdir -p "$work/$dest"
    cp -R "$src"/. "$work/$dest"/
    ;;
  remove)
    rm -rf "${work:?}/${2:?undermappe}"
    ;;
  prune)
    shift
    for dir in "$work"/pr-preview/pr-*; do
      [ -d "$dir" ] || continue
      n=${dir##*/pr-}
      case " $* " in *" $n "*) ;; *) rm -rf "$dir" ;; esac
    done
    rmdir "$work/pr-preview" 2>/dev/null || true
    set -- prune
    ;;
  release)
    src=$(cd "${2:?mappe}" && pwd)
    version=${3:?versjon}
    old='' previous=''
    if [ -f "$work/versions.json" ]; then
      old=$(jq -r '.release // empty' "$work/versions.json")
      previous=$(jq -r '.previous // empty' "$work/versions.json")
    fi
    if [ -n "$old" ] && [ "$(major "$old")" != "$(major "$version")" ]; then
      rm -rf "${work:?}/v"
      mkdir -p "$work/v/$old"
      mapfile -t files < <(root_files)
      [ ${#files[@]} -eq 0 ] || mv "${files[@]}" "$work/v/$old/"
      previous=$old
    fi
    mapfile -t files < <(root_files)
    [ ${#files[@]} -eq 0 ] || rm -rf "${files[@]}"
    cp -R "$src"/. "$work"/
    jq -n --arg release "$version" --arg previous "$previous" \
      '{release: $release, previous: (if $previous == "" then null else $previous end)}' > "$work/versions.json"
    ;;
  *)
    echo "Ukjent kommando: $cmd" >&2
    exit 2
    ;;
esac
touch "$work/.nojekyll"

git -C "$work" add -A
after=$(git -C "$work" write-tree)
if [ "$after" = "$before" ]; then
  echo "gh-pages er uendret."
  echo "changed=false" >> "${GITHUB_OUTPUT:-/dev/null}"
  exit 0
fi
commit=$(git -C "$work" \
  -c user.name="github-actions[bot]" \
  -c user.email="41898282+github-actions[bot]@users.noreply.github.com" \
  commit-tree "$after" -m "Nettsiden: $cmd ${3:-${2:-}}")
git -C "$work" push --quiet --force origin "$commit:refs/heads/$branch"
echo "changed=true" >> "${GITHUB_OUTPUT:-/dev/null}"
