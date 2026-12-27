package vn.hitechcloud.mail.features.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.Account
import vn.hitechcloud.mail.core.AccountKind
import vn.hitechcloud.mail.core.Alias
import vn.hitechcloud.mail.design.GroupCard
import vn.hitechcloud.mail.design.GroupFootnote
import vn.hitechcloud.mail.design.Icon
import vn.hitechcloud.mail.design.ListRow
import vn.hitechcloud.mail.design.ListRowValue
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.NoticeRow
import vn.hitechcloud.mail.design.SheetLeading
import vn.hitechcloud.mail.model.AddressSignature
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.addressSignature
import vn.hitechcloud.mail.model.alias
import vn.hitechcloud.mail.model.importGmailSignature
import vn.hitechcloud.mail.model.loadSignatures
import vn.hitechcloud.mail.model.setAddressSignature
import kotlinx.coroutines.launch

/**
 * 08 · Settings · Address (iOS: AddressView): one address an account sends from. Sending says
 * how Gmail sends it (itself or through the address's own server), where replies go and whether
 * new messages start from it, with a warning (the app's callout) when its mail may be treated as
 * spam. Signature chooses what its mail starts with: for an alias the account's default, none or
 * one of the account's signatures; for the account's own address, the account's default. Gmail's
 * own signature for it can be taken in.
 */
@Composable
fun AddressScreen(model: AppModel, state: AppState, accountId: String, address: String, onBack: () -> Unit) {
    val account = state.account(accountId) ?: return
    val alias = account.alias(address)
    val signatures = state.signatures[accountId]
    /** What its mail starts with; null until it is read. */
    var choice by remember { mutableStateOf<AddressSignature?>(null) }
    LaunchedEffect(signatures) {
        if (signatures == null) model.loadSignatures(accountId)
        model.state.value.account(accountId)?.let { choice = model.addressSignature(address, it) }
    }
    SettingsScreen(address, SheetLeading.Back, onBack) {
        Sending(account, alias)
        SignatureChoices(model, state, account, alias, address, choice) { choice = it }
    }
}

@Composable
private fun Sending(account: Account, alias: Alias?) {
    val context = LocalContext.current
    val colors = HiTechCloudMailTheme.colors
    val gmail = account.kind == AccountKind.GMAIL
    val replyTo = alias?.replyTo ?: account.replyTo
    if (!gmail && replyTo.isEmpty()) return
    SettingsHeader(stringResource(R.string.sending_header))
    GroupCard {
        if (gmail) {
            ListRow(stringResource(R.string.sent_by), divider = false) {
                ListRowValue(alias?.relay?.ifEmpty { null } ?: stringResource(R.string.provider_gmail))
            }
        }
        if (alias != null && alias.unaligned) {
            // The app's callout, in amber: its mail may be treated as spam.
            NoticeRow(
                HiTechCloudMailIcon.Alert, colors.accentAmber,
                stringResource(R.string.unaligned_warning, alias.address.substringAfterLast('@')),
                divider = true,
            )
        }
        if (replyTo.isNotEmpty()) {
            ListRow(stringResource(R.string.replies_go_to), divider = gmail) { ListRowValue(replyTo) }
        }
        if (alias?.gmailDefault == true) {
            ListRow(stringResource(R.string.new_messages)) { ListRowValue(stringResource(R.string.start_from_it)) }
        }
        if (gmail) {
            ListRow(stringResource(R.string.open_gmail_settings), icon = HiTechCloudMailIcon.Settings, titleColor = colors.accent, onClick = {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(gmailSendAs(account))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: ActivityNotFoundException) {
                }
            })
        }
    }
}

@Composable
private fun SignatureChoices(
    model: AppModel,
    state: AppState,
    account: Account,
    alias: Alias?,
    address: String,
    choice: AddressSignature?,
    setChoice: (AddressSignature?) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val signatures = state.signatures[account.id].orEmpty()
    val offersGmail = account.kind == AccountKind.GMAIL && (alias?.gmailSignature ?: account.gmailSignature)

    @Composable
    fun option(title: String, option: AddressSignature, value: String? = null, first: Boolean = false) {
        val chosen = choice == option
        ListRow(
            title,
            divider = !first,
            modifier = Modifier.semantics { selected = chosen },
            onClick = {
                if (!chosen) {
                    val before = choice
                    setChoice(option)
                    scope.launch {
                        val now = model.state.value.account(account.id) ?: return@launch
                        if (!model.setAddressSignature(option, address, now)) setChoice(before)
                    }
                }
            },
        ) {
            if (value != null) ListRowValue(value)
            if (chosen) Icon(HiTechCloudMailIcon.Check, size = 18.dp, tint = HiTechCloudMailTheme.colors.accent)
        }
    }

    SettingsHeader(stringResource(R.string.signature_header))
    GroupCard {
        if (alias != null) {
            option(stringResource(R.string.account_default), AddressSignature.AccountDefault, value = signatures.firstOrNull { it.isDefault }?.displayName(), first = true)
        }
        option(stringResource(R.string.no_signature), AddressSignature.None, first = alias == null)
        for (signature in signatures) option(signature.displayName(), AddressSignature.Signature(signature.id))
        if (offersGmail) {
            ListRow(stringResource(R.string.use_gmail_signature), icon = HiTechCloudMailIcon.Plus, titleColor = HiTechCloudMailTheme.colors.accent, onClick = {
                scope.launch {
                    model.importGmailSignature(address, account.id)
                    model.state.value.account(account.id)?.let { setChoice(model.addressSignature(address, it)) }
                }
            })
        }
    }
    GroupFootnote(
        stringResource(
            when {
                alias == null -> R.string.own_address_signature_footnote
                offersGmail -> R.string.alias_signature_gmail_footnote
                else -> R.string.alias_signature_footnote
            },
        ),
    )
}
