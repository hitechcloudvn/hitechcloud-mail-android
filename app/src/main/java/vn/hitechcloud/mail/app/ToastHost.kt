package vn.hitechcloud.mail.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.CatchUpResult
import vn.hitechcloud.mail.core.LeftBehind
import vn.hitechcloud.mail.core.MovedToDrafts
import vn.hitechcloud.mail.core.SentCopy
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.ToastView
import vn.hitechcloud.mail.design.text
import vn.hitechcloud.mail.features.mailboxes.title
import vn.hitechcloud.mail.features.selection.bulkRunning
import vn.hitechcloud.mail.features.selection.bulkSummary
import vn.hitechcloud.mail.features.selection.deletedManyForever
import vn.hitechcloud.mail.features.selection.icon
import vn.hitechcloud.mail.model.LabelDeletion
import vn.hitechcloud.mail.model.SnoozeTimeText
import vn.hitechcloud.mail.model.Toast
import vn.hitechcloud.mail.model.Words

/**
 * The toast the model shows, in words and with its glyph, and Undo when it offers one; Cancel
 * before it while an action on many conversations runs ([onCancel]).
 */
@Composable
fun ToastHost(toast: Toast, onUndo: () -> Unit, modifier: Modifier = Modifier, onCancel: () -> Unit = {}) {
    val (icon, text) = when (val what = toast.what) {
        is Toast.What.SenderSorted -> HiTechCloudMailIcon.Inbox to when (val category = what.category) {
            null -> stringResource(R.string.sender_sorted_automatic, what.name)
            else -> stringResource(if (what.onGmail) R.string.sender_sorted_gmail else R.string.sender_sorted, what.name, stringResource(category.title(what.style)))
        }
        is Toast.What.LabelCreated -> HiTechCloudMailIcon.Tag to stringResource(R.string.label_created, what.name)
        is Toast.What.MovedToLabel -> HiTechCloudMailIcon.Folder to stringResource(R.string.moved_to_label, what.name)
        is Toast.What.AccountTurnedOff -> HiTechCloudMailIcon.Power to stringResource(R.string.account_turned_off, what.email)
        is Toast.What.LabelDeleted -> HiTechCloudMailIcon.Tag to stringResource(
            when (what.deletion) {
                LabelDeletion.GmailLabel, LabelDeletion.ServerLabel, LabelDeletion.ProtonLabel -> R.string.label_deleted
                LabelDeletion.Tag -> R.string.tag_deleted
                LabelDeletion.ProtonFolder -> R.string.folder_deleted
                LabelDeletion.FolderWithMail -> R.string.folder_deleted_with_mail
            },
        )
        is Toast.What.Blocked -> HiTechCloudMailIcon.Ban to stringResource(R.string.sender_blocked, what.name)
        is Toast.What.SenderAccepted -> HiTechCloudMailIcon.Check to stringResource(R.string.gatekeeper_accepted, what.name)
        is Toast.What.SenderRefused -> HiTechCloudMailIcon.Ban to stringResource(R.string.gatekeeper_blocked, what.name)
        Toast.What.BlockNeedsConnection -> HiTechCloudMailIcon.WifiOff to stringResource(R.string.gatekeeper_offline)
        is Toast.What.Unblocked -> HiTechCloudMailIcon.Ban to stringResource(R.string.sender_unblocked, what.name)
        Toast.What.MarkedDone -> HiTechCloudMailIcon.Done to stringResource(R.string.marked_done)
        Toast.What.MovedToTrash -> HiTechCloudMailIcon.Trash to stringResource(R.string.moved_to_trash)
        Toast.What.ReportedSpam -> HiTechCloudMailIcon.Ban to stringResource(R.string.reported_as_spam)
        Toast.What.Restored -> HiTechCloudMailIcon.Done to stringResource(R.string.restored)
        Toast.What.MovedToInbox -> HiTechCloudMailIcon.Done to stringResource(R.string.moved_to_inbox)
        Toast.What.DeletedForever -> HiTechCloudMailIcon.Trash to stringResource(R.string.deleted_forever)
        is Toast.What.Snoozed -> (if (what.onlyIfNoReply) HiTechCloudMailIcon.Bell else HiTechCloudMailIcon.Clock) to stringResource(
            if (what.onlyIfNoReply) R.string.reminder_if_nobody_replies else R.string.snoozed_until,
            SnoozeTimeText.hint(what.untilMs),
        )
        Toast.What.Sending -> HiTechCloudMailIcon.Send to stringResource(R.string.sending)
        is Toast.What.MessageSent -> HiTechCloudMailIcon.Send to withCopyNote(stringResource(R.string.message_sent), what.copy)
        is Toast.What.WaitingForConnection -> HiTechCloudMailIcon.WifiOff to stringResource(
            if (what.kept) R.string.offline_sent_when_back else R.string.offline_keep_open,
        )
        is Toast.What.MaybeSent -> HiTechCloudMailIcon.Alert to maybeSent(what)
        is Toast.What.NotSent -> HiTechCloudMailIcon.Alert to
            stringResource(R.string.was_not_sent, quoted(what.subject)) + " " + whereNow(what.inDrafts)
        is Toast.What.SignedOutNotSent -> HiTechCloudMailIcon.Alert to stringResource(R.string.not_sent_signed_out, quoted(what.subject))
        is Toast.What.SentWaiting -> HiTechCloudMailIcon.Send to
            withCopyNote(stringResource(R.string.sent_which_was_waiting, quoted(what.subject)), what.copy)
        is Toast.What.LeftBehind -> HiTechCloudMailIcon.Alert to leftBehind(what.moved)
        is Toast.What.BackOnline -> HiTechCloudMailIcon.Send to backOnline(what.done)
        is Toast.What.ScheduledSent -> HiTechCloudMailIcon.Send to scheduledOutcome(what)
        is Toast.What.ScheduledMaybeSent, is Toast.What.ScheduledGone -> HiTechCloudMailIcon.Alert to scheduledOutcome(what)
        is Toast.What.ScheduledOutcomes -> HiTechCloudMailIcon.Alert to what.parts.map { scheduledOutcome(it) }.joinToString(" ")
        is Toast.What.Scheduled -> HiTechCloudMailIcon.Clock to stringResource(R.string.scheduled_for, Words.time(what.atMs))
        is Toast.What.Rescheduled -> HiTechCloudMailIcon.Clock to stringResource(R.string.rescheduled_for, Words.time(what.atMs))
        Toast.What.ScheduleCancelled -> HiTechCloudMailIcon.Clock to stringResource(R.string.schedule_cancelled)
        Toast.What.NoLongerScheduled -> HiTechCloudMailIcon.Alert to stringResource(R.string.no_longer_scheduled)
        Toast.What.BeingSent -> HiTechCloudMailIcon.Send to stringResource(R.string.being_sent_now)
        is Toast.What.StaysScheduled -> HiTechCloudMailIcon.Alert to stringResource(R.string.not_sent_stays_scheduled, quoted(what.subject))
        Toast.What.ScheduleNotSaved -> HiTechCloudMailIcon.WifiOff to stringResource(R.string.schedule_not_saved)
        is Toast.What.NotScheduled -> HiTechCloudMailIcon.Alert to stringResource(R.string.not_scheduled, quoted(what.subject))
        is Toast.What.DraftHeld -> if (what.why == null) {
            HiTechCloudMailIcon.WifiOff to stringResource(R.string.draft_held_offline)
        } else {
            HiTechCloudMailIcon.Alert to stringResource(R.string.draft_not_saved_because, what.why.text()) +
                if (what.kept) " " + whereNow(inDrafts = false) else ""
        }
        Toast.What.DraftGone -> HiTechCloudMailIcon.Alert to stringResource(R.string.draft_gone)
        Toast.What.FinishWriting -> HiTechCloudMailIcon.Alert to stringResource(R.string.finish_writing_first)
        is Toast.What.KeysAdded -> HiTechCloudMailIcon.Key to pluralStringResource(R.plurals.keys_added, what.count, what.count)
        is Toast.What.KeyAdded -> HiTechCloudMailIcon.Key to stringResource(R.string.key_added_for, what.address)
        is Toast.What.KeyFileSaved -> HiTechCloudMailIcon.Key to stringResource(R.string.key_file_saved, what.name)
        Toast.What.LinkCopied -> HiTechCloudMailIcon.Copy to stringResource(R.string.link_copied)
        Toast.What.LinkNotFound -> HiTechCloudMailIcon.Alert to stringResource(R.string.link_not_found)
        Toast.What.LinkNotUnderstood -> HiTechCloudMailIcon.Alert to stringResource(R.string.link_not_understood)
        is Toast.What.EmptyingBin -> HiTechCloudMailIcon.Trash to stringResource(R.string.emptying_bin, binName(what.spam))
        is Toast.What.BinAlreadyEmpty -> HiTechCloudMailIcon.Trash to stringResource(R.string.bin_already_empty, binName(what.spam))
        is Toast.What.BinEmptied -> HiTechCloudMailIcon.Trash to pluralStringResource(R.plurals.bin_emptied, what.count, what.count, binName(what.spam))
        is Toast.What.BinNotEmptied -> HiTechCloudMailIcon.Alert to stringResource(R.string.bin_not_emptied, binName(what.spam))
        is Toast.What.FilterSaved -> HiTechCloudMailIcon.Sort to stringResource(if (what.isNew) R.string.filters_created else R.string.filters_saved)
        is Toast.What.FilterDone -> HiTechCloudMailIcon.Sort to pluralStringResource(R.plurals.filters_done, what.count, what.count)
        Toast.What.FilterNotApplied -> HiTechCloudMailIcon.Alert to stringResource(R.string.filters_not_applied)
        Toast.What.FilterDeleted -> HiTechCloudMailIcon.Trash to stringResource(R.string.filters_deleted)
        Toast.What.FilterNotSaved -> HiTechCloudMailIcon.Alert to stringResource(R.string.filters_not_saved)
        is Toast.What.BulkRunning -> what.action.icon to bulkRunning(what)
        is Toast.What.BulkDone -> when {
            what.failed > 0 -> HiTechCloudMailIcon.Alert
            what.undoing -> HiTechCloudMailIcon.Undo
            else -> what.action.icon
        } to bulkSummary(what)
        is Toast.What.DeletedManyForever -> (if (what.failed > 0) HiTechCloudMailIcon.Alert else HiTechCloudMailIcon.Trash) to deletedManyForever(what)
        is Toast.What.SelectedFirst -> HiTechCloudMailIcon.Check to pluralStringResource(R.plurals.selected_the_first, what.count, what.count)
    }
    ToastView(
        icon,
        text,
        modifier,
        iconTint = if (icon == HiTechCloudMailIcon.WifiOff) HiTechCloudMailTheme.colors.accentAmber else HiTechCloudMailTheme.colors.textSecondary,
        action = if (toast.hasUndo) stringResource(R.string.undo) else null,
        onAction = onUndo,
        countdown = toast.countdown,
        cancel = if (toast.cancel != null) stringResource(R.string.cancel) else null,
        onCancel = onCancel,
        progress = toast.progress,
        isWorking = (toast.what as? Toast.What.FilterSaved)?.applying == true,
    )
}

/** Trash or Spam, as Empty Trash's and Empty Spam's toasts name it. */
@Composable
private fun binName(spam: Boolean): String = stringResource(if (spam) R.string.mailbox_spam else R.string.mailbox_trash)

/** What became of due messages, of one kind. */
@Composable
private fun scheduledOutcome(what: Toast.What): String = when (what) {
    is Toast.What.ScheduledSent -> withCopyNote(pluralStringResource(R.plurals.scheduled_sent, what.count, what.count), what.copy)
    is Toast.What.ScheduledMaybeSent -> pluralStringResource(R.plurals.scheduled_maybe_sent, what.count, what.count)
    is Toast.What.ScheduledGone -> stringResource(R.string.scheduled_gone, quoted(what.subject))
    is Toast.What.MaybeSent -> maybeSent(what)
    else -> ""
}

@Composable
private fun maybeSent(what: Toast.What.MaybeSent): String =
    stringResource(R.string.may_already_be_sent, quoted(what.subject)) + " " + whereNow(what.inDrafts)

/** A subject in quotes, shortened as the Mac shortens it; "A message" without one. */
@Composable
private fun quoted(subject: String): String {
    val trimmed = subject.trim()
    if (trimmed.isEmpty()) return stringResource(R.string.a_message)
    val short = if (trimmed.codePointCount(0, trimmed.length) > 40) {
        trimmed.substring(0, trimmed.offsetByCodePoints(0, 39)) + "…"
    } else {
        trimmed
    }
    return stringResource(R.string.quoted_subject, short)
}

/** Where a message that was not sent is now. */
@Composable
private fun whereNow(inDrafts: Boolean): String = stringResource(if (inDrafts) R.string.it_is_in_drafts else R.string.it_is_kept_here)

/** What an earlier run left, and where it is now. */
@Composable
private fun leftBehind(moved: MovedToDrafts): String {
    val subject = quoted(moved.subject)
    val why = when (moved.why) {
        LeftBehind.MAYBE_SENT -> stringResource(R.string.may_already_be_sent, subject)
        LeftBehind.REFUSED -> stringResource(R.string.was_not_sent, subject)
        LeftBehind.WRITING -> stringResource(R.string.still_being_written, subject)
        LeftBehind.UNSCHEDULED -> stringResource(R.string.quit_before_keeping, subject)
    }
    return why + " " + whereNow(moved.inDrafts)
}

/** Back online: what waited went, or what went to Drafts instead. */
@Composable
private fun backOnline(done: CatchUpResult): String {
    done.movedToDrafts.firstOrNull()?.let { first ->
        val subject = quoted(first.subject)
        val what = if (first.why == LeftBehind.MAYBE_SENT) {
            stringResource(R.string.back_online_may_be_sent, subject)
        } else {
            stringResource(R.string.back_online_not_sent, subject)
        }
        return what + " " + whereNow(first.inDrafts)
    }
    val sent = done.sent.toInt()
    if (sent <= 0) return stringResource(R.string.back_online)
    return withCopyNote(pluralStringResource(R.plurals.back_online_sent, sent, sent), done.sentCopy)
}

/**
 * [said] (that mail went), and a quiet note when its copy is not in Sent yet: kept on this
 * phone to be filed later, or not confirmed. Nothing more where the provider files it (Gmail,
 * Microsoft, JMAP) or the copy is there. As the Mac's `with_copy_note`.
 */
@Composable
private fun withCopyNote(said: String, copy: SentCopy?): String = when (copy) {
    SentCopy.SAVED_LOCALLY -> said + " " + stringResource(R.string.sent_copy_later)
    SentCopy.UNCONFIRMED -> said + " " + stringResource(R.string.sent_copy_unconfirmed)
    SentCopy.PROVIDER_MANAGED, SentCopy.CONFIRMED, null -> said
}
