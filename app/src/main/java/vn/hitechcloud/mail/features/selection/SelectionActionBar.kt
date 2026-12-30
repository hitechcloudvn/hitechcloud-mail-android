package vn.hitechcloud.mail.features.selection

import vn.hitechcloud.mail.model.isAllSelected
import vn.hitechcloud.mail.design.SearchBarHeight
import vn.hitechcloud.mail.design.BarIconButton
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.heading
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.ThreadAction
import vn.hitechcloud.mail.design.Icon
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.glass
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.BulkAction
import vn.hitechcloud.mail.model.BulkOptions
import vn.hitechcloud.mail.model.LabelRequest
import vn.hitechcloud.mail.model.ThreadKey
import vn.hitechcloud.mail.model.bulkOptions
import vn.hitechcloud.mail.model.selectedThreads

/**
 * What can be done to the threads picked, in one glass capsule at the tab bar's place (the tab
 * bar slides away under it, as under a thread's action bar), as icons (iOS:
 * SelectionActionBar): Done (Move to inbox in Done, Spam and Trash), read or unread, star or
 * unstar, Move to (one account's threads), Trash (Delete forever in Trash), and More with Label,
 * Snooze and Report spam where they apply, by the same rules as one thread's ([BulkOptions]).
 * Each runs as one job on all of them; nothing picked, they wait. [isCompact]: beside a narrow
 * list (a foldable's portrait), narrower actions.
 */
@Composable
fun SelectionActionBar(state: AppState, selecting: ListSelecting, modifier: Modifier = Modifier, isCompact: Boolean = false) {
    val options = state.bulkOptions ?: return
    val picked = state.selectedThreads.map { it.first }
    val enabled = picked.isNotEmpty()
    val width = if (isCompact) CompactWidth else ActionWidth
    val label = stringResource(R.string.selection_actions)
    Row(
        modifier
            .glass(CircleShape)
            .padding(horizontal = 5.dp, vertical = 4.dp)
            .semantics {
                isTraversalGroup = true
                paneTitle = label
            },
        verticalAlignment = Alignment.CenterVertically,
    ) { Actions(options, picked, selecting, width, enabled) }
}

/**
 * The phone's bar while selecting, in the search bar's place: Cancel, how many are picked, and
 * what can be done to them, with Select all in More; nothing picked yet, Select all alone.
 */
@Composable
fun PhoneSelectionBar(state: AppState, selecting: ListSelecting, modifier: Modifier = Modifier) {
    val options = state.bulkOptions
    val picked = state.selectedThreads.map { it.first }
    val title = selectionTitle(state)
    val all = state.isAllSelected
    val toggleAll = { if (all) selecting.deselectAll() else selecting.selectAll() }
    Row(
        modifier.fillMaxWidth().heightIn(min = SearchBarHeight).padding(horizontal = 8.dp).semantics { isTraversalGroup = true },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BarIconButton(HiTechCloudMailIcon.X, stringResource(R.string.cancel), selecting.end)
        Text(
            if (picked.isEmpty()) title else "${picked.size}",
            style = HiTechCloudMailTextStyle.Headline.style,
            color = HiTechCloudMailTheme.colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 4.dp).semantics {
                contentDescription = title
                heading()
            },
        )
        if (picked.isEmpty() || options == null) {
            BarText(stringResource(if (all) R.string.deselect_all else R.string.select_all), toggleAll)
        } else {
            Actions(options, picked, selecting, CompactWidth, enabled = true, selectAll = stringResource(if (all) R.string.deselect_all else R.string.select_all) to toggleAll)
        }
    }
}

/** A word in the bar that acts as a button. */
@Composable
private fun BarText(text: String, onClick: () -> Unit) {
    Box(
        Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onClick).heightIn(min = 44.dp).padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = HiTechCloudMailTextStyle.SubheadMedium.style, color = HiTechCloudMailTheme.colors.accent, maxLines = 1) }
}

@Composable
private fun RowScope.Actions(
    options: BulkOptions,
    picked: List<ThreadKey>,
    selecting: ListSelecting,
    width: Dp,
    enabled: Boolean,
    selectAll: Pair<String, () -> Unit>? = null,
) {
    options.primary?.let { primary ->
        if (primary is BulkAction.Restore) {
            Action(HiTechCloudMailIcon.Inbox, stringResource(R.string.row_move_to_inbox), width, enabled) { selecting.act(primary) }
        } else {
            Action(HiTechCloudMailIcon.Done, stringResource(R.string.row_mark_done), width, enabled) { selecting.act(primary) }
        }
    }
    if (options.read == ThreadAction.MARK_READ) {
        Action(HiTechCloudMailIcon.MailOpen, stringResource(R.string.mark_as_read), width, enabled) { selecting.act(BulkAction.Apply(ThreadAction.MARK_READ)) }
    } else {
        Action(HiTechCloudMailIcon.MailDot, stringResource(R.string.mark_as_unread), width, enabled) { selecting.act(BulkAction.Apply(ThreadAction.MARK_UNREAD)) }
    }
    if (options.star == ThreadAction.STAR) {
        Action(HiTechCloudMailIcon.Star, stringResource(R.string.star), width, enabled) { selecting.act(BulkAction.Apply(ThreadAction.STAR)) }
    } else {
        Action(HiTechCloudMailIcon.StarMinus, stringResource(R.string.remove_star), width, enabled) { selecting.act(BulkAction.Apply(ThreadAction.UNSTAR)) }
    }
    if (options.accountId != null) {
        Action(HiTechCloudMailIcon.Folder, stringResource(R.string.row_move_to), width, enabled) { selecting.label(LabelRequest(picked, LabelRequest.Mode.Move)) }
    }
    if (options.deletesForever) {
        Action(HiTechCloudMailIcon.Trash, stringResource(R.string.delete_forever), width, enabled) { selecting.deleteForever(picked) }
    } else {
        Action(HiTechCloudMailIcon.Trash, stringResource(R.string.move_to_trash), width, enabled) { selecting.act(BulkAction.Apply(ThreadAction.TRASH)) }
    }
    if (selectAll != null || options.canLabel || options.canSnooze || options.canReportSpam) {
        More(options, picked, selecting, width, enabled, selectAll)
    }
}

/** More: Label…, Snooze… and Report spam, where they apply. */
@Composable
private fun More(options: BulkOptions, picked: List<ThreadKey>, selecting: ListSelecting, width: Dp, enabled: Boolean, selectAll: Pair<String, () -> Unit>?) {
    val colors = HiTechCloudMailTheme.colors
    var open by remember { mutableStateOf(false) }
    Box {
        Action(HiTechCloudMailIcon.More, stringResource(R.string.more), width, enabled) { open = true }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = colors.surfaceRaised) {
            selectAll?.let { (text, run) ->
                MenuItem(text) {
                    open = false
                    run()
                }
            }
            if (options.canLabel) {
                MenuItem(stringResource(R.string.row_label)) {
                    open = false
                    selecting.label(LabelRequest(picked, LabelRequest.Mode.Label))
                }
            }
            if (options.canSnooze) {
                MenuItem(stringResource(R.string.swipe_snooze_more)) {
                    open = false
                    selecting.snooze()
                }
            }
            if (options.canReportSpam) {
                MenuItem(stringResource(R.string.report_spam), destructive = true) {
                    open = false
                    selecting.act(BulkAction.Apply(ThreadAction.SPAM))
                }
            }
        }
    }
}

@Composable
private fun MenuItem(text: String, destructive: Boolean = false, onClick: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    DropdownMenuItem(
        text = { Text(text, style = HiTechCloudMailTextStyle.Body.style, color = if (destructive) colors.accentRose else colors.textPrimary) },
        onClick = onClick,
    )
}

/** An icon only, faint while nothing is picked; its name is what TalkBack says. */
@Composable
private fun Action(icon: HiTechCloudMailIcon, label: String, width: Dp, enabled: Boolean, run: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    Box(
        Modifier
            .width(width)
            .height(ActionHeight)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = run)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, size = 22.dp, tint = if (enabled) colors.textPrimary else colors.textFaint)
    }
}

/** Up to six, so a little narrower than the thread's five. */
private val ActionWidth = 56.dp
private val CompactWidth = 44.dp
private val ActionHeight = 48.dp

/** The bar's height: an action and its insets. */
val SelectionActionBarHeight = ActionHeight + 8.dp
