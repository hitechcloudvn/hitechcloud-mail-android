package vn.hitechcloud.mail.design

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R

/** Whether Compose shows its word: not while the list under it goes down, again once it comes back up. */
@Stable
class ComposeFabState : NestedScrollConnection {
    var isExpanded by mutableStateOf(true)

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (available.y < 0f) isExpanded = false else if (available.y > 0f) isExpanded = true
        return Offset.Zero
    }
}

@Composable
fun rememberComposeFabState(): ComposeFabState = remember { ComposeFabState() }

/** Compose, floating over the phone's lists at the bottom right: the brand's button with its glyph and its word. */
@Composable
fun ComposeFab(isExpanded: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = HiTechCloudMailTheme.colors
    val label = stringResource(R.string.compose)
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier
            .shadow(6.dp, shape)
            .clip(shape)
            .background(Brand.button, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = label }
            .heightIn(min = ComposeFabHeight)
            .widthIn(min = ComposeFabHeight)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(HiTechCloudMailIcon.Compose, size = 24.dp, tint = colors.onAccent)
        AnimatedVisibility(
            isExpanded,
            enter = expandHorizontally(expandFrom = Alignment.Start) + fadeIn(),
            exit = shrinkHorizontally(shrinkTowards = Alignment.Start) + fadeOut(),
        ) {
            Text(
                label,
                style = HiTechCloudMailTextStyle.BodyMedium.style,
                color = colors.onAccent,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(start = 10.dp, end = 4.dp).clearAndSetSemantics {},
            )
        }
    }
}

/** Compose's height, and its gap from the screen's side and foot. */
val ComposeFabHeight = 56.dp
val ComposeFabMargin = 16.dp
