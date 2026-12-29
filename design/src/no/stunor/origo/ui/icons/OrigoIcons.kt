package no.stunor.origo.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Origos egne symboler, og de eneste appene bruker. Et nytt symbol tegnes her, ikke lånt fra en ikonfont.
 *
 * Reglene, så settet står sammen:
 * - Rutenett på 256 × 256 enheter (det Phosphor brukte), vist som 24 dp.
 * - Strek 16 med runde ender og hjørner. Fylte flater bare for små detaljer (et hull, et hode) og for
 *   statusmerkene, som er én fylt flate med tegnet som et motsatt vridd hull. Noen symboler har i tillegg
 *   en fylt utgave, `…Filled`, bygd på samme måte: for den valgte fanen ([selected]), knappene i toppmenyen
 *   på web og plasseringene.
 * - Tegnet i svart. Fargen kommer fra tinten til `Icon`, så lys og mørk modus følger av seg selv.
 * - Ingen tekst i symbolet.
 *
 * iOS-appene tegner de samme symbolene fra sine asset-kataloger (arrangørappen hele settet, deltakerappen
 * fanelinja). `scripts/origo-icons-ios.py` skriver dem fra stiene her, så kjør det etter hver endring i denne fila.
 */
object OrigoIcons {
    /**
     * Brikka: en EmiTag på håndleddet, med to bølger fordi den leses uten kontakt. Uten visere, så den
     * ikke leses som en klokke — appen bruker klokka for tid.
     */
    val Chip: ImageVector by lazy {
        icon(
            name = "Chip",
            strokes = listOf(
                // Remmen over og under brikka.
                "M68 80L74 24H118L124 80",
                "M68 176L74 232H118L124 176",
                "M76 80H116a28 28 0 0 1 28 28V148a28 28 0 0 1 -28 28H76a28 28 0 0 1 -28 -28V108a28 28 0 0 1 28 -28z",
                "M172 102a36 36 0 0 1 0 52",
                "M200 80a64 64 0 0 1 0 96",
            ),
            fills = listOf("M84 128a12 12 0 1 0 24 0a12 12 0 1 0 -24 0z"),
        )
    }

    /**
     * Brikka er leid eller lånt ut og skal leveres tilbake: en pil tilbake. Står i tillegg til brikka —
     * ved brikkenummeret og i målbanneret «Saml inn leiebrikke». En pil og ikke et pengesymbol, for på
     * et Origo-løp lånes brikka ut gratis.
     */
    val RentedOut: ImageVector by lazy {
        icon(
            name = "RentedOut",
            strokes = listOf("M88 56L40 104L88 152", "M40 104H160a56 56 0 0 1 0 112H104"),
        )
    }

    /** Livestasjonen (ETS): kofferten den står i ute på posten, med radiosignaler. */
    val LiveStation: ImageVector by lazy {
        icon(
            name = "LiveStation",
            strokes = listOf(
                "M36 120H156a20 20 0 0 1 20 20V204a20 20 0 0 1 -20 20H36a20 20 0 0 1 -20 -20V140a20 20 0 0 1 20 -20z",
                // Håndtaket og lokket.
                "M64 120V100a12 12 0 0 1 12 -12H116a12 12 0 0 1 12 12V120",
                "M16 164H176",
                "M184 80a36 36 0 0 1 36 36",
                "M184 48a68 68 0 0 1 68 68",
            ),
        )
    }

    /** Tilgangsstyring: et ID-kort med en person — hvem som kommer inn på løpet, og med hvilken rolle. */
    val AccessControl: ImageVector by lazy {
        icon(
            name = "AccessControl",
            strokes = listOf(
                "M44 56H212a20 20 0 0 1 20 20V180a20 20 0 0 1 -20 20H44a20 20 0 0 1 -20 -20V76a20 20 0 0 1 20 -20z",
                "M60 168a32 32 0 0 1 64 0",
                "M156 108H200",
                "M156 148H192",
            ),
            fills = listOf("M72 112a20 20 0 1 0 40 0a20 20 0 1 0 -40 0z"),
        )
    }

    /**
     * Avgifter og tjenester: et bankkort — det man betaler med. Ikke en kvittering, som kan forveksles med
     * strekktidslappen, og uten valutategn.
     */
    val Fees: ImageVector by lazy {
        icon(
            name = "Fees",
            strokes = listOf(
                "M40 56H216a16 16 0 0 1 16 16V184a16 16 0 0 1 -16 16H40a16 16 0 0 1 -16 -16V72a16 16 0 0 1 16 -16z",
                // Magnetstripen og to felt med tall.
                "M24 100H232",
                "M56 160H96",
                "M128 160H152",
            ),
        )
    }

    /** Parkering: P-skiltet, en avrundet firkant med P. */
    val Parking: ImageVector by lazy {
        icon(
            name = "Parking",
            strokes = listOf(
                "M60 32H196a28 28 0 0 1 28 28V196a28 28 0 0 1 -28 28H60a28 28 0 0 1 -28 -28V60a28 28 0 0 1 28 -28z",
                "M104 184V72H144a32 32 0 0 1 0 64H104",
            ),
        )
    }

    /** E-post: en konvolutt, som i «Endre e-post». */
    val Envelope: ImageVector by lazy {
        icon(
            name = "Envelope",
            strokes = listOf(
                "M40 72H216a16 16 0 0 1 16 16V168a16 16 0 0 1 -16 16H40a16 16 0 0 1 -16 -16V88a16 16 0 0 1 16 -16z",
                "M32 84L128 148L224 84",
            ),
        )
    }

    /**
     * Låst: en hengelås med nøkkelhull. «Sett passord», og bannerne som sier at noe er låst (lisensen,
     * et løp fra Eventor).
     */
    val Lock: ImageVector by lazy {
        icon(
            name = "Lock",
            strokes = listOf(
                "M56 112H200a16 16 0 0 1 16 16V196a16 16 0 0 1 -16 16H56a16 16 0 0 1 -16 -16V128a16 16 0 0 1 16 -16z",
                "M88 112V80a40 40 0 0 1 80 0V112",
                "M128 150V170",
            ),
        )
    }

    /** Logg ut: en dør med en pil ut. */
    val SignOut: ImageVector by lazy {
        icon(
            name = "SignOut",
            strokes = listOf(
                "M116 48H64a16 16 0 0 0 -16 16V192a16 16 0 0 0 16 16H116",
                "M116 128H212",
                "M184 100L212 128L184 156",
            ),
        )
    }

    /** Legg til / koble til: et pluss. */
    val Plus: ImageVector by lazy {
        icon(
            name = "Plus",
            strokes = listOf("M128 72V184", "M72 128H184"),
        )
    }

    /** Slett: en søppelbøtte. */
    val Trash: ImageVector by lazy {
        icon(
            name = "Trash",
            strokes = listOf(
                "M52 76H204",
                "M100 76V60a12 12 0 0 1 12 -12H144a12 12 0 0 1 12 12V76",
                "M72 76V196a20 20 0 0 0 20 20H164a20 20 0 0 0 20 -20V76",
                "M112 108V184",
                "M144 108V184",
            ),
        )
    }

    /** Personvern: et skjold med en hake, som i «Personvernerklæring». */
    val Shield: ImageVector by lazy {
        icon(
            name = "Shield",
            strokes = listOf(
                "M128 40L206 74V122C206 174 168 200 128 214C88 200 50 174 50 122V74z",
                "M98 126L120 148L162 102",
            ),
        )
    }

    /** Vanlig trening: et flagg på stang — et treningsløp med start og mål. */
    val Training: ImageVector by lazy {
        icon(
            name = "Training",
            strokes = listOf("M78 40V216", "M78 48H186L158 82L186 116H78"),
        )
    }

    /**
     * Lyntrening: et lyn — en rask trening som tidtas i mål. Det samme symbolet som «Lyntrening»-merket
     * i løpslista bærer.
     */
    val QuickTraining: ImageVector by lazy {
        icon(
            name = "QuickTraining",
            strokes = listOf("M150 24L66 140H122L108 232L190 116H134Z"),
        )
    }

    /**
     * Globusen: der et land ikke har flagg — IOF-Eventor, en ukjent eller tom nasjonalitet. Bare ekvator og
     * én meridian, så den leses som en klode også på 12–16 dp, ved siden av de runde flaggene.
     */
    val Globe: ImageVector by lazy {
        icon(
            name = "Globe",
            strokes = listOf(
                "M28 128a100 100 0 1 0 200 0a100 100 0 1 0 -200 0z",
                "M28 128H228",
                "M128 28a50 100 0 0 0 0 200a50 100 0 0 0 0 -200z",
            ),
        )
    }

    /**
     * Løperen: en deltaker som løper alene, i en individuell klasse. Står ved siden av [Team], så de to
     * skiller en løper fra et lag der appen viser begge.
     */
    val Runner: ImageVector by lazy {
        icon(
            name = "Runner",
            strokes = listOf(
                "M140 82L116 146",
                "M134 98L170 118L196 106",
                "M132 98L96 118L74 110",
                "M116 146L156 174L150 222",
                "M116 146L92 186L50 194",
            ),
            fills = listOf("M134 48a22 22 0 1 0 44 0a22 22 0 1 0 -44 0z"),
        )
    }

    /**
     * Laget: to løpere og veksling mellom dem — et stafettlag. Pinnen står loddrett mellom hendene, på tvers
     * av armene, så den ikke glir inn i dem. Løperne er [Runner], bare mindre.
     */
    val Team: ImageVector by lazy {
        icon(
            name = "Team",
            strokes = listOf(
                "M71 100L55 143",
                "M67 111L92 124L109 116",
                "M66 111L41 124L26 119",
                "M55 143L82 162L78 195",
                "M55 143L39 170L10 176",
                "M209 100L193 143",
                "M205 111L230 124L247 116",
                "M204 111L179 124L164 119",
                "M193 143L220 162L216 195",
                "M193 143L177 170L148 176",
                "M137 103V131",
            ),
            fills = listOf(
                "M67 77a15 15 0 1 0 30 0a15 15 0 1 0 -30 0z",
                "M205 77a15 15 0 1 0 30 0a15 15 0 1 0 -30 0z",
            ),
        )
    }

    /** Deltakerne: tre personer, hodene fylt — antallet påmeldte. */
    val Participants: ImageVector by lazy {
        icon(
            name = "Participants",
            strokes = listOf(
                "M72 204a56 56 0 0 1 112 0",
                "M20 196a40 40 0 0 1 53.7 -37.6",
                "M236 196a40 40 0 0 0 -53.7 -37.6",
            ),
            fills = listOf(
                "M100 100a28 28 0 1 0 56 0a28 28 0 1 0 -56 0z",
                "M40 112a20 20 0 1 0 40 0a20 20 0 1 0 -40 0z",
                "M176 112a20 20 0 1 0 40 0a20 20 0 1 0 -40 0z",
            ),
        )
    }

    /** Vinkel ned: en meny eller seksjon som foldes ut. */
    val CaretDown: ImageVector by lazy {
        icon(
            name = "CaretDown",
            strokes = listOf("M64 96L128 160L192 96"),
        )
    }

    /** Vinkel opp: det som er foldet ut, foldes sammen. */
    val CaretUp: ImageVector by lazy {
        icon(
            name = "CaretUp",
            strokes = listOf("M192 160L128 96L64 160"),
        )
    }

    /**
     * Vinkel til venstre: tilbake, øverst til venstre i toppfeltet, og «forrige» (måned, side) i en stegvelger.
     * Som tilbaketegnet på iOS.
     */
    val CaretLeft: ImageVector by lazy {
        icon(
            name = "CaretLeft",
            strokes = listOf("M160 64L96 128L160 192"),
        )
    }

    /** Vinkel til høyre: neste, eller en rad som går videre. */
    val CaretRight: ImageVector by lazy {
        icon(
            name = "CaretRight",
            strokes = listOf("M96 192L160 128L96 64"),
        )
    }


    /** Pil til høyre: videre, eller fra–til mellom to datoer. */
    val ArrowRight: ImageVector by lazy {
        icon(
            name = "ArrowRight",
            strokes = listOf("M48 128H208", "M152 72L208 128L152 184"),
        )
    }

    /** Pil opp: flytt opp i en rekkefølge. */
    val ArrowUp: ImageVector by lazy {
        icon(
            name = "ArrowUp",
            strokes = listOf("M128 208V48", "M72 104L128 48L184 104"),
        )
    }

    /** Pil ned: flytt ned i en rekkefølge. */
    val ArrowDown: ImageVector by lazy {
        icon(
            name = "ArrowDown",
            strokes = listOf("M128 48V208", "M72 152L128 208L184 152"),
        )
    }

    /** Lukk: et kryss, like stort som [Plus]. */
    val Close: ImageVector by lazy {
        icon(
            name = "Close",
            strokes = listOf("M80 80L176 176", "M176 80L80 176"),
        )
    }

    /** Valgt / bekreft: en hake. */
    val Check: ImageVector by lazy {
        icon(
            name = "Check",
            strokes = listOf("M48 136L104 192L208 72"),
        )
    }

    /** Meny: tre streker. Også visningen «Liste» ved siden av kartet. */
    val Menu: ImageVector by lazy {
        icon(
            name = "Menu",
            strokes = listOf("M56 72H200", "M56 128H200", "M56 184H200"),
        )
    }

    /** Søk: et forstørrelsesglass. */
    val Search: ImageVector by lazy {
        icon(
            name = "Search",
            strokes = listOf("M40 112a72 72 0 1 0 144 0a72 72 0 1 0 -144 0z", "M164 164L216 216"),
        )
    }

    /** Rediger: en blyant. */
    val Edit: ImageVector by lazy {
        icon(
            name = "Edit",
            strokes = listOf("M184 40L216 72L96 192L48 208L64 160z", "M160 64L192 96"),
        )
    }

    /**
     * Laget av en språkmodell: en stor og en liten gnist. Står på knappen som ber om et forslag og ved teksten
     * modellen har skrevet. Gnistene har buede sider, så de ikke leses som plusstegnene rundt veiviserens stav.
     */
    val Generated: ImageVector by lazy {
        icon(
            name = "Generated",
            strokes = listOf(
                "M108 72Q117 139 184 148Q117 157 108 224Q99 157 32 148Q99 139 108 72z",
                "M196 28Q200 60 232 64Q200 68 196 100Q192 68 160 64Q192 60 196 28z",
            ),
        )
    }

    /** Oppdater / prøv igjen: en pil rundt med klokka. */
    val Refresh: ImageVector by lazy {
        icon(
            name = "Refresh",
            strokes = listOf("M200 128a72 72 0 1 1 -21 -51", "M184 40V80H144"),
        )
    }

    /**
     * Angre: en pil som snur og går tilbake til venstre. En U-sving og ikke en krok som [RentedOut], som er
     * «lever tilbake», og ikke en sirkel som [Refresh]. [Redo] er speilbildet.
     */
    val Undo: ImageVector by lazy {
        icon(
            name = "Undo",
            strokes = listOf("M96 56L48 104L96 152", "M48 104H156a52 52 0 0 1 52 52V208"),
        )
    }

    /** Gjør om: [Undo] speilet, en pil som snur og går videre til høyre. */
    val Redo: ImageVector by lazy {
        icon(
            name = "Redo",
            strokes = listOf("M160 56L208 104L160 152", "M208 104H100a52 52 0 0 0 -52 52V208"),
        )
    }

    /** Minus: mindre (zoom ut, kortere tidsvindu). Like bred som [Plus]. */
    val Minus: ImageVector by lazy {
        icon(
            name = "Minus",
            strokes = listOf("M72 128H184"),
        )
    }

    /** Mer: tre prikker, en meny med flere valg for raden. */
    val More: ImageVector by lazy {
        icon(
            name = "More",
            strokes = emptyList(),
            fills = listOf(
                "M44 128a16 16 0 1 0 32 0a16 16 0 1 0 -32 0z",
                "M112 128a16 16 0 1 0 32 0a16 16 0 1 0 -32 0z",
                "M180 128a16 16 0 1 0 32 0a16 16 0 1 0 -32 0z",
            ),
        )
    }

    /** Tøm feltet: fylt sirkel med et kryss, samme form som [StatusError]. Står inne i et tekstfelt. */
    val Clear: ImageVector by lazy {
        icon(
            name = "Clear",
            strokes = emptyList(),
            fills = listOf(
                "M24 128a104 104 0 1 0 208 0a104 104 0 1 0 -208 0zM142.1 128L174.7 160.5A10 10 0 0 1 160.5 174.7L128 142.1L95.5 174.7A10 10 0 0 1 81.3 160.5L113.9 128L81.3 95.5A10 10 0 0 1 95.5 81.3L128 113.9L160.5 81.3A10 10 0 0 1 174.7 95.5L142.1 128Z",
            ),
        )
    }

    /** Ikke påbegynt: en tom ring, like stor som de fylte statusmerkene. */
    val StatusNotStarted: ImageVector by lazy {
        icon(
            name = "StatusNotStarted",
            strokes = listOf("M32 128a96 96 0 1 0 192 0a96 96 0 1 0 -192 0z"),
        )
    }

    /** Ferdig / i orden: fylt sirkel med en hake. */
    val StatusDone: ImageVector by lazy {
        icon(
            name = "StatusDone",
            strokes = emptyList(),
            fills = listOf(
                "M24 128a104 104 0 1 0 208 0a104 104 0 1 0 -208 0zM72.9 139.1A10 10 0 0 1 87.1 124.9L112 149.9L168.9 92.9A10 10 0 0 1 183.1 107.1L119.1 171.1A10 10 0 0 1 104.9 171.1L72.9 139.1Z",
            ),
        )
    }

    /** Gjelder ikke / hoppet over: fylt sirkel med en strek. */
    val StatusMinus: ImageVector by lazy {
        icon(
            name = "StatusMinus",
            strokes = emptyList(),
            fills = listOf(
                "M24 128a104 104 0 1 0 208 0a104 104 0 1 0 -208 0zM84 138A10 10 0 0 1 84 118L172 118A10 10 0 0 1 172 138L84 138Z",
            ),
        )
    }

    /** Feil: fylt sirkel med et kryss. */
    val StatusError: ImageVector by lazy {
        icon(
            name = "StatusError",
            strokes = emptyList(),
            fills = listOf(
                "M24 128a104 104 0 1 0 208 0a104 104 0 1 0 -208 0zM142.1 128L174.7 160.5A10 10 0 0 1 160.5 174.7L128 142.1L95.5 174.7A10 10 0 0 1 81.3 160.5L113.9 128L81.3 95.5A10 10 0 0 1 95.5 81.3L128 113.9L160.5 81.3A10 10 0 0 1 174.7 95.5L142.1 128Z",
            ),
        )
    }

    /** Varsel: fylt trekant med utropstegn — verdt et blikk, men stopper ikke noe. */
    val StatusWarning: ImageVector by lazy {
        icon(
            name = "StatusWarning",
            strokes = emptyList(),
            fills = listOf(
                "M110.7 50.2L29.2 192A20 20 0 0 0 46.5 222L209.5 222A20 20 0 0 0 226.8 192L145.3 50.2A20 20 0 0 0 110.7 50.2ZM118 94A10 10 0 0 1 138 94L138 152A10 10 0 0 1 118 152L118 94ZM114 186a14 14 0 1 1 28 0a14 14 0 1 1 -28 0z",
            ),
        )
    }

    /** Informasjon: fylt sirkel med en «i» med serif og fot. */
    val StatusInfo: ImageVector by lazy {
        icon(
            name = "StatusInfo",
            strokes = emptyList(),
            fills = listOf(
                "M24 128a104 104 0 1 0 208 0a104 104 0 1 0 -208 0zM108 124A10 10 0 0 1 108 104L132 104A10 10 0 0 1 142 114L142 170L160 170A10 10 0 0 1 160 190L104 190A10 10 0 0 1 104 170L122 170L122 124L108 124ZM114 74a14 14 0 1 1 28 0a14 14 0 1 1 -28 0z",
            ),
        )
    }

    /** Oversikt: et hus med dør, i én form. */
    val Overview: ImageVector by lazy {
        icon(
            name = "Overview",
            strokes = listOf(
                "M48 116L128 48L208 116V200a16 16 0 0 1 -16 16H64a16 16 0 0 1 -16 -16z",
                "M108 216V164a8 8 0 0 1 8 -8H140a8 8 0 0 1 8 8V216",
            ),
        )
    }

    /** Sett opp løpet: en tryllestav med gnister. */
    val SetupWizard: ImageVector by lazy {
        icon(
            name = "SetupWizard",
            strokes = listOf(
                "M48 208L156 100",
                "M184 48V96",
                "M160 72H208",
                "M104 48V76",
                "M90 62H118",
                "M208 128V152",
                "M196 140H220",
            ),
        )
    }

    /** Klasser: en merkelapp, som i klassefilteret. */
    val Classes: ImageVector by lazy {
        icon(
            name = "Classes",
            strokes = listOf(
                "M40 52V124a12 12 0 0 0 3.5 8.5L131.5 220.5a12 12 0 0 0 17 0L220.5 148.5a12 12 0 0 0 0 -17L132.5 43.5A12 12 0 0 0 124 40H52a12 12 0 0 0 -12 12z",
            ),
            fills = listOf(
                "M74 88a14 14 0 1 0 28 0a14 14 0 1 0 -28 0z",
            ),
        )
    }

    /** Løyper: et brettet kart. */
    val Courses: ImageVector by lazy {
        icon(
            name = "Courses",
            strokes = listOf(
                "M32 64L96 40L160 64L224 40V192L160 216L96 192L32 216z",
                "M96 40V192",
                "M160 64V216",
            ),
        )
    }

    /** Post: postflagget, delt på skrå med den ene halvdelen fylt. */
    val Control: ImageVector by lazy {
        icon(
            name = "Control",
            strokes = listOf(
                "M48 48H208V208H48z",
                "M48 208L208 48",
            ),
            fills = listOf(
                "M208 48V208H48z",
            ),
        )
    }

    /** Tidtakingsstasjon: et postflagg med signal ut fra hjørnet. */
    val TimingStation: ImageVector by lazy {
        icon(
            name = "TimingStation",
            strokes = listOf(
                "M32 112H144V224H32z",
                "M32 224L144 112",
                "M144 72a40 40 0 0 1 40 40",
                "M144 36a76 76 0 0 1 76 76",
            ),
            fills = listOf(
                "M144 112V224H32z",
            ),
        )
    }

    /** Påmelding: en person med et pluss. */
    val Registration: ImageVector by lazy {
        icon(
            name = "Registration",
            strokes = listOf(
                "M68 92a36 36 0 1 0 72 0a36 36 0 1 0 -72 0z",
                "M40 208a64 60 0 0 1 128 0",
                "M200 104V168",
                "M168 136H232",
            ),
        )
    }

    /** Opprop: en megafon. */
    val CallUp: ImageVector by lazy {
        icon(
            name = "CallUp",
            strokes = listOf(
                "M48 104H88L176 56V200L88 152H48a16 16 0 0 1 -16 -16V120a16 16 0 0 1 16 -16z",
                "M88 152L104 208",
                "M208 104a32 32 0 0 1 0 48",
            ),
        )
    }

    /** Start: trekanten fra kartet, startsymbolet i orientering. */
    val Start: ImageVector by lazy {
        icon(
            name = "Start",
            strokes = listOf(
                "M128.0 52.0L207.7 190.0L48.3 190.0z",
            ),
        )
    }

    /** Mål: to ringer, målsymbolet fra kartet og postlista. */
    val Finish: ImageVector by lazy {
        icon(
            name = "Finish",
            strokes = listOf(
                "M24 128a104 104 0 1 0 208 0a104 104 0 1 0 -208 0z",
                "M71 128a57 57 0 1 0 114 0a57 57 0 1 0 -114 0z",
            ),
        )
    }

    /** Brikkesjekk: brikka med en hake i. */
    val ChipCheck: ImageVector by lazy {
        icon(
            name = "ChipCheck",
            strokes = listOf(
                "M104 72H152a28 28 0 0 1 28 28V156a28 28 0 0 1 -28 28H104a28 28 0 0 1 -28 -28V100a28 28 0 0 1 28 -28z",
                "M92 72L98 24H158L164 72",
                "M92 184L98 232H158L164 184",
                "M104 128L122 146L154 110",
            ),
        )
    }

    /** Starttider: en liste med en klokke. */
    val StartTimes: ImageVector by lazy {
        icon(
            name = "StartTimes",
            strokes = listOf(
                "M40 72H152",
                "M40 128H112",
                "M40 184H96",
                "M128 168a48 48 0 1 0 96 0a48 48 0 1 0 -96 0z",
                "M176 144V168L196 180",
            ),
        )
    }

    /** Løypetildeling: gafling, én vei som deler seg i to. */
    val CourseAssignment: ImageVector by lazy {
        icon(
            name = "CourseAssignment",
            strokes = listOf(
                "M128 224V144",
                "M128 144L64 80",
                "M128 144L192 80",
                "M64 128V80H112",
                "M144 80H192V128",
            ),
        )
    }

    /** Fordel klasser: to piler som krysser og bytter plass. */
    val DistributeClasses: ImageVector by lazy {
        icon(
            name = "DistributeClasses",
            strokes = listOf(
                "M32 80H72C128 80 128 176 184 176H224",
                "M200 152L224 176L200 200",
                "M32 176H72C128 176 128 80 184 80H224",
                "M200 56L224 80L200 104",
            ),
        )
    }

    /** Publiser: en rakett på vei opp, med flamme. */
    val Publish: ImageVector by lazy {
        icon(
            name = "Publish",
            strokes = listOf(
                "M200 56 C206 106 172 150 117 183 L73 139 C106 84 150 50 200 56 z",
                "M95 117 L50 117 L28 139 L64 153",
                "M139 161 L139 206 L117 228 L103 192",
                "M73 161 C59 175 53 203 53 203 C53 203 81 197 95 183",
                "M130 109a18 18 0 1 0 35 0a18 18 0 1 0 -35 0z",
            ),
        )
    }

    /** Rød sone: et varsellys. */
    val RedZone: ImageVector by lazy {
        icon(
            name = "RedZone",
            strokes = listOf(
                "M72 176V128a56 56 0 0 1 112 0V176",
                "M56 176H200a8 8 0 0 1 8 8V208a8 8 0 0 1 -8 8H56a8 8 0 0 1 -8 -8V184a8 8 0 0 1 8 -8z",
                "M128 32V48",
                "M56 64L68 76",
                "M200 64L188 76",
            ),
        )
    }

    /** Speaker: en mikrofon på stativ, så den ikke blandes med megafonen i [CallUp]. */
    val Speaker: ImageVector by lazy {
        icon(
            name = "Speaker",
            strokes = listOf(
                "M128 32H128a32 32 0 0 1 32 32V112a32 32 0 0 1 -32 32H128a32 32 0 0 1 -32 -32V64a32 32 0 0 1 32 -32z",
                "M64 112a64 64 0 0 0 128 0",
                "M128 176V224",
                "M88 224H168",
            ),
        )
    }

    /** Skjermer: en skjerm på fot. */
    val Display: ImageVector by lazy {
        icon(
            name = "Display",
            strokes = listOf(
                "M40 40H216a16 16 0 0 1 16 16V168a16 16 0 0 1 -16 16H40a16 16 0 0 1 -16 -16V56a16 16 0 0 1 16 -16z",
                "M128 184V216",
                "M88 216H168",
            ),
        )
    }

    /** Arenaskjerm: pallen. */
    val Podium: ImageVector by lazy {
        icon(
            name = "Podium",
            strokes = listOf(
                "M32 216V152H96V104H160V176H224V216z",
            ),
        )
    }

    /** Startklokke: en stoppeklokke. */
    val Stopwatch: ImageVector by lazy {
        icon(
            name = "Stopwatch",
            strokes = listOf(
                "M48 144a80 80 0 1 0 160 0a80 80 0 1 0 -160 0z",
                "M128 144L160 112",
                "M104 40H152",
                "M128 40V64",
            ),
        )
    }

    /** Skriver med ark. */
    val Printer: ImageVector by lazy {
        icon(
            name = "Printer",
            strokes = listOf(
                "M64 96V40H192V96",
                "M64 176H48a16 16 0 0 1 -16 -16V112a16 16 0 0 1 16 -16H208a16 16 0 0 1 16 16V160a16 16 0 0 1 -16 16H192",
                "M64 152H192V224H64z",
            ),
            fills = listOf(
                "M178 128a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z",
            ),
        )
    }

    /** Resultater: en pokal. */
    val Results: ImageVector by lazy {
        icon(
            name = "Results",
            strokes = listOf(
                "M80 40H176V96a48 48 0 0 1 -96 0z",
                "M80 60H44V76a36 36 0 0 0 40 36",
                "M176 60H212V76a36 36 0 0 1 -40 36",
                "M128 144V208",
                "M88 216H168",
            ),
        )
    }

    /** Sammenlagt: to medaljer, flere løp lagt sammen. */
    val OverallResults: ImageVector by lazy {
        icon(
            name = "OverallResults",
            strokes = listOf(
                "M46 32L64 118",
                "M106 32L88 118",
                "M70 32H82",
                "M32 160a44 44 0 1 0 88 0a44 44 0 1 0 -88 0z",
                "M58 160a18 18 0 1 0 36 0a18 18 0 1 0 -36 0z",
                "M150 32L168 118",
                "M210 32L192 118",
                "M174 32H186",
                "M136 160a44 44 0 1 0 88 0a44 44 0 1 0 -88 0z",
                "M162 160a18 18 0 1 0 36 0a18 18 0 1 0 -36 0z",
            ),
        )
    }

    /** Avslutt løpet: det rutete flagget. */
    val CloseRace: ImageVector by lazy {
        icon(
            name = "CloseRace",
            strokes = listOf(
                "M56 224V40",
                "M56 48H200V152H56",
            ),
            fills = listOf(
                "M56 48H104V100H56z",
                "M152 48H200V100H152z",
                "M104 100H152V152H104z",
            ),
        )
    }

    /** Oppgjør: en kalkulator. */
    val Settlement: ImageVector by lazy {
        icon(
            name = "Settlement",
            strokes = listOf(
                "M76 24H180a20 20 0 0 1 20 20V212a20 20 0 0 1 -20 20H76a20 20 0 0 1 -20 -20V44a20 20 0 0 1 20 -20z",
                "M92 52H164a8 8 0 0 1 8 8V84a8 8 0 0 1 -8 8H92a8 8 0 0 1 -8 -8V60a8 8 0 0 1 8 -8z",
            ),
            fills = listOf(
                "M88 132a12 12 0 1 0 24 0a12 12 0 1 0 -24 0z",
                "M116 132a12 12 0 1 0 24 0a12 12 0 1 0 -24 0z",
                "M144 132a12 12 0 1 0 24 0a12 12 0 1 0 -24 0z",
                "M88 168a12 12 0 1 0 24 0a12 12 0 1 0 -24 0z",
                "M116 168a12 12 0 1 0 24 0a12 12 0 1 0 -24 0z",
                "M144 168a12 12 0 1 0 24 0a12 12 0 1 0 -24 0z",
                "M90 204a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z",
                "M118 204a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z",
                "M146 204a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z",
            ),
        )
    }

    /** Endringslogg: en klokke med pil bakover. */
    val ChangeLog: ImageVector by lazy {
        icon(
            name = "ChangeLog",
            strokes = listOf(
                "M56 128a72 72 0 1 0 21 -51",
                "M72 40V80H112",
                "M128 88V128L156 148",
            ),
        )
    }

    /** Arrangementet: fire fliser. */
    val Event: ImageVector by lazy {
        icon(
            name = "Event",
            strokes = listOf(
                "M56 40H96a16 16 0 0 1 16 16V96a16 16 0 0 1 -16 16H56a16 16 0 0 1 -16 -16V56a16 16 0 0 1 16 -16z",
                "M160 40H200a16 16 0 0 1 16 16V96a16 16 0 0 1 -16 16H160a16 16 0 0 1 -16 -16V56a16 16 0 0 1 16 -16z",
                "M56 144H96a16 16 0 0 1 16 16V200a16 16 0 0 1 -16 16H56a16 16 0 0 1 -16 -16V160a16 16 0 0 1 16 -16z",
                "M160 144H200a16 16 0 0 1 16 16V200a16 16 0 0 1 -16 16H160a16 16 0 0 1 -16 -16V160a16 16 0 0 1 16 -16z",
            ),
        )
    }

    /** Løpsdata: en database. */
    val RaceData: ImageVector by lazy {
        icon(
            name = "RaceData",
            strokes = listOf(
                "M48 72a80 32 0 1 0 160 0a80 32 0 1 0 -160 0z",
                "M48 72V184a80 32 0 0 0 160 0V72",
                "M48 128a80 32 0 0 0 160 0",
            ),
        )
    }

    /** Forberedelse: en utklippstavle med tekst. */
    val Preparation: ImageVector by lazy {
        icon(
            name = "Preparation",
            strokes = listOf(
                "M88 48H64a16 16 0 0 0 -16 16V208a16 16 0 0 0 16 16H192a16 16 0 0 0 16 -16V64a16 16 0 0 0 -16 -16H168",
                "M100 32H156a12 12 0 0 1 12 12V60a12 12 0 0 1 -12 12H100a12 12 0 0 1 -12 -12V44a12 12 0 0 1 12 -12z",
                "M88 120H168",
                "M88 160H168",
                "M88 200H136",
            ),
        )
    }

    /** Løpsdagen: et kompass. */
    val RaceDay: ImageVector by lazy {
        icon(
            name = "RaceDay",
            strokes = listOf(
                "M32 128a96 96 0 1 0 192 0a96 96 0 1 0 -192 0z",
                "M128 56L152 128L128 200L104 128z",
            ),
            fills = listOf(
                "M128 56L152 128H104z",
            ),
        )
    }

    /** Etter løpet: sola som går ned, så den ikke blandes med pokalen i [Results]. */
    val AfterRace: ImageVector by lazy {
        icon(
            name = "AfterRace",
            strokes = listOf(
                "M24 184H232",
                "M72 184a56 56 0 0 1 112 0",
                "M128 72V96",
                "M52 112L68 128",
                "M204 112L188 128",
                "M96 216H160",
            ),
        )
    }

    /** Veiledning: en lyspære. */
    val Guide: ImageVector by lazy {
        icon(
            name = "Guide",
            strokes = listOf(
                "M100 166a64 64 0 1 1 56 0V192H100z",
                "M104 224H152",
                "M128 192V148",
            ),
        )
    }

    /** Tilbakemelding: en snakkeboble med tekst. */
    val Feedback: ImageVector by lazy {
        icon(
            name = "Feedback",
            strokes = listOf(
                "M48 48H208a16 16 0 0 1 16 16V168a16 16 0 0 1 -16 16H112L64 224V184H48a16 16 0 0 1 -16 -16V64a16 16 0 0 1 16 -16z",
                "M80 96H176",
                "M80 136H144",
            ),
        )
    }

    /** Kontoen: en person i en ring. */
    val Account: ImageVector by lazy {
        icon(
            name = "Account",
            strokes = listOf(
                "M32 128a96 96 0 1 0 192 0a96 96 0 1 0 -192 0z",
                "M96 108a32 32 0 1 0 64 0a32 32 0 1 0 -64 0z",
                "M68 196a64 56 0 0 1 120 0",
            ),
        )
    }

    /** Kalender: velg et løp, eller en dato. */
    val Calendar: ImageVector by lazy {
        icon(
            name = "Calendar",
            strokes = listOf(
                "M48 48H208a16 16 0 0 1 16 16V200a16 16 0 0 1 -16 16H48a16 16 0 0 1 -16 -16V64a16 16 0 0 1 16 -16z",
                "M32 96H224",
                "M80 32V64",
                "M176 32V64",
            ),
        )
    }

    /** Plass 1: ring med tallet. Fargen (gull) kommer fra tinten. */
    val Place1: ImageVector by lazy {
        icon(
            name = "Place1",
            strokes = listOf(
                "M32 128a96 96 0 1 0 192 0a96 96 0 1 0 -192 0z",
                "M110 92L136 76V180",
            ),
        )
    }

    /** Plass 1, fylt: skive med tallet som hull. Fargen (gull) kommer fra tinten. */
    val Place1Filled: ImageVector by lazy {
        icon(
            name = "Place1Filled",
            strokes = emptyList(),
            fills = listOf(
                "M24 128a104 104 0 1 0 208 0a104 104 0 1 0 -208 0zM111.4 100.9L107.9 100.8L104.7 99.3L102.3 96.7L101.1 93.4L101.2 89.9L102.7 86.7L105.3 84.3L132.8 67.6L136.2 67L138 67.2L141.1 68.6L142.4 69.7L144.3 72.6L145 76L145 180L144.8 181.8L143.5 185L141 187.5L137.8 188.8L134.2 188.8L131 187.5L128.5 185L127.2 181.8L127 92.1L113.1 100.4Z",
            ),
        )
    }

    /** Plass 2: ring med tallet. Fargen (sølv) kommer fra tinten. */
    val Place2: ImageVector by lazy {
        icon(
            name = "Place2",
            strokes = listOf(
                "M32 128a96 96 0 1 0 192 0a96 96 0 1 0 -192 0z",
                "M100 104a28 28 0 1 1 50 16L100 180H158",
            ),
        )
    }

    /** Plass 2, fylt: skive med tallet som hull. Fargen (sølv) kommer fra tinten. */
    val Place2Filled: ImageVector by lazy {
        icon(
            name = "Place2Filled",
            strokes = emptyList(),
            fills = listOf(
                "M24 128a104 104 0 1 0 208 0a104 104 0 1 0 -208 0zM107.4 109.1L104.9 111.5L101.7 112.8L98.2 112.8L94.9 111.4L92.5 108.9L91.2 105.7L91.1 99.8L92.3 92.8L94 88L97.5 81.8L100.6 77.8L105.9 73L110.2 70.3L116.7 67.5L121.6 66.3L128.8 65.7L133.8 66.2L140.7 68L145.3 70L151.3 74L155 77.4L159.3 83.1L162.9 90.4L164.8 99.3L164.8 106.5L164.1 110.5L161.6 118.2L156.9 125.8L119.2 171L158 171L161.4 171.7L163 172.5L165.5 175L166.8 178.2L167 180L166.8 181.8L165.5 185L163 187.5L159.8 188.8L158 189L100 189L96.7 188.4L95.2 187.6L92.7 185.3L91.8 183.8L91 180.5L91.1 178.8L92.1 175.6L142.8 114.5L145.1 110.9L146.8 104.9L146.5 98.7L145.2 94.7L143 91.1L140.1 88.1L136.7 85.8L130.7 83.9L124.5 84.1L120.5 85.3L116.8 87.3L113.8 90.1L111.4 93.5L109.7 97.4L108.8 105.8Z",
            ),
        )
    }

    /** Plass 3: ring med tallet. Fargen (bronse) kommer fra tinten. */
    val Place3: ImageVector by lazy {
        icon(
            name = "Place3",
            strokes = listOf(
                "M32 128a96 96 0 1 0 192 0a96 96 0 1 0 -192 0z",
                "M102 94a26 24 0 1 1 28 34",
                "M130 128a28 26 0 1 1 -30 36",
            ),
        )
    }

    /** Plass 3, fylt: skive med tallet som hull. Fargen (bronse) kommer fra tinten. */
    val Place3Filled: ImageVector by lazy {
        icon(
            name = "Place3Filled",
            strokes = emptyList(),
            fills = listOf(
                "M24 128a104 104 0 1 0 208 0a104 104 0 1 0 -208 0zM108.7 100.1L107.3 101.2L104.2 102.7L100.7 102.9L97.4 101.7L94.8 99.3L93.3 96.2L93.1 92.7L94.3 89.4L98.3 83.6L101.1 80.6L105.2 77.5L108.7 75.4L115.4 72.8L124.5 71.4L131.7 71.9L136.7 73.1L143.3 76L146.8 78.2L150.7 81.5L155.2 87L157.7 91.5L159.1 95.3L160.4 103.3L159.6 111.4L156.8 119L154.7 122.4L150.3 127.6L155 132.4L157.4 135.6L161.2 143.9L162.6 150.6L162.7 154.6L161.5 162.5L158.5 170L153.1 177.2L150.1 180L144.3 184L135.8 187.3L128.7 188.6L120.6 188.3L115.7 187.4L109 184.9L102.1 180.6L98.4 177.3L94 171.8L91.4 166.6L91 164.9L91.4 161.4L93 158.3L95.7 156.1L99.1 155L102.6 155.4L105.7 157L106.9 158.3L110.2 163.5L114.7 167.5L120.6 170L124.9 170.7L131.4 169.9L137.2 167.2L141.5 163.1L144.1 158L144.7 154.4L144.4 150.7L143.2 147.2L141.2 143.9L138.4 141.1L134.9 138.8L125 135.5L122.5 133L121.7 131.5L121 128.2L121.7 124.6L123.6 121.6L126.5 119.7L134.4 117.1L137.6 114.8L140.1 112L141.7 108.8L142.4 105.4L142.2 102L141.1 98.7L137.9 94.2L134.7 91.8L131 90.2L126.8 89.4L122.6 89.6L118.6 90.7L115 92.6L112.1 95.1Z",
            ),
        )
    }

    /** Startnummer: lappen med #. Det generelle symbolet, som fanen «Startnummer» i utskriftene. */
    val Bib: ImageVector by lazy {
        icon(
            name = "Bib",
            strokes = listOf(
                "M40 56H216a16 16 0 0 1 16 16V184a16 16 0 0 1 -16 16H40a16 16 0 0 1 -16 -16V72a16 16 0 0 1 16 -16z",
                "M116 92L108 164",
                "M152 92L144 164",
                "M88 112H172",
                "M84 144H168",
            ),
        )
    }

    /** Startnummer i et merke: bare #, der lappen blir for liten. */
    val Hash: ImageVector by lazy {
        icon(
            name = "Hash",
            strokes = listOf(
                "M104 40L88 216",
                "M168 40L152 216",
                "M48 96H216",
                "M40 160H208",
            ),
        )
    }

    /** Klokke: en ring med visere, for starttid og klokkeslett. */
    val Clock: ImageVector by lazy {
        icon(
            name = "Clock",
            strokes = listOf(
                "M32 128a96 96 0 1 0 192 0a96 96 0 1 0 -192 0z",
                "M128 72V128L168 152",
            ),
        )
    }

    /** Liste: prikker og streker, som påmeldings- og startlista. */
    val BulletList: ImageVector by lazy {
        icon(
            name = "BulletList",
            strokes = listOf(
                "M96 72H216",
                "M96 128H216",
                "M96 184H216",
            ),
            fills = listOf(
                "M38 72a14 14 0 1 0 28 0a14 14 0 1 0 -28 0z",
                "M38 128a14 14 0 1 0 28 0a14 14 0 1 0 -28 0z",
                "M38 184a14 14 0 1 0 28 0a14 14 0 1 0 -28 0z",
            ),
        )
    }

    /** Nummerert liste: tall og streker, som resultatlista. */
    val NumberedList: ImageVector by lazy {
        icon(
            name = "NumberedList",
            strokes = listOf(
                "M96 72H216",
                "M96 128H216",
                "M96 184H216",
                "M40 60L54 52V92",
                "M40 118a12 12 0 1 1 22 8L40 148H64",
                "M40 168a12 10 0 1 1 13 16",
                "M53 184a12 11 0 1 1 -13 18",
            ),
        )
    }

    /** Fotorientering: o-skoen med pigger under. */
    val FootO: ImageVector by lazy {
        icon(
            name = "FootO",
            strokes = listOf(
                "M32 184V112L72 100L104 132H164C200 132 224 148 224 172V184z",
                "M84 120L100 108",
                "M108 136L124 124",
            ),
            fills = listOf(
                "M50 204a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z",
                "M90 204a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z",
                "M138 204a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z",
                "M186 204a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z",
            ),
        )
    }

    /** Skiorientering: en ski med tupp og to staver med trinse. */
    val SkiO: ImageVector by lazy {
        icon(
            name = "SkiO",
            strokes = listOf(
                "M24 208H200a24 24 0 0 0 24 -24",
                "M96 40L80 184",
                "M160 40L176 184",
                "M68 168L92 172",
                "M164 172L188 168",
            ),
        )
    }

    /** Sykkelorientering: sykkelen. */
    val MtbO: ImageVector by lazy {
        icon(
            name = "MtbO",
            strokes = listOf(
                "M20 176a44 44 0 1 0 88 0a44 44 0 1 0 -88 0z",
                "M148 176a44 44 0 1 0 88 0a44 44 0 1 0 -88 0z",
                "M64 176L116 176L164 116",
                "M100 116L116 176",
                "M92 116H112",
                "M164 116L192 176",
                "M164 116L156 88H180",
            ),
        )
    }

    /** Presisjonsorientering (pre-o): kikkerten. */
    val PreO: ImageVector by lazy {
        icon(
            name = "PreO",
            strokes = listOf(
                "M32 172a44 44 0 1 0 88 0a44 44 0 1 0 -88 0z",
                "M136 172a44 44 0 1 0 88 0a44 44 0 1 0 -88 0z",
                "M36 156L68 64H108L120 140",
                "M220 156L188 64H148L136 140",
                "M108 100H148",
            ),
        )
    }

    /**
     * Skog: én gran, som skogkartet (ISOM). Samme gran som i [MiddleDistance] og [LongDistance], der to og
     * tre graner er distansen.
     */
    val Forest: ImageVector by lazy {
        icon(
            name = "Forest",
            strokes = listOf(
                "M128 28L176 104H152L204 180H52L104 104H80z",
                "M128 180V220",
            ),
        )
    }

    /**
     * Innendørs: en plantegning sett ovenfra, med vegger og en døråpning, som innendørskartet (ISInOM).
     * Med vilje uten tak, så den ikke leses som hjemmet ([Overview]).
     */
    val FloorPlan: ImageVector by lazy {
        icon(
            name = "FloorPlan",
            strokes = listOf(
                "M104 224H32V32H224V224H152",
                "M128 32V96",
                "M32 136H92",
                "M136 136H224",
            ),
        )
    }

    /** Lekeplass: en sklie med stige, som skolekartet (skolegårdsnormen i ISSprOM). */
    val Playground: ImageVector by lazy {
        icon(
            name = "Playground",
            strokes = listOf(
                "M48 216V64",
                "M88 216V64",
                "M48 112H88",
                "M48 160H88",
                "M48 64H104",
                "M104 64C160 64 160 216 224 216",
                "M24 216H48",
            ),
        )
    }

    /** Klubben: et beachflagg, som klubbene setter opp på arenaen. */
    val Club: ImageVector by lazy {
        icon(
            name = "Club",
            strokes = listOf(
                "M112 24V216",
                "M112 32C152 32 176 52 176 88L168 196L112 184z",
                "M80 228L112 208L144 228",
            ),
        )
    }

    /** Klubbløs: klubbflagget med en strek over, der klubblogoen ellers står. */
    val NoClub: ImageVector by lazy {
        icon(
            name = "NoClub",
            strokes = listOf(
                "M112 24V216",
                "M112 32C152 32 176 52 176 88L168 196L112 184z",
                "M80 228L112 208L144 228",
                "M40 48L216 224",
            ),
        )
    }

    /** Område: en kartnål med området under, for filteret på sted. */
    val Area: ImageVector by lazy {
        icon(
            name = "Area",
            strokes = listOf(
                "M128 176S72 124 72 88a56 56 0 0 1 112 0c0 36 -56 88 -56 88z",
                "M110 88a18 18 0 1 0 36 0a18 18 0 1 0 -36 0z",
                "M84 172C52 178 32 188 32 200c0 17 43 28 96 28s96 -11 96 -28c0 -12 -20 -22 -52 -28",
            ),
        )
    }

    /**
     * Kart: et brettet kart. For et orienteringskart som ting (et kart i Kart, mappen med kartet i Filer),
     * der [Area] er et sted.
     */
    val Map: ImageVector by lazy {
        icon(
            name = "Map",
            strokes = listOf(
                "M32 64L96 40L160 64L224 40V192L160 216L96 192L32 216Z",
                "M96 40V192",
                "M160 64V216",
            ),
        )
    }

    /**
     * Kartlag: et lag med ett under. For det som legges over eller under kartet (OpenStreetMap, løypa), der
     * [Map] er kartet selv.
     */
    val Layers: ImageVector by lazy {
        icon(
            name = "Layers",
            strokes = listOf(
                "M128 40L232 100L128 160L24 100Z",
                "M24 156L128 216L232 156",
            ),
        )
    }

    /** Avlyst: kalenderen med et kryss. */
    val Cancelled: ImageVector by lazy {
        icon(
            name = "Cancelled",
            strokes = listOf(
                "M48 48H208a16 16 0 0 1 16 16V200a16 16 0 0 1 -16 16H48a16 16 0 0 1 -16 -16V64a16 16 0 0 1 16 -16z",
                "M32 96H224",
                "M80 32V64",
                "M176 32V64",
                "M104 128L152 176",
                "M152 128L104 176",
            ),
        )
    }

    /** Mesterskap: én medalje. To medaljer er [OverallResults]. */
    val Championship: ImageVector by lazy {
        icon(
            name = "Championship",
            strokes = listOf(
                "M84 32L106 110",
                "M172 32L150 110",
                "M120 32H136",
                "M72 164a56 56 0 1 0 112 0a56 56 0 1 0 -112 0z",
                "M106 164a22 22 0 1 0 44 0a22 22 0 1 0 -44 0z",
            ),
        )
    }

    /** Sprint: en blokk og et løvtre, by og park. */
    val Sprint: ImageVector by lazy {
        icon(
            name = "Sprint",
            strokes = listOf(
                "M40 216V72H128V216",
                "M148 132a36 36 0 1 0 72 0a36 36 0 1 0 -72 0z",
                "M184 168V216",
                "M24 216H232",
            ),
            fills = listOf(
                "M60 104a8 8 0 1 0 16 0a8 8 0 1 0 -16 0z",
                "M92 104a8 8 0 1 0 16 0a8 8 0 1 0 -16 0z",
                "M60 144a8 8 0 1 0 16 0a8 8 0 1 0 -16 0z",
                "M92 144a8 8 0 1 0 16 0a8 8 0 1 0 -16 0z",
                "M60 184a8 8 0 1 0 16 0a8 8 0 1 0 -16 0z",
                "M92 184a8 8 0 1 0 16 0a8 8 0 1 0 -16 0z",
            ),
        )
    }

    /** Mellomdistanse: to graner, skogen. */
    val MiddleDistance: ImageVector by lazy {
        icon(
            name = "MiddleDistance",
            strokes = listOf(
                "M88 72L122.0 126.4H105.0L132.2 174.0H43.800000000000004L71.0 126.4H54.0z",
                "M88 174.0V197.8",
                "M176 40L218.0 107.2H197.0L230.6 166.0H121.4L155.0 107.2H134.0z",
                "M176 166.0V195.4",
                "M24 216H232",
            ),
        )
    }

    /** Langdistanse: tre graner. */
    val LongDistance: ImageVector by lazy {
        icon(
            name = "LongDistance",
            strokes = listOf(
                "M64 88L92.0 132.8H78.0L100.4 172.0H27.6L50.0 132.8H36.0z",
                "M64 172.0V191.6",
                "M128 48L166.0 108.8H147.0L177.4 162.0H78.6L109.0 108.8H90.0z",
                "M128 162.0V188.6",
                "M196 88L224.0 132.8H210.0L232.4 172.0H159.6L182.0 132.8H168.0z",
                "M196 172.0V191.6",
                "M24 216H232",
            ),
        )
    }

    /** Ultralang: fjellet. */
    val UltraLongDistance: ImageVector by lazy {
        icon(
            name = "UltraLongDistance",
            strokes = listOf(
                "M24 208L104 72L148 136L176 100L232 208z",
            ),
        )
    }

    /** Spill av: en fylt trekant mot høyre. Start er [Start], trekanten opp. */
    val Play: ImageVector by lazy {
        icon(
            name = "Play",
            strokes = listOf(
                "M88 52L204 128L88 204z",
            ),
            fills = listOf(
                "M88 52L204 128L88 204z",
            ),
        )
    }

    /** Pause: to fylte streker. */
    val Pause: ImageVector by lazy {
        icon(
            name = "Pause",
            strokes = listOf(
                "M78 52H94a10 10 0 0 1 10 10V194a10 10 0 0 1 -10 10H78a10 10 0 0 1 -10 -10V62a10 10 0 0 1 10 -10z",
                "M162 52H178a10 10 0 0 1 10 10V194a10 10 0 0 1 -10 10H162a10 10 0 0 1 -10 -10V62a10 10 0 0 1 10 -10z",
            ),
            fills = listOf(
                "M78 52H94a10 10 0 0 1 10 10V194a10 10 0 0 1 -10 10H78a10 10 0 0 1 -10 -10V62a10 10 0 0 1 10 -10z",
                "M162 52H178a10 10 0 0 1 10 10V194a10 10 0 0 1 -10 10H162a10 10 0 0 1 -10 -10V62a10 10 0 0 1 10 -10z",
            ),
        )
    }

    /** Tabell: rutenett med en overskriftsrad. */
    val Table: ImageVector by lazy {
        icon(
            name = "Table",
            strokes = listOf(
                "M44 48H212a12 12 0 0 1 12 12V196a12 12 0 0 1 -12 12H44a12 12 0 0 1 -12 -12V60a12 12 0 0 1 12 -12z",
                "M32 96H224",
                "M32 152H224",
                "M104 96V208",
            ),
        )
    }

    /** Graf: en linje som går opp og ned, med akser. */
    val Chart: ImageVector by lazy {
        icon(
            name = "Chart",
            strokes = listOf(
                "M40 40V216H216",
                "M72 168L120 112L160 144L216 72",
            ),
        )
    }

    /** Bytt løper: personen med to piler. */
    val SwapRunner: ImageVector by lazy {
        icon(
            name = "SwapRunner",
            strokes = listOf(
                "M68 92a36 36 0 1 0 72 0a36 36 0 1 0 -72 0z",
                "M40 208a64 60 0 0 1 128 0",
                "M176 96H232",
                "M208 72L232 96L208 120",
                "M232 168H176",
                "M200 144L176 168L200 192",
            ),
        )
    }

    /** Fjern løper: personen med minus. */
    val RemoveRunner: ImageVector by lazy {
        icon(
            name = "RemoveRunner",
            strokes = listOf(
                "M68 92a36 36 0 1 0 72 0a36 36 0 1 0 -72 0z",
                "M40 208a64 60 0 0 1 128 0",
                "M176 136H232",
            ),
        )
    }

    /** Filter: en trakt. */
    val Filter: ImageVector by lazy {
        icon(
            name = "Filter",
            strokes = listOf(
                "M40 48H216a8 8 0 0 1 6 13L152 140V200a8 8 0 0 1 -4 7L116 224a8 8 0 0 1 -12 -7V140L34 61a8 8 0 0 1 6 -13z",
            ),
        )
    }

    /** USB: tregrenen fra kontakten. Tilkobling med kabel, som i «Utstyr». */
    val Usb: ImageVector by lazy {
        icon(
            name = "Usb",
            strokes = listOf(
                "M128 56V192",
                "M128 164L80 132V108",
                "M128 136L176 108V88",
            ),
            fills = listOf(
                "M128 24L150 60H106z",
                "M66 96a14 14 0 1 0 28 0a14 14 0 1 0 -28 0z",
                "M164 64H188V88H164z",
                "M108 208a20 20 0 1 0 40 0a20 20 0 1 0 -40 0z",
            ),
        )
    }

    /** Bluetooth: runen. Trådløs tilkobling, som i «Utstyr». */
    val Bluetooth: ImageVector by lazy {
        icon(
            name = "Bluetooth",
            strokes = listOf(
                "M76 88L180 168L128 212V44L180 88L76 168",
            ),
        )
    }

    /** Utstyr: en kabel med plugg, for alt som er koblet til appen. */
    val Devices: ImageVector by lazy {
        icon(
            name = "Devices",
            strokes = listOf(
                "M128 136V176a40 40 0 0 1 -40 40H40",
                "M108 64H148a12 12 0 0 1 12 12V124a12 12 0 0 1 -12 12H108a12 12 0 0 1 -12 -12V76a12 12 0 0 1 12 -12z",
                "M112 64V32",
                "M144 64V32",
            ),
        )
    }

    /** Brikkeleseren: en boks med signal opp. Gjelder alle lesere, ikke bare eScan. Livestasjonen er [LiveStation], kofferten. */
    val ChipReader: ImageVector by lazy {
        icon(
            name = "ChipReader",
            strokes = listOf(
                "M52 136H204a20 20 0 0 1 20 20V204a20 20 0 0 1 -20 20H52a20 20 0 0 1 -20 -20V156a20 20 0 0 1 20 -20z",
                "M102 105A40 40 0 0 1 154 105",
                "M79 78A76 76 0 0 1 177 78",
                "M56 50A112 112 0 0 1 200 50",
            ),
        )
    }

    /** Taste inn: talltastaturet som prikker. */
    val Numpad: ImageVector by lazy {
        icon(
            name = "Numpad",
            strokes = emptyList(),
            fills = listOf(
                "M61 52a15 15 0 1 0 30 0a15 15 0 1 0 -30 0z",
                "M113 52a15 15 0 1 0 30 0a15 15 0 1 0 -30 0z",
                "M165 52a15 15 0 1 0 30 0a15 15 0 1 0 -30 0z",
                "M61 104a15 15 0 1 0 30 0a15 15 0 1 0 -30 0z",
                "M113 104a15 15 0 1 0 30 0a15 15 0 1 0 -30 0z",
                "M165 104a15 15 0 1 0 30 0a15 15 0 1 0 -30 0z",
                "M61 156a15 15 0 1 0 30 0a15 15 0 1 0 -30 0z",
                "M113 156a15 15 0 1 0 30 0a15 15 0 1 0 -30 0z",
                "M165 156a15 15 0 1 0 30 0a15 15 0 1 0 -30 0z",
                "M113 208a15 15 0 1 0 30 0a15 15 0 1 0 -30 0z",
            ),
        )
    }

    /** QR-kode: tre hjørner og et fast mønster av ruter. */
    val QrCode: ImageVector by lazy {
        icon(
            name = "QrCode",
            strokes = listOf(
                "M52 40H92a12 12 0 0 1 12 12V92a12 12 0 0 1 -12 12H52a12 12 0 0 1 -12 -12V52a12 12 0 0 1 12 -12z",
                "M164 40H204a12 12 0 0 1 12 12V92a12 12 0 0 1 -12 12H164a12 12 0 0 1 -12 -12V52a12 12 0 0 1 12 -12z",
                "M52 152H92a12 12 0 0 1 12 12V204a12 12 0 0 1 -12 12H52a12 12 0 0 1 -12 -12V164a12 12 0 0 1 12 -12z",
            ),
            fills = listOf(
                "M64 60H80a4 4 0 0 1 4 4V80a4 4 0 0 1 -4 4H64a4 4 0 0 1 -4 -4V64a4 4 0 0 1 4 -4z",
                "M176 60H192a4 4 0 0 1 4 4V80a4 4 0 0 1 -4 4H176a4 4 0 0 1 -4 -4V64a4 4 0 0 1 4 -4z",
                "M64 172H80a4 4 0 0 1 4 4V192a4 4 0 0 1 -4 4H64a4 4 0 0 1 -4 -4V176a4 4 0 0 1 4 -4z",
                "M156 152H172a4 4 0 0 1 4 4V172a4 4 0 0 1 -4 4H156a4 4 0 0 1 -4 -4V156a4 4 0 0 1 4 -4z",
                "M196 152H212a4 4 0 0 1 4 4V172a4 4 0 0 1 -4 4H196a4 4 0 0 1 -4 -4V156a4 4 0 0 1 4 -4z",
                "M176 172H192a4 4 0 0 1 4 4V192a4 4 0 0 1 -4 4H176a4 4 0 0 1 -4 -4V176a4 4 0 0 1 4 -4z",
                "M156 192H172a4 4 0 0 1 4 4V212a4 4 0 0 1 -4 4H156a4 4 0 0 1 -4 -4V196a4 4 0 0 1 4 -4z",
                "M196 192H212a4 4 0 0 1 4 4V212a4 4 0 0 1 -4 4H196a4 4 0 0 1 -4 -4V196a4 4 0 0 1 4 -4z",
            ),
        )
    }

    /** Kamera: kamerahuset med linsen. */
    val Camera: ImageVector by lazy {
        icon(
            name = "Camera",
            strokes = listOf(
                "M40 96a16 16 0 0 1 16 -16H84L100 56H156L172 80H200a16 16 0 0 1 16 16V192a16 16 0 0 1 -16 16H56a16 16 0 0 1 -16 -16z",
                "M92 140a36 36 0 1 0 72 0a36 36 0 1 0 -72 0z",
            ),
        )
    }

    /** Lommelykt, av. */
    val Torch: ImageVector by lazy {
        icon(
            name = "Torch",
            strokes = listOf(
                "M80 80H176L156 136H100z",
                "M100 136H156V216a8 8 0 0 1 -8 8H108a8 8 0 0 1 -8 -8z",
            ),
            fills = listOf(
                "M118 168a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z",
            ),
        )
    }

    /** Lommelykt, på: med lysstråler. */
    val TorchOn: ImageVector by lazy {
        icon(
            name = "TorchOn",
            strokes = listOf(
                "M80 80H176L156 136H100z",
                "M100 136H156V216a8 8 0 0 1 -8 8H108a8 8 0 0 1 -8 -8z",
                "M128 20V44",
                "M68 32L84 54",
                "M188 32L172 54",
            ),
            fills = listOf(
                "M118 168a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z",
            ),
        )
    }

    /** Fil: et blankt ark med brettet hjørne. */
    val File: ImageVector by lazy {
        icon(
            name = "File",
            strokes = listOf(
                "M64 32H152L200 80V216a8 8 0 0 1 -8 8H64a8 8 0 0 1 -8 -8V40a8 8 0 0 1 8 -8z",
                "M152 32V80H200",
            ),
        )
    }

    /** Dokument: arket med linjer, for PDF, Word og tekst. */
    val Document: ImageVector by lazy {
        icon(
            name = "Document",
            strokes = listOf(
                "M64 32H152L200 80V216a8 8 0 0 1 -8 8H64a8 8 0 0 1 -8 -8V40a8 8 0 0 1 8 -8z",
                "M152 32V80H200",
                "M92 128H164",
                "M92 160H164",
                "M92 192H136",
            ),
        )
    }

    /** Bildefil: arket med fjell og sol. */
    val ImageFile: ImageVector by lazy {
        icon(
            name = "ImageFile",
            strokes = listOf(
                "M64 32H152L200 80V216a8 8 0 0 1 -8 8H64a8 8 0 0 1 -8 -8V40a8 8 0 0 1 8 -8z",
                "M152 32V80H200",
                "M76 204L116 156L140 180L156 164L180 204",
            ),
            fills = listOf(
                "M96 124a12 12 0 1 0 24 0a12 12 0 1 0 -24 0z",
            ),
        )
    }

    /** Løypefil: arket med kodetegnet, for IOF XML fra løpslegginga. */
    val CourseFile: ImageVector by lazy {
        icon(
            name = "CourseFile",
            strokes = listOf(
                "M64 32H152L200 80V216a8 8 0 0 1 -8 8H64a8 8 0 0 1 -8 -8V40a8 8 0 0 1 8 -8z",
                "M152 32V80H200",
                "M104 136L80 160L104 184",
                "M152 136L176 160L152 184",
                "M136 128L120 192",
            ),
        )
    }

    /** Kartfil: arket med det brettede kartet ([Map]), for OCAD, OpenOrienteering Mapper og kart som PDF. */
    val MapFile: ImageVector by lazy {
        icon(
            name = "MapFile",
            strokes = listOf(
                "M64 32H152L200 80V216a8 8 0 0 1 -8 8H64a8 8 0 0 1 -8 -8V40a8 8 0 0 1 8 -8z",
                "M152 32V80H200",
                "M80 132L112 120L144 132L176 120V188L144 200L112 188L80 200Z",
                "M112 120V188",
                "M144 132V200",
            ),
        )
    }

    /** Bilde: et bilde i en ramme, som et vedlegg. */
    val Image: ImageVector by lazy {
        icon(
            name = "Image",
            strokes = listOf(
                "M48 48H208a16 16 0 0 1 16 16V192a16 16 0 0 1 -16 16H48a16 16 0 0 1 -16 -16V64a16 16 0 0 1 16 -16z",
                "M32 176L92 116L148 172",
                "M136 160L168 128L224 184",
            ),
            fills = listOf(
                "M158 92a14 14 0 1 0 28 0a14 14 0 1 0 -28 0z",
            ),
        )
    }

    /** Lenke: to ledd i en kjetting. */
    val Link: ImageVector by lazy {
        icon(
            name = "Link",
            strokes = listOf(
                "M140 84l20 -20a40 40 0 0 1 56 56l-28 28a40 40 0 0 1 -56 0",
                "M116 172l-20 20a40 40 0 0 1 -56 -56l28 -28a40 40 0 0 1 56 0",
                "M104 152L152 104",
            ),
        )
    }

    /** Last opp: en sky med pil opp, for køen som venter på nettet og for opplasting. */
    val Upload: ImageVector by lazy {
        icon(
            name = "Upload",
            strokes = listOf(
                "M80 192H184a40 40 0 0 0 4 -80a60 60 0 0 0 -116 -12a46 46 0 0 0 8 92z",
                "M128 176V120",
                "M104 144L128 120L152 144",
            ),
        )
    }

    /** Del: boksen med pil ut. */
    val Share: ImageVector by lazy {
        icon(
            name = "Share",
            strokes = listOf(
                "M88 96H72a8 8 0 0 0 -8 8V208a8 8 0 0 0 8 8H184a8 8 0 0 0 8 -8V104a8 8 0 0 0 -8 -8H168",
                "M128 32V144",
                "M96 64L128 32L160 64",
            ),
        )
    }

    /** Kopier: to ark over hverandre. */
    val Copy: ImageVector by lazy {
        icon(
            name = "Copy",
            strokes = listOf(
                "M104 88H208a16 16 0 0 1 16 16V208a16 16 0 0 1 -16 16H104a16 16 0 0 1 -16 -16V104a16 16 0 0 1 16 -16z",
                "M168 88V48a8 8 0 0 0 -8 -8H48a8 8 0 0 0 -8 8V160a8 8 0 0 0 8 8H88",
            ),
        )
    }

    /** Oversikt, fylt: for den valgte fanen. */
    val OverviewFilled: ImageVector by lazy {
        icon(
            name = "OverviewFilled",
            strokes = emptyList(),
            fills = listOf(
                "M40 200L40 116L40.7 112.6L42.8 109.9L124.1 41L125.6 40.4L128.8 40L130.4 40.4L133.2 41.9L213.2 109.9L215.3 112.6L216 116L216 200L215.7 203.9L214.4 208.4L211.5 214L208.4 217.5L204.7 220.4L201.9 221.8L197.4 223.3L192 224L148 224L148 156L108 156L108 224L64 224L60.1 223.7L55.6 222.4L50 219.5L47.6 217.5L44.5 214L41.6 208.4L40.3 203.9Z",
            ),
        )
    }

    /** Kalender, fylt: for den valgte fanen. */
    val CalendarFilled: ImageVector by lazy {
        icon(
            name = "CalendarFilled",
            strokes = emptyList(),
            fills = listOf(
                "M38.1 42.2L42.6 40.7L47.2 40L62 40L62 61L62.6 64.5L63.8 67.8L66.6 72L70 75L75.5 77.4L80 78L84.5 77.4L90 75L93.4 72L96.2 67.8L97.4 64.5L98 61L98 40L158 40L158 61L159.4 66.9L162.6 72L166 75L170 77L175 78L179.5 77.7L185.2 75.5L188.7 72.7L192.2 67.8L193.4 64.5L194 61L194 40L208 40L213.4 40.7L216.4 41.6L220.7 43.6L224.4 46.5L227.5 50L229.8 54.1L231.3 58.6L232 64L232 200L231.7 203.9L230.4 208.4L228.4 212.7L225.5 216.4L222 219.5L217.9 221.8L213.4 223.3L208 224L48 224L44.1 223.7L39.6 222.4L35.3 220.4L31.6 217.5L28.5 214L26.2 209.9L24.7 205.4L24 200.8L24 64L24.7 58.6L25.6 55.6L27.6 51.3L31.6 46.5L35.3 43.6ZM94.8 138.1L94.8 133.9L93.1 129.9L90.1 126.9L86.1 125.2L81.9 125.2L77.9 126.9L74.9 129.9L73.2 133.9L73.2 138.1L74.9 142.1L77.9 145.1L81.9 146.8L86.1 146.8L90.1 145.1L93.1 142.1ZM138.9 137.1L138.5 132.8L136.5 129L133.2 126.3L129.1 125.1L124.8 125.5L121 127.5L118.3 130.8L117.1 134.9L117.5 139.2L119.5 143L122.8 145.7L126.9 146.9L131.2 146.5L135 144.5L137.7 141.2ZM182.9 137.1L182.5 132.8L180.5 129L177.2 126.3L173.1 125.1L168.8 125.5L165 127.5L162.3 130.8L161.1 134.9L161.5 139.2L163.5 143L166.8 145.7L170.9 146.9L175.2 146.5L179 144.5L181.7 141.2ZM94.8 182.1L94.8 177.9L93.1 173.9L90.1 170.9L86.1 169.2L81.9 169.2L77.9 170.9L74.9 173.9L73.2 177.9L73.2 182.1L74.9 186.1L77.9 189.1L81.9 190.8L86.1 190.8L90.1 189.1L93.1 186.1ZM138.9 181.1L138.5 176.8L136.5 173L133.2 170.3L129.1 169.1L124.8 169.5L121 171.5L118.3 174.8L117.1 178.9L117.5 183.2L119.5 187L122.8 189.7L126.9 190.9L131.2 190.5L135 188.5L137.7 185.2ZM182.9 181.1L182.5 176.8L180.5 173L177.2 170.3L173.1 169.1L168.8 169.5L165 171.5L162.3 174.8L161.1 178.9L161.5 183.2L163.5 187L166.8 189.7L170.9 190.9L175.2 190.5L179 188.5L181.7 185.2ZM40 101L216 101L217.9 100.6L219.5 99.5L220.6 97.9L221 96L220.6 94.1L219.5 92.5L217.9 91.4L216 91L40 91L38.1 91.4L36.5 92.5L35.4 94.1L35 96L35.4 97.9L36.5 99.5L38.1 100.6ZM72.6 63.1L72 60L72.2 22.4L73.3 19.6L75.6 17.3L78.4 16.2L81.6 16.2L84.4 17.3L85.7 18.3L86.7 19.6L87.8 22.4L87.8 61.6L87.4 63.1L85.7 65.7L83.1 67.4L80 68L78.4 67.8L75.6 66.7L74.3 65.7ZM168.6 63.1L168 60L168.2 22.4L169.3 19.6L171.6 17.3L174.4 16.2L177.6 16.2L179.1 16.6L181.7 18.3L182.7 19.6L183.8 22.4L183.8 61.6L182.7 64.4L180.4 66.7L179.1 67.4L176 68L172.9 67.4L171.6 66.7L170.3 65.7Z",
            ),
        )
    }

    /** Konto, fylt: for den valgte fanen. */
    val AccountFilled: ImageVector by lazy {
        icon(
            name = "AccountFilled",
            strokes = emptyList(),
            fills = listOf(
                "M24 131.1L24.5 118.3L25.8 108.6L28.1 99.1L31.3 89.8L35.3 80.9L40.3 72.2L45.9 64.2L52.3 56.7L61.6 47.9L69.4 42.1L77.8 36.9L86.6 32.6L95.7 29.1L105.2 26.5L114.8 24.8L124.9 24L134.7 24.2L144.4 25.3L156.9 28.1L166.2 31.3L175.1 35.3L183.6 40.1L191.8 45.9L199.3 52.3L208.1 61.6L213.9 69.4L219.1 77.8L223.4 86.6L226.9 96L229.5 105.4L231.2 115.1L232 124.9L231.8 134.7L230.7 144.4L227.9 156.9L224.7 166.2L220.7 175.1L215.9 183.6L210.1 191.8L203.7 199.3L196.7 206.1L189 212.2L178.2 219.1L169.4 223.4L160 226.9L150.6 229.5L140.9 231.2L131.1 232L121.3 231.8L108.6 230.2L99.1 227.9L89.8 224.7L80.9 220.7L72.4 215.9L64.2 210.1L56.7 203.7L47.9 194.4L42.1 186.6L36.9 178.2L32.6 169.4L29.1 160.3L26.5 150.8L24.8 140.9ZM96.6 101.9L96.1 111L97.3 117L99.6 122.7L102.8 127.8L107 132.2L112 135.7L117.5 138.2L123.4 139.7L129.5 140L135.5 139.1L141.3 137.1L146.6 134.1L151.2 130.1L154.9 125.3L157.7 119.9L159.4 114.1L160 108L159.4 101.9L157.7 96.1L153.2 88.2L149 83.8L144 80.3L138.5 77.8L132.6 76.3L126.5 76L120.5 76.9L114.7 78.9L109.4 81.9L104.8 85.9L101.1 90.7L98.3 96.1ZM75.3 199.3L78.7 192.7L83.2 186.7L88.7 181.3L95 176.7L102.2 172.9L110 170.1L118.2 168.2L126.6 167.5L135 167.9L143.3 169.3L151.3 171.8L161 176.7L167.3 181.3L172.8 186.7L177.3 192.7L181.5 200.7L182.5 201.9L185.2 203.5L188.3 204L189.8 203.8L192.7 202.5L193.9 201.5L195.5 198.8L196 195.7L195.3 192.7L192.6 187.2L186.9 178.6L180 171.2L174.9 166.9L169.6 163.2L160.5 158.4L150.4 154.6L137 152L126.1 151.5L119 152L112.1 153.1L105.3 154.7L98.7 157L92.4 159.8L86.4 163.2L80.8 167.1L75.7 171.5L69.1 178.6L65.3 184L60.7 192.7L60 195.7L60.5 198.8L62.1 201.5L64.7 203.3L66.2 203.8L67.7 204L70.8 203.5L73.5 201.9Z",
            ),
        )
    }

    /** Resultater, fylt: for den valgte fanen. */
    val ResultsFilled: ImageVector by lazy {
        icon(
            name = "ResultsFilled",
            strokes = emptyList(),
            fills = listOf(
                "M40.9 52.6L44 52L72 52L72 40L72.6 36.9L74.3 34.3L76.9 32.6L78.4 32.2L176 32L179.1 32.6L180.4 33.3L182.7 35.6L183.4 36.9L184 40L184 52L213.6 52.2L216.4 53.3L218.7 55.6L219.8 58.4L220 60L220 76.3L219.4 83.7L217.7 90.2L216.1 94.3L212.9 100.2L208.3 106.1L202.3 111.5L196 115.4L186.2 119L178.5 120.1L173.4 128.7L169 134.1L163.5 139.3L157.8 143.4L148.4 148.2L142.2 150.2L136 151.4L136 208L168 208L171.1 208.6L172.4 209.3L174.7 211.6L175.8 214.4L175.8 217.6L175.4 219.1L174.7 220.4L172.4 222.7L169.6 223.8L168 224L88 224L86.4 223.8L83.6 222.7L81.3 220.4L80.2 217.6L80.2 214.4L80.6 212.9L82.3 210.3L84.9 208.6L88 208L120 208L120 151.4L113.8 150.2L107.6 148.2L97.8 143.1L92.1 139L87 134.1L82.6 128.7L77.5 120.1L69.8 119L60 115.4L53.2 111.1L45.7 103.8L41.6 97.6L39.6 93.7L37.4 87.3L36.2 80L36.2 58.4L37.3 55.6L38.3 54.3ZM183.9 99.3L183.5 103.2L188.9 101.1L192.9 98.5L196.4 95.4L199.3 91.7L202.5 85.3L203.6 80.8L204 68L184 68ZM72 68L52 68L52.4 80.8L53.5 85.3L56.7 91.7L61.3 97L67.1 101.1L72.5 103.2Z",
            ),
        )
    }

    /** Klubb, fylt. */
    val ClubFilled: ImageVector by lazy {
        icon(
            name = "ClubFilled",
            strokes = emptyList(),
            fills = listOf(
                "M106 221.2L84.2 234.8L81.3 235.9L78.2 235.8L75.4 234.5L73.2 232.2L72.1 229.3L72 227.8L72.7 224.7L74.5 222.2L104 203.6L104 24L104.6 20.9L106.3 18.3L108.9 16.6L112 16L115.1 16.6L117.7 18.3L119.4 20.9L120 24.3L134.6 26.3L147.5 30.3L153.4 33.1L159 36.4L166.7 42.8L171 47.5L174.7 52.6L177.8 58.2L180.1 63.9L182 70.3L183.3 77L184 88.6L176 196.6L175.2 199.5L172.2 202.8L167.8 204L120 193.9L120 203.6L148.2 221.2L150.5 223.4L151.8 226.2L152 227.8L151.5 230.8L149.8 233.5L148.6 234.5L145.8 235.8L142.7 235.9L139.8 234.8L118 221.2L115.1 223.4L112 224L108.9 223.4Z",
            ),
        )
    }

    /** Lyst tema: en sol med åtte stråler. */
    val Sun: ImageVector by lazy {
        icon(
            name = "Sun",
            strokes = listOf(
                "M84 128a44 44 0 1 0 88 0a44 44 0 1 0 -88 0z",
                "M200 128L224 128",
                "M179 179L196 196",
                "M128 200L128 224",
                "M77 179L60 196",
                "M56 128L32 128",
                "M77 77L60 60",
                "M128 56L128 32",
                "M179 77L196 60",
            ),
        )
    }

    /** Mørkt tema, og natt-o i kalenderen: en månesigd. */
    val Moon: ImageVector by lazy {
        icon(
            name = "Moon",
            strokes = listOf(
                "M212 150A88 88 0 1 1 106 44a72 72 0 0 0 106 106z",
            ),
        )
    }

    /** Følg systemet: en ring med den ene halvdelen fylt, mellom lyst og mørkt. */
    val ThemeSystem: ImageVector by lazy {
        icon(
            name = "ThemeSystem",
            strokes = listOf(
                "M32 128a96 96 0 1 0 192 0a96 96 0 1 0 -192 0z",
            ),
            fills = listOf(
                "M128 32A96 96 0 0 0 128 224z",
            ),
        )
    }

    /** Hjelp: en fylt skive med spørsmålstegnet som hull, som [StatusInfo]. Står bak «?» ved tittelen. */
    val Help: ImageVector by lazy {
        icon(
            name = "Help",
            strokes = emptyList(),
            fills = listOf(
                "M231.5 117.8L232 128L231.5 138.2L230 148.3L227.5 158.2L224.1 167.8L219.7 177L214.5 185.8L208.4 194L201.5 201.5L194 208.4L185.8 214.5L177 219.7L167.8 224.1L158.2 227.5L148.3 230L138.2 231.5L128 232L117.8 231.5L107.7 230L97.8 227.5L88.2 224.1L79 219.7L70.2 214.5L62 208.4L54.5 201.5L47.6 194L41.5 185.8L36.3 177L31.9 167.8L28.5 158.2L26 148.3L24.5 138.2L24 128L24.5 117.8L26 107.7L28.5 97.8L31.9 88.2L36.3 79L41.5 70.2L47.6 62L54.5 54.5L62 47.6L70.2 41.5L79 36.3L88.2 31.9L97.8 28.5L107.7 26L117.8 24.5L128 24L138.2 24.5L148.3 26L158.2 28.5L167.8 31.9L177 36.3L185.8 41.5L194 47.6L201.5 54.5L208.4 62L214.5 70.2L219.7 79L224.1 88.2L227.5 97.8L230 107.7ZM109.7 102.4L110.9 94.2L113.5 89.1L117.7 85L122.9 82.5L126.7 81.8L130.6 81.9L136.1 83.7L139.3 85.8L142 88.5L144.9 93.6L145.8 97.3L145.9 101.2L145.2 105L143.7 108.5L140.1 113L130.5 120L125.1 125.3L120.7 132.2L118.9 137.7L118.2 142L118 152L118.8 155.8L119.7 157.6L120.9 159.1L124.2 161.2L128 162L131.8 161.2L135.1 159.1L137.2 155.8L138 152L138.1 143.7L139.5 139.4L143 135.6L150.9 130.1L156.1 125.3L160.9 118.7L163.2 114.1L165.2 107.3L166 99.2L165.6 94L163.5 86.1L159.7 78.9L155.3 73.3L151.5 69.9L144.6 65.6L136.9 62.8L129.9 61.8L121.7 62.3L116.7 63.5L110.1 66.2L106.6 68.3L99.7 74.4L95.5 80.1L93.6 83.7L90.7 92.5L90 99.6L90.6 103.4L92.6 106.7L95.8 109.1L99.6 110L101.5 109.9L105.2 108.6L108.1 105.9ZM139.9 185.2L139.5 180.5L137.3 176.4L133.7 173.4L129.2 172.1L124.5 172.5L120.4 174.7L117.4 178.3L116.1 182.8L116.5 187.5L118.7 191.6L122.3 194.6L126.8 195.9L131.5 195.5L135.6 193.3L138.6 189.7Z",
            ),
        )
    }

    /** Testløp: en kolbe med væske. */
    val Flask: ImageVector by lazy {
        icon(
            name = "Flask",
            strokes = listOf(
                "M100 32H156",
                "M108 32V100L48 204a12 12 0 0 0 10 20H198a12 12 0 0 0 10 -20L148 100V32",
                "M76 164H180",
            ),
        )
    }

    /** Dra for å flytte: seks prikker. Tre streker ville vært [Menu]. */
    val DragHandle: ImageVector by lazy {
        icon(
            name = "DragHandle",
            strokes = emptyList(),
            fills = listOf(
                "M86 72a14 14 0 1 0 28 0a14 14 0 1 0 -28 0z",
                "M142 72a14 14 0 1 0 28 0a14 14 0 1 0 -28 0z",
                "M86 128a14 14 0 1 0 28 0a14 14 0 1 0 -28 0z",
                "M142 128a14 14 0 1 0 28 0a14 14 0 1 0 -28 0z",
                "M86 184a14 14 0 1 0 28 0a14 14 0 1 0 -28 0z",
                "M142 184a14 14 0 1 0 28 0a14 14 0 1 0 -28 0z",
            ),
        )
    }

    /** Arenaskjermen: en skjerm på fot, delt i fire felt. Fire ruter alene er [Event]. */
    val ArenaDisplay: ImageVector by lazy {
        icon(
            name = "ArenaDisplay",
            strokes = listOf(
                "M40 40H216a16 16 0 0 1 16 16V168a16 16 0 0 1 -16 16H40a16 16 0 0 1 -16 -16V56a16 16 0 0 1 16 -16z",
                "M128 40V184",
                "M24 112H232",
                "M96 224H160",
                "M128 184V224",
            ),
        )
    }

    /** Melding på skjermen: et oppslag på et stativ. Snakkeboblen er [Feedback]. */
    val Notice: ImageVector by lazy {
        icon(
            name = "Notice",
            strokes = listOf(
                "M48 48H208a16 16 0 0 1 16 16V160a16 16 0 0 1 -16 16H48a16 16 0 0 1 -16 -16V64a16 16 0 0 1 16 -16z",
                "M72 92H184",
                "M72 132H152",
                "M128 176V224",
            ),
        )
    }

    /** Fullskjerm: fire hjørner. */
    val Fullscreen: ImageVector by lazy {
        icon(
            name = "Fullscreen",
            strokes = listOf(
                "M40 96V40H96",
                "M160 40H216V96",
                "M216 160V216H160",
                "M96 216H40V160",
            ),
        )
    }

    /** Inkludert: en ring med hake, søsken av [StatusNotStarted]. Rollen følger av en annen. */
    val StatusIncluded: ImageVector by lazy {
        icon(
            name = "StatusIncluded",
            strokes = listOf(
                "M32 128a96 96 0 1 0 192 0a96 96 0 1 0 -192 0z",
                "M88 132L116 160L172 104",
            ),
        )
    }

    /** Nivå: tre stolper, for klassifiseringen av et løp (nasjonalt, krets, klubb). */
    val Level: ImageVector by lazy {
        icon(
            name = "Level",
            strokes = listOf(
                "M64 216V168",
                "M128 216V112",
                "M192 216V56",
            ),
        )
    }

    /** Prikk: en fylt skive, som bakgrunn for et merke og i «live»-prikken. */
    val Dot: ImageVector by lazy {
        icon(
            name = "Dot",
            strokes = emptyList(),
            fills = listOf(
                "M24 128a104 104 0 1 0 208 0a104 104 0 1 0 -208 0z",
            ),
        )
    }

    /** Buss: fronten med frontrute, lykter og hjul. Transportmiddelet på en holdeplass. */
    val Bus: ImageVector by lazy {
        icon(
            name = "Bus",
            strokes = listOf(
                "M84 28H172a28 28 0 0 1 28 28V180a28 28 0 0 1 -28 28H84a28 28 0 0 1 -28 -28V56a28 28 0 0 1 28 -28z",
                "M56 128H200",
                "M84 60H172",
                "M80 208V228",
                "M176 208V228",
            ),
            fills = listOf(
                "M76 168a12 12 0 1 0 24 0a12 12 0 1 0 -24 0z",
                "M156 168a12 12 0 1 0 24 0a12 12 0 1 0 -24 0z",
            ),
        )
    }

    /** Trikk: vognen med strømavtaker og lykter. Bare for trikk; tog er [Train] og T-bane [Metro]. */
    val Tram: ImageVector by lazy {
        icon(
            name = "Tram",
            strokes = listOf(
                "M88 72H168a24 24 0 0 1 24 24V184a24 24 0 0 1 -24 24H88a24 24 0 0 1 -24 -24V96a24 24 0 0 1 24 -24z",
                "M64 136H192",
                "M96 32H160",
                "M128 32L112 72",
                "M96 208L76 236",
                "M160 208L180 236",
            ),
            fills = listOf(
                "M86 172a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z",
                "M150 172a10 10 0 1 0 20 0a10 10 0 1 0 -20 0z",
            ),
        )
    }

    /** Tog: et tog sett fra siden, med frontrute, på skinnen. Transportmiddelet på en stasjon. */
    val Train: ImageVector by lazy {
        icon(
            name = "Train",
            strokes = listOf(
                "M24 72H128C184 72 232 116 232 152C232 168 220 176 204 176H24",
                "M140 74V124H210",
                "M24 124H88",
                "M24 216H232",
            ),
        )
    }

    /** T-bane: vognfronten på skinner i en tunnel. Transportmiddelet på en stasjon. */
    val Metro: ImageVector by lazy {
        icon(
            name = "Metro",
            strokes = listOf(
                "M28 224V124a100 100 0 0 1 200 0V224",
                "M104 72H152a28 28 0 0 1 28 28V160a24 24 0 0 1 -24 24H100a24 24 0 0 1 -24 -24V100a28 28 0 0 1 28 -28z",
                "M76 132H180",
                "M92 184L76 224",
                "M164 184L180 224",
            ),
        )
    }

    /** Båt: en ferje sett fra siden. Transportmiddelet på en kai. */
    val Boat: ImageVector by lazy {
        icon(
            name = "Boat",
            strokes = listOf(
                "M24 152H232L208 204H48z",
                "M64 152V112H176V152",
                "M92 112V80H140V112",
            ),
        )
    }

    /** Lisens: et takket segl med en hake. Rosetten og medaljen er opptatt av mesterskapet ([Championship]). */
    val Licence: ImageVector by lazy {
        icon(
            name = "Licence",
            strokes = listOf(
                "M128 24L156 44L190 42L200 75L228 94L216 126L228 158L200 177L190 210L156 208L128 228L100 208L66 210L56 177L28 158L40 126L28 94L56 75L66 42L100 44z",
                "M92 128L118 154L166 104",
            ),
        )
    }

    /** Nøkkel: en API-nøkkel til et annet system. Et låst felt er [Lock], og hvem som har tilgang er [AccessControl]. */
    val Key: ImageVector by lazy {
        icon(
            name = "Key",
            strokes = listOf(
                "M160 24a72 72 0 1 1 -22 140.6L120 184H96V208H72V232H24V184L91.4 116.6A72 72 0 0 1 160 24z",
            ),
            fills = listOf("M166 76a14 14 0 1 0 28 0a14 14 0 1 0 -28 0z"),
        )
    }

    /** Farger og logo: en malerpalett med tre fargeklatter. */
    val Palette: ImageVector by lazy {
        icon(
            name = "Palette",
            strokes = listOf(
                "M128 28a100 100 0 0 0 0 200c18 0 26 -14 20 -30c-7 -20 6 -38 27 -38H200c18 0 28 -14 28 -34C228 70 184 28 128 28z",
            ),
            fills = listOf("M67 132a13 13 0 1 0 26 0a13 13 0 1 0 -26 0z", "M87 84a13 13 0 1 0 26 0a13 13 0 1 0 -26 0z", "M139 76a13 13 0 1 0 26 0a13 13 0 1 0 -26 0z"),
        )
    }

    /** Arkiv: en boks med lokk, for hvor lenge noe blir liggende. En klokke ville lignet [ChangeLog]. */
    val Archive: ImageVector by lazy {
        icon(
            name = "Archive",
            strokes = listOf(
                "M32 48H224a8 8 0 0 1 8 8V88a8 8 0 0 1 -8 8H32a8 8 0 0 1 -8 -8V56a8 8 0 0 1 8 -8z",
                "M40 96V200a8 8 0 0 0 8 8H208a8 8 0 0 0 8 -8V96",
                "M104 136H152",
            ),
        )
    }

    /** Lagringsplass: en sylinder i tre lag, for hvor mye plass filene tar. */
    val Storage: ImageVector by lazy {
        icon(
            name = "Storage",
            strokes = listOf(
                "M40 72a88 40 0 1 0 176 0a88 40 0 1 0 -176 0z",
                "M40 72V184c0 22 39 40 88 40s88 -18 88 -40V72",
                "M40 128c0 22 39 40 88 40s88 -18 88 -40",
            ),
        )
    }

    /** Alle symbolene i settet, for testen som bygger dem. */
    internal val all: List<ImageVector> get() =
        listOf(
            Chip, RentedOut, LiveStation, AccessControl, Fees, Parking, Envelope, Lock, SignOut, Plus, Trash, Shield,
            Training, QuickTraining, Globe, Runner, Team, Participants, CaretDown, CaretUp, CaretLeft,
            CaretRight, ArrowRight, ArrowUp, ArrowDown, Close, Check, Menu, Search, Edit, Refresh, Undo, Redo, Minus,
            More, Clear, StatusNotStarted, StatusDone, StatusMinus, StatusError, StatusWarning, StatusInfo,
            Overview, SetupWizard, Classes, Courses, Control, TimingStation, Registration, CallUp, Start, Finish,
            ChipCheck, StartTimes, CourseAssignment, DistributeClasses, Publish, RedZone, Speaker, Display, Podium, Stopwatch, Printer,
            Results, OverallResults, CloseRace, Settlement, ChangeLog, Event, RaceData, Preparation, RaceDay,
            AfterRace, Guide, Feedback, Account, Calendar,
            Place1, Place2, Place3, Place1Filled, Place2Filled, Place3Filled, Bib, Hash, Clock, BulletList,
            NumberedList, FootO, SkiO, MtbO, PreO, Club, NoClub, Area, Cancelled, Championship, Sprint,
            MiddleDistance, LongDistance, UltraLongDistance, Play, Pause, Table, Chart, SwapRunner, RemoveRunner,
            Filter,
            Usb, Bluetooth, Devices, ChipReader, Numpad, QrCode, Camera, Torch, TorchOn, File, Document, ImageFile,
            CourseFile, MapFile, Map, Layers, Image, Link, Upload, Share, Copy, OverviewFilled, CalendarFilled, AccountFilled, ResultsFilled,
            ClubFilled, Sun, Moon, ThemeSystem, Help, Flask, DragHandle, ArenaDisplay, Notice, Fullscreen, StatusIncluded,
            Level, Dot, Bus, Tram, Train, Metro, Boat, Forest, FloorPlan, Playground, Generated,
            Licence, Key, Palette, Archive, Storage,
        )

    /** Den fylte utgaven av et symbol, for den valgte fanen i en bunnlinje — symbolet selv når det ikke har en. */
    fun selected(icon: ImageVector): ImageVector = when (icon) {
        Overview -> OverviewFilled
        Calendar -> CalendarFilled
        Account -> AccountFilled
        Results -> ResultsFilled
        Club -> ClubFilled
        else -> icon
    }

    private fun icon(name: String, strokes: List<String>, fills: List<String> = emptyList()): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = GRID,
            viewportHeight = GRID,
        ).apply {
            strokes.forEach { d ->
                addPath(
                    pathData = addPathNodes(d),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = STROKE,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
            fills.forEach { d -> addPath(pathData = addPathNodes(d), fill = SolidColor(Color.Black)) }
        }.build()

    private const val GRID = 256f
    private const val STROKE = 16f
}
