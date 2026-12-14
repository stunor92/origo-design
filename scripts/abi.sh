#!/usr/bin/env bash
# Det binære grensesnittet (ABI) til biblioteket, slik appene og origo-account lenkes mot det.
#
# Et bibliotek som bruker designsystemet (origo-account, og appene selv), er bygd mot signaturene i
# versjonen det ble kompilert med. Forsvinner eller endres en av dem, feiler lenkingen i appen som
# tar inn en nyere versjon: på wasm og iOS stopper bygget, på Android og JVM krasjer det når koden kjøres. Så lenge en
# versjon bare legger til, virker alt som ble bygd mot en eldre versjon med samme hovedversjon.
#
# design/api/design.klib.api er ABI-en til wasm-klibben (felles kode og det som bare finnes på web),
# skrevet av `klib dump-abi` fra Kotlin/Native. Den sjekkes inn, så en endring i den vises i PR-en.
#
#   scripts/abi.sh update         bygger klibben og skriver fila på nytt
#   scripts/abi.sh check          feiler hvis fila ikke stemmer med koden (CI)
#   scripts/abi.sh removed <ref>  lister det som er fjernet eller endret siden <ref>, og feiler hvis
#                                 noe er det, med mindre BREAKING=1 (CI setter det for en PR med «!»
#                                 i tittelen eller «BREAKING CHANGE» i beskrivelsen)
set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$repo_root"

api_file=design/api/design.klib.api
klib_file=build/tasks/_design_compileWasmJs/design.klib

# `klib`-verktøyet følger med Kotlin/Native, som toolchainen henter når den bygger for iOS.
find_klib_tool() {
  local version
  version=$(awk '/^  kotlin:/ { k = 1 } k && /^    version:/ { print $2; exit }' design/module.yaml)
  local dir
  for dir in "$HOME/.cache/JetBrains/Kotlin" "$HOME/Library/Caches/JetBrains/Kotlin"; do
    [ -d "$dir/extract.cache" ] || continue
    find "$dir/extract.cache" -maxdepth 3 -path "*kotlin-native-prebuilt-$version-*/bin/klib" -type f 2>/dev/null | head -n 1
  done | head -n 1
}

dump() {
  ./kotlin task :design:compileWasmJs > /dev/null
  local tool
  tool=$(find_klib_tool)
  if [ -z "$tool" ]; then
    echo "Henter Kotlin/Native (bygger for iOS-simulatoren én gang) …" >&2
    ./kotlin task :design:compileIosSimulatorArm64Debug > /dev/null
    tool=$(find_klib_tool)
  fi
  if [ -z "$tool" ]; then
    echo "Fant ikke klib-verktøyet fra Kotlin/Native." >&2
    exit 1
  fi
  local err
  err=$(mktemp)
  if ! "$tool" dump-abi "$klib_file" 2> "$err"; then
    cat "$err" >&2
    rm -f "$err"
    exit 1
  fi
  rm -f "$err"
}

# Én linje per deklarasjon; innrykket sier hvor den står, signaturen bak // hva den er.
declarations() {
  sed -e 's/^[[:space:]]*//' -e '/^\/\//d' -e '/^}$/d' -e '/^$/d' | LC_ALL=C sort -u
}

case "${1:-}" in
  update)
    mkdir -p "$(dirname "$api_file")"
    dump > "$api_file.tmp"
    mv "$api_file.tmp" "$api_file"
    echo "Skrev $api_file."
    ;;

  check)
    current=$(mktemp)
    trap 'rm -f "$current"' EXIT
    dump > "$current"
    if ! diff -u "$api_file" "$current" > /dev/null 2>&1; then
      echo "::error file=$api_file::ABI-en har endret seg. Kjør scripts/abi.sh update og sjekk inn fila."
      diff -u "$api_file" "$current" || true
      exit 1
    fi
    echo "$api_file stemmer med koden."
    ;;

  removed)
    base=${2:?"Bruk: scripts/abi.sh removed <ref>"}
    if ! git cat-file -e "$base:$api_file" 2> /dev/null; then
      echo "$base har ingen $api_file ennå, så det er ingenting å sammenligne med."
      exit 0
    fi
    gone=$(LC_ALL=C comm -23 <(git show "$base:$api_file" | declarations) <(declarations < "$api_file"))
    if [ -z "$gone" ]; then
      echo "Ingenting er fjernet eller endret siden $base."
      exit 0
    fi
    count=$(printf '%s\n' "$gone" | wc -l | tr -d ' ')
    echo "Fjernet eller endret siden $base ($count):"
    printf '%s\n' "$gone" | sed 's/^/  /'
    if [ "${BREAKING:-0}" = 1 ]; then
      echo "PR-en er merket som brytende, så det blir en ny hovedversjon."
      exit 0
    fi
    echo "::error file=$api_file::Endringen brekker biblioteker som er bygd mot en eldre versjon, som origo-account." \
      "Behold den gamle signaturen (se «Versions and commits» i AGENTS.md), eller merk PR-en som brytende med «!» i tittelen."
    exit 1
    ;;

  *)
    sed -n '2,/^set /p' "$0" | sed -e '$d' -e 's/^# \{0,1\}//'
    exit 2
    ;;
esac
