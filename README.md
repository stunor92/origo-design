# origo-design

The design system shared by **OriGo**, **OriMap** and **OriDrive**: one profile, three accent colours.

- [`design/`](design/) is a Compose Multiplatform library (Android, iOS, web/wasm, desktop JVM) published as
  `no.stunor.origo:origo-design`. It holds the theme and brand palettes, typography, `OrigoIcons`, the brand logos
  and the components that know nothing about races, persons or Eventor (form rows and sections, buttons, text
  fields, filter panels, banners, pickers, the adaptive list/detail layout, the photo crop sheet, …).
- [`brand/`](brand/) is the profile outside code: the tokens (`tokens.json`), the logos as PNG, the forest photo and
  the guide to colours, type and logo use (in Norwegian).
- [`site/`](site/) and [`scripts/build-site.py`](scripts/build-site.py) make the design system's web page, at
  <https://stunor92.github.io/origo-design/>: colours, type, logos, icons and components, all read from the sources
  above, with a switch between the three brands and light and dark.

## Use it

The library is served as a Maven repository from GitHub Pages. No token is needed.

Kotlin Toolchain (`module.yaml`):

```yaml
repositories:
  - https://stunor92.github.io/origo-design/

dependencies:
  - no.stunor.origo:origo-design:<version>
```

Gradle:

```kotlin
repositories {
    maven("https://stunor92.github.io/origo-design/")
}
dependencies {
    implementation("no.stunor.origo:origo-design:<version>")
}
```

The versions are the [releases](https://github.com/stunor92/origo-design/releases).

Pick the brand at the root of the app. Everything below follows it: `MaterialTheme.colorScheme`, `primaryColor()`,
`backgroundOrange()`, `brandSurfaceColor()`, `brandLogoColor()` and `BrandLogo()`.

```kotlin
OriGoTheme(darkTheme = isSystemInDarkTheme(), brand = OriBrand.OriMap) {
    BrandLogo(Modifier.height(32.dp))
    // …
}
```

`OriBrand.OriGo` is the default, and gives exactly the colours OriGo has always had.

## Develop

The project builds with [Kotlin Toolchain](https://github.com/JetBrains/amper) through `./kotlin`, on JDK 21.

```bash
./kotlin test -p jvm
```

```bash
./kotlin test -p android
```

```bash
./kotlin task :design:compileWasmJs
```

```bash
./kotlin task :design:compileIosSimulatorArm64Debug
```

`scripts/check-multiplatform-tests.sh` catches common test code that only compiles on the JVM; CI runs it on every
pull request. Rules for changing the design system are in [`AGENTS.md`](AGENTS.md).

## Release

Commits follow [Conventional Commits](https://www.conventionalcommits.org/). release-please keeps a release pull
request open against `main`; merging it tags the version, creates the GitHub release, and
[`release.yml`](.github/workflows/release.yml) publishes the library:

1. it unpacks the Maven folder attached to the previous release (`maven-repo.zip`),
2. publishes the new version to Maven Local and moves it on top (`scripts/stage-maven-repo.py`, which also writes
   the metadata and checksums a remote repository has),
3. attaches the folder, now with every version, to the new release,
4. builds the web page into the same folder (`scripts/build-site.py`: `index.html` and `site/`, beside `no/`),
5. and deploys it to GitHub Pages.

So no binaries live in git. A push to `main` without a new version redeploys Pages too, with the folder from the
latest release and the web page built from `main`, so the page follows `main`; so does running the workflow by hand
(`workflow_dispatch`). To look at the page locally:

```bash
python3 scripts/build-site.py /tmp/origo-site && python3 -m http.server -d /tmp/origo-site
```

Repository settings this needs: **Pages → Source: GitHub Actions**, and **Actions → General → Allow GitHub Actions
to create and approve pull requests** for release-please.
