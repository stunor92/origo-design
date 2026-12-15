# origo-design

The design system shared by **OriGo** and its tools **OriGo Arrangør**, **Kart**, **Filer** and **Løype**: one profile,
five accent colours.

- [`design/`](design/) is a Compose Multiplatform library (Android, iOS, web/wasm, desktop JVM) published as
  `no.stunor.origo:origo-design`. It holds the theme and brand palettes, typography, `OrigoIcons`, the brand logos
  and the components that know nothing about races, persons or Eventor (form rows and sections, buttons, text
  fields, filter panels, banners, pickers, the adaptive list/detail layout, the photo crop sheet, …).
- [`brand/`](brand/) is the profile outside code: the tokens (`tokens.json`), the logos as SVG and PNG (drawn by `scripts/brand-logos.py`), the forest photo and
  the guide to colours, type and logo use (in Norwegian).
- [`site/`](site/) and [`scripts/build-site.py`](scripts/build-site.py) make the design system's web page,
  **Kompass**, at <https://stunor92.github.io/origo-design/>: getting started, the profile (colours, type, logos,
  layout, photo), icons, a page per component with its examples live, and the playground, all read from the sources
  above, with a switch between the five brands and light and dark.

## Use it

The library is published to [GitHub Packages](https://github.com/stunor92/origo-design/packages). GitHub Packages
asks for a token even for a public package: a personal access token (classic) with the `read:packages` scope. A
fine-grained token does not work there.

Kotlin Toolchain (`module.yaml`) reads the user name and token from a properties file:

```yaml
repositories:
  - id: origoDesign
    url: https://maven.pkg.github.com/stunor92/origo-design
    credentials:
      file: ../github-packages.properties   # relative to this module.yaml; keep it out of git
      usernameKey: username
      passwordKey: password

dependencies:
  - no.stunor.origo:origo-design:<version>
```

```properties
username=<GitHub user name>
password=<token with read:packages>
```

The file has to exist whenever the project model is read, even by a build that does not need the library, so a CI
job or a Docker build that has no token writes one with placeholder values.

Gradle:

```kotlin
repositories {
    maven("https://maven.pkg.github.com/stunor92/origo-design") {
        credentials {
            username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GH_PACKAGES_USER")
            password = providers.gradleProperty("gpr.key").orNull ?: System.getenv("GH_PACKAGES_TOKEN")
        }
    }
}
dependencies {
    implementation("no.stunor.origo:origo-design:<version>")
}
```

The versions are the [releases](https://github.com/stunor92/origo-design/releases).
Within a major version a release only adds (`design/api/design.klib.api` is checked on every pull request), so a
library built against an older 1.x, such as origo-account, works with a newer 1.x in the same app.

Pick the brand at the root of the app. Everything below follows it: `MaterialTheme.colorScheme`, `primaryColor()`,
`backgroundOrange()`, `brandSurfaceColor()`, `brandLogoColor()` and `BrandLogo()`.

```kotlin
OriGoTheme(darkTheme = isSystemInDarkTheme(), brand = OriBrand.Maps) {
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
request open against `main`; merging it tags the version and creates the GitHub release, and
[`release.yml`](.github/workflows/release.yml) publishes the library to GitHub Packages with
`./kotlin publish githubPackages -m design`, using the workflow's own `GITHUB_TOKEN`.

The web page lives on the `gh-pages` branch, which GitHub Pages serves (Settings → Pages → *Deploy from a branch*,
`gh-pages`, `/ (root)`), and has a menu to switch between versions of the library:

- `https://stunor92.github.io/origo-design/`: the latest release, built from its tag when
  [`release.yml`](.github/workflows/release.yml) makes it (or when the workflow is run by hand).
- `…/next/`: `main`, rebuilt on every push, as the next release will look.
- `…/v/<version>/`: the latest release of the previous major (before 1.0, the previous minor), kept when a release
  starts a new one.
- `…/pr-preview/pr-<number>/`: each pull request from this repository, component pictures included. When CI has built
  it, [`pages-preview.yml`](.github/workflows/pages-preview.yml) puts it there and comments the link on the pull
  request; it is removed when the pull request closes.

[`scripts/pages-branch.sh`](scripts/pages-branch.sh) writes the branch, keeps it to one commit and keeps
`versions.json`, which the menu reads. No binaries live in the history of `main`. To look at the page locally:

```bash
python3 scripts/build-site.py /tmp/origo-site && python3 -m http.server -d /tmp/origo-site
```

The component pictures are rendered by `ShowcaseTest` in OriGo, light and dark, from `showcaseExamples` in the
`showcase` module. The page shows them while the live examples load and in browsers without WasmGC; without them
and without the playground, the component pages have no examples. With them:

```bash
./kotlin test -m showcase -p jvm --jvm-args=-Dorigo.showcase.dir=/tmp/origo-examples
```

```bash
python3 scripts/build-site.py /tmp/origo-site --examples /tmp/origo-examples && python3 -m http.server -d /tmp/origo-site
```

The same examples run live in the browser in the playground (`playground`, a Compose wasm app), with brand, theme,
width and each example's own parameters (`ShowcaseScope`) as controls. The page puts it under `lekeplass/app/`: each
component page shows its own examples live with their parameters (`?komponent=…`), and «Lekeplass» in the menu shows
all of them (`?innebygd`). The page's theme switch reaches both; the page itself is always OriGo, and the playground on its own page lets you try the other brands. It needs a browser with WasmGC (Chrome,
Firefox, Safari 18.2 or newer). With it:

```bash
./kotlin build -m playground -v release
```

```bash
python3 scripts/build-site.py /tmp/origo-site --examples /tmp/origo-examples --playground build/tasks/_playground_buildWasmJsAppWasmJsRelease && python3 -m http.server -d /tmp/origo-site
```

Repository settings this needs: **Pages → Source: Deploy from a branch, `gh-pages`, `/ (root)`**, and **Actions → General → Allow GitHub Actions
to create and approve pull requests** for release-please.
