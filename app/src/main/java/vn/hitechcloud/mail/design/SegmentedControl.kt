package vn.hitechcloud.mail.design

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * The kit's Segmented: a choice of a few (Theme). The system's segmented buttons, in HiTechCloud Mail's
 * colors, so they follow the system's look, font size and accessibility on their own.
 */
@Composable
fun <T> SegmentedControl(options: List<Pair<T, String>>, selection: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    val colors = HiTechCloudMailTheme.colors
    SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
        options.forEachIndexed { index, (option, title) ->
            SegmentedButton(
                selected = option == selection,
                onClick = { onSelect(option) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = colors.surfaceSelected,
                    activeContentColor = colors.textPrimary,
                    activeBorderColor = colors.borderStrong,
                    inactiveContainerColor = colors.surfaceHover,
                    inactiveContentColor = colors.textSecondary,
                    inactiveBorderColor = colors.borderStrong,
                ),
                icon = {},
            ) {
                Text(title, style = HiTechCloudMailTextStyle.SubheadMedium.style, maxLines = 1)
            }
        }
    }
}
