package vn.hitechcloud.mail.features.inbox

import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.Mailbox
import vn.hitechcloud.mail.core.ThreadRow
import vn.hitechcloud.mail.features.mailboxes.RowMenuItem
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.GroupAsk
import vn.hitechcloud.mail.model.SenderGroupRef
import vn.hitechcloud.mail.model.actsAs
import vn.hitechcloud.mail.model.canMoveGroup
import vn.hitechcloud.mail.model.isInboxLike

/** A group row's menu: the list's row menu, for all the conversations it holds. */
internal fun groupMenuItems(
    state: AppState,
    ref: SenderGroupRef,
    threads: List<ThreadRow>,
    markRead: () -> Unit,
    move: () -> Unit,
    ask: (GroupAsk.Kind) -> Unit,
): List<RowMenuItem> = buildList {
    val mailbox = state.actsAs(ref.key)
    if (threads.any { it.unread }) add(RowMenuItem(R.string.mark_as_read, 0, run = markRead))
    if (canMoveGroup(ref, threads)) add(RowMenuItem(R.string.row_move_to, 0, run = move))
    if (mailbox.isInboxLike) add(RowMenuItem(R.string.row_mark_done, 0) { ask(GroupAsk.Kind.Done) })
    if (ref.key.mailbox == Mailbox.Trash) {
        add(RowMenuItem(R.string.delete_forever, 1, destructive = true) { ask(GroupAsk.Kind.DeleteForever) })
    } else {
        add(RowMenuItem(R.string.move_to_trash, 1, destructive = true) { ask(GroupAsk.Kind.Trash) })
    }
}
