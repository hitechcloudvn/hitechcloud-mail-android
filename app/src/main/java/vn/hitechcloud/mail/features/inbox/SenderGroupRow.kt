package vn.hitechcloud.mail.features.inbox

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.Authenticity
import vn.hitechcloud.mail.core.ThreadRow
import vn.hitechcloud.mail.design.AccountStripeWidth
import vn.hitechcloud.mail.design.Icon
import vn.hitechcloud.mail.design.LocalAccountStripes
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.SenderAvatar
import vn.hitechcloud.mail.design.weighted
import vn.hitechcloud.mail.features.mailboxes.RowMenuItem
import vn.hitechcloud.mail.features.mailboxes.ThreadRowMenu
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.MailDate
import vn.hitechcloud.mail.model.SenderGroupRef
import vn.hitechcloud.mail.model.groupPerson
import vn.hitechcloud.mail.model.hasOlderMail

/**
 * A group's row: the Thread Row with the avatar and name of whom its conversations are with,
 * how many there are, and the subjects of the newest two. It opens the group, and does nothing
 * to the mail.
 */
@Composable
internal fun SenderGroupRow(
    state: AppState,
    ref: SenderGroupRef,
    threads: List<ThreadRow>,
    onClick: (() -> Unit)?,
    items: List<RowMenuItem>,
) {
    val colors = HiTechCloudMailTheme.colors
    val newest = threads[0]
    val more = state.hasOlderMail(ref)
    val person = groupPerson(ref.sender, threads)
    val unread = threads.any { it.unread }
    val unreadText = stringResource(R.string.unread)
    val opens = stringResource(R.string.group_opens_list)
    val count = "${threads.size}" + if (more) "+" else ""
    val spoken = if (more) stringResource(R.string.group_or_more, threads.size) else count
    val account = threads.map { it.accountId ?: ref.key.accountId }.toSet().singleOrNull()
    val stripe = if (ref.key.isEveryAccount) LocalAccountStripes.current[account] else null
    val inset = LocalListInset.current
    var menuOpen by remember { mutableStateOf(false) }
    val actions = rowActions(items, emptyList())
    Box(
        Modifier
            .fillMaxWidth()
            .then(
                if (stripe == null) Modifier
                else Modifier.drawWithContent {
                    drawContent()
                    drawRect(stripe, size = Size(AccountStripeWidth.toPx(), size.height))
                },
            )
            .background(colors.bgList)
            .padding(horizontal = inset)
            .then(
                if (onClick == null) Modifier
                else Modifier.combinedClickable(
                    onClickLabel = opens,
                    onClick = onClick,
                    onLongClick = if (items.isEmpty()) null else ({ menuOpen = true }),
                ),
            )
            .semantics(mergeDescendants = true) {
                if (unread) stateDescription = unreadText
                if (actions.isNotEmpty()) customActions = actions
            },
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            val vouched = newest.senderAddress.equals(ref.sender, ignoreCase = true)
            SenderAvatar(person.name, person.address, authenticity = if (vouched) newest.authenticity else Authenticity.UNKNOWN)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(person.name, style = HiTechCloudMailTextStyle.Sender.style.weighted(unread), color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                        Text(count, style = HiTechCloudMailTextStyle.Caption.style, color = colors.textTertiary, modifier = Modifier.clearAndSetSemantics { contentDescription = spoken })
                        Icon(HiTechCloudMailIcon.Next, size = 14.dp, tint = colors.textTertiary)
                    }
                    Text(MailDate.short(newest.timestampMs, stringResource(R.string.yesterday)), style = HiTechCloudMailTextStyle.Footnote.style.weighted(unread), color = if (unread) colors.accent else colors.textTertiary)
                }
                val none = stringResource(R.string.no_subject)
                Text(newest.subject.ifEmpty { none }, style = HiTechCloudMailTextStyle.SubheadMedium.style.weighted(newest.unread), color = if (newest.unread) colors.textPrimary else colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(threads[1].subject.ifEmpty { none }, style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (items.isNotEmpty()) ThreadRowMenu(menuOpen, { menuOpen = false }, items)
    }
}
