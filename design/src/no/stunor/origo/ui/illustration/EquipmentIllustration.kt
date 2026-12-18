package no.stunor.origo.ui.illustration

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import no.stunor.origo.ui.theme.LocalOriGoDarkTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.equipment_android
import origo.design.generated.resources.equipment_android_dark
import origo.design.generated.resources.equipment_escan_ble
import origo.design.generated.resources.equipment_escan_ble_dark
import origo.design.generated.resources.equipment_escan_koder
import origo.design.generated.resources.equipment_escan_koder_dark
import origo.design.generated.resources.equipment_escan_pa
import origo.design.generated.resources.equipment_escan_pa_dark
import origo.design.generated.resources.equipment_escan_skriver
import origo.design.generated.resources.equipment_escan_skriver_dark
import origo.design.generated.resources.equipment_ets_klokke
import origo.design.generated.resources.equipment_ets_klokke_dark
import origo.design.generated.resources.equipment_ets_kode
import origo.design.generated.resources.equipment_ets_kode_dark
import origo.design.generated.resources.equipment_ets_mini
import origo.design.generated.resources.equipment_ets_mini_dark
import origo.design.generated.resources.equipment_ets_modem
import origo.design.generated.resources.equipment_ets_modem_dark
import origo.design.generated.resources.equipment_pc
import origo.design.generated.resources.equipment_pc_dark
import origo.design.generated.resources.equipment_skriver_bluetooth
import origo.design.generated.resources.equipment_skriver_bluetooth_dark
import origo.design.generated.resources.equipment_skriver_epson
import origo.design.generated.resources.equipment_skriver_epson_dark
import origo.design.generated.resources.equipment_skriver_usb
import origo.design.generated.resources.equipment_skriver_usb_dark

/**
 * Tegningene av utstyret, laget av `scripts/equipment-illustrations.py`. Hjelpesidene til OriGo viser de
 * samme tegningene med forklarende tekst (`brand/illustrasjoner/utstyr/`); her er de uten tekst, så teksten
 * ved siden av kan oversettes.
 */
enum class EquipmentScene {
    /** eScan2 med «Clear/ON»-tasten markert, og batteriet. */
    EscanPower,

    /** To eScan2 med hver sin kode, A (250) og B (251). */
    EscanCodes,

    /** eScan2 som skriver ut på skriveren over Bluetooth. */
    EscanPrinter,

    /** eScan2 over Bluetooth til en telefon, uten kabel. */
    EscanBle,

    /** eScan2 og skriveren koblet til en bærbar PC med hver sin USB-kabel. */
    Computer,

    /** eScan2 koblet i ladeporten på et nettbrett med USB-C-kabel, og skriveren over Bluetooth. */
    Android,

    /** Skriveren koblet til en bærbar PC med USB-kabel. */
    PrinterUsb,

    /** Skriveren koblet til et nettbrett over Bluetooth. */
    PrinterBluetooth,

    /** ETS mini forfra, med «On/Off» og lampene. */
    EtsMini,

    /** ETS mini med «Ny klokke=» i skjermen og «Enter» markert. */
    EtsClock,

    /** ETS mini med kodemenyen i skjermen og tasten ved «Mellom» markert. */
    EtsCode,

    /** ETS mini i drift, med «4G» og klokka i skjermen. */
    EtsModem,

    /** Epson TM-P20II koblet til en iPhone over Bluetooth, slik iPhone og iPad skriver ut. */
    PrinterEpson,
}

/** Tegningen av [scene] for lys eller mørk bunn. */
fun equipmentIllustrationResource(scene: EquipmentScene, dark: Boolean): DrawableResource = when (scene) {
    EquipmentScene.EscanPower -> if (dark) Res.drawable.equipment_escan_pa_dark else Res.drawable.equipment_escan_pa
    EquipmentScene.EscanCodes -> if (dark) Res.drawable.equipment_escan_koder_dark else Res.drawable.equipment_escan_koder
    EquipmentScene.EscanPrinter -> if (dark) Res.drawable.equipment_escan_skriver_dark else Res.drawable.equipment_escan_skriver
    EquipmentScene.EscanBle -> if (dark) Res.drawable.equipment_escan_ble_dark else Res.drawable.equipment_escan_ble
    EquipmentScene.Computer -> if (dark) Res.drawable.equipment_pc_dark else Res.drawable.equipment_pc
    EquipmentScene.Android -> if (dark) Res.drawable.equipment_android_dark else Res.drawable.equipment_android
    EquipmentScene.PrinterUsb -> if (dark) Res.drawable.equipment_skriver_usb_dark else Res.drawable.equipment_skriver_usb
    EquipmentScene.PrinterBluetooth ->
        if (dark) Res.drawable.equipment_skriver_bluetooth_dark else Res.drawable.equipment_skriver_bluetooth
    EquipmentScene.EtsMini -> if (dark) Res.drawable.equipment_ets_mini_dark else Res.drawable.equipment_ets_mini
    EquipmentScene.EtsClock -> if (dark) Res.drawable.equipment_ets_klokke_dark else Res.drawable.equipment_ets_klokke
    EquipmentScene.EtsCode -> if (dark) Res.drawable.equipment_ets_kode_dark else Res.drawable.equipment_ets_kode
    EquipmentScene.EtsModem -> if (dark) Res.drawable.equipment_ets_modem_dark else Res.drawable.equipment_ets_modem
    EquipmentScene.PrinterEpson ->
        if (dark) Res.drawable.equipment_skriver_epson_dark else Res.drawable.equipment_skriver_epson
}

/**
 * En tegning av utstyret i appens farger, for lyst eller mørkt tema etter temaet appen viser. Tegningen har
 * ingen tekst, så den står ved siden av en tekst som sier hva den viser; [contentDescription] er da null.
 */
@Composable
fun EquipmentIllustration(
    scene: EquipmentScene,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
) {
    Image(
        painter = painterResource(equipmentIllustrationResource(scene, LocalOriGoDarkTheme.current)),
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
    )
}
