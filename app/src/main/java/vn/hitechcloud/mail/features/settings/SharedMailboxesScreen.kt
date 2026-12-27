package vn.hitechcloud.mail.features.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.design.SheetLeading
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.addSharedMailbox
import vn.hitechcloud.mail.model.removeSharedMailbox

/**
 * Settings › an account › Shared mailboxes (iOS: SharedMailboxesView): the Microsoft 365
 * mailboxes opened with the account's own sign-in. Microsoft is asked before one is added; what
 * it refuses shows under the field.
 */
@Composable
fun SharedMailboxesScreen(model: AppModel, state: AppState, accountId: String, onBack: () -> Unit) {
    val account = state.account(accountId) ?: return
    SettingsScreen(stringResource(R.string.shared_mailboxes), SheetLeading.Back, onBack) {
        AddressListEditor(
            addresses = account.sharedMailboxes,
            placeholder = "support@example.com",
            footnote = stringResource(R.string.shared_mailboxes_footnote),
            removeName = stringResource(R.string.shared_mailbox_remove),
            addingTitle = stringResource(R.string.imap_checking),
            add = { model.addSharedMailbox(it, accountId) },
            remove = { model.removeSharedMailbox(it, accountId) },
        )
    }
}
