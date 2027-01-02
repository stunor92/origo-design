# Agent Instructions for origo-design

This repository is the design system of OriGo and its tools for clubs and organisers (OriGo Arrangør, Kart, Filer and
Løype; in code `OriBrand.Organiser`, `Maps`, `Drive` and `Course`). It is a public library that other apps pin by
version, so every change here is a change to their look. Read this file before changing anything.

## What lives here

- `design/src/no/stunor/origo/ui/theme`: `OriGoTheme`, the colour schemes, `Brand.kt` (the five brands and their
  palettes), `Color.kt` (the colour helpers) and `Type.kt`.
- `design/src/no/stunor/origo/ui/icons/OrigoIcons.kt`: the whole icon set.
- `design/src/no/stunor/origo/ui/components/**`: the generic components (`form/` for the inset grouped form rows,
  `image/` for photo and logo handling), and `BrandLogo`.
- `design/src/no/stunor/origo/ui/illustration`: the drawings. `OrigoIllustration` + `Illustration` are the animated
  scenes (300 × 160, one five-second loop) drawn in code with `IllustrationScope`; `EquipmentScene` +
  `EquipmentIllustration` are the equipment drawings. `ControlSymbol`/`drawControlSymbol` in `components/` draw an
  orienteering post the same way everywhere.
- `design/composeResources`: the components' own strings, the logo font OriGo Grotesk (`font/`, generated; `OriGoTheme` also sets the titles in it: `titleLarge`, `headline*` and `display*`) and the
  equipment drawings (`equipment_*.xml`, one light and one `_dark`, generated). `drawable/brand_photo_*.jpg` are copies of the
  main images in `brand/bilder/`, which `WebLanding` shows; `WebLandingTest` checks that they match.
- `scripts/equipment-illustrations.py`: the one source of the equipment drawings. It writes the app drawables
  without text and the SVGs with Norwegian labels in `brand/illustrasjoner/utstyr/`, which OriGo's help pages
  fetch for the version OriGo pins. Change the drawing there and rerun it; never edit the generated files.
- `showcase/`: `showcaseExamples`, the examples of the components, with the parameters worth trying read from
  `ShowcaseScope` (`text`, `toggle`, `choice`). `ShowcaseTest` in `showcase/test@jvm` renders them with the
  defaults for the page. Not published.
- `playground/`: a Compose wasm app that shows each example live, with brand, theme, width and its parameters as
  controls. The page puts it under `lekeplass/app/`: whole as the «Lekeplass» page (`?innebygd`) and one
  component's examples on that component's page (`?komponent=Name`), both following the page's theme switch; the page is always OriGo, and only the whole playground switches brand. Not published.
- `brand/`: the profile outside code. `tokens.json` and `README.md` describe the same colours as `Brand.kt` and
  `Color.kt`: change one, change the other in the same commit.
- `site/` and `scripts/build-site.py`: the web page on GitHub Pages, **Kompass**: Kom i gang, Profil, Ikoner,
  Komponenter (one page per component, its examples live) and Lekeplass, as one page per folder that all link from
  the root of the version (`<base>`). It holds no content of its own: colours, type,
  spacing and radii come from `tokens.json`, the text from `brand/README.md` (each `## ` section on its page), the
  logos and photo from `brand/`, the icons from the paths and KDoc in `OrigoIcons.kt` (grouped by `ICON_GROUPS` in
  `build-site.py`, with each `…Filled` beside its symbol), the components from the KDoc of the public `@Composable`
  functions in `components/` and `web/`, their live examples from `playground/` (with the pictures `ShowcaseTest`
  renders of `showcaseExamples` in OriGo, light and dark, while they load and in browsers without WasmGC). So a change there shows on the page under `next/`
  after the next push to `main` and in its root with the next release, and the page is fixed in those sources, not
  in `site/`. CI builds it; render it (see `README.md`) after a visual change.
- `renovate/ori.json5`: the Renovate setup every OriGo repository shares. It lies here because this repository is
  public, and a public repository cannot read a preset in a private one. So keep secrets and internal details out of it.

Nothing here may know about races, persons, clubs, Eventor, Supabase or any app's data. A component that needs a
domain type belongs in the app. `ProfileOverview` is the look of the profile's front page only: it takes names, pictures,
labels and callbacks, and origo-account, which has the account, fills it. Drawings are the one kind of thing that may *show* the sport (a course, a chip, a
start list, an eScan) whichever app uses them, like the icons do, but they still take no app type and no app
data: an app maps its own types to an `OrigoIllustration`, an `EquipmentScene` or a `ControlMarkerShape`. The Kotlin packages (`no.stunor.origo.ui.*`) are the ones OriGo already imports, so
keep them.

## Rules

- **Reuse first.** Before writing a component, look for one here and extend it with a parameter if it is close.
  The pieces apps share are the `FormSection`/`FormRow` family (where a section stands is a `SectionStatus`
  mark at its heading, `headerStatus`, never a row in the card: a form is for filling in) and `SectionedListItem`, `FilterCard`,
  `ActionBanner`/`ErrorActionBanner`/`EmptyListMessage`, `UsageCard` (what is left of a limit and what uses it, with
  loading and failed states; `UsageMeter` is the thin strip), `AccentCard` (the one coloured card: colour, stripe
  or filled, icons and pictures, subtitle and `AccentCardAction`s are parameters), `OptionSelector`,
  `AvatarStack` (several photos over each other), `FlagLogo` (a logo with the flag as the fallback), `FormAddRow`,
  `rememberImagePicker` (the platform's picker; the bytes decide the type), `ExpandableFab`, `ListDetailLayout`, `BrandScope` (an entry to another tool in that tool's colours), `AdaptiveFormContainer`, the web shell (`WebShell`, the frame the web apps share: the top bar, the page title, the scrolling and the profile's
  fixed place behind the account button, with `WebPageColumn` for the width; `WebTopBar`, `WebPageHeader`, which draws the test environment strip on the web, and `WebLanding`, a tool's front page with its main image, the same before and after signing in: the card beside it holds the sign-in or the user's own things, the store links in the image carry a `PlatformLogo`, and a `backdrop` such as a map can fill the page under the image, with the selling points moved up into it, and `aside` stands under the card), `EnvironmentBanner`, the
  desktop shell in `ui/desktop/` (`DesktopShell`: the menu bar and the account button that a program on the computer has
  instead of `WebTopBar`; `AppMenu` and `MenuEntry` are the entries, also for right-click menus, and `MenuShortcuts` their
  keys), `FrontPage` (the front page of an app on a phone or tablet: the main image, `FrontPageHighlight` and a short list
  over the content; `WebLanding` is the one on the web), `PromptCard` (a page with nothing to show yet, and the one thing to
  do about it), `ShortcutTiles`,
  `GeoMap` in `components/map/` (the map on the web and desktop: OpenStreetMap tiles, o-map images, lines and post
  symbols, with `contentPadding` for what lies over it; Android and iOS keep their platform maps), `Timeline` and
  `TimelineEditor` in `components/timeline/` (blocks in lanes along a time axis: `Timeline` shows the whole window
  fitted to its width, to look at, and `TimelineEditor` moves the blocks in a window of its own, with time running
  down on a phone; the app owns the data and what a move means) and the breakpoints
  `TwoPaneMinWidth` (600 dp) and `SideBySideFiltersMinWidth` (900 dp). Do not hand-roll a segmented button row or
  tab row; `OptionSelector` is the one. A component apps share gets an example in `showcaseExamples`, with
  what is worth trying (texts, switches, styles) read from `ShowcaseScope` so the playground can change it.
- **Theme colours, never literals.** Use `MaterialTheme.colorScheme.*` and the helpers in `Color.kt`
  (`primaryColor()`, `backgroundOrange()`, `errorRed()`, `successColor()`, …). They follow `LocalOriGoDarkTheme` and
  `LocalOriBrand`, so a component never branches on the theme or the brand itself.
- **OriGo does not change by accident.** `OriBrand.OriGo` must keep giving exactly the colour scheme OriGo had;
  `BrandTest` pins it. A deliberate change to OriGo's colours is a `feat` with a note in the commit body.
- **Icons are drawn here, in `OrigoIcons`,** on a 256-unit grid with stroke 16 and round caps, never borrowed from
  a font or an icon library. A new symbol is chosen with the owner: render three to six alternatives side by side
  at 72 and 24 pt, say which you recommend and why, then draw the chosen one. One concept has one symbol. A new
  symbol also gets a place in `ICON_GROUPS` in `scripts/build-site.py`; the site build stops until it has one. The iOS
  apps in OriGo turn `OrigoIcons.kt` into asset catalogues with OriGo's `scripts/origo-icons-ios.py`, from the
  version OriGo pins.
- **Drawings are made here too,** in the style of the ones that exist: flat shapes in theme colours (the
  `IllustrationPalette` for the animated ones), round strokes, no shadows and no text an app would have to
  translate. An animated drawing keeps the timeline: everything has come in by the poster frame
  (`IllustrationPoster`), which is what a still drawing, reduced motion and screenshots show. The ids of
  `OrigoIllustration` are sent between apps and platforms, so never change one; add a new entry instead. A new
  drawing gets a place in the `Illustration` or `EquipmentIllustration` example in `showcaseExamples`.
- **Brand logos** come from `scripts/brand-logos.py`, the one source of the wordmark «ORIGO», the compass mark, the
  app icons and the font OriGo Grotesk the product names are set in. It writes the font, `BrandLogoShapes.kt`
  (which `BrandLogo` draws in code, with the product name from `brand_product_*` in the user's language) and the
  files in `brand/logoer/`. Change the shapes there and rerun it; never edit the generated files. The needle always
  has the brand colour, also in the one-colour logos. A logo change is chosen with the owner, like an icon. A
  product name with a letter the font lacks needs the letter drawn first (`BrandTest` checks the names).
- **Strings.** A component that shows text takes it as a parameter where the caller knows better, and otherwise
  uses a string from `design/composeResources/values/strings.xml`, added to `values-nb`, `values-nn` and `values-sv`
  in the same change. No hardcoded display text.
- **Little text.** Labels and buttons say what is going on; a footer or hint is the exception (see OriGo's
  «Text in the Apps» rules).

## Kotlin Multiplatform

`src/` and the common `test/` compile for Android, iOS, wasm and the JVM. No JDK, Android, UIKit or browser APIs
in common code; use the platform source sets (`src@android`, `src@skia`, `src@jvm`, `src@ios`, `src@wasmJs`).
In common tests, backtick names must avoid `, . ; : [ ] < > / \ ( ) ? & @ # $ % * | { } ~` and JVM-only APIs such
as `Thread.sleep` are out; `scripts/check-multiplatform-tests.sh` guards both. Compose UI tests live in `test@jvm`
with `runComposeUiTest` from `androidx.compose.ui.test.v2`, and assert on `testTag`, not on text.

Run before calling work done:

```bash
LANG=C.UTF-8 ./kotlin test -p jvm
```

```bash
./kotlin task :design:compileWasmJs
```

```bash
./kotlin task :design:compileIosSimulatorArm64Debug
```

```bash
./kotlin build -m playground
```

CI also runs the Android tests. A green compile does not verify a visual change: render it and show it. Nor does it
show that the playground loads: wasm that compiles can still be refused by the browser (a generic `@Composable`
function on an interface did that), so open it after changing `showcase/` or `playground/`.

## Versions and commits

Conventional Commits, English subject, imperative, no trailing period: `feat(theme): …`, `fix(form): …`.
release-please turns them into versions, so the type matters:

- `fix`: a bug fix with the same API.
- `feat`: a new component, parameter, icon or brand.
- A removed or renamed public declaration, a changed default, or a changed signature is a breaking change: write
  `feat!:` / `fix!:` or a `BREAKING CHANGE:` footer. It gives a new major version.

### Keep the binary interface within a major version

origo-account and the apps are built against the signatures of the version they were compiled with. As long as a
release only adds, a library built against 1.0 links with every later 1.x, so origo-account does not have to be
released again for a change here. A removed or changed signature breaks that: the app either fails to link
(OriGo's web build treats it as an error) or crashes when the code runs.

`design/api/design.klib.api` is that interface (the wasm klib, dumped by `klib dump-abi`). After changing a public
declaration, run `scripts/abi.sh update` and commit the file; CI fails if it is out of date. The ABI workflow fails
a pull request that removes or changes a line in it, unless its title has the `!`.

Adding a parameter, even one with a default, changes the signature. Keep the old one instead:

- **A function or composable:** add the new parameter, and keep the old signature as an overload that calls the
  new one, marked `@Deprecated("…", level = DeprecationLevel.HIDDEN)`. Hidden, it is left out of code completion
  and overload resolution, so new code only sees the new one.
- **A data class:** add the property last, with a default, and keep a hidden secondary constructor and a hidden
  `copy` with the old parameters.
- **A renamed function:** add the new name, and keep the old one hidden, calling the new. A class or an enum
  entry cannot be renamed that way: that waits for a major version.

Hidden declarations go when the next major version is made anyway.

Apps pick up a change only when they bump the version they pin, so a change made for OriGo is followed by a bump
in OriGo. origo-account is bumped only for a new major version, or when it uses something new itself.
