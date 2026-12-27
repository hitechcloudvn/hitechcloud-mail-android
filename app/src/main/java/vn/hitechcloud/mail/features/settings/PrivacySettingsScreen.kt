package vn.hitechcloud.mail.features.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.design.FactRow
import vn.hitechcloud.mail.design.GroupCard
import vn.hitechcloud.mail.design.GroupFootnote
import vn.hitechcloud.mail.design.Icon
import vn.hitechcloud.mail.design.ListRow
import vn.hitechcloud.mail.design.ListRowChevron
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailSwitch
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.NoticeRow
import vn.hitechcloud.mail.design.SheetLeading
import vn.hitechcloud.mail.design.ToggleRow
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.ContactsState
import vn.hitechcloud.mail.model.clearKeptMail
import vn.hitechcloud.mail.model.contactsAreOn
import vn.hitechcloud.mail.model.retrySystemContacts
import vn.hitechcloud.mail.model.setSystemContactsOn
import vn.hitechcloud.mail.model.setUsageCounts
import vn.hitechcloud.mail.model.showContactsSettings

/**
 * 08 · Settings · Privacy & Security (iOS: PrivacySettingsView), as on the Mac: Gatekeeper, the mail kept on
 * this phone and clearing it (a dialog asks first, and says what goes with it), Contacts with
 * its switch and, under it, what keeps it from working with the way to fix it, Anonymous usage
 * counts, then what HiTechCloud Mail keeps and how.
 */
@Composable
fun PrivacySettingsScreen(model: AppModel, state: AppState, open: (SettingsPage) -> Unit, onBack: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    val context = LocalContext.current
    var confirmsClear by rememberSaveable { mutableStateOf(false) }
    // Access may have changed in the system's settings while the app was away.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(Unit) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { model.showContactsSettings() }
    }
    val contactsOn = state.contactsAreOn

    SettingsScreen(stringResource(R.string.privacy_and_security), SheetLeading.Back, onBack) {
        GroupCard {
            ListRow(stringResource(R.string.gatekeeper), icon = HiTechCloudMailIcon.Shield, divider = false, onClick = { open(SettingsPage.Gatekeeper) }) { ListRowChevron() }
        }
        SettingsHeader(stringResource(R.string.mail_on_this_phone_header))
        GroupCard {
            ListRow(
                stringResource(R.string.clear_kept_mail),
                icon = HiTechCloudMailIcon.Trash,
                titleColor = colors.accentRose,
                iconColor = colors.accentRose,
                divider = false,
                enabled = !state.settings.isClearingKeptMail,
                onClick = { confirmsClear = true },
            )
        }
        GroupFootnote(stringResource(if (contactsOn) R.string.clear_footnote_contacts else R.string.clear_footnote))

        SettingsHeader(stringResource(R.string.contacts_header))
        GroupCard { ContactsRow(state.contacts) { model.setSystemContactsOn(it) } }
        state.contacts.problem?.let { problem ->
            GroupCard {
                when (problem) {
                    ContactsState.Problem.NotAllowed -> {
                        NoticeRow(HiTechCloudMailIcon.Alert, colors.accentRose, stringResource(R.string.contacts_not_allowed))
                        ListRow(stringResource(R.string.open_settings), icon = HiTechCloudMailIcon.Settings, titleColor = colors.accent, onClick = {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        })
                    }
                    ContactsState.Problem.ReadFailed -> {
                        NoticeRow(HiTechCloudMailIcon.Alert, colors.accentRose, stringResource(R.string.contacts_read_failed))
                        ListRow(
                            stringResource(R.string.try_again_title),
                            icon = HiTechCloudMailIcon.Reload,
                            titleColor = colors.accent,
                            enabled = !state.contacts.isSyncing,
                            onClick = { model.retrySystemContacts() },
                        )
                    }
                    ContactsState.Problem.Unavailable -> NoticeRow(HiTechCloudMailIcon.Alert, colors.accentRose, stringResource(R.string.contacts_unavailable))
                }
            }
        }

        SettingsHeader(stringResource(R.string.usage_header))
        GroupCard {
            ToggleRow(stringResource(R.string.usage_counts), state.settings.usageCounts, { model.setUsageCounts(it) }, icon = HiTechCloudMailIcon.Activity, divider = false)
        }
        GroupFootnote(stringResource(R.string.usage_counts_footnote))

        Spacer(Modifier.height(8.dp))
        GroupCard {
            FactRow(HiTechCloudMailIcon.Lock, stringResource(R.string.fact_encrypted), stringResource(R.string.fact_encrypted_detail), divider = false)
            FactRow(HiTechCloudMailIcon.Key, stringResource(R.string.fact_sign_ins), stringResource(R.string.fact_sign_ins_detail))
            FactRow(HiTechCloudMailIcon.Mail, stringResource(R.string.fact_only_needs), stringResource(R.string.fact_only_needs_detail))
            FactRow(HiTechCloudMailIcon.Eye, stringResource(R.string.fact_shown_safely), stringResource(R.string.fact_shown_safely_detail))
        }
    }

    if (confirmsClear) {
        AlertDialog(
            onDismissRequest = { confirmsClear = false },
            confirmButton = {
                TextButton({
                    confirmsClear = false
                    model.clearKeptMail()
                }) { Text(stringResource(R.string.clear), style = HiTechCloudMailTextStyle.BodyMedium.style, color = colors.accentRose) }
            },
            dismissButton = {
                TextButton({ confirmsClear = false }) {
                    Text(stringResource(R.string.cancel), style = HiTechCloudMailTextStyle.BodyMedium.style, color = colors.accent)
                }
            },
            title = { Text(stringResource(R.string.clear_kept_mail_title), style = HiTechCloudMailTextStyle.Headline.style, color = colors.textPrimary) },
            text = {
                Text(
                    stringResource(if (contactsOn) R.string.clear_message_contacts else R.string.clear_message),
                    style = HiTechCloudMailTextStyle.Subhead.style,
                    color = colors.textSecondary,
                )
            },
            containerColor = colors.surfaceRaised,
        )
    }
}

/**
 * The kit's Source Row for Contacts: what it does, or how many cards it reads, and its switch,
 * as on the Mac: it can always be turned off, and on only while Android has not refused (the
 * message under it says how to allow it). Only "not available" is greyed out.
 */
@Composable
private fun ContactsRow(contacts: ContactsState, onChange: (Boolean) -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    val enabled = !contacts.isAsking && contacts.problem != ContactsState.Problem.Unavailable
    val status = when {
        !contacts.isReading || contacts.problem != null -> stringResource(R.string.contacts_detail)
        contacts.kept == null -> stringResource(R.string.contacts_reading)
        contacts.kept == 0 -> stringResource(R.string.contacts_none)
        else -> pluralStringResource(R.plurals.contacts_kept, contacts.kept, contacts.kept)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = contacts.isOn, enabled = enabled, role = Role.Switch) { onChange(it) }
            .padding(horizontal = 16.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(HiTechCloudMailIcon.Users, tint = colors.accent)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(R.string.contacts), style = HiTechCloudMailTextStyle.Body.style, color = colors.textPrimary)
            Text(status, style = HiTechCloudMailTextStyle.Footnote.style, color = colors.textTertiary)
        }
        HiTechCloudMailSwitch(contacts.isOn, onCheckedChange = null, enabled = enabled, modifier = Modifier.alpha(if (enabled) 1f else 0.5f))
    }
}
