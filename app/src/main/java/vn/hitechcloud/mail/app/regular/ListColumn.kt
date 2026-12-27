package vn.hitechcloud.mail.app.regular

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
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
import vn.hitechcloud.mail.core.Mailbox
import vn.hitechcloud.mail.core.ThreadRow
import vn.hitechcloud.mail.design.ComposeButton
import vn.hitechcloud.mail.design.FloatingChrome
import vn.hitechcloud.mail.design.GlassIconButton
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.features.gatekeeper.GatekeeperScreen
import vn.hitechcloud.mail.features.inbox.CheckedItem
import vn.hitechcloud.mail.features.inbox.FollowsSelectedThread
import vn.hitechcloud.mail.features.inbox.InboxScreen
import vn.hitechcloud.mail.features.inbox.LocalListInset
import vn.hitechcloud.mail.features.inbox.LocalThreadSelection
import vn.hitechcloud.mail.features.inbox.ThreadSelection
import vn.hitechcloud.mail.features.inbox.ThreadSwipes
import vn.hitechcloud.mail.features.inbox.connectionOverline
import vn.hitechcloud.mail.features.labels.LabelEditing
import vn.hitechcloud.mail.features.mailboxes.EmptyBinDialogs
import vn.hitechcloud.mail.features.mailboxes.MailboxListScreen
import vn.hitechcloud.mail.features.mailboxes.listSubtitle
import vn.hitechcloud.mail.features.mailboxes.listTitle
import vn.hitechcloud.mail.features.scheduled.ScheduledScreen
import vn.hitechcloud.mail.features.selection.CancelSelectionButton
import vn.hitechcloud.mail.features.selection.ListSelecting
import vn.hitechcloud.mail.features.selection.SelectAllButton
import vn.hitechcloud.mail.features.selection.SelectionActionBar
import vn.hitechcloud.mail.features.selection.SelectionActionBarHeight
import vn.hitechcloud.mail.features.selection.selectionTitle
import vn.hitechcloud.mail.features.templates.TemplatesScreen
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.InboxFilter
import vn.hitechcloud.mail.model.ListChoice
import vn.hitechcloud.mail.model.MailDate
import vn.hitechcloud.mail.model.ThreadKey
import vn.hitechcloud.mail.model.displayName
import vn.hitechcloud.mail.model.isSelecting
import vn.hitechcloud.mail.model.listShown
import vn.hitechcloud.mail.model.loadMoreInbox
import vn.hitechcloud.mail.model.loadMoreMailbox
import vn.hitechcloud.mail.model.markAllRead
import vn.hitechcloud.mail.model.openDraft
import vn.hitechcloud.mail.model.refreshCountingNew
import vn.hitechcloud.mail.model.refreshInboxCountingNew
import vn.hitechcloud.mail.model.selectSplit
import vn.hitechcloud.mail.model.selectableThreads
import vn.hitechcloud.mail.model.setInboxFilter
import vn.hitechcloud.mail.model.showListing
import vn.hitechcloud.mail.model.startCompose
import vn.hitechcloud.mail.model.threadKeys

/**
 * The list column of the tablet's split view (iOS: ListColumn, 02 · Inbox): its bar (Show
 * sidebar while the sidebar is hidden, the title with today's date or the account under it,
 * More and Compose), then the inbox or the mailbox picked in the sidebar. A row picks the
 * thread the column beside it shows ([onSelect]); a draft opens in the composer.
 *
 * [isSidebarHidden]: the bar has the sidebar button ([onShowSidebar]), and the inbox its
 * chips. [isInboxZero]: nothing to list, the sky behind the columns shows through.
 *
 * Selecting in the list (More's Select, a row's Select), the bar has how many are picked,
 * Select all and Cancel, and the selection's actions float over the column's foot.
 */
@Composable
fun ListColumn(
    model: AppModel,
    state: AppState,
    list: ListChoice,
    selection: ThreadKey?,
    onSelect: (ThreadKey) -> Unit,
    isSidebarHidden: Boolean,
    onShowSidebar: () -> Unit,
    onLabelGone: () -> Unit,
    onGatekeeper: (accountId: String?) -> Unit,
    onGatekeeperClosed: () -> Unit,
    onTemplatesClosed: () -> Unit,
    swipes: ThreadSwipes,
    modifier: Modifier = Modifier,
) {
    val rows = rememberLazyListState()
    // The list in front: an opened thread's neighbours are read ahead from it first.
    val shown = when (list) {
        ListChoice.Inbox -> state.inboxKey
        is ListChoice.Listing -> list.key
        is ListChoice.Gatekeeper, is ListChoice.Scheduled, ListChoice.Templates -> null
    }
    val selecting = state.isSelecting(shown)
    val bar = @Composable {
        Crossfade(selecting, animationSpec = tween(250), label = "bar") { selectingNow ->
            if (selectingNow) SelectingBar(state, swipes.selecting) else Bar(model, state, list, isSidebarHidden, onShowSidebar, swipes.selecting)
        }
    }
    // Clear of the selection's actions at the foot.
    val bottomInset = if (selecting) 24.dp + SelectionActionBarHeight + 8.dp else 24.dp
    FollowsSelectedThread(rows, state.threadKeys(list), selection)
    LaunchedEffect(shown) { model.listShown(shown) }
    Box(modifier) {
        // Rows pick the thread beside the list, highlighted, 8 dp in from the column's sides.
        CompositionLocalProvider(LocalThreadSelection provides ThreadSelection(selection), LocalListInset provides 8.dp) {
            when (list) {
                ListChoice.Inbox -> InboxScreen(
                    state = state,
                    bottomInset = bottomInset,
                    reselections = 0,
                    onShowInbox = {},
                    onSearch = {},
                    onFilter = { model.setInboxFilter(it) },
                    onSplit = { model.selectSplit(it) },
                    onRefresh = { model.refreshInboxCountingNew() },
                    onLoadMore = { model.loadMoreInbox() },
                    onOpen = { row -> onSelect(ThreadKey(row.accountOf(state.inboxKey?.accountId), row.id)) },
                    list = rows,
                    swipes = swipes,
                    bar = bar,
                    showsChips = isSidebarHidden,
                    showsInboxZero = false,
                    onGatekeeper = onGatekeeper,
                )
                // Its own bar, with Back.
                is ListChoice.Gatekeeper -> GatekeeperScreen(model, state, list.accountId, bottomInset, onOpen = onSelect, onBack = onGatekeeperClosed, selection = selection)
                ListChoice.Templates -> TemplatesScreen(model, state, bottomInset, onBack = onTemplatesClosed)
                is ListChoice.Scheduled -> ScheduledScreen(
                    model = model,
                    state = state,
                    accountId = list.accountId,
                    bottomInset = bottomInset,
                    onSearch = {},
                    onBack = onLabelGone,
                    bar = bar,
                )
                is ListChoice.Listing -> {
                    val key = list.key
                    MailboxListScreen(
                        state = state,
                        key = key,
                        bottomInset = bottomInset,
                        onShow = { model.showListing(key) },
                        onRefresh = { model.refreshCountingNew(key) },
                        onLoadMore = { model.loadMoreMailbox(key) },
                        onOpen = { row ->
                            val thread = ThreadKey(row.accountOf(key.accountId), row.id)
                            // A draft opens in the composer, as on the phone.
                            if (key.mailbox == Mailbox.Drafts) model.openDraft(thread) else onSelect(thread)
                        },
                        onSearch = {},
                        onBack = onLabelGone,
                        editLabels = { edit, done -> LabelEditing(model, state, edit, done) },
                        emptyBin = { emptying, done -> EmptyBinDialogs(model, state, emptying, done) },
                        swipes = swipes,
                        bar = bar,
                        showsInboxZero = false,
                        list = rows,
                        onGatekeeper = onGatekeeper,
                    )
                }
            }
        }
        // Selection: the actions over the list's foot (no tabs beside a thread).
        AnimatedVisibility(
            visible = selecting,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { it * 2 } + fadeIn(tween(250)),
            exit = slideOutVertically { it * 2 } + fadeOut(tween(250)),
        ) {
            SelectionActionBar(state, swipes.selecting, Modifier.navigationBarsPadding().padding(start = 8.dp, end = 8.dp, bottom = 8.dp))
        }
    }
}

/** The list's bar while selecting: how many are picked, Select all and Cancel. */
@Composable
private fun SelectingBar(state: AppState, selecting: ListSelecting) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, top = 6.dp, bottom = 8.dp)
            .height(FloatingChrome.itemSize),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            selectionTitle(state),
            style = HiTechCloudMailTextStyle.Headline.style,
            color = HiTechCloudMailTheme.colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        SelectAllButton(state, selecting)
        CancelSelectionButton(selecting)
    }
}

/**
 * The list's bar: Show sidebar (while it is hidden), the title over its overline, More and
 * Compose, its buttons' centres level with the thread's bar beside it.
 */
@Composable
private fun Bar(model: AppModel, state: AppState, list: ListChoice, isSidebarHidden: Boolean, onShowSidebar: () -> Unit, selecting: ListSelecting) {
    val colors = HiTechCloudMailTheme.colors
    val connection = if (list == ListChoice.Inbox) connectionOverline(state) else null
    val title = when (list) {
        ListChoice.Inbox -> stringResource(R.string.inbox)
        is ListChoice.Listing -> listTitle(state, list.key)
        is ListChoice.Gatekeeper -> stringResource(R.string.gatekeeper)
        is ListChoice.Scheduled -> stringResource(R.string.mailbox_scheduled)
        ListChoice.Templates -> stringResource(R.string.template_title)
    }
    val subtitle = when (list) {
        ListChoice.Inbox -> connection ?: MailDate.today()
        is ListChoice.Listing -> listSubtitle(state, list.key).orEmpty()
        is ListChoice.Gatekeeper, ListChoice.Templates -> ""
        is ListChoice.Scheduled -> list.accountId?.let { state.account(it)?.displayName.orEmpty() } ?: stringResource(R.string.all_accounts)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = if (isSidebarHidden) 12.dp else 20.dp, end = 12.dp, top = 6.dp, bottom = 8.dp)
            .height(FloatingChrome.itemSize),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isSidebarHidden) {
            GlassIconButton(HiTechCloudMailIcon.Sidebar, stringResource(R.string.show_sidebar), onShowSidebar, Modifier.padding(end = 4.dp))
        }
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = HiTechCloudMailTextStyle.Subject.style, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                subtitle.uppercase(),
                style = HiTechCloudMailTextStyle.Overline.style,
                color = if (connection != null) colors.accentAmber else colors.textFaint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        // Scheduled has nothing to select or to mark read.
        if (list !is ListChoice.Scheduled) More(model, state, list, selecting)
        ComposeButton(stringResource(R.string.compose), { model.startCompose() }, size = FloatingChrome.itemSize)
    }
}

/**
 * More: Select (a list with threads), the inbox's Show (All or Unread, as its filter was) and
 * Mark all as read; another list's Mark all as read.
 */
@Composable
private fun More(model: AppModel, state: AppState, list: ListChoice, selecting: ListSelecting) {
    val key = when (list) {
        ListChoice.Inbox -> state.inboxKey
        is ListChoice.Listing -> list.key
        is ListChoice.Gatekeeper, is ListChoice.Scheduled, ListChoice.Templates -> null
    }
    val colors = HiTechCloudMailTheme.colors
    var open by remember { mutableStateOf(false) }
    Box {
        GlassIconButton(HiTechCloudMailIcon.More, stringResource(R.string.more), { open = true })
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = colors.surfaceRaised) {
            if (key != null && state.selectableThreads(key).isNotEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.select), style = HiTechCloudMailTextStyle.Body.style) },
                    onClick = {
                        open = false
                        selecting.begin(key, null)
                    },
                )
            }
            if (list == ListChoice.Inbox) {
                Text(
                    stringResource(R.string.show),
                    style = HiTechCloudMailTextStyle.Footnote.style,
                    color = colors.textTertiary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
                for (filter in InboxFilter.entries) {
                    CheckedItem(stringResource(if (filter == InboxFilter.All) R.string.filter_all else R.string.filter_unread), checked = filter == state.inboxFilter) {
                        open = false
                        model.setInboxFilter(filter)
                    }
                }
                HorizontalDivider(color = colors.borderSubtle)
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.mark_all_as_read), style = HiTechCloudMailTextStyle.Body.style) },
                onClick = {
                    open = false
                    model.markAllRead(list)
                },
            )
        }
    }
}

/** The account a listed row is in: its own in a merged list, else the listing's. */
private fun ThreadRow.accountOf(listing: String?): String = accountId ?: listing.orEmpty()
