package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.form.FormAddRow
import no.stunor.origo.ui.components.form.FormDestructiveRow
import no.stunor.origo.ui.components.form.FormDisclosureRow
import no.stunor.origo.ui.components.form.FormRow
import no.stunor.origo.ui.components.form.FormSection
import no.stunor.origo.ui.components.image.AvatarStack
import no.stunor.origo.ui.components.image.FlagLogoLabel
import no.stunor.origo.ui.components.image.ImageAvatar
import no.stunor.origo.ui.components.image.StackedAvatar
import no.stunor.origo.ui.icons.OrigoIcons
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.admin_cancel
import origo.design.generated.resources.profile_about_section
import origo.design.generated.resources.profile_account_section
import origo.design.generated.resources.profile_add_person
import origo.design.generated.resources.profile_admin_section
import origo.design.generated.resources.profile_delete
import origo.design.generated.resources.profile_delete_account
import origo.design.generated.resources.profile_delete_confirm
import origo.design.generated.resources.profile_log_out
import origo.design.generated.resources.profile_people_section
import origo.design.generated.resources.profile_settings_section

const val PROFILE_PHOTOS_TAG = "profile-photos"
const val PROFILE_ADD_PERSON_TAG = "profile-add-person"
const val PROFILE_LOG_OUT_TAG = "profile-log-out"
const val PROFILE_DELETE_TAG = "profile-delete-account"
const val PROFILE_DELETE_CONFIRM_TAG = "profile-delete-confirm"

/**
 * En person i [ProfileOverview]. [label] er linja under navnet, for eksempel der personen er registrert, med logoen
 * [labelLogoUrl] eller flagget til [labelCountry]. [badge] er et merke ved navnet. [modifier] er radens.
 */
class ProfilePerson(
    val name: String,
    val photoUrl: String? = null,
    val label: String? = null,
    val labelLogoUrl: String? = null,
    val labelCountry: String = "",
    val badge: String? = null,
    val modifier: Modifier = Modifier,
    val onClick: () -> Unit,
)

/** En rad i [ProfileOverview] som åpner noe. [value] er det som er valgt der. */
class ProfileLink(
    val label: String,
    val icon: ImageVector,
    val value: String? = null,
    val modifier: Modifier = Modifier,
    val onClick: () -> Unit,
)

/**
 * Forsiden på profilen, lik i alle appene: bildene, personene, innstillingene, kontoen, det for administratorer, og
 * sletting av kontoen alene nederst, så ingen treffer den når de skal logge ut. Den kjenner ingen konto, bare det som
 * skal vises. Rammen rundt (rulling, bredde og bakgrunn) er appens; på web er det [no.stunor.origo.ui.web.WebShell].
 *
 * [persons] er null til de er hentet, og kompasset vises så lenge [loading]. [personsFooter] er teksten under dem.
 * [settings], [account] og [administration] er radene i hver sin gruppe; en tom gruppe vises ikke. «Logg ut» står
 * alltid sist under kontoen, og [onDelete] kalles først når brukeren har bekreftet. [about] er appens egne rader.
 */
@Composable
fun ProfileOverview(
    persons: List<ProfilePerson>?,
    onAddPerson: () -> Unit,
    settings: List<ProfileLink>,
    account: List<ProfileLink>,
    onLogOut: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    photos: List<StackedAvatar> = emptyList(),
    loading: Boolean = persons == null,
    personsFooter: String? = null,
    addPersonModifier: Modifier = Modifier,
    administration: List<ProfileLink> = emptyList(),
    about: (@Composable () -> Unit)? = null,
) {
    Column(modifier.fillMaxWidth()) {
        ProfilePhotos(photos)
        when {
            persons != null -> FormSection(header = stringResource(Res.string.profile_people_section), footer = personsFooter) {
                persons.forEach { PersonRow(it) }
                FormAddRow(
                    text = stringResource(Res.string.profile_add_person),
                    leadingSize = 36.dp,
                    modifier = addPersonModifier.testTag(PROFILE_ADD_PERSON_TAG),
                    onClick = onAddPerson,
                )
            }
            loading -> Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) { CompassSpinner(size = 48.dp) }
        }
        LinkSection(stringResource(Res.string.profile_settings_section), settings)
        FormSection(header = stringResource(Res.string.profile_account_section)) {
            account.forEach { LinkRow(it, divider = true) }
            FormRow(
                onClick = onLogOut,
                divider = false,
                leading = { RowIcon(OrigoIcons.SignOut) },
                modifier = Modifier.testTag(PROFILE_LOG_OUT_TAG),
            ) {
                Text(
                    text = stringResource(Res.string.profile_log_out),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        LinkSection(stringResource(Res.string.profile_admin_section), administration)
        about?.let { rows -> FormSection(header = stringResource(Res.string.profile_about_section)) { rows() } }
        DeleteSection(onDelete)
    }
}

/** Bildene øverst på profilen: ett, eller flere stablet. Ingenting når [photos] er tom. */
@Composable
fun ProfilePhotos(photos: List<StackedAvatar>, modifier: Modifier = Modifier) {
    if (photos.isEmpty()) return
    AvatarStack(
        avatars = photos,
        size = 80.dp,
        modifier = modifier.fillMaxWidth().wrapContentWidth().padding(top = 16.dp).testTag(PROFILE_PHOTOS_TAG),
    )
}

@Composable
private fun PersonRow(person: ProfilePerson) {
    FormRow(
        onClick = person.onClick,
        showChevron = true,
        leading = { ImageAvatar(person.photoUrl, person.name) },
        modifier = person.modifier,
    ) {
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = person.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f, fill = false),
                )
                person.badge?.let { LabelBadge(it, muted = true) }
            }
            person.label?.let { FlagLogoLabel(it, person.labelLogoUrl, person.labelCountry) }
        }
    }
}

@Composable
private fun LinkSection(header: String, links: List<ProfileLink>) {
    if (links.isEmpty()) return
    FormSection(header = header) {
        links.forEachIndexed { index, link -> LinkRow(link, divider = index < links.lastIndex) }
    }
}

@Composable
private fun LinkRow(link: ProfileLink, divider: Boolean) {
    FormDisclosureRow(
        label = link.label,
        value = link.value,
        leading = { RowIcon(link.icon) },
        divider = divider,
        modifier = link.modifier,
        onClick = link.onClick,
    )
}

@Composable
private fun DeleteSection(onDelete: () -> Unit) {
    var confirming by remember { mutableStateOf(false) }
    FormSection {
        FormDestructiveRow(
            text = stringResource(Res.string.profile_delete_account),
            onClick = { confirming = true },
            leading = {
                Icon(OrigoIcons.Trash, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
            },
            modifier = Modifier.testTag(PROFILE_DELETE_TAG),
        )
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(Res.string.profile_delete_account)) },
            text = { Text(stringResource(Res.string.profile_delete_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = { confirming = false; onDelete() },
                    modifier = Modifier.testTag(PROFILE_DELETE_CONFIRM_TAG),
                ) { Text(stringResource(Res.string.profile_delete)) }
            },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text(stringResource(Res.string.admin_cancel)) } },
        )
    }
}

@Composable
private fun RowIcon(icon: ImageVector) {
    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
}
