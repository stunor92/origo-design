#!/usr/bin/env bash
# Skriver til gh-pages-branchen, som er det GitHub Pages deployer: nettsiden fra main i roten og en
# forhåndsvisning per pull request under pr-preview/pr-<nummer>/. Brukes av workflowene; deployen
# selv er .github/workflows/pages-deploy.yml.
#
#   scripts/pages-branch.sh put <mappe>                 mappa blir roten; forhåndsvisningene står
#   scripts/pages-branch.sh put <mappe> <undermappe>    mappa blir undermappa
#   scripts/pages-branch.sh remove <undermappe>
#
# Med OPEN_PRS satt (numrene til de åpne pull requestene, skilt med mellomrom) fjernes også
# forhåndsvisningene til pull requester som er lukket. release.yml gjør det hver gang main bygges.
#
# Branchen holdes på én commit, som byttes ut hver gang: bildene i hver forhåndsvisning ville ellers
# blitt liggende i historikken for alltid. Workflowene som skriver, står i samme concurrency-gruppe
# (gh-pages), så to skrivinger aldri overkjører hverandre. Skriver changed=true|false til
# $GITHUB_OUTPUT når den er satt.
set -euo pipefail

branch=gh-pages
cmd=${1:?put eller remove}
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

case "$cmd" in
  put)
    src=$(cd "${2:?mappe}" && pwd)
    dest=${3:-}
    if [ -z "$dest" ]; then
      find "$work" -mindepth 1 -maxdepth 1 ! -name .git ! -name pr-preview -exec rm -rf {} +
      cp -R "$src"/. "$work"/
    else
      rm -rf "${work:?}/$dest"
      mkdir -p "$work/$dest"
      cp -R "$src"/. "$work/$dest"/
    fi
    ;;
  remove)
    rm -rf "${work:?}/${2:?undermappe}"
    ;;
  *)
    echo "Ukjent kommando: $cmd" >&2
    exit 2
    ;;
esac
if [ -n "${OPEN_PRS+set}" ]; then
  for dir in "$work"/pr-preview/pr-*; do
    [ -d "$dir" ] || continue
    number=${dir##*/pr-}
    case " $OPEN_PRS " in
      *" $number "*) ;;
      *) rm -rf "$dir" ;;
    esac
  done
fi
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
