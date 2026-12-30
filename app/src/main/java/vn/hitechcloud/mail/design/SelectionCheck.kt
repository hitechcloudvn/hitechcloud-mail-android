package vn.hitechcloud.mail.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * A picked thread's check, in its avatar's place: a disc in the accent. Drawn only; the row says
 * that it is selected (a state, not this).
 */
@Composable
fun SelectionCheck(modifier: Modifier = Modifier) {
    val colors = HiTechCloudMailTheme.colors
    Box(modifier.size(AvatarSize).background(colors.accent, CircleShape), contentAlignment = Alignment.Center) {
        Icon(HiTechCloudMailIcon.Check, size = 20.dp, tint = colors.onAccent)
    }
}
