package vn.hitechcloud.mail.design

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.Authenticity
import vn.hitechcloud.mail.core.ThreadRow
import vn.hitechcloud.mail.model.DraftPreview
import vn.hitechcloud.mail.model.MailDate
import vn.hitechcloud.mail.model.RowPeople
import vn.hitechcloud.mail.model.SenderWords
import vn.hitechcloud.mail.model.namesSomeone
import vn.hitechcloud.mail.model.shownSender

/**
 * Rows narrower than a phone's (a foldable's list beside the thread, 300 dp): the pill after
 * the sender is left out rather than squeezing the sender's name (iOS: ThreadRow's
 * ViewThatFits).
 */
val LocalRowsAreNarrow = staticCompositionLocalOf { false }

/** Settings › Appearance › Subject on its own line: the subject over two lines of the message, else beside its start. */
val LocalSubjectOwnLine = staticCompositionLocalOf { true }

/**
 * Settings › Appearance › Account colors: each account's colour for its rows in a list of
 * several accounts, by account id; empty while the switch is off or with one account.
 */
val LocalAccountStripes = staticCompositionLocalOf<Map<String, Color>> { emptyMap() }

/** The addresses each account sends from, by account id, for the rows that name the user "Me". */
val LocalOwnAddresses = staticCompositionLocalOf<Map<String, List<String>>> { emptyMap() }

/**
 * A pill a list puts on its rows (Drafts' "Draft"), in place of the thread's label; with
 * [icon], a mailbox's glyph in the dot's place (where a search result is).
 */
data class RowPill(val name: String, val dot: Color, val icon: HiTechCloudMailIcon? = null)

/**
 * The kit's Thread Row: avatar (the sender's picture once found), sender, count and label,
 * time, then the subject on its own line and two lines of the latest message (Subject=Own
 * line), or the subject and the start of the message side by side on one line
 * (Subject=Beside), as [LocalSubjectOwnLine] says. [labels] are the thread's own labels by name
 * (the first one shows, its dot in [labelDot], the label's colour, else the accent); [pill]
 * takes their place; [time] replaces the date (when a snoozed
 * thread comes back); [ownCopies]: listed in Sent or Drafts, the account's own copies, which
 * show the user's picture. In Drafts ([inDrafts]) the lines show only what was written,
 * without the message it quotes. It names up to two people and counts the rest ([RowPeople]),
 * by the addresses [accountId]'s account sends from, and outside Drafts a conversation whose
 * latest message was never sent has "Draft" in its label's place. One element for TalkBack, unread as its state.
 *
 * [onLongClick] opens the row's menu (a mailbox's list), and [actions] are what TalkBack
 * offers on the row (its swipes and its menu).
 *
 * In a list beside the thread (tablet, foldable), [isSelected] says whether it is the thread
 * shown there: that one sits on a rounded surface/selected, [inset] in from the list's sides
 * (Figma: iOS/Thread Row · Selected), selected as its state too. Null on the phone.
 *
 * While threads are being selected, [check] says whether this one is: a picked row has the
 * check in its avatar's place and sits on the same surface, selected as its state; null
 * otherwise. Shift held as it is clicked (a tablet's mouse or keyboard) runs
 * [onShiftClick] instead of [onClick], when given.
 *
 * [stripe], in a list of several accounts with Account colors on, is the row's account's
 * colour: a bar down the row's left edge, its whole height, so one account's rows read as
 * one bar (iOS: ThreadRow's accountStripe).
 *
 * A conversation whose latest message came marked as of high importance has a red "!" before
 * its subject ([UrgentMark]).
 *
 * An unread row is in heavier type, its time in the accent. A tap on the avatar runs
 * [onAvatarClick] (it picks the thread), and [onStar] puts the star at the row's end; both are
 * among [actions] for TalkBack, as Select and Star.
 *
 * [title] takes the names' place (Scheduled's "To: Ana"), the faces staying theirs. Without
 * [onClick] it is only shown (the mail a filter catches), on whatever is under it.
 */
@Composable
fun ThreadRowView(
    row: ThreadRow,
    onClick: (() -> Unit)?,
    accountId: String? = row.accountId,
    labels: List<String> = emptyList(),
    labelDot: Color? = null,
    pill: RowPill? = null,
    time: String? = null,
    inDrafts: Boolean = false,
    isSelected: Boolean? = null,
    inset: Dp = 0.dp,
    ownCopies: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    actions: List<CustomAccessibilityAction> = emptyList(),
    check: Boolean? = null,
    onShiftClick: (() -> Unit)? = null,
    stripe: Color? = null,
    title: String? = null,
    onAvatarClick: (() -> Unit)? = null,
    onStar: (() -> Unit)? = null,
) {
    val colors = HiTechCloudMailTheme.colors
    val unreadText = stringResource(R.string.unread)
    val snippet = if (inDrafts) DraftPreview.ownPart(row.snippet) else row.snippet
    val words = SenderWords(
        me = stringResource(R.string.sender_me),
        draft = stringResource(R.string.draft),
        unknownSender = stringResource(R.string.unknown_sender),
    )
    // In Drafts, a draft that names no one yet says "Draft", without the pill that says it again.
    val unnamedDraft = inDrafts && !row.namesSomeone(words)
    val own = LocalOwnAddresses.current[accountId].orEmpty()
    val people = remember(row, ownCopies, own) { RowPeople.of(row, recipients = ownCopies, own = own) }
    val sender = title ?: people?.names(words.me) ?: row.shownSender(inDrafts, words)
    val more = if (title == null) people?.more ?: 0 else 0
    val senderSaid = if (more > 0) pluralStringResource(R.plurals.row_more_people, more, sender, more) else sender
    val highlight = RoundedCornerShape(16.dp)
    val starRoom = if (onStar == null) 0.dp else StarTarget - 16.dp
    // Picked while selecting, else the thread shown beside the list.
    val selectedNow = check ?: isSelected
    // Whether Shift was held as the row was last pressed (a click says nothing of it).
    val shift = remember { ShiftHeld() }
    Box(
        Modifier
            .fillMaxWidth()
            // Over the row, picked or not; nothing for TalkBack to read.
            .then(
                if (stripe == null) Modifier
                else Modifier.drawWithContent {
                    drawContent()
                    drawRect(stripe, size = Size(AccountStripeWidth.toPx(), size.height))
                },
            )
            .then(if (onClick == null) Modifier else Modifier.background(colors.bgList))
            .padding(horizontal = inset)
            // The phone's rows keep their square press.
            .then(
                if (selectedNow == null) Modifier
                else Modifier.clip(highlight).background(if (selectedNow) colors.surfaceSelected else Color.Transparent, highlight),
            )
            .then(if (onShiftClick == null) Modifier else Modifier.pointerInput(Unit) { shift.follow(this) })
            .then(
                if (onClick == null) Modifier
                else Modifier.combinedClickable(
                    onClick = { if (shift.held && onShiftClick != null) onShiftClick() else onClick() },
                    onLongClick = onLongClick,
                ),
            )
            .semantics(mergeDescendants = true) {
                if (row.unread) stateDescription = unreadText
                if (selectedNow != null) selected = selectedNow
                if (actions.isNotEmpty()) customActions = actions
            },
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            AnimatedContent(
                targetState = check == true,
                // TalkBack picks the row with its Select action, or the row itself while selecting.
                modifier = Modifier.clearAndSetSemantics {}.then(
                    if (onAvatarClick == null) Modifier else Modifier.clip(CircleShape).clickable(onClick = onAvatarClick),
                ),
                transitionSpec = { (fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.8f)) togetherWith fadeOut(tween(150)) },
                label = "check",
            ) { picked ->
                if (picked) SelectionCheck() else RowFaces(row, if (title == null) sender else "", people, ownCopies)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // The sender, the count and the pill take what the time leaves.
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(sender, style = HiTechCloudMailTextStyle.Sender.style.weighted(row.unread), color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false).then(if (more > 0) Modifier.clearAndSetSemantics { this.text = AnnotatedString(senderSaid) } else Modifier))
                        if (more > 0) {
                            Text("+$more", style = HiTechCloudMailTextStyle.Caption.style, color = colors.textTertiary, modifier = Modifier.clearAndSetSemantics {})
                        }
                        if (row.messageCount > 1u) {
                            Text("${row.messageCount}", style = HiTechCloudMailTextStyle.Caption.style, color = colors.textTertiary)
                        }
                        // Never sent: said in every list but Drafts, whose rows all are.
                        val draft = row.draft && !inDrafts
                        val narrow = LocalRowsAreNarrow.current
                        if (draft) {
                            if (narrow) {
                                Icon(HiTechCloudMailIcon.Draft, Modifier.clearAndSetSemantics { this.text = AnnotatedString(words.draft) }, size = 14.dp, tint = colors.textTertiary)
                            } else {
                                LabelPill(words.draft, icon = HiTechCloudMailIcon.Draft)
                            }
                        }
                        when {
                            narrow -> Unit
                            pill != null -> if (!unnamedDraft) LabelPill(pill.name, dot = pill.dot, icon = pill.icon)
                            !draft && labels.isNotEmpty() -> LabelPill(labels.first(), dot = labelDot ?: colors.accent)
                        }
                    }
                    Text(
                        time ?: MailDate.short(row.timestampMs, stringResource(R.string.yesterday)),
                        style = HiTechCloudMailTextStyle.Footnote.style.weighted(row.unread),
                        color = if (row.unread) colors.accent else colors.textTertiary,
                    )
                }
                if (LocalSubjectOwnLine.current) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (row.urgent) UrgentMark()
                        Text(
                            row.subject.ifEmpty { stringResource(R.string.no_subject) },
                            style = HiTechCloudMailTextStyle.SubheadMedium.style.weighted(row.unread),
                            color = if (row.unread) colors.textPrimary else colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (row.hasAttachments == true) {
                            Icon(HiTechCloudMailIcon.Clip, size = 14.dp, tint = colors.textTertiary)
                        }
                    }
                    Text(snippet, style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(end = starRoom))
                } else {
                    Row(Modifier.padding(end = starRoom), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (row.urgent) UrgentMark()
                        Text(
                            row.subject.ifEmpty { stringResource(R.string.no_subject) },
                            style = HiTechCloudMailTextStyle.SubheadMedium.style.weighted(row.unread),
                            color = if (row.unread) colors.textPrimary else colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            // At most 200 dp, so the start of the message shows after it.
                            modifier = Modifier.widthIn(max = 200.dp),
                        )
                        if (row.hasAttachments == true) {
                            Icon(HiTechCloudMailIcon.Clip, size = 14.dp, tint = colors.textTertiary)
                        }
                        Text(snippet, style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        if (onStar != null) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .clearAndSetSemantics {}
                    .clip(CircleShape)
                    .clickable(onClick = onStar)
                    .size(StarTarget),
                contentAlignment = Alignment.Center,
            ) {
                Icon(HiTechCloudMailIcon.Star, size = 20.dp, tint = if (row.starred) colors.accentAmber else colors.textFaint)
            }
        }
    }
}

/** The red "!" before a subject: the sender marked the message as of high importance. */
@Composable
internal fun UrgentMark(modifier: Modifier = Modifier, size: Dp = 14.dp) {
    val label = stringResource(R.string.high_importance)
    Icon(HiTechCloudMailIcon.Urgent, modifier.clearAndSetSemantics { this.text = AnnotatedString(label) }, size = size, tint = HiTechCloudMailTheme.colors.accentRose)
}

/** A row's words: heavier while the thread is unread. */
internal fun TextStyle.weighted(unread: Boolean): TextStyle = copy(fontWeight = if (unread) FontWeight.SemiBold else FontWeight.Normal)

/**
 * The row's avatar: the first person it names in front of the second, in one avatar's room,
 * parted by a ring; the sender's alone on a row that names no one yet. Only the latest
 * message's sender is vouched for by the row: anyone else's picture comes as unknown.
 */
@Composable
private fun RowFaces(row: ThreadRow, sender: String, people: RowPeople?, ownCopies: Boolean) {
    val address = row.senderAddress.orEmpty().trim()

    @Composable
    fun face(one: RowPeople.Named, size: Dp) {
        val isSender = one.person.address.trim().equals(address, ignoreCase = true)
        SenderAvatar(
            name = one.person.name.trim(), address = one.person.address.trim(),
            authenticity = if (isSender) row.authenticity else Authenticity.UNKNOWN,
            ownCopy = ownCopies && (isSender || one.isOwn),
            size = size,
        )
    }
    val faces = people?.faces.orEmpty()
    when (faces.size) {
        0 -> SenderAvatar(name = sender, address = address, authenticity = row.authenticity, ownCopy = ownCopies)
        1 -> face(faces[0], AvatarSize)
        else -> Box(Modifier.size(AvatarSize)) {
            face(faces[1], StackedFaceSize)
            Box(
                Modifier.align(Alignment.BottomEnd).offset(StackedFaceRing, StackedFaceRing)
                    .background(HiTechCloudMailTheme.colors.bgList, CircleShape).padding(StackedFaceRing),
            ) { face(faces[0], StackedFaceSize) }
        }
    }
}

/** Each of two faces in one avatar's room (three quarters of it), and the ring between them, as on the Mac. */
private val StackedFaceSize = 30.dp
private val StackedFaceRing = 1.5.dp

/** The avatar's size, and the check's in its place. */
internal val AvatarSize = 40.dp

/** The star's target at the row's end. */
private val StarTarget = 48.dp

/** The account colour's bar at the row's left edge: narrower than the Mac's 4, beside the phone's edge. */
internal val AccountStripeWidth = 3.dp

/** Follows the presses on a row, keeping whether Shift was held at the last one. */
private class ShiftHeld {
    var held = false
        private set

    suspend fun follow(scope: PointerInputScope) = scope.awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            if (event.type == PointerEventType.Press) held = event.keyboardModifiers.isShiftPressed
        }
    }
}
