#!/usr/bin/env bash
# Vakt mot felles testkode som bare kompilerer for JVM.
#
# CI kjører testene på JVM og Android. Et felles `test/`-kildesett kompileres
# også for iOS og wasm, og kan derfor brekke der uten at noe blir rødt: CI har
# ingen macOS-runner.
#
# To feilklasser, begge rene tekstmønstre, begge gratis å fange her:
#
#   1. BACKTICK-NAVN MED TEGN KOTLIN/NATIVE AVVISER. Native mangler JVM-ens
#      navnemangling, så `fun \`… sendes som PUT, ikke POST\`()` dør på «name
#      contains illegal characters». JVM og Android godtar det samme navnet.
#
#   2. JVM-BARE API-ER. `Thread.sleep` i et felles testkildesett kompilerer på
#      JVM og Android og finnes ikke på native eller wasm.
#
# Dette er en liste, ikke en kompilator: et JVM-bare API som ikke står nedenfor
# slipper gjennom. Utvid lista når et nytt et dukker opp.
set -uo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$repo_root"

# Tegnene Kotlin/Native faktisk avviser, målt mot kompilatoren (Kotlin 2.4.10)
# ett tegn om gangen. Bindestrek, apostrof, «=», «+», «!», «^», tankestrek og
# alt ikke-ASCII går fint — det er bare denne mengden som er forbudt.
illegal_class=']),.;:<>/\()?&@#$%*|{}~['
declaration_re="(fun|val|var|class|object|interface)[[:space:]]+\`[^\`]*[${illegal_class}][^\`]*\`"

# Kildesett som kompileres for et native-mål: det felles `test/`, og `test@`-sett
# for native-plattformene. `test@jvm`, `test@android` og `test@wasmJs` når aldri
# Kotlin/Native og er derfor med vilje utenfor.
native_test_dirs() {
    local module_yaml module_dir dir
    for module_yaml in */module.yaml; do
        grep -qE '^\s*platforms:.*\bios' "$module_yaml" || continue
        module_dir="$(dirname "$module_yaml")"
        for dir in "$module_dir/test" "$module_dir"/test@{ios,iosArm64,iosSimulatorArm64,apple,native}; do
            [ -d "$dir" ] && printf '%s\n' "$dir"
        done
    done
}

# `mapfile` finnes ikke i bash 3.2, som er det macOS leverer — og dette skriptet
# skal kunne kjøres lokalt før man pusher, ikke bare på ubuntu-runneren.
dirs=()
dir_count=0
while IFS= read -r dir; do
    dirs[$dir_count]="$dir"
    dir_count=$((dir_count + 1))
done < <(native_test_dirs)

if [ "$dir_count" -eq 0 ]; then
    echo "FEIL: fant ingen native testkildesett — har module.yaml-formatet endret seg?" >&2
    exit 1
fi

# Kommentarlinjer siles ut overalt under: KDoc siterer gjerne et testnavn eller
# nevner `Thread.sleep` i en forklaring, og en vakt som stopper CI på en
# kommentar er en vakt folk lærer seg å omgå.
strip_comments() {
    grep -vE '^[^:]*:[0-9]+:[[:space:]]*(\*|//|/\*)'
}

failures=0

# --- 1. Navn Kotlin/Native avviser -------------------------------------------
name_hits="$(grep -rnE --include='*.kt' -- "$declaration_re" "${dirs[@]}" | strip_comments || true)"

if [ -n "$name_hits" ]; then
    echo "FEIL: backtick-navn som Kotlin/Native avviser (\"name contains illegal characters\"):" >&2
    printf '%s\n' "$name_hits" | sed 's/^/        /' >&2
    echo >&2
    echo "        Bytt ut tegnet — konvensjonen i repoet er \" - \" for komma." >&2
    echo "        Forbudte tegn: , . ; : [ ] < > / \\ ( ) ? & @ # \$ % * | { } ~" >&2
    echo >&2
    failures=$((failures + 1))
fi

# --- 2. API-er som bare finnes på JVM og Android -----------------------------
# `java.lang` er auto-importert på JVM, så `Thread.sleep(10)` står uten import og
# er usynlig for et importsøk. Derfor er dette navnene, ikke bare importlinjene.
# `Thread`/`ClassLoader`/`Runtime` fanges som bare ord, ikke bare foran et punktum:
# `val c: ClassLoader` er like ukompilerbar på native som `Thread.sleep`. `System`
# krever punktum — ordet alene er for vanlig i tekst til å stå trygt.
# `.replaceAll` er Javas `List.replaceAll`/`String.replaceAll`: på native krever den
# opt-in (ExperimentalNativeApi), på wasm finnes den ikke. Den sto i
# EventAdminBrandingTest uten at CI så det.
jvm_only_re='(^|[^A-Za-z0-9_.])(Thread|ThreadLocal|ClassLoader|Runtime)\b|(^|[^A-Za-z0-9_.])System[[:space:]]*\.|^[[:space:]]*import[[:space:]]+javax?\.|::class[[:space:]]*\.java\b|[^A-Za-z0-9_]javaClass\b|kotlin\.concurrent\.thread|\.replaceAll\b'

api_hits="$(grep -rnE --include='*.kt' -- "$jvm_only_re" "${dirs[@]}" | strip_comments || true)"

if [ -n "$api_hits" ]; then
    echo "FEIL: JVM-bare API-er i et felles testkildesett — finnes ikke på native eller wasm:" >&2
    printf '%s\n' "$api_hits" | sed 's/^/        /' >&2
    echo >&2
    echo "        Ekte venting i runTest: withContext(Dispatchers.Default) { delay(n) } —" >&2
    echo "        \`delay\` alene returnerer umiddelbart på testscheduleren. Trenger testen" >&2
    echo "        virkelig JVM-en, hører den hjemme i modulens test@jvm/." >&2
    echo "        I stedet for list.replaceAll: indexOfFirst og list[i] = …, eller map." >&2
    echo >&2
    failures=$((failures + 1))
fi

if [ "$failures" -ne 0 ]; then
    echo "==> $failures problem(er) i de felles testkildesettene." >&2
    exit 1
fi

echo "PASS: $dir_count felles testkildesett kompilerer for mer enn JVM og Android."
