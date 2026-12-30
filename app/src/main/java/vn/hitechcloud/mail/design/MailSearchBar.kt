package vn.hitechcloud.mail.design

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R

/**
 * The bar at the top of the phone's lists: the menu, which opens the drawer, the words that open
 * Search, and the [account]'s picture at the end.
 */
@Composable
fun MailSearchBar(onMenu: () -> Unit, onSearch: () -> Unit, modifier: Modifier = Modifier, account: @Composable () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    Row(
        modifier
            .padding(horizontal = SearchBarMargin)
            .fillMaxWidth()
            .heightIn(min = SearchBarHeight)
            .height(IntrinsicSize.Min)
            .clip(CircleShape)
            .background(colors.surfaceHover, CircleShape)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BarIconButton(HiTechCloudMailIcon.Menu, stringResource(R.string.mailboxes), onMenu)
        Box(
            Modifier.weight(1f).fillMaxHeight().clickable(role = Role.Button, onClick = onSearch).padding(start = 4.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                stringResource(R.string.search_mail),
                style = HiTechCloudMailTextStyle.Body.style,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        account()
    }
}

/** The search bar's height, and its place from the screen's sides. */
val SearchBarHeight = 52.dp
val SearchBarMargin = 12.dp
