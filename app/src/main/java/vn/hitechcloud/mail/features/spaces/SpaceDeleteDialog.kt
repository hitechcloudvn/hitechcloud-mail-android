package vn.hitechcloud.mail.features.spaces

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme

/**
 * Delete “Work”? (18 · Spaces · Delete), as the Mac asks it: its accounts move to [first], the
 * first Space left, and no mail is deleted. Android's own alert.
 */
@Composable
fun SpaceDeleteDialog(name: String, first: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceRaised,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = { Text(stringResource(R.string.spaces_delete_title, name), style = HiTechCloudMailTextStyle.Headline.style) },
        text = { Text(stringResource(R.string.spaces_delete_detail, first), style = HiTechCloudMailTextStyle.Subhead.style) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.spaces_delete_confirm), style = HiTechCloudMailTextStyle.BodyMedium.style, color = colors.accentRose)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), style = HiTechCloudMailTextStyle.Body.style, color = colors.accent)
            }
        },
    )
}
