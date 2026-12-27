package vn.hitechcloud.mail.features.blocking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.design.GlassIconButton
import vn.hitechcloud.mail.design.GroupCard
import vn.hitechcloud.mail.design.NavTitle
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.SectionHeader
import vn.hitechcloud.mail.features.inbox.ChromeRow
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.displayName

/**
 * 12 · Blocked senders (iOS: BlockedSendersView): each account's blocked addresses with
 * Unblock, confirmed first. Settings opens it. [onShow] reads the lists as it opens.
 */
@Composable
fun BlockedSendersScreen(state: AppState, onShow: () -> Unit, onUnblock: (address: String, accountId: String) -> Unit, onBack: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    /** The sender whose Unblock was tapped, until it is confirmed: their address and account. */
    var unblocking by remember { mutableStateOf<Pair<String, String>?>(null) }
    LaunchedEffect(Unit) { onShow() }

    Column(Modifier.fillMaxSize().background(colors.surfaceRaised).statusBarsPadding()) {
        ChromeRow(
            modifier = Modifier.padding(top = 6.dp),
            leading = { GlassIconButton(HiTechCloudMailIcon.Back, stringResource(R.string.back), onBack) },
            title = { NavTitle(stringResource(R.string.blocked_senders)) },
        )
        LazyColumn(
            Modifier.fillMaxSize().navigationBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "intro") {
                Footnote(stringResource(R.string.blocked_footnote), Modifier.padding(bottom = 6.dp))
            }
            for (account in state.accounts) {
                val blocked = state.blockedSenders[account.id].orEmpty()
                if (blocked.isEmpty()) continue
                item(key = "header-${account.id}") {
                    SectionHeader(account.displayName.uppercase(), Modifier.padding(start = 4.dp, top = 10.dp))
                }
                item(key = "card-${account.id}") {
                    GroupCard {
                        blocked.forEachIndexed { index, address ->
                            BlockedSenderRow(address, divider = index > 0) { unblocking = address to account.id }
                        }
                    }
                }
            }
            item(key = "how") { Footnote(stringResource(R.string.blocked_how), Modifier.padding(top = 2.dp)) }
        }
    }

    unblocking?.let { (address, accountId) ->
        AlertDialog(
            onDismissRequest = { unblocking = null },
            confirmButton = {
                TextButton({
                    unblocking = null
                    onUnblock(address, accountId)
                }) { Text(stringResource(R.string.unblock), style = HiTechCloudMailTextStyle.BodyMedium.style, color = colors.accent) }
            },
            dismissButton = {
                TextButton({ unblocking = null }) {
                    Text(stringResource(R.string.cancel), style = HiTechCloudMailTextStyle.BodyMedium.style, color = colors.accent)
                }
            },
            title = { Text(stringResource(R.string.unblock_title), style = HiTechCloudMailTextStyle.Headline.style, color = colors.textPrimary) },
            text = { Text(stringResource(R.string.unblock_message, address), style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textSecondary) },
            containerColor = colors.surfaceRaised,
        )
    }
}

@Composable
private fun Footnote(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = HiTechCloudMailTextStyle.Footnote.style,
        color = HiTechCloudMailTheme.colors.textTertiary,
        modifier = modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 2.dp),
    )
}
