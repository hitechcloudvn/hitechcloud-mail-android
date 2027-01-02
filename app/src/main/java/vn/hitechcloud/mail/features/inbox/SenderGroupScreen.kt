package vn.hitechcloud.mail.features.inbox

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.ThreadRow
import vn.hitechcloud.mail.design.FloatingChrome
import vn.hitechcloud.mail.design.GlassIconButton
import vn.hitechcloud.mail.design.NavTitle
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.SearchBarHeight
import vn.hitechcloud.mail.features.mailboxes.rowMenuItems
import vn.hitechcloud.mail.features.selection.PhoneSelectionBar
import vn.hitechcloud.mail.features.selection.SelectionHeaderRow
import vn.hitechcloud.mail.features.selection.SelectsThreads
import vn.hitechcloud.mail.features.selection.rowSelecting
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.SenderGroupRef
import vn.hitechcloud.mail.model.ThreadGroup
import vn.hitechcloud.mail.model.actsAs
import vn.hitechcloud.mail.model.beginSelecting
import vn.hitechcloud.mail.model.closeSenderGroup
import vn.hitechcloud.mail.model.followOlderMail
import vn.hitechcloud.mail.model.groupPerson
import vn.hitechcloud.mail.model.hasOlderMail
import vn.hitechcloud.mail.model.isSelecting
import vn.hitechcloud.mail.model.keepGroupRows
import vn.hitechcloud.mail.model.labelColor
import vn.hitechcloud.mail.model.labelNames
import vn.hitechcloud.mail.model.leavesWhenEmpty
import vn.hitechcloud.mail.model.loadOlderMail
import vn.hitechcloud.mail.model.members
import vn.hitechcloud.mail.model.sharedFolder
import vn.hitechcloud.mail.model.wakeOlderMail
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * An open group: the conversations with one person or service, under their name, each row as
 * in the list it came from. Their older mail loads as the end is reached; it goes back to the
 * list once none is left and nothing more can come. On the phone ([isPhone]), selecting has its
 * actions at the top, as in the phone's lists.
 */
@Composable
fun SenderGroupScreen(
    state: AppState,
    ref: SenderGroupRef,
    bottomInset: Dp,
    onOpen: (ThreadRow) -> Unit,
    swipes: ThreadSwipes,
    isPhone: Boolean = false,
) {
    val colors = HiTechCloudMailTheme.colors
    val model = swipes.model
    val key = ref.key
    val listed = state.members(ref.sender, key, state.openGroupRows)
    val more = state.hasOlderMail(ref)
    val search = state.groupSearches[ref]
    val leaves = state.leavesWhenEmpty(ref)
    var hasListed by remember(ref) { mutableStateOf(false) }
    SideEffect {
        model.keepGroupRows(ref, listed)
        if (listed.isNotEmpty()) hasListed = true
    }
    LaunchedEffect(listed.isEmpty(), leaves, hasListed) {
        if (hasListed && listed.isEmpty() && leaves) model.closeSenderGroup(key)
    }
    BackHandler { model.closeSenderGroup(key) }
    val selecting = swipes.selecting
    SelectsThreads(state, key, selecting)
    val list = rememberLazyListState()
    LaunchedEffect(ref) { model.followOlderMail(ref) }
    // A scroll with the end showing asks again what rested.
    LaunchedEffect(ref) {
        snapshotFlow { list.isScrollInProgress && list.layoutInfo.visibleItemsInfo.any { it.key == END } }
            .distinctUntilChanged()
            .collect { if (it) model.wakeOlderMail(ref) }
    }
    val name = groupPerson(ref.sender, listed).name
    val title = "$name  ${listed.size}" + if (more) "+" else ""
    val spoken = if (more) stringResource(R.string.group_named_or_more, name, listed.size) else "$name, ${listed.size}"
    Column(Modifier.fillMaxSize().background(colors.bgList).statusBarsPadding()) {
        if (state.isSelecting(key)) {
            if (isPhone) PhoneSelectionBar(state, selecting, Modifier.padding(top = 6.dp))
            else SelectionHeaderRow(state, selecting, Modifier.padding(top = 6.dp))
        } else {
            // On the phone as tall as the selection's bar, so picking a row does not move it.
            val room = if (isPhone) (SearchBarHeight - FloatingChrome.itemSize) / 2 else 0.dp
            ChromeRow(
                modifier = Modifier.padding(top = 6.dp + room, bottom = room),
                leading = { GlassIconButton(HiTechCloudMailIcon.Back, stringResource(R.string.back), { model.closeSenderGroup(key) }) },
                title = {
                    NavTitle(title, Modifier.clearAndSetSemantics {
                        heading()
                        contentDescription = spoken
                    })
                },
                trailing = {},
            )
        }
        LazyColumn(Modifier.fillMaxSize(), state = list, contentPadding = PaddingValues(top = 8.dp, bottom = bottomInset)) {
            val shared = state.sharedFolder(key.accountId, key.mailbox)
            val mailbox = state.actsAs(key)
            threadSections(
                groups = listOf(ThreadGroup(ThreadGroup.Title.Earlier, listed)),
                showsDates = false,
                onOpen = onOpen,
                labels = { row -> state.labelNames(row, key.accountId) },
                labelColors = state::labelColor,
                swipes = swipes,
                mailbox = mailbox,
                canSnooze = shared == null,
                menu = { row, thread ->
                    rowMenuItems(state, row, thread, mailbox, swipes.menu) { model.beginSelecting(key, thread, ref.sender) }
                },
                accountOf = { row -> row.accountId ?: key.accountId },
                selecting = state.rowSelecting(key, selecting),
                onPick = { model.beginSelecting(key, it, ref.sender) },
                listsEveryAccount = key.isEveryAccount,
            )
            if (more) {
                item(key = END) {
                    LaunchedEffect(Unit) { model.wakeOlderMail(ref) }
                    LaunchedEffect(search?.step ?: 0) { model.loadOlderMail(ref) }
                    Box(Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                        when {
                            search?.isOffline == true ->
                                Text(stringResource(R.string.error_title_offline), style = HiTechCloudMailTextStyle.Footnote.style, color = colors.textTertiary)
                            search == null || search.next != null -> CircularProgressIndicator(color = colors.accent)
                            // Resting: the row stays, for a scroll to wake it.
                            else -> Box(Modifier.height(20.dp))
                        }
                    }
                }
            }
        }
    }
}

private const val END = "older-mail"
