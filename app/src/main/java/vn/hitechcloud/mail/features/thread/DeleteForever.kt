package vn.hitechcloud.mail.features.thread

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme

/**
 * Delete forever, as the Mac asks it: a destructive confirmation first (iOS: DeleteForever).
 * [confirm] deletes; [dismiss] closes it either way. [title] and [message] say it of many
 * (a selection in Trash).
 */
@Composable
fun DeleteForeverDialog(
    confirm: () -> Unit,
    dismiss: () -> Unit,
    title: String = stringResource(R.string.delete_forever_title),
    message: String = stringResource(R.string.delete_forever_message),
) {
    val colors = HiTechCloudMailTheme.colors
    AlertDialog(
        onDismissRequest = dismiss,
        containerColor = colors.surfaceRaised,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = { Text(title, style = HiTechCloudMailTextStyle.Headline.style) },
        text = { Text(message, style = HiTechCloudMailTextStyle.Subhead.style) },
        confirmButton = {
            TextButton(onClick = {
                dismiss()
                confirm()
            }) {
                Text(stringResource(R.string.delete_forever), style = HiTechCloudMailTextStyle.BodyMedium.style, color = colors.accentRose)
            }
        },
        dismissButton = {
            TextButton(onClick = dismiss) {
                Text(stringResource(R.string.cancel), style = HiTechCloudMailTextStyle.Body.style, color = colors.accent)
            }
        },
    )
}

/**
 * Gmail needs its full mail access before deleting for good, which HiTechCloud Mail asks for only when
 * it is needed: Continue signs in again on Google's page asking for it ([grant]), and the thread
 * is deleted after. Nothing is deleted until it is allowed.
 */
@Composable
fun FullAccessDialog(grant: () -> Unit, dismiss: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    AlertDialog(
        onDismissRequest = dismiss,
        containerColor = colors.surfaceRaised,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = { Text(stringResource(R.string.one_more_permission), style = HiTechCloudMailTextStyle.Headline.style) },
        text = { Text(stringResource(R.string.full_access_message), style = HiTechCloudMailTextStyle.Subhead.style) },
        confirmButton = {
            TextButton(onClick = {
                dismiss()
                grant()
            }) {
                Text(stringResource(R.string.continue_word), style = HiTechCloudMailTextStyle.BodyMedium.style, color = colors.accent)
            }
        },
        dismissButton = {
            TextButton(onClick = dismiss) {
                Text(stringResource(R.string.cancel), style = HiTechCloudMailTextStyle.Body.style, color = colors.accent)
            }
        },
    )
}
