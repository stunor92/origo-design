#!/usr/bin/env bash
# Henter JDK-en Kotlin-verktøykjeden kompilerer med, før `./kotlin` gjør det selv.
#
# Verktøykjeden laster JDK 25 fra Adoptiums GitHub-releaser første gang den kompilerer. GitHub
# svarer på `releases/download` med en 302 som har en Content-Security-Policy-header på over
# 9000 tegn, og nedlasteren i verktøykjeden (Ktor) godtar maks 8192 tegn per linje:
#
#   io.ktor.utils.io.charsets.TooLongLineException: Line exceeds limit of 8192 characters
#
# curl har ingen slik grense. Fila legges i verktøykjedens nedlastingscache under det navnet den
# leter etter, og da bruker den fila i stedet for å laste ned. Navnet (prefikset er verktøykjedens
# eget) og sjekksummen hører til JDK-versjonen verktøykjeden velger; endrer den versjon, blir fila
# her bare ubrukt, og bygget feiler igjen med feilen over — oppdater da de tre verdiene under.
#
# Gjør ingenting når JDK-en alt finnes (nedlastet eller pakket ut), eller på andre plattformer
# enn Linux x86_64, der ingen av byggene våre kjører.
set -euo pipefail

url="https://github.com/adoptium/temurin25-binaries/releases/download/jdk-25.0.5%2B8/OpenJDK25U-jdk_x64_linux_hotspot_25.0.5_8.tar.gz"
name="bd467c5b70-OpenJDK25U-jdk_x64_linux_hotspot_25.0.5_8.tar.gz"
sha256="68982529869257d0ee6b824ec5aa270ff8b118bb438670da0b97ebdab178d7fb"

toolchain_cache="${KOTLIN_TOOLCHAIN_CACHE:-$HOME/.cache/JetBrains/Kotlin}"
download_dir="$toolchain_cache/download.cache"
target="$download_dir/$name"

if [ "$(uname -s)-$(uname -m)" != "Linux-x86_64" ]; then
  echo "prefetch-toolchain-jdk: $(uname -s)-$(uname -m), ingenting å hente"
  exit 0
fi

if [ -s "$target" ] || compgen -G "$toolchain_cache/extract.cache/$name.*.d.flag" > /dev/null; then
  echo "prefetch-toolchain-jdk: JDK-en finnes alt"
  exit 0
fi

mkdir -p "$download_dir"
partial="$target.part"
trap 'rm -f "$partial"' EXIT

echo "prefetch-toolchain-jdk: henter $url"
if command -v curl > /dev/null; then
  curl -fsSL --retry 3 -o "$partial" "$url"
else
  wget -q --tries=3 -O "$partial" "$url"
fi

actual="$(sha256sum "$partial" | cut -d' ' -f1)"
if [ "$actual" != "$sha256" ]; then
  echo "prefetch-toolchain-jdk: feil sjekksum ($actual, ventet $sha256)" >&2
  exit 1
fi

mv "$partial" "$target"
echo "prefetch-toolchain-jdk: lagt i $target"
