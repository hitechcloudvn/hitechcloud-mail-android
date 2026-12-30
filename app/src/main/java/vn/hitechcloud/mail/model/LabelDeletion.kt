package vn.hitechcloud.mail.model

import vn.hitechcloud.mail.core.AccountKind
import vn.hitechcloud.mail.core.Label
import vn.hitechcloud.mail.core.ProtonPlace
import vn.hitechcloud.mail.core.RoleFolder

/**
 * What deleting one of an account's labels or folders does to the mail in it, which the question
 * says before and the toast after, as the Mac does (iOS: LabelDeletion).
 */
enum class LabelDeletion {
    /** A Gmail label: its mail stays. */
    GmailLabel,

    /** A JMAP label: its mail stays (the engine files what only that label held). */
    ServerLabel,

    /** A tag of an IMAP server, a keyword on its messages: they stay. */
    Tag,

    /** Proton Mail Bridge's: a label's mail stays, and a folder's stays in All Mail. */
    ProtonLabel,
    ProtonFolder,

    /** A folder of an IMAP or Microsoft account: the server deletes the mail in it too. */
    FolderWithMail;

    companion object {
        /**
         * Whether an account signed in to with a password is on Gmail's servers, where folders are
         * labels. The engine names no Trash or Sent of theirs, as it does of any other server's, so
         * a Gmail address read from another server is not taken for one. [roles]: those known once
         * the server has listed its folders.
         */
        fun isGmail(email: String, roles: List<RoleFolder>): Boolean =
            email.substringAfterLast('@').lowercase() in setOf("gmail.com", "googlemail.com") &&
                roles.all { it.serverLabelId == null }

        /** The labels an account with folders keeps the mail of: on Gmail's servers ([onGmail]), all of them. */
        fun keepingMail(labels: List<Label>, onGmail: Boolean): Map<String, LabelDeletion> = buildMap {
            for (label in labels) {
                when {
                    onGmail -> put(label.id, GmailLabel)
                    label.tag -> put(label.id, Tag)
                    label.proton == ProtonPlace.FOLDERS -> put(label.id, ProtonFolder)
                    label.proton != null -> put(label.id, ProtonLabel)
                }
            }
        }
    }
}

/**
 * What deleting the label or folder [labelId] does to the mail in it. A folder not known to keep
 * its mail is said to take it along: the server deletes both.
 */
fun AppState.deletionOf(labelId: String, accountId: String): LabelDeletion = when (account(accountId)?.kind) {
    AccountKind.GMAIL -> LabelDeletion.GmailLabel
    AccountKind.JMAP -> LabelDeletion.ServerLabel
    else -> labelsKeepingMail[accountId]?.get(labelId) ?: LabelDeletion.FolderWithMail
}
