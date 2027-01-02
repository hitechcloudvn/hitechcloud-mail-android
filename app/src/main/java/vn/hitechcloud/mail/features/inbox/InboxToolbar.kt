package vn.hitechcloud.mail.features.inbox

import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.model.waitingCount
import vn.hitechcloud.mail.design.AccountAvatar
import vn.hitechcloud.mail.design.FloatingChrome
import vn.hitechcloud.mail.design.GlassIconButton
import vn.hitechcloud.mail.design.Icon
import vn.hitechcloud.mail.design.NavTitle
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.InboxFilter
import vn.hitechcloud.mail.model.MailDate

/**
 * The Inbox's top bar (02 · Inbox), as iOS's InboxToolbar: the account on the left (its
 * menu picks All inboxes or an account), "Inbox" over today's date in the middle (OFFLINE,
 * in amber, while offline), Search and More (All or Unread, Select, Mark all as read) on the
 * right. [onSelect] starts selecting in the list, where it can.
 */
@Composable
fun InboxToolbar(
    state: AppState,
    onShowInbox: (accountId: String?) -> Unit,
    onSearch: () -> Unit,
    onFilter: (InboxFilter) -> Unit,
    onAddAccount: (() -> Unit)?,
    onSettings: (() -> Unit)?,
    modifier: Modifier = Modifier,
    titleLeads: Boolean = false,
    onMarkAllRead: (() -> Unit)? = null,
    onSelect: (() -> Unit)? = null,
) {
    val colors = HiTechCloudMailTheme.colors
    ChromeRow(
        modifier = modifier,
        titleLeads = titleLeads,
        leading = { AccountMenu(state, onShowInbox, onAddAccount, onSettings) },
        title = {
            val connection = connectionOverline(state)
            if (connection != null) {
                NavTitle(stringResource(R.string.inbox), subtitle = connection, subtitleColor = colors.accentAmber)
            } else {
                NavTitle(stringResource(R.string.inbox), subtitle = MailDate.today())
            }
        },
        trailing = {
            GlassIconButton(HiTechCloudMailIcon.Search, stringResource(R.string.search), onSearch)
            MoreMenu(state.inboxFilter, onFilter, onMarkAllRead, onSelect)
        },
    )
}

/**
 * Under the Inbox's title while offline, or with messages waiting for the connection:
 * "OFFLINE · 2 WAITING" (in amber); null otherwise, when the date shows.
 */
@Composable
fun connectionOverline(state: AppState): String? {
    val waiting = state.waitingCount
    return when {
        !state.showsOffline && waiting == 0 -> null
        !state.showsOffline -> pluralStringResource(R.plurals.waiting_overline, waiting, waiting)
        waiting > 0 -> pluralStringResource(R.plurals.offline_waiting_overline, waiting, waiting)
        else -> stringResource(R.string.offline_overline)
    }
}

/**
 * A screen's row of glass at the top, at the Inbox's places: [leading] on the left, the
 * [title] centred between the sides, [trailing] on the right (two 44 dp items at most).
 * [titleLeads]: the title after [leading] instead, for a column narrower than a phone (a
 * foldable's list beside the thread; iOS: `inboxHeaderTitleLeads`).
 */
@Composable
fun ChromeRow(
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit = {},
    title: @Composable () -> Unit = {},
    trailing: @Composable () -> Unit = {},
    titleLeads: Boolean = false,
) {
    if (titleLeads) {
        Row(
            modifier.fillMaxWidth().height(FloatingChrome.itemSize).padding(horizontal = FloatingChrome.margin),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FloatingChrome.itemGap),
        ) {
            leading()
            Box(Modifier.weight(1f)) { title() }
            trailing()
        }
        return
    }
    Box(
        modifier.fillMaxWidth().height(FloatingChrome.itemSize).padding(horizontal = FloatingChrome.margin),
        contentAlignment = Alignment.Center,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(FloatingChrome.itemGap)) {
            leading()
            Spacer(Modifier.weight(1f))
            trailing()
        }
        Box(Modifier.padding(horizontal = FloatingChrome.itemSize * 2 + FloatingChrome.itemGap + FloatingChrome.titleGap)) {
            title()
        }
    }
}

/** The account's picture: its menu has All inboxes (with more than one account) and the accounts. */
@Composable
fun AccountMenu(
    state: AppState,
    onShowInbox: (String?) -> Unit,
    onAddAccount: (() -> Unit)?,
    onSettings: (() -> Unit)?,
    glyph: Dp = FloatingChrome.itemSize,
) {
    var open by remember { mutableStateOf(false) }
    val label = stringResource(R.string.accounts)
    Box {
        Box(
            Modifier.size(FloatingChrome.itemSize).clip(CircleShape).clickable(role = Role.Button) { open = true }.semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) { AccountGlyph(state, size = glyph) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            // The Space shown's accounts (every account without Spaces).
            if (state.spaceAccounts.size > 1) {
                CheckedItem(stringResource(R.string.all_inboxes), checked = state.isInboxMerged) {
                    open = false
                    onShowInbox(null)
                }
            }
            for (account in state.spaceAccounts) {
                CheckedItem(account.email, checked = !state.isInboxMerged && account.id == state.accountId) {
                    open = false
                    onShowInbox(account.id)
                }
            }
            AccountActions(onAddAccount, onSettings) { open = false }
        }
    }
}

/** Add account and Settings, under a line, where the app has them. */
@Composable
fun AccountActions(onAddAccount: (() -> Unit)?, onSettings: (() -> Unit)?, divider: Boolean = true, close: () -> Unit) {
    if (onAddAccount == null && onSettings == null) return
    if (divider) HorizontalDivider(color = HiTechCloudMailTheme.colors.borderSubtle)
    onAddAccount?.let { add -> MenuText(stringResource(R.string.add_account)) { close(); add() } }
    onSettings?.let { settings -> MenuText(stringResource(R.string.settings)) { close(); settings() } }
}

/**
 * The account's picture, as large as the glass beside it; the initials keep the size they
 * have at 36 (Figma: 13.5).
 */
@Composable
fun AccountGlyph(state: AppState, modifier: Modifier = Modifier, size: Dp = FloatingChrome.itemSize) {
    AccountAvatar(state.account, modifier.size(size).clip(CircleShape), size = size, initialsSize = 13.5f)
}

/** More: All or Unread, as the list's filter, then Select and Mark all as read. */
@Composable
internal fun MoreMenu(filter: InboxFilter, onFilter: (InboxFilter) -> Unit, onMarkAllRead: (() -> Unit)?, onSelect: (() -> Unit)?, isFlat: Boolean = false) {
    var open by remember { mutableStateOf(false) }
    Box {
        MoreButton(isFlat) { open = true }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            Text(
                stringResource(R.string.show),
                style = HiTechCloudMailTextStyle.Footnote.style,
                color = HiTechCloudMailTheme.colors.textTertiary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
            for (choice in InboxFilter.entries) {
                CheckedItem(stringResource(choice.label()), checked = choice == filter) {
                    open = false
                    onFilter(choice)
                }
            }
            if (onSelect != null || onMarkAllRead != null) HorizontalDivider(color = HiTechCloudMailTheme.colors.borderSubtle)
            if (onSelect != null) {
                MenuText(stringResource(R.string.select)) {
                    open = false
                    onSelect()
                }
            }
            if (onMarkAllRead != null) {
                MenuText(stringResource(R.string.mark_all_as_read)) {
                    open = false
                    onMarkAllRead()
                }
            }
        }
    }
}

private fun InboxFilter.label(): Int = when (this) {
    InboxFilter.All -> R.string.filter_all
    InboxFilter.Unread -> R.string.filter_unread
}

/** A menu's choice, checked when it is the one on (a state for TalkBack too). */
@Composable
fun CheckedItem(text: String, checked: Boolean, icon: HiTechCloudMailIcon? = null, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text, style = HiTechCloudMailTextStyle.Body.style) },
        onClick = onClick,
        leadingIcon = icon?.let { { Icon(it, size = 20.dp, tint = HiTechCloudMailTheme.colors.textPrimary) } },
        trailingIcon = if (checked) {
            { Icon(HiTechCloudMailIcon.Check, size = 18.dp, tint = HiTechCloudMailTheme.colors.accent) }
        } else {
            null
        },
        modifier = Modifier.semantics { selected = checked },
    )
}

@Composable
private fun MenuText(text: String, onClick: () -> Unit) {
    DropdownMenuItem(text = { Text(text, style = HiTechCloudMailTextStyle.Body.style) }, onClick = onClick)
}
