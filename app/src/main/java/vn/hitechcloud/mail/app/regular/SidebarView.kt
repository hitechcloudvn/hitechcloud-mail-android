package vn.hitechcloud.mail.app.regular

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.Account
import vn.hitechcloud.mail.core.Mailbox
import vn.hitechcloud.mail.core.MailboxSection
import vn.hitechcloud.mail.design.AccountAvatar
import vn.hitechcloud.mail.design.GlassIconButton
import vn.hitechcloud.mail.design.Icon
import vn.hitechcloud.mail.design.LocalAccountTint
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.SectionHeader
import vn.hitechcloud.mail.design.SidebarRow
import vn.hitechcloud.mail.design.SidebarSearchField
import vn.hitechcloud.mail.design.labelTint
import vn.hitechcloud.mail.design.tint
import vn.hitechcloud.mail.features.mailboxes.LabelMenu
import vn.hitechcloud.mail.features.mailboxes.icon
import vn.hitechcloud.mail.features.mailboxes.spaceSwipes
import vn.hitechcloud.mail.features.mailboxes.title
import vn.hitechcloud.mail.features.spaces.SpaceSwitcherHost
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.InboxSplit
import vn.hitechcloud.mail.model.LabelEdit
import vn.hitechcloud.mail.model.LabelTree
import vn.hitechcloud.mail.model.ListChoice
import vn.hitechcloud.mail.model.ListingKey
import vn.hitechcloud.mail.model.allInboxesUnread
import vn.hitechcloud.mail.model.count
import vn.hitechcloud.mail.model.displayName
import vn.hitechcloud.mail.model.everyAccountMailboxes
import vn.hitechcloud.mail.model.everyCount
import vn.hitechcloud.mail.model.hasLabels
import vn.hitechcloud.mail.model.id
import vn.hitechcloud.mail.model.inboxMailbox
import vn.hitechcloud.mail.model.labels
import vn.hitechcloud.mail.model.mailboxes
import vn.hitechcloud.mail.model.scheduled
import vn.hitechcloud.mail.model.scheduledPlace
import vn.hitechcloud.mail.model.selectAccount
import vn.hitechcloud.mail.model.selectSplit
import vn.hitechcloud.mail.model.setShowsEveryAccount
import vn.hitechcloud.mail.model.sharedMailboxes
import vn.hitechcloud.mail.model.showEveryAccountsMailboxes
import vn.hitechcloud.mail.model.showMailboxes
import vn.hitechcloud.mail.model.shownSpace
import vn.hitechcloud.mail.model.shownSplit
import vn.hitechcloud.mail.model.splits
import vn.hitechcloud.mail.model.switchSpaceBy

/**
 * The kit's iPad/Sidebar (iOS: SidebarView): Mailboxes with the button that hides it
 * ([onHide]), Search, the accounts (All inboxes first), Templates, the account's Split Inbox and
 * mailboxes (or, with All inboxes, every account's), its labels, and Settings at the foot
 * ([onSettings]). In the phone's drawer there is no [onHide] nor [onSearch] (its swipe closes
 * it, and the bar over the list searches), and [onEditAccounts] puts the accounts in order. Picking one shows it in the list ([onList]); a label held has its menu ([onEditLabel]).
 */
@Composable
fun SidebarView(
    model: AppModel,
    state: AppState,
    list: ListChoice,
    onList: (ListChoice) -> Unit,
    onHide: (() -> Unit)?,
    onSearch: (() -> Unit)?,
    onSettings: (() -> Unit)?,
    onEditLabel: (LabelEdit) -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.mailboxes),
    onEditAccounts: (() -> Unit)? = null,
) {
    val colors = HiTechCloudMailTheme.colors
    LaunchedEffect(state.accountId) { state.accountId?.let { model.showMailboxes(it) } }
    val switchSpaceBy: (Int) -> Unit = remember(model) { { step -> model.switchSpaceBy(step) } }
    LaunchedEffect(state.showsEveryAccount) { if (state.showsEveryAccount) model.showEveryAccountsMailboxes() }

    Column(modifier.fillMaxHeight().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                title,
                style = HiTechCloudMailTextStyle.Title.style,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            if (onHide != null) GlassIconButton(HiTechCloudMailIcon.Sidebar, stringResource(R.string.hide_sidebar), onHide)
        }
        if (onSearch != null) SidebarSearchField(onSearch)
        // The list runs down to Settings' line, and scrolls its last row clear of it.
        // What is selected takes the shown account's colour, as on the Mac.
        CompositionLocalProvider(LocalAccountTint provides if (state.showsEveryAccount) null else state.account?.tint) {
            LazyColumn(Modifier.weight(1f).spaceSwipes(switchSpaceBy.takeIf { onHide != null && state.spaces.size > 1 }), contentPadding = PaddingValues(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                accounts(model, state, list, onList, onEditAccounts)
                templates(state, list, onList)
                if (state.showsEveryAccount) {
                    everyAccount(state, list, onList)
                } else {
                    state.account?.let { sections(model, state, it, list, onList, onEditLabel) }
                }
            }
        }
        // The Space switcher at the sidebar's foot, as on the Mac.
        SpaceSwitcherHost(model, state, Modifier.fillMaxWidth())
        if (onSettings != null) {
            Column {
                Box(Modifier.fillMaxWidth().height(1.dp).background(colors.borderSubtle))
                SidebarRow(HiTechCloudMailIcon.Settings, stringResource(R.string.settings), onSettings, Modifier.padding(top = 8.dp))
            }
        }
    }
}

/** A section's overline, in the sidebar's places. */
private fun LazyListScope.header(key: String, onEdit: (() -> Unit)? = null, title: @Composable () -> String) {
    item(key = "header-$key") {
        Row(Modifier.padding(top = 14.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            SectionHeader(title(), Modifier.weight(1f).padding(start = 8.dp), color = HiTechCloudMailTheme.colors.textTertiary)
            if (onEdit != null) {
                val hint = stringResource(R.string.edit_accounts_hint)
                Text(
                    stringResource(R.string.edit),
                    style = HiTechCloudMailTextStyle.SubheadMedium.style,
                    color = HiTechCloudMailTheme.colors.accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button, onClickLabel = hint, onClick = onEdit)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

/**
 * ACCOUNTS: All inboxes (with more than one), then each account by its address: the Space
 * shown's (ACCOUNTS · WORK).
 */
private fun LazyListScope.accounts(model: AppModel, state: AppState, list: ListChoice, onList: (ListChoice) -> Unit, onEdit: (() -> Unit)?) {
    val space = state.shownSpace
    header("accounts", onEdit.takeIf { state.spaceAccounts.size > 1 }) { if (space != null) stringResource(R.string.accounts_of, space.name.uppercase()) else stringResource(R.string.accounts_header) }
    if (space != null && state.spaceAccounts.isEmpty()) {
        item(key = "empty-space") {
            Text(
                stringResource(R.string.spaces_empty_sidebar),
                style = HiTechCloudMailTextStyle.Subhead.style,
                color = HiTechCloudMailTheme.colors.textTertiary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }
    }
    if (state.spaceAccounts.size > 1) {
        item(key = "all-inboxes") {
            CompositionLocalProvider(LocalAccountTint provides null) {
                SidebarRow(
                    HiTechCloudMailIcon.Mail,
                    stringResource(R.string.all_inboxes),
                    onClick = {
                        model.setShowsEveryAccount(true)
                        onList(ListChoice.Listing(ListingKey.allInboxes))
                    },
                    count = state.allInboxesUnread,
                    isSelected = list == ListChoice.Listing(ListingKey.allInboxes),
                )
            }
        }
    }
    items(state.spaceAccounts, key = { "account-${it.id}" }) { account ->
        // The account shown is picked too, unless every account's are (All inboxes). Its
        // nickname or full address, cut short with "…" when the sidebar is too narrow for it,
        // and its colour for the selection, as the Mac's sidebar.
        CompositionLocalProvider(LocalAccountTint provides account.tint) {
            SidebarRow(
                title = account.nickname.ifEmpty { account.email },
                onClick = {
                    model.setShowsEveryAccount(false)
                    onList(ListChoice.Inbox)
                    model.selectAccount(account.id)
                    model.selectSplit(null)
                },
                count = state.inboxUnread(account.id),
                isSelected = !state.showsEveryAccount && account.id == state.accountId,
            ) { AccountAvatar(account, size = 24.dp, initialsSize = 9f) }
        }
    }
}

/** Templates, a little under the accounts: every account uses them. */
private fun LazyListScope.templates(state: AppState, list: ListChoice, onList: (ListChoice) -> Unit) {
    item(key = "templates") {
        CompositionLocalProvider(LocalAccountTint provides null) {
            SidebarRow(
                HiTechCloudMailIcon.FileText,
                stringResource(R.string.template_title),
                onClick = { onList(ListChoice.Templates) },
                modifier = Modifier.padding(top = 10.dp),
                count = state.templates.saved?.size ?: 0,
                isSelected = list == ListChoice.Templates,
            )
        }
    }
}

/** MAILBOX · EVERY ACCOUNT (MAILBOX · WORK with Spaces): every account's Starred, Snoozed, Sent… each one list of them all. */
private fun LazyListScope.everyAccount(state: AppState, list: ListChoice, onList: (ListChoice) -> Unit) {
    val space = state.shownSpace
    header("every") { if (space != null) stringResource(R.string.mailbox_of, space.name.uppercase()) else stringResource(R.string.mailbox_every_account) }
    val mailboxes = state.everyAccountMailboxes
    withScheduled(state, null, mailboxes, list, onList, key = { "every-$it" }) { mailbox ->
        val choice = ListChoice.Listing(ListingKey.every(mailbox))
        SidebarRow(mailbox.icon, mailbox.title(), { onList(choice) }, count = state.everyCount(mailbox), isSelected = list == choice)
    }
}

/**
 * The account shown: its Split Inbox (the inbox and its categories) or its inbox, its
 * mailboxes, then its labels as a tree (folders on IMAP and Microsoft accounts).
 */
private fun LazyListScope.sections(
    model: AppModel,
    state: AppState,
    account: Account,
    list: ListChoice,
    onList: (ListChoice) -> Unit,
    onEditLabel: (LabelEdit) -> Unit,
) {
    val name = account.displayName.uppercase()
    fun inbox(category: InboxSplit?) = item(key = "inbox-${category?.name}") {
        val mailbox = inboxMailbox(category)
        SidebarRow(
            mailbox.icon,
            mailbox.title(),
            onClick = {
                onList(ListChoice.Inbox)
                model.selectSplit(category)
            },
            count = state.unreadCount(category),
            isSelected = list == ListChoice.Inbox && state.shownSplit == category,
        )
    }
    if (state.hasSplitInbox(account.id)) {
        header("split") { stringResource(R.string.inbox_categories_of, name) }
        inbox(null)
        for (category in state.splits(account.id)) inbox(category)
        header("mailbox") { stringResource(R.string.mailbox_of, name) }
    } else {
        header("mailbox") { stringResource(R.string.mailbox_of, name) }
        inbox(null)
    }
    val mailboxes = state.mailboxes(account.id, MailboxSection.MAILBOXES).map { it.mailbox }
    withScheduled(state, account.id, mailboxes, list, onList, key = { "mailbox-$it" }) { mailbox ->
        val choice = ListChoice.Listing(ListingKey(account.id, mailbox))
        SidebarRow(mailbox.icon, mailbox.title(), { onList(choice) }, count = state.count(mailbox, account.id), isSelected = list == choice)
    }
    labels(state, account, list, onList, onEditLabel)
    // The mailboxes shared with it, each with its folders under its name.
    val shared = state.sharedMailboxes(account.id)
    if (shared.isEmpty()) return
    header("shared") { stringResource(R.string.shared_section) }
    for (mailbox in shared) {
        item(key = "shared-${mailbox.group}") {
            Text(
                mailbox.name,
                style = HiTechCloudMailTextStyle.SubheadMedium.style,
                color = HiTechCloudMailTheme.colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp).semantics { heading() },
            )
        }
        items(mailbox.roles, key = { "label-${it.id}" }) { folder ->
            val choice = ListChoice.Listing(ListingKey(account.id, Mailbox.Label(folder.id)))
            SidebarRow(folder.icon, folder.label.name, { onList(choice) }, count = state.count(folder, account.id), isSelected = list == choice)
        }
        items(mailbox.folders, key = { "label-${it.id}" }) { node ->
            val choice = ListChoice.Listing(ListingKey(account.id, Mailbox.Label(node.id)))
            SidebarRow(
                title = node.own,
                onClick = { onList(choice) },
                count = state.count(Mailbox.Label(node.id), account.id),
                isSelected = list == choice,
            ) { Icon(HiTechCloudMailIcon.Tag, Modifier.padding(start = (22 * node.depth).dp), tint = labelTint(node)) }
        }
    }
}

/** The mailboxes' rows with Scheduled in its place, while something waits ([scheduledPlace]). */
private fun LazyListScope.withScheduled(
    state: AppState,
    accountId: String?,
    mailboxes: List<Mailbox>,
    list: ListChoice,
    onList: (ListChoice) -> Unit,
    key: (Mailbox) -> String,
    row: @Composable (Mailbox) -> Unit,
) {
    val place = state.scheduledPlace(accountId, mailboxes) ?: return items(mailboxes, key = key) { row(it) }
    items(mailboxes.take(place), key = key) { row(it) }
    item(key = "scheduled-$accountId") {
        val choice = ListChoice.Scheduled(accountId)
        SidebarRow(
            HiTechCloudMailIcon.ClockArrowUp,
            stringResource(R.string.mailbox_scheduled),
            { onList(choice) },
            count = state.scheduled(accountId).size,
            isSelected = list == choice,
        )
    }
    items(mailboxes.drop(place), key = key) { row(it) }
}

/** The account's own labels as a tree, each with its menu when held. */
private fun LazyListScope.labels(
    state: AppState,
    account: Account,
    list: ListChoice,
    onList: (ListChoice) -> Unit,
    onEditLabel: (LabelEdit) -> Unit,
) {
    val name = account.displayName.uppercase()
    val labels = state.labels(account.id)
    // An IMAP or Microsoft account has folders, as the Mac calls them; Gmail and JMAP labels.
    header("labels") { stringResource(if (account.kind.hasLabels) R.string.labels_of else R.string.folders_of, name) }
    items(LabelTree.nodes(labels), key = { "label-${it.id}" }) { node ->
        val choice = ListChoice.Listing(ListingKey(account.id, Mailbox.Label(node.label.id)))
        var menu by remember { mutableStateOf(false) }
        Box {
            SidebarRow(
                title = node.own,
                onClick = { onList(choice) },
                count = state.count(Mailbox.Label(node.label.id), account.id),
                isSelected = list == choice,
                onLongClick = { menu = true },
            ) { Icon(HiTechCloudMailIcon.Tag, Modifier.padding(start = (22 * node.depth).dp), tint = labelTint(node)) }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                LabelMenu(node.label, account) {
                    menu = false
                    onEditLabel(it)
                }
            }
        }
    }
    item(key = "new-label") {
        SidebarRow(
            HiTechCloudMailIcon.Plus,
            stringResource(if (account.kind.hasLabels) R.string.new_label else R.string.new_folder),
            onClick = { onEditLabel(LabelEdit.New(account.id)) },
        )
    }
}
