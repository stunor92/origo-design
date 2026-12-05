#!/usr/bin/env python3
"""Gjør det `kotlin publish mavenLocal` la i ~/.m2 om til et Maven-repo GitHub Pages kan servere.

Kotlin Toolchain kan publisere til Maven Local, men ikke til en vanlig mappe. Maven Local har ikke
helt formen et fjernrepo har, så skriptet:

  1. kopierer gruppa (no/stunor/origo) fra ~/.m2/repository inn i målmappa, oppå versjonene som
     allerede ligger der fra tidligere releaser,
  2. fjerner filene som bare hører til et lokalt repo (_remote.repositories, maven-metadata-local.xml),
  3. skriver maven-metadata.xml for hver artefakt med alle versjonene i mappa,
  4. legger sjekksummer ved hver fil. Uten dem faller resolverne tilbake til POM-en og mister
     Gradle-modulmetadataen, som er det som velger riktig plattformvariant av et KMP-bibliotek.

    scripts/stage-maven-repo.py ~/.m2/repository /tmp/origo-design-maven-repo
"""
import argparse
import hashlib
import re
import shutil
import time
from pathlib import Path

CHECKSUMS = {"md5": hashlib.md5, "sha1": hashlib.sha1, "sha256": hashlib.sha256, "sha512": hashlib.sha512}
LOCAL_ONLY = {"_remote.repositories", "maven-metadata-local.xml"}


def version_key(version: str):
    return [(0, int(part), "") if part.isdigit() else (1, 0, part) for part in re.split(r"[.\-]", version)]


def metadata(group: str, artifact: str, versions: list[str]) -> str:
    latest = versions[-1]
    listed = "\n".join(f"      <version>{v}</version>" for v in versions)
    return f"""<?xml version="1.0" encoding="UTF-8"?>
<metadata>
  <groupId>{group}</groupId>
  <artifactId>{artifact}</artifactId>
  <versioning>
    <latest>{latest}</latest>
    <release>{latest}</release>
    <versions>
{listed}
    </versions>
    <lastUpdated>{time.strftime("%Y%m%d%H%M%S", time.gmtime())}</lastUpdated>
  </versioning>
</metadata>
"""


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("local_repo", type=Path, help="Maven Local, vanligvis ~/.m2/repository")
    parser.add_argument("target", type=Path, help="mappa Pages serverer")
    parser.add_argument("--group", default="no.stunor.origo")
    args = parser.parse_args()

    group_path = Path(*args.group.split("."))
    source = args.local_repo / group_path
    if not source.is_dir():
        raise SystemExit(f"Fant ingenting publisert i {source}")
    shutil.copytree(source, args.target / group_path, dirs_exist_ok=True)

    for path in list(args.target.rglob("*")):
        if path.is_file() and (path.name in LOCAL_ONLY or path.name.startswith("maven-metadata-local.xml.")):
            path.unlink()

    for artifact_dir in sorted({pom.parent.parent for pom in (args.target / group_path).rglob("*.pom")}):
        versions = sorted((d.name for d in artifact_dir.iterdir() if d.is_dir()), key=version_key)
        (artifact_dir / "maven-metadata.xml").write_text(metadata(args.group, artifact_dir.name, versions))

    for path in sorted(args.target.rglob("*")):
        if not path.is_file() or path.suffix.lstrip(".") in CHECKSUMS:
            continue
        data = path.read_bytes()
        for ext, algorithm in CHECKSUMS.items():
            path.with_name(f"{path.name}.{ext}").write_text(algorithm(data).hexdigest())

    print(f"La {args.group} fra {args.local_repo} i {args.target}.")


if __name__ == "__main__":
    main()
