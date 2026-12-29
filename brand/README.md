# OriGo

Én familie, fem merkevarer. OriGo er appen alle løpere begynner i; de andre er verktøyene for klubber og arrangører, og heter «OriGo» og et produktnavn på brukerens språk.

- **OriGo** er deltakerappen — påmelding, løpsinformasjon og resultater.
- **OriGo Arrangør** er arrangørens verktøy: løpet, påmeldingene, startlistene og tidtakingen.
- **OriGo Kart** er alt av karttjenester: synfaring, karttegning, trykk og kartarkivet.
- **OriGo Filer** er klubbenes filer: møtereferater, innbydelser og løypefiler, med tilgang styrt fra OriGo.
- **OriGo Løype** er løypeleggingen: poster, løyper og løypetrykk, lagret som dokumenter i løpets mappe i Filer.

De deler kompassmerket, ordmerket «ORIGO», typografien og hele oppsettet — det eneste som skifter er aksentfargen: **oransje for OriGo, mose for Arrangør, rød for Kart, petrol for Filer og løypelilla for Løype**. OriGo snakker til mange på én gang, Arrangør til dem som setter opp et løp, Kart til den som bestiller, eier eller leter etter et kart, Filer til de som skal få jobben gjort, og Løype til løypeleggeren.

I koden er merkevarene `OriBrand.OriGo`, `Organiser`, `Maps`, `Drive` og `Course`, og filene i [`logoer/`](logoer/) heter `origo`, `origo-organiser`, `origo-maps`, `origo-drive` og `origo-course`.

Mose er skoggrønn, gulere og mørkere enn grønnfargene for påmeldt og godkjent (`entry-green`, `success`), så den ikke leses som en status. Den ligger lengst unna oransje, rød, petrol og lilla av fargene vi prøvde.

Petrol er OriGo-oransjen dreid i fargehjulet med samme lyshet, så kontrastene holder på samme måte. Den ligger godt unna kartets blå (`result-blue`) og grønne (`entry-green`).

Løypelilla er fargen løypa trykkes i på et orienteringskart, så Løype kjennes igjen som løype. Den ligger langt nok fra Kart-rødt til at de to ikke forveksles, også i mørkt tema.

Fargene står i [`tokens.json`](tokens.json) og i koden, i `design/.../ui/theme/Brand.kt` og `Color.kt`. Logoene ligger i [`logoer/`](logoer/), og `BrandLogo` tegner de samme formene i appen. Verdiene er de samme begge steder: endres én, endres begge.

## Kom i gang

Biblioteket heter `no.stunor.origo:origo-design` og ligger på GitHub Packages, som krever et token også for en offentlig pakke: et klassisk personlig token med `read:packages`. Med Kotlin Toolchain står det i `module.yaml`:

```yaml
repositories:
  - id: origoDesign
    url: https://maven.pkg.github.com/stunor92/origo-design
    credentials:
      file: ../github-packages.properties
      usernameKey: username
      passwordKey: password

dependencies:
  - no.stunor.origo:origo-design:<versjon>
```

Velg merkevaren i roten av appen. Alt under følger den: `MaterialTheme.colorScheme`, `primaryColor()`, `brandSurfaceColor()` og `BrandLogo()`.

```kotlin
OriGoTheme(darkTheme = isSystemInDarkTheme(), brand = OriBrand.Maps) {
    BrandLogo(Modifier.height(32.dp))
}
```

Gradle, versjonene og hvordan siden bygges står i [README-en i repoet](../README.md). Komponentene kan prøves live i lekeplassen før de tas i bruk.

## Prinsipper

- **Skogen er bakgrunnen, ikke mønsteret.** Foto får bære flatene — forsider, seksjonsskiller, hero. Resten av systemet er hvitt, svart og én farge. For Kart er kartutsnittet et like gyldig bakgrunnsmotiv som skogen.
- **Én farge om gangen.** En flate bruker OriGo-oransje, Arrangør-mose, Kart-rødt, Filer-petrol *eller* Løype-lilla. Aldri to i samme visning, med mindre poenget er å vise at de hører sammen.
- **En inngang til et annet verktøy bærer det verktøyets farge og logo.** Knappen i OriGo som åpner løpet i OriGo Arrangør er mosegrønn med Arrangørs merke, selv om resten av siden er oransje, så brukeren ser hvor den fører. I koden: `BrandScope(OriBrand.Organiser) { … }` rundt inngangen. Bare inngangen; resten av visningen har appens egen farge.
- **Aksent, ikke flatedekning.** Merkefargen står i tall, titler, aktive tilstander og små flater. Store fargefelt er unntaket.
- **Svart bærer merket.** Kompass-O-en og «ORIGO» er svarte på lys bunn og hvite på mørk bunn. Nålen i merket beholder merkefargen overalt, også når logoen ellers er i én farge.

## Farger

Tokenene ligger i [`tokens.json`](tokens.json) med bruksnotat på hver enkelt. I appen velger `OriGoTheme(brand = …)` merkevaren, og `primaryColor()`, `backgroundOrange()`, `brandSurfaceColor()` og `brandLogoColor()` følger den. Kort fortalt:

- `surface-100` er standardflaten. `surface-origo` / `surface-organiser` / `surface-maps` / `surface-drive` / `surface-course` er den tonede flaten du bruker til kort, sitater og fremhevede blokker — med `ink` som tekst. Den er nesten hvit (nesten svart i mørkt tema) og skal bare hinte om merkefargen; verktøyenes flater har samme lyshet og en like svak tone, så petrol og mose ikke slår sterkere ut enn OriGos fersken.
- `origo-primary` / `organiser-primary` / `maps-primary` / `drive-primary` / `course-primary` er grensesnittfargen: knapper, lenker, tall, aktiv tilstand. Den er mørkere i lyst tema og lysere i mørkt, slik at kontrasten holder begge veier.
- `origo-brand` (#C55C14), `organiser-brand` (#5E7F1B), `maps-brand` (#CC0000), `drive-brand` (#048DA4) og `course-brand` (#A0259F) er *logofargene*. De skifter ikke mellom temaene og brukes bare i logo og ikon.
- Kart- og løypefargene (`start-red`, `result-blue`, `entry-green`) er funksjonelle og hører til kartgrafikken. De er ikke merkefarger og skal ikke brukes dekorativt. Merk at Kart-rødt ligger nær ISOM-rødt i kartet — legg aldri merkefargen oppå et kartutsnitt der den kan forveksles med løypepåtegning.
- `weather-blue` er fargen til værkortet (`weatherColor()`), himmelblå så den ikke forveksles med `result-blue`.
- `level-n` / `level-c` / `level-b` / `level-a` er løypenivåene: grønn, blå, rød og svart. De brukes bare i `CourseLevelBadge`, med hvit tekst, og er like i begge temaer.
- `alert` er en flatefarge. Gul tekst leses ikke. Tekst og ikoner oppå `alert` er svarte i begge temaene (`onAlertColor()`).

Kontrast: `ink-muted` på `surface-100` er ~5:1, `origo-primary` og `drive-primary` på hvit er ~4.8:1, `course-primary` ~7.7:1 og `organiser-primary` ~6.1:1. `alert` og `success` er under kravet som tekstfarger og er derfor definert som flate- og ikonfarger.

## Typografi

Skjermflatene bruker systemfonten (`sans`), med titlene i OriGo Grotesk (se under). Presentasjoner bruker Calibri (`deck`), som følger med Office på både Mac og Windows og dermed ser lik ut hos alle mottakere.

Logoen har sin egen skrift, **OriGo Grotesk**, tegnet her (`scripts/brand-logos.py`) og eid av OriGo, så det er ingen lisens å ta hensyn til. Den er bygd av strøk med fast tykkelse, som ikonene, med endene kuttet på skrå i 45° — samme vinkel som nålen — og O-en er kompassringen. Den har de latinske bokstavene norsk, dansk, svensk, finsk, islandsk, færøysk, samisk og engelsk bruker (også med akutt, grav, cirkumfleks og trema), sifre med lik bredde og vanlig tegnsetting, men foreløpig ingen kerning. `BrandLogo` skriver produktnavnet med den (`design/composeResources/font/origo_grotesk.ttf`), og i appene står titlene i den: tittelen i toppfeltet og overskriftene (`titleLarge`, `headline*` og `display*` i `OriGoTheme`). Resten — brødtekst, knapper, etiketter, lister og kort — står i systemfonten, så skriften blir et kjennetegn og ikke et mønster.

Hold deg til skalaen i `tokens.json`. Titler i halvfet, brødtekst i vanlig vekt, bildetekst i `ink-muted`. Ingen understreking av titler, ingen fargede streker under overskrifter.

## Logo

Ordmerket er «ORIGO» i store bokstaver: O-ene og G-en er sirkler med samme mål som kompassmerket, og den første O-en *er* merket, med nålen inni. I verktøyene står produktnavnet etter, i OriGo Grotesk. Alle logoene ligger i [`logoer/`](logoer/), og i appen tegner `BrandLogo(brand, kind, onDark, monochrome)` dem, med produktnavnet på brukerens språk.

- **OriGo** — «ORI» og ringen svarte (hvite på mørk bunn), «GO» og nålen oransje.
- **Verktøyene** — «ORIGO» ensfarget, nålen og produktnavnet i merkefargen. På mørk bunn står hele teksten i hvitt; nålen beholder merkefargen.
- **Ensfarget** — all tekst i svart eller hvitt, til trykk og flater der merkefargen ikke passer. Nålen beholder merkefargen også her.
- **Merket (kompass-O)** — bare symbolet, til favicon, bunntekst og steder der ordmerket blir for smalt.
- **App-ikon** — merket på hvit eller mørk flate. Verktøyene har en stripe i merkefargen nederst med produktnavnet i hvitt, så de skilles på hjemskjermen.

Nålen er to trekanter som møtes kant i kant: den øvre fylt i merkefargen, den nedre hvit med en kantlinje i merkefargen innenfor trekanten.

Regler:

- Frisone rundt logoen = høyden på O-en.
- Minste bredde på ordmerket: 90 px på skjerm, 25 mm på trykk. Under det: bruk merket alene.
- Ikke roter, strekk, legg på skygge eller bytt farge på logoen. Nålen har alltid merkefargen.
- På foto: bruk den mørke varianten og sørg for at området bak er nedtonet nok til at hvit tekst holder 4.5:1.
- Logoene tegnes i `scripts/brand-logos.py`. Endre dem der og kjør skriptet; rediger aldri filene i `logoer/` for hånd.

## Ikoner

Alle ikoner i appene er OrigoIcons, Origos eget sett (`design/.../ui/icons/OrigoIcons.kt`). Et nytt symbol tegnes på et rutenett på 256 med strek 16 og runde ender, i stedet for å lånes fra et ikonbibliotek som bare ligner, og det velges sammen med eieren før det tegnes. Ikonene er svarte i filen og får fargen fra flaten de står på: `ink-muted` i lister, merkefargen når de er valgt. Noen symboler har en fylt utgave (`…Filled`) for den valgte fanen og knappene i toppmenyen på web; den står ved siden av symbolet, og et trykk på den viser hvordan de to brukes.

## Komponenter

Komponentene i `design/.../ui/components/` og `design/.../ui/web/` er de delte byggeklossene i appene: `FormSection` med skjemaradene, `OptionSelector`, bannerne, listene, toppmenyen på web og resten. Finnes det en komponent for jobben, brukes den. Er den nesten riktig, får den en ny parameter. Eksemplene på hver komponent er live: de følger merkevaren og temaet du har valgt øverst, og parameterne ved siden av kan endres.

## Illustrasjoner

Tegningene er små scener i appenes farger. De følger merkevaren og temaet, og de har ingen tekst som må oversettes: teksten ved siden av sier hva de viser. Det er to slags.

- **Animerte tegninger** (`OrigoIllustration`, vist med `Illustration`): tolv scener på en flate på 300 × 160, som veiviseren i OriGo bruker til hvert steg. De går i løkke på fem sekunder når skjermen tillater det, og står ellers på plakatbildet, der alt er kommet inn. Redusert bevegelse i systemet stopper dem.
- **Utstyret** (`EquipmentScene`, vist med `EquipmentIllustration`): eScan2, skriveren, ETS mini og maskinene de kobles til, tegnet av `scripts/equipment-illustrations.py`. Samme tegning blir en vektortegning uten tekst til appene og en SVG med forklarende tekst til OriGos hjelpesider, i [`illustrasjoner/utstyr/`](illustrasjoner/utstyr/). Under ser du SVG-ene.

En ny tegning lages her, i samme stil: flate former i fargene fra temaet, runde streker, ingen skygger og ingen tekst i appene. Endre en tegning i kilden og kjør skriptet på nytt; de genererte filene endres aldri for hånd.

## Foto

Skogsbildet ([`bilder/skog.jpg`](bilder/skog.jpg)) er hovedbildet i OriGo: høstskog med en orienteringspost. Kart har kartet under arbeid ([`bilder/kart.jpg`](bilder/kart.jpg)): et oppdiktet orienteringskart der høyre del ennå bare er grunnlaget, med en høydekurve halvveis tegnet. Løype har det samme kartet med en løype i løypelilla ([`bilder/loype.jpg`](bilder/loype.jpg)). Arrangør har arenaen på løpsdagen ([`bilder/arrangor.jpg`](bilder/arrangor.jpg)): telt og målbue i mose i en glenne ved skogkanten. Filer har klubbens arkivhylle ([`bilder/arkiv.jpg`](bilder/arkiv.jpg)): permer i petrol og grått, kartruller og et ark som er tatt ut. Alle brukes på forsider og seksjonsskiller, alltid med en mørk gradient over den halvdelen som skal bære tekst. Egne bilder skal ha samme karakter — dagslys, skog eller terreng, mennesker i bevegelse, ingen oppstilte gruppebilder.

## Oppsett

- Sidemarg `space-8`, avstand mellom blokker `space-5`.
- Kort får `surface-origo` / `surface-organiser` / `surface-maps` / `surface-drive` / `surface-course` og `radius-md`. Ingen ramme og ingen skygge på toppen av det.
- Ikke sett fargede striper langs kanten av kort eller slides — flaten gjør jobben.
- Tabeller: overskriftsrad i merkefargen med `ink-inverse` tekst, annenhver rad i `surface-200`, hårstrek i `border`.

## PowerPoint-maler

Profilen finnes som ferdige PowerPoint-maler (én for OriGo og én for OriGo Kart) med elleve oppsett: forside, seksjon, tittel og innhold, to kolonner, tekst og bilde, tabell, diagram, app-skjermbilder, team, sitat og avslutning. De bruker tokenene på denne siden, med Calibri som font. Eksempelinnholdet er skrevet for hver sin virkelighet: OriGo-malen viser et produkt for arrangører og løpere, Kart-malen et karttilbud fra synfaring til trykk.
