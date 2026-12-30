package vn.hitechcloud.mail.features.inbox

import androidx.compose.runtime.Composable
import vn.hitechcloud.mail.core.ThreadRow
import vn.hitechcloud.mail.features.labels.LabelsSheet
import vn.hitechcloud.mail.features.thread.FullAccessDialog
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.ListEntry
import vn.hitechcloud.mail.model.ListingKey
import vn.hitechcloud.mail.model.SenderGroupRef
import vn.hitechcloud.mail.model.allowGroupDelete
import vn.hitechcloud.mail.model.askGroup
import vn.hitechcloud.mail.model.confirmGroup
import vn.hitechcloud.mail.model.dismissGroupAsk
import vn.hitechcloud.mail.model.dismissGroupMove
import vn.hitechcloud.mail.model.dismissGroupNeedsAccess
import vn.hitechcloud.mail.model.isSelecting
import vn.hitechcloud.mail.model.markGroupRead
import vn.hitechcloud.mail.model.moveGroup
import vn.hitechcloud.mail.model.openSenderGroup
import kotlinx.coroutines.launch

// Group mail by sender: a group's row in a list, with its menu and what that asks, and the
// open group's screen, which takes the list's place. (iOS: SenderGroupRow, SenderGroupLink,
// SenderGroupMenu, SenderGroupAlerts and SenderGroupView.)

/**
 * The group rows of the list [key], by the conversation each stands at, for `threadSections`;
 * with what their menus ask. A group neither swipes nor, while selecting, does anything.
 */
@Composable
fun senderGroupRows(
    state: AppState,
    key: ListingKey,
    entries: List<ListEntry>,
    swipes: ThreadSwipes?,
): (ThreadRow) -> (@Composable () -> Unit)? {
    val model = swipes?.model
    if (model != null) {
        // In the model's own scope: leaving the list must not stop it half way.
        state.groupAsk?.takeIf { it.ref.key == key }?.let { ask ->
            GroupAskDialog(ask, confirm = { model.work.launch { model.confirmGroup(ask) } }, dismiss = model::dismissGroupAsk)
        }
        state.groupNeedsAccess?.takeIf { it.ref.key == key }?.let { ask ->
            FullAccessDialog(grant = { model.allowGroupDelete(ask) }, dismiss = model::dismissGroupNeedsAccess)
        }
        state.groupMove?.takeIf { it.ref.key == key }?.let { move ->
            LabelsSheet(model = model, state = state, request = move.request, onDismiss = model::dismissGroupMove)
        }
    }
    val groups = entries.filterIsInstance<ListEntry.Group>().associateBy { it.thread.accountId to it.thread.id }
    val selecting = state.isSelecting(key)
    return rows@{ row ->
        val group = groups[row.accountId to row.id] ?: return@rows null
        if (model == null) return@rows null
        @Composable {
            val ref = SenderGroupRef(key, group.sender)
            SenderGroupRow(
                state = state,
                ref = ref,
                threads = group.threads,
                onClick = if (selecting) null else ({ model.openSenderGroup(ref) }),
                items = if (selecting) emptyList() else groupMenuItems(
                    state,
                    ref,
                    group.threads,
                    markRead = { model.work.launch { model.markGroupRead(ref, group.threads) } },
                    move = { model.moveGroup(ref, group.threads) },
                    ask = { kind -> model.askGroup(kind, ref, group.threads) },
                ),
            )
        }
    }
}
