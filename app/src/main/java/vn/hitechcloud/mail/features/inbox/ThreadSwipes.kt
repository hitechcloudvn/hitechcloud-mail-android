package vn.hitechcloud.mail.features.inbox

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.Mailbox
import vn.hitechcloud.mail.core.ThreadRow
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.SwipeAction
import vn.hitechcloud.mail.design.SwipeRole
import vn.hitechcloud.mail.features.labels.LabelsSheet
import vn.hitechcloud.mail.features.mailboxes.SenderCategoryDialog
import vn.hitechcloud.mail.features.mailboxes.ThreadRowActions
import vn.hitechcloud.mail.features.mailboxes.openInBrowser
import vn.hitechcloud.mail.features.selection.ListSelecting
import vn.hitechcloud.mail.features.snooze.SnoozeSheet
import vn.hitechcloud.mail.features.thread.DeleteForeverDialog
import vn.hitechcloud.mail.features.thread.FullAccessDialog
import vn.hitechcloud.mail.features.thread.copyLink
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.BulkAction
import vn.hitechcloud.mail.model.DeleteOutcome
import vn.hitechcloud.mail.model.LabelRequest
import vn.hitechcloud.mail.model.SwipeButtonKind
import vn.hitechcloud.mail.model.Swipes
import vn.hitechcloud.mail.model.ThreadKey
import vn.hitechcloud.mail.model.actOnSelection
import vn.hitechcloud.mail.model.beginSelecting
import vn.hitechcloud.mail.model.deleteForever
import vn.hitechcloud.mail.model.deselectAll
import vn.hitechcloud.mail.model.endSelecting
import vn.hitechcloud.mail.model.extendSelection
import vn.hitechcloud.mail.model.findRelated
import vn.hitechcloud.mail.model.functions
import vn.hitechcloud.mail.model.grantFullAccessThenDelete
import vn.hitechcloud.mail.model.isSelecting
import vn.hitechcloud.mail.model.markDone
import vn.hitechcloud.mail.model.markDoneFromThread
import vn.hitechcloud.mail.model.markRead
import vn.hitechcloud.mail.model.markUnread
import vn.hitechcloud.mail.model.messageLink
import vn.hitechcloud.mail.model.moveToInbox
import vn.hitechcloud.mail.model.reportSpam
import vn.hitechcloud.mail.model.selectAll
import vn.hitechcloud.mail.model.selectedThreads
import vn.hitechcloud.mail.model.shownSubject
import vn.hitechcloud.mail.model.snooze
import vn.hitechcloud.mail.model.toggleSelected
import vn.hitechcloud.mail.model.toggleStar
import vn.hitechcloud.mail.model.trash
import kotlinx.coroutines.launch

/**
 * The swipes on a thread's row, as chosen in Settings › Swipe Actions ([Swipes], iOS:
 * ThreadSwipes): Done to the right, Snooze then Trash to the left unless chosen; a full swipe
 * runs the outermost. Each reads for the mailbox listed ([Swipes.buttons]): Done as Move to
 * inbox in Done, Spam and Trash, Snooze in an inbox only, and in Trash, Trash as Delete
 * forever, which asks first and never runs on a full swipe. Done and Trash show the Undo
 * toast, as from the open thread. [openRow] is the one row open in the lists; [settings] the
 * swipes as Settings keeps them; [menu] is what a mailbox's rows' long-press menu does;
 * [selecting] what the lists do while threads are picked in them.
 */
class ThreadSwipes(
    val openRow: MutableState<String?>,
    val settings: MutableState<Swipes>,
    private val done: (ThreadKey) -> Unit,
    private val snooze: (ThreadKey) -> Unit,
    private val trash: (ThreadKey) -> Unit,
    private val deleteForever: (ThreadKey) -> Unit,
    val menu: ThreadRowActions,
    val selecting: ListSelecting,
    /** For what a group's row and its open group do (SenderGroups.kt). */
    val model: AppModel,
) {
    /** A row's buttons each way, and whether a full swipe runs the outermost. */
    data class Row(
        val leading: List<SwipeAction>,
        val trailing: List<SwipeAction>,
        val fullSwipeLeading: Boolean,
        val fullSwipeTrailing: Boolean,
    )

    /** The swipes of [row]'s row ([key]) in [mailbox]; [canSnooze]: not a shared mailbox's mail. */
    @Composable
    fun row(row: ThreadRow, key: ThreadKey, mailbox: Mailbox = Mailbox.Inbox, canSnooze: Boolean = true): Row {
        val swipes = settings.value
        fun kinds(right: Boolean) = swipes.buttons(right, mailbox, isUnread = row.unread, isStarred = row.starred, canSnooze = canSnooze)
        val leading = kinds(true)
        val trailing = kinds(false)
        return Row(
            leading = leading.map { action(it, key) },
            trailing = trailing.map { action(it, key) },
            fullSwipeLeading = Swipes.fullSwipes(leading, towardsRight = true),
            fullSwipeTrailing = Swipes.fullSwipes(trailing, towardsRight = false),
        )
    }

    /** One button: the word under its icon, and its full name for TalkBack, as the Mac's. */
    @Composable
    private fun action(kind: SwipeButtonKind, key: ThreadKey): SwipeAction = when (kind) {
        SwipeButtonKind.Done ->
            SwipeAction("done", HiTechCloudMailIcon.Done, stringResource(R.string.swipe_done), stringResource(R.string.swipe_mark_done), SwipeRole.Done) { done(key) }
        SwipeButtonKind.MoveToInbox ->
            SwipeAction("inbox", HiTechCloudMailIcon.Inbox, stringResource(R.string.swipe_inbox), stringResource(R.string.row_move_to_inbox), SwipeRole.Done) { menu.moveToInbox(key) }
        SwipeButtonKind.Snooze ->
            SwipeAction("snooze", HiTechCloudMailIcon.Clock, stringResource(R.string.swipe_snooze), stringResource(R.string.swipe_snooze_more), SwipeRole.Snooze) { snooze(key) }
        SwipeButtonKind.Trash ->
            SwipeAction("trash", HiTechCloudMailIcon.Trash, stringResource(R.string.swipe_trash), stringResource(R.string.move_to_trash), SwipeRole.Destructive) { trash(key) }
        SwipeButtonKind.DeleteForever ->
            SwipeAction("delete", HiTechCloudMailIcon.Trash, stringResource(R.string.swipe_delete), stringResource(R.string.delete_forever), SwipeRole.Destructive) { deleteForever(key) }
        SwipeButtonKind.Read ->
            SwipeAction("read", HiTechCloudMailIcon.MailOpen, stringResource(R.string.swipe_read), stringResource(R.string.swipe_mark_read), SwipeRole.Read) { menu.markRead(key) }
        SwipeButtonKind.Unread ->
            SwipeAction("read", HiTechCloudMailIcon.MailDot, stringResource(R.string.swipe_unread), stringResource(R.string.swipe_mark_unread), SwipeRole.Read) { menu.markUnread(key) }
        SwipeButtonKind.Star ->
            SwipeAction("star", HiTechCloudMailIcon.Star, stringResource(R.string.swipe_star), stringResource(R.string.swipe_star), SwipeRole.Star) { menu.toggleStar(key) }
        SwipeButtonKind.Unstar ->
            SwipeAction("star", HiTechCloudMailIcon.StarMinus, stringResource(R.string.swipe_unstar), stringResource(R.string.remove_star), SwipeRole.Star) { menu.toggleStar(key) }
    }

    companion object {
        /** The row's key in [openRow]: its account and thread, apart. */
        fun key(thread: ThreadKey): String = "${thread.accountId}\u001F${thread.threadId}"
    }
}

/**
 * The lists' swipes and rows' menus, with what they bring up: the Snooze sheet for the thread a
 * swipe picked, Delete forever's question (and Gmail's full access after it), and the Labels
 * sheet for Label… and Move to…. Selecting, the same for what is picked: the Labels sheet, the
 * Snooze sheet for them all, and Delete forever's question for them (Trash).
 */
@Composable
fun threadSwipes(model: AppModel, state: AppState): ThreadSwipes {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val openRow = remember { mutableStateOf<String?>(null) }
    // As Settings keeps them: a change there shows on every row at once.
    val settings = remember { mutableStateOf(state.swipes) }
    settings.value = state.swipes
    var snoozing by remember { mutableStateOf<ThreadKey?>(null) }
    var deleting by remember { mutableStateOf<ThreadKey?>(null) }
    var needsAccess by remember { mutableStateOf<ThreadKey?>(null) }
    var sorting by remember { mutableStateOf<ThreadKey?>(null) }
    var labelling by remember { mutableStateOf<LabelRequest?>(null) }
    // Selecting: the Snooze sheet for how many are picked, and those to delete forever.
    var snoozingMany by remember { mutableStateOf<Int?>(null) }
    var deletingMany by remember { mutableStateOf<List<ThreadKey>?>(null) }
    var needsAccessMany by remember { mutableStateOf<List<ThreadKey>?>(null) }
    snoozing?.let { key ->
        val subject = shownSubject(state.thread(key)?.subject.orEmpty(), stringResource(R.string.untitled))
        SnoozeSheet(subject = subject, functions = model.functions, onDismiss = { snoozing = null }) { untilMs, onlyIfNoReply ->
            scope.launch { model.snooze(key, untilMs, onlyIfNoReply) }
        }
    }
    deleting?.let { key ->
        DeleteForeverDialog(
            confirm = { scope.launch { if (model.deleteForever(key) == DeleteOutcome.NeedsFullAccess) needsAccess = key } },
            dismiss = { deleting = null },
        )
    }
    needsAccess?.let { key -> FullAccessDialog(grant = { model.grantFullAccessThenDelete(key) { needsAccess = key } }, dismiss = { needsAccess = null }) }
    sorting?.let { key -> SenderCategoryDialog(model, key) { sorting = null } }
    labelling?.let { request ->
        // Move to offers Inbox where the thread is not in one (Done, Spam, Trash, a label).
        LabelsSheet(
            model = model,
            state = state,
            request = request,
            onDismiss = { labelling = null },
            onMoveToInbox = { scope.launch { model.moveToInbox(request.thread) } },
        )
    }
    snoozingMany?.let { count ->
        SnoozeSheet(
            subject = pluralStringResource(R.plurals.conversations_count, count, count),
            functions = model.functions,
            onDismiss = { snoozingMany = null },
        ) { untilMs, onlyIfNoReply ->
            model.work.launch { model.actOnSelection(BulkAction.Snooze(untilMs, onlyIfNoReply)) }
        }
    }
    deletingMany?.let { keys ->
        DeleteForeverDialog(
            confirm = {
                model.endSelecting()
                model.work.launch { if (model.deleteForever(keys) == DeleteOutcome.NeedsFullAccess) needsAccessMany = keys }
            },
            dismiss = { deletingMany = null },
            title = pluralStringResource(R.plurals.delete_many_forever_title, keys.size, keys.size),
            message = stringResource(R.string.delete_many_forever_message),
        )
    }
    needsAccessMany?.let { keys ->
        FullAccessDialog(grant = { model.grantFullAccessThenDelete(keys) { needsAccessMany = keys } }, dismiss = { needsAccessMany = null })
    }
    return remember(model) {
        ThreadSwipes(
            openRow = openRow,
            settings = settings,
            done = { scope.launch { model.markDoneFromThread(it) } },
            snooze = { snoozing = it },
            trash = { scope.launch { model.trash(it) } },
            deleteForever = { deleting = it },
            menu = ThreadRowActions(
                markRead = { scope.launch { model.markRead(it) } },
                markUnread = { scope.launch { model.markUnread(it) } },
                toggleStar = { scope.launch { model.toggleStar(it) } },
                markDone = { scope.launch { model.markDone(it) } },
                moveToInbox = { scope.launch { model.moveToInbox(it) } },
                label = { labelling = it },
                trash = { scope.launch { model.trash(it) } },
                deleteForever = { deleting = it },
                reportSpam = { scope.launch { model.reportSpam(it) } },
                findRelated = { related, key, person -> model.findRelated(related, key, person) },
                copyLink = { key -> scope.launch { model.messageLink(key)?.let { copyLink(context, model, it) } } },
                sortSender = { sorting = it },
                openInGmail = { openInBrowser(context, it) },
            ),
            model = model,
            selecting = ListSelecting(
                begin = { key, thread -> model.beginSelecting(key, thread) },
                toggle = { model.toggleSelected(it) },
                extend = { model.extendSelection(it) },
                end = { model.endSelecting() },
                endIn = { key -> if (model.state.value.isSelecting(key)) model.endSelecting() },
                selectAll = { model.work.launch { model.selectAll() } },
                deselectAll = { model.deselectAll() },
                act = { action -> model.work.launch { model.actOnSelection(action) } },
                label = { labelling = it },
                snooze = { snoozingMany = model.state.value.selectedThreads.size },
                deleteForever = { deletingMany = it },
            ),
        )
    }
}
