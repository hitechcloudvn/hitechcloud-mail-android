package vn.hitechcloud.mail.features.inbox

import vn.hitechcloud.mail.model.displayName
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.design.BarIconButton
import vn.hitechcloud.mail.design.FloatingChrome
import vn.hitechcloud.mail.design.GlassIconButton
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.MailSearchBar
import vn.hitechcloud.mail.model.AppState

/** What the search bar over the phone's lists opens: the drawer, Search, and the [account]'s menu. */
class PhoneChrome(val onDrawer: () -> Unit, val onSearch: () -> Unit, val account: @Composable () -> Unit)

/**
 * The top of the phone's lists: the search bar, then the list's name with its [more] at the end.
 * While selecting, [selection] is in the search bar's place and the name stays, so the rows do not
 * move under the finger that picks them.
 */
@Composable
fun PhoneListBar(
    phone: PhoneChrome,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: Color = HiTechCloudMailTheme.colors.textSecondary,
    selection: (@Composable () -> Unit)? = null,
    more: @Composable () -> Unit = {},
) {
    Column(modifier) {
        if (selection != null) selection() else MailSearchBar(phone.onDrawer, phone.onSearch, account = phone.account)
        Row(
            Modifier.fillMaxWidth().heightIn(min = FloatingChrome.itemSize).padding(start = 20.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title.uppercase(),
                style = HiTechCloudMailTextStyle.Overline.style,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            if (selection == null) Box { more() }
        }
    }
}

/** The Inbox's name over its list: All inboxes, the account's, or the category shown. */
@Composable
internal fun inboxName(state: AppState): String {
    val split = state.split
    return when {
        split != null -> stringResource(split.title)
        state.isInboxMerged -> stringResource(R.string.all_inboxes)
        state.spaceAccounts.size > 1 -> stringResource(R.string.inbox) + " · " + state.account?.displayName.orEmpty()
        else -> stringResource(R.string.inbox)
    }
}

/** More, on glass, or on its own in the phone's bars. */
@Composable
internal fun MoreButton(isFlat: Boolean, onClick: () -> Unit) {
    val label = stringResource(R.string.more)
    if (isFlat) BarIconButton(HiTechCloudMailIcon.More, label, onClick) else GlassIconButton(HiTechCloudMailIcon.More, label, onClick)
}
