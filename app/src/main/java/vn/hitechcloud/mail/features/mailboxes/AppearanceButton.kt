package vn.hitechcloud.mail.features.mailboxes

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.design.GlassIconButton
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.features.inbox.CheckedItem
import vn.hitechcloud.mail.model.Appearance

/**
 * 06 · Mailboxes' sun glass button: the app's Appearance (System, Light or Dark). The frame
 * draws the same sun in both themes, so the choice and the current one are in its menu, and
 * TalkBack says which is on.
 */
@Composable
fun AppearanceButton(appearance: Appearance, onAppearance: (Appearance) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val current = stringResource(appearance.label())
    Box {
        GlassIconButton(
            HiTechCloudMailIcon.Sun,
            stringResource(R.string.appearance),
            onClick = { open = true },
            modifier = Modifier.semantics { stateDescription = current },
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            for (choice in Appearance.entries) {
                CheckedItem(stringResource(choice.label()), checked = choice == appearance) {
                    open = false
                    onAppearance(choice)
                }
            }
        }
    }
}

private fun Appearance.label(): Int = when (this) {
    Appearance.System -> R.string.appearance_system
    Appearance.Light -> R.string.appearance_light
    Appearance.Dark -> R.string.appearance_dark
}
