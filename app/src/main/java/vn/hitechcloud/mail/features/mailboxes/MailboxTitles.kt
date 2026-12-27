package vn.hitechcloud.mail.features.mailboxes

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.role
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.Mailbox
import vn.hitechcloud.mail.core.SharedRole
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.features.inbox.title
import vn.hitechcloud.mail.model.InboxSplit
import vn.hitechcloud.mail.model.SharedFolder

// How a mailbox reads in Mailboxes and at the top of its list (iOS: Mailbox+Display.swift):
// its name and kit icon, as the Mac's sidebar names and draws them.

/** The mailbox's name: its own, or for a label, [labelName]. */
@Composable
fun Mailbox.title(labelName: String? = null): String = when (this) {
    Mailbox.Inbox -> stringResource(R.string.inbox)
    is Mailbox.Split, Mailbox.Priority, Mailbox.Other -> stringResource(InboxSplit.of(this).title)
    Mailbox.Starred -> stringResource(R.string.mailbox_starred)
    Mailbox.Important -> stringResource(R.string.mailbox_important)
    Mailbox.Snoozed -> stringResource(R.string.mailbox_snoozed)
    Mailbox.Reminders -> stringResource(R.string.mailbox_reminders)
    Mailbox.Drafts -> stringResource(R.string.mailbox_drafts)
    Mailbox.Sent -> stringResource(R.string.mailbox_sent)
    Mailbox.Done -> stringResource(R.string.mailbox_done)
    Mailbox.AllMail -> stringResource(R.string.mailbox_all_mail)
    Mailbox.Spam -> stringResource(R.string.mailbox_spam)
    Mailbox.Trash -> stringResource(R.string.mailbox_trash)
    is Mailbox.Label -> labelName.orEmpty()
}

/** The kit's glyph for the mailbox. */
val Mailbox.icon: HiTechCloudMailIcon
    get() = when (this) {
        Mailbox.Inbox -> HiTechCloudMailIcon.Inbox
        is Mailbox.Split, Mailbox.Priority, Mailbox.Other -> InboxSplit.of(this).icon
        Mailbox.Starred -> HiTechCloudMailIcon.Star
        Mailbox.Important -> HiTechCloudMailIcon.Activity
        Mailbox.Snoozed -> HiTechCloudMailIcon.Clock
        Mailbox.Reminders -> HiTechCloudMailIcon.Bell
        Mailbox.Drafts -> HiTechCloudMailIcon.Draft
        Mailbox.Sent -> HiTechCloudMailIcon.Send
        Mailbox.Done -> HiTechCloudMailIcon.Done
        Mailbox.AllMail -> HiTechCloudMailIcon.Archive
        Mailbox.Spam -> HiTechCloudMailIcon.Ban
        Mailbox.Trash -> HiTechCloudMailIcon.Trash
        is Mailbox.Label -> HiTechCloudMailIcon.Tag
    }

/** An inbox category's glyph, or the inbox's own (null). */
private val InboxSplit?.icon: HiTechCloudMailIcon
    get() = when (this) {
        null -> HiTechCloudMailIcon.Inbox
        InboxSplit.IMPORTANT -> HiTechCloudMailIcon.Zap
        InboxSplit.PRIMARY -> HiTechCloudMailIcon.Users
        InboxSplit.UPDATES -> HiTechCloudMailIcon.Bell
        InboxSplit.PROMOTIONS -> HiTechCloudMailIcon.Tag
        InboxSplit.OTHER -> HiTechCloudMailIcon.Archive
    }

/** A shared mailbox's folder's icon: its job's, else a folder's. */
val SharedFolder.icon: HiTechCloudMailIcon
    get() = when (role) {
        SharedRole.INBOX -> HiTechCloudMailIcon.Inbox
        SharedRole.SENT -> Mailbox.Sent.icon
        SharedRole.DRAFTS -> Mailbox.Drafts.icon
        SharedRole.TRASH -> Mailbox.Trash.icon
        SharedRole.SPAM -> Mailbox.Spam.icon
        SharedRole.ARCHIVE -> HiTechCloudMailIcon.Archive
        null -> HiTechCloudMailIcon.Folder
    }
