package vn.hitechcloud.mail.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.design.GroupCard
import vn.hitechcloud.mail.design.GroupFootnote
import vn.hitechcloud.mail.design.ListRow
import vn.hitechcloud.mail.design.ListRowChevron
import vn.hitechcloud.mail.design.ListRowValue
import vn.hitechcloud.mail.design.MenuRow
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.PictureTile
import vn.hitechcloud.mail.design.SegmentedControl
import vn.hitechcloud.mail.design.SheetLeading
import vn.hitechcloud.mail.design.ThemeColors
import vn.hitechcloud.mail.design.ThemeTile
import vn.hitechcloud.mail.design.ToggleRow
import vn.hitechcloud.mail.features.inboxzero.InboxZeroPicture
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.Appearance
import vn.hitechcloud.mail.model.setAccountColors
import vn.hitechcloud.mail.model.setAppearance
import vn.hitechcloud.mail.model.InboxType
import vn.hitechcloud.mail.model.setInboxType
import vn.hitechcloud.mail.model.setPreference
import vn.hitechcloud.mail.model.ZeroLook
import vn.hitechcloud.mail.model.setZeroLook
import vn.hitechcloud.mail.model.setThemeColors
import vn.hitechcloud.mail.model.standardPreferences

/**
 * 08 · Settings · Appearance (iOS: AppearanceSettingsView): the theme (the phone's, light or
 * dark, for the whole app) and its colors, what Inbox zero shows (the sun and the moon, or
 * Classic), the layout (the size of mail text, Inbox type, the order of a conversation, the
 * subject's line in a list, account colors, senders' pictures) and how mail is shown: its
 * original formatting, dark emails, remote images, and when a thread counts as read.
 */
@Composable
fun AppearanceSettingsScreen(model: AppModel, state: AppState, open: (SettingsPage) -> Unit, onBack: () -> Unit) {
    val preferences = state.preferences ?: standardPreferences
    SettingsScreen(stringResource(R.string.appearance), SheetLeading.Back, onBack) {
        SettingsHeader(stringResource(R.string.theme_header))
        SegmentedControl(
            options = Appearance.entries.map { it to stringResource(it.label) },
            selection = state.appearance,
            onSelect = { model.setAppearance(it) },
        )
        GroupFootnote(stringResource(R.string.theme_footnote))

        SettingsHeader(stringResource(R.string.colors_header))
        // The sides each tile shows: both while Theme follows the phone.
        val sides = when (state.appearance) {
            Appearance.System -> listOf(false, true)
            Appearance.Light -> listOf(false)
            Appearance.Dark -> listOf(true)
        }
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            for (row in ThemeColors.entries.chunked(3)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (theme in row) {
                        ThemeTile(theme, sides, isSelected = theme == state.themeColors, onClick = { model.setThemeColors(theme) }, modifier = Modifier.weight(1f))
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        GroupFootnote(stringResource(R.string.colors_footnote))

        SettingsHeader(stringResource(R.string.inbox_zero_header))
        Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (look in ZeroLook.entries) {
                PictureTile(stringResource(look.label), isSelected = look == state.zeroLook, onClick = { model.setZeroLook(look) }, modifier = Modifier.weight(1f)) {
                    InboxZeroPicture(look, Modifier.weight(1f).fillMaxHeight())
                }
            }
        }

        SettingsHeader(stringResource(R.string.layout_header))
        GroupCard {
            MenuRow(
                stringResource(R.string.mail_text_size),
                selection = preferences.textSize,
                options = textSizes.map { it to stringResource(it.label) },
                onSelect = { size -> model.setPreference { it.copy(textSize = size) } },
                icon = HiTechCloudMailIcon.Type,
                divider = false,
            )
            MenuRow(
                stringResource(R.string.inbox_type),
                selection = state.inboxType,
                options = InboxType.entries.map { it to stringResource(it.label) },
                onSelect = { model.setInboxType(it) },
                icon = HiTechCloudMailIcon.Star,
            )
            ToggleRow(
                stringResource(R.string.group_conversations), preferences.conversations,
                { on -> model.setPreference { it.copy(conversations = on) } }, icon = HiTechCloudMailIcon.Mail,
            )
            ToggleRow(
                stringResource(R.string.group_mail_by_sender), preferences.groupBySender,
                { on -> model.setPreference { it.copy(groupBySender = on) } }, icon = HiTechCloudMailIcon.Users,
            )
            ToggleRow(
                stringResource(R.string.newest_message_first), preferences.newestFirst,
                { on -> model.setPreference { it.copy(newestFirst = on) } }, icon = HiTechCloudMailIcon.Sort,
            )
            ToggleRow(
                stringResource(R.string.subject_own_line), preferences.subjectOwnLine,
                { on -> model.setPreference { it.copy(subjectOwnLine = on) } }, icon = HiTechCloudMailIcon.List,
            )
            // Only a list of several accounts has rows to tell apart.
            if (state.accounts.size > 1) {
                ToggleRow(stringResource(R.string.account_colors), state.accountColors, { model.setAccountColors(it) }, icon = HiTechCloudMailIcon.Users)
            }
            val sources = state.settings.avatarSources
            ListRow(stringResource(R.string.profile_pictures), icon = HiTechCloudMailIcon.User, onClick = { open(SettingsPage.ProfilePictures) }) {
                if (sources.isNotEmpty()) ListRowValue(stringResource(if (sources.any { it.enabled }) R.string.setting_on else R.string.setting_off))
                ListRowChevron()
            }
        }
        // The size applies to the text of emails only: the rest of the app follows the phone's font size.
        GroupFootnote(stringResource(R.string.text_size_footnote))
        GroupFootnote(stringResource(R.string.group_conversations_footnote))
        GroupFootnote(stringResource(R.string.group_mail_by_sender_footnote))

        SettingsHeader(stringResource(R.string.reading_header))
        GroupCard {
            ToggleRow(
                stringResource(R.string.show_original_formatting), preferences.originalView,
                { on -> model.setPreference { it.copy(originalView = on) } }, icon = HiTechCloudMailIcon.Brush, divider = false,
            )
            ToggleRow(
                stringResource(R.string.darken_emails), preferences.darkEmails,
                { on -> model.setPreference { it.copy(darkEmails = on) } }, icon = HiTechCloudMailIcon.Moon,
            )
            ToggleRow(
                stringResource(R.string.load_remote_images), preferences.loadImages,
                { on -> model.setPreference { it.copy(loadImages = on) } }, icon = HiTechCloudMailIcon.Image,
            )
            ToggleRow(
                stringResource(R.string.show_images_in_reader_mode), preferences.readerImages,
                { on -> model.setPreference { it.copy(readerImages = on) } }, icon = HiTechCloudMailIcon.News,
            )
            ListRow(stringResource(R.string.always_load_images_from), icon = HiTechCloudMailIcon.Users, onClick = { open(SettingsPage.ImagesFrom) }) {
                if (preferences.imagesFrom.isNotEmpty()) ListRowValue("%,d".format(preferences.imagesFrom.size))
                ListRowChevron()
            }
            MenuRow(
                stringResource(R.string.show_attachments),
                selection = preferences.attachmentsAbove,
                options = listOf(false to stringResource(R.string.attachments_below), true to stringResource(R.string.attachments_above)),
                onSelect = { above -> model.setPreference { it.copy(attachmentsAbove = above) } },
                icon = HiTechCloudMailIcon.Clip,
            )
            MenuRow(
                stringResource(R.string.mark_as_read_setting),
                selection = preferences.markRead,
                options = markReadChoices.map { it to stringResource(it.label) },
                onSelect = { choice -> model.setPreference { it.copy(markRead = choice) } },
                icon = HiTechCloudMailIcon.Eye,
            )
        }
        GroupFootnote(stringResource(R.string.reading_footnote))
    }
}
