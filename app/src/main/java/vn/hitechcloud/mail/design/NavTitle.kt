package vn.hitechcloud.mail.design

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow

/**
 * The kit's Nav Title: a screen's title in Headline in the top bar, with an optional
 * Overline under it (the date, the account, "If nobody replies"), read as one heading.
 * [subtitleColor] is tertiary, or amber while offline.
 */
@Composable
fun NavTitle(title: String, modifier: Modifier = Modifier, subtitle: String? = null, subtitleColor: Color = HiTechCloudMailTheme.colors.textTertiary) {
    val colors = HiTechCloudMailTheme.colors
    Column(modifier.semantics(mergeDescendants = true) { heading() }, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = HiTechCloudMailTextStyle.Headline.style, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (subtitle != null) {
            Text(subtitle.uppercase(), style = HiTechCloudMailTextStyle.Overline.style, color = subtitleColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
