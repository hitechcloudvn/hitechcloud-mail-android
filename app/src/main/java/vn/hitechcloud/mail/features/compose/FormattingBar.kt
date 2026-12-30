package vn.hitechcloud.mail.features.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.design.Icon
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.glass

/**
 * The text styles and Link, in a glass capsule over the keyboard. A style
 * that is on at the caret takes the accent on the selected fill. (iOS: FormattingBar.)
 */
@Composable
fun FormattingBar(
    editor: ComposeEditorModel,
    link: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.padding(bottom = 8.dp).glass(CircleShape).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Tool(HiTechCloudMailIcon.Bold, stringResource(R.string.bold), editor.isBold) { editor.exec("bold") }
        Tool(HiTechCloudMailIcon.Italic, stringResource(R.string.italic), editor.isItalic) { editor.exec("italic") }
        Tool(HiTechCloudMailIcon.Underline, stringResource(R.string.underline), editor.isUnderlined) { editor.exec("underline") }
        Tool(HiTechCloudMailIcon.Bullets, stringResource(R.string.bulleted_list), editor.isBulleted) { editor.exec("insertUnorderedList") }
        Tool(HiTechCloudMailIcon.Link, stringResource(R.string.link), editor.link != null, onClick = link)
    }
}

/** One of the bar's tools: its glyph, lit on the selected fill while [isOn] (the signature editor's bar too). */
@Composable
internal fun Tool(
    icon: HiTechCloudMailIcon,
    label: String,
    isOn: Boolean,
    modifier: Modifier = Modifier,
    selectable: Boolean = true,
    width: Dp = 46.dp,
    onClick: () -> Unit,
) {
    val colors = HiTechCloudMailTheme.colors
    Box(
        modifier
            .size(width = width, height = 44.dp)
            .clip(CircleShape)
            .background(if (isOn) colors.surfaceSelected else Color.Transparent, CircleShape)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = label
                role = Role.Button
                if (selectable) selected = isOn
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, size = 18.dp, tint = if (isOn) colors.accent else colors.textPrimary)
    }
}
