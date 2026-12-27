package vn.hitechcloud.mail.features.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.stringResource
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.design.GroupCard
import vn.hitechcloud.mail.design.GroupFootnote
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.SheetLeading
import vn.hitechcloud.mail.design.ToggleRow
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.displayName
import vn.hitechcloud.mail.model.setGatekeeper
import vn.hitechcloud.mail.model.showGatekeeperSettings

/**
 * Settings › Privacy & Security › Gatekeeper (iOS: GatekeeperSettingsView): a switch for each
 * account, off until turned on, what it does, and that every device has its own.
 */
@Composable
fun GatekeeperSettingsScreen(model: AppModel, state: AppState, onBack: () -> Unit) {
    LaunchedEffect(Unit) { model.showGatekeeperSettings() }
    SettingsScreen(stringResource(R.string.gatekeeper), SheetLeading.Back, onBack) {
        GroupCard {
            state.accounts.forEachIndexed { index, account ->
                ToggleRow(
                    account.displayName, state.gatekeeperOn[account.id] == true,
                    { on -> model.setGatekeeper(on, account.id) },
                    icon = HiTechCloudMailIcon.Mail, divider = index > 0, enabled = account.id in state.gatekeeperOn,
                )
            }
        }
        GroupFootnote(stringResource(R.string.gatekeeper_what))
        GroupFootnote(stringResource(R.string.gatekeeper_each_device))
    }
}
