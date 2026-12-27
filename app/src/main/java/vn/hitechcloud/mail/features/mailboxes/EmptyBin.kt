package vn.hitechcloud.mail.features.mailboxes

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.Mailbox
import vn.hitechcloud.mail.design.GroupCard
import vn.hitechcloud.mail.design.GroupRow
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.features.thread.FullAccessDialog
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.EmptyBinOutcome
import vn.hitechcloud.mail.model.ListingKey
import vn.hitechcloud.mail.model.binAccounts
import vn.hitechcloud.mail.model.emptyBin
import vn.hitechcloud.mail.model.grantFullAccessThenEmpty
import kotlinx.coroutines.launch

/**
 * Empty Trash or Empty Spam, at the top of the bin's list (iOS: EmptyBinButton): everything in
 * it is deleted from the server for good, every account's under its every-account list. Asked
 * first ([EmptyBinDialogs]).
 */
@Composable
fun EmptyBinButton(key: ListingKey, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = HiTechCloudMailTheme.colors
    GroupCard(modifier) {
        GroupRow(
            icon = HiTechCloudMailIcon.Trash,
            iconColor = colors.accentRose,
            title = stringResource(if (key.mailbox == Mailbox.Spam) R.string.empty_spam else R.string.empty_trash),
            divider = false,
            onClick = onClick,
            titleColor = colors.accentRose,
        )
    }
}

/**
 * Empty Trash or Spam as the Mac asks it, while [key] is set: a destructive confirmation
 * first, then, when a Gmail account needs its full mail access, the ask for it (Google's
 * page), after which the bin is emptied. [done] closes the confirmation.
 */
@Composable
fun EmptyBinDialogs(model: AppModel, state: AppState, key: ListingKey?, done: () -> Unit) {
    val scope = rememberCoroutineScope()
    // The bin waiting for an account's full mail access, and that account.
    var needsAccess by remember { mutableStateOf<Pair<ListingKey, String>?>(null) }
    fun empty(bin: ListingKey) {
        scope.launch {
            val outcome = model.emptyBin(bin)
            if (outcome is EmptyBinOutcome.NeedsFullAccess) needsAccess = bin to outcome.accountId
        }
    }
    if (key != null) {
        val colors = HiTechCloudMailTheme.colors
        val spam = key.mailbox == Mailbox.Spam
        val accounts = state.binAccounts(key).size
        val message = when {
            spam && accounts > 1 -> pluralStringResource(R.plurals.empty_spam_message_all, accounts, accounts)
            spam -> stringResource(R.string.empty_spam_message)
            accounts > 1 -> pluralStringResource(R.plurals.empty_trash_message_all, accounts, accounts)
            else -> stringResource(R.string.empty_trash_message)
        }
        AlertDialog(
            onDismissRequest = done,
            containerColor = colors.surfaceRaised,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = {
                Text(stringResource(if (spam) R.string.empty_spam_question else R.string.empty_trash_question), style = HiTechCloudMailTextStyle.Headline.style)
            },
            text = { Text(message, style = HiTechCloudMailTextStyle.Subhead.style) },
            confirmButton = {
                TextButton(onClick = {
                    done()
                    empty(key)
                }) {
                    Text(
                        stringResource(if (spam) R.string.empty_spam else R.string.empty_trash),
                        style = HiTechCloudMailTextStyle.BodyMedium.style,
                        color = colors.accentRose,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = done) {
                    Text(stringResource(R.string.cancel), style = HiTechCloudMailTextStyle.Body.style, color = colors.accent)
                }
            },
        )
    }
    needsAccess?.let { (bin, account) ->
        FullAccessDialog(
            grant = { model.grantFullAccessThenEmpty(bin, account) { again -> needsAccess = bin to again } },
            dismiss = { needsAccess = null },
        )
    }
}
