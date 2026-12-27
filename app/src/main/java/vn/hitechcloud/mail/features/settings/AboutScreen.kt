package vn.hitechcloud.mail.features.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.BuildConfig
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.design.GroupCard
import vn.hitechcloud.mail.design.ListRow
import vn.hitechcloud.mail.design.ListRowChevron
import vn.hitechcloud.mail.design.ListRowValue
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.SheetLeading
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.coreVersion

/** 08 · Settings · About (iOS: AboutView): the app and engine versions, the website, privacy and terms. */
@Composable
fun AboutScreen(model: AppModel, onBack: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    val context = LocalContext.current
    val engine = remember(model) { model.coreVersion() }
    val open: (String) -> Unit = { address ->
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(address)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
        }
    }
    SettingsScreen(stringResource(R.string.about), SheetLeading.Back, onBack) {
        Column(
            Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp).semantics(mergeDescendants = true) {},
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(
                painterResource(R.mipmap.ic_launcher),
                contentDescription = null,
                modifier = Modifier.padding(bottom = 4.dp).size(88.dp).clip(RoundedCornerShape(19.766.dp)),
            )
            Text(stringResource(R.string.app_name), style = HiTechCloudMailTextStyle.Title.style, color = colors.textPrimary)
            Text(
                stringResource(R.string.version_and_engine, BuildConfig.VERSION_NAME, engine),
                style = HiTechCloudMailTextStyle.Footnote.style,
                color = colors.textTertiary,
            )
        }
        GroupCard {
            LinkRow(stringResource(R.string.visit_website), HiTechCloudMailIcon.Link, "https://hitechcloud.vn", open, value = "hitechcloud.vn", divider = false)
            LinkRow(stringResource(R.string.privacy), HiTechCloudMailIcon.Lock, "https://hitechcloud.vn/chinh-sach-bao-mat/", open)
            LinkRow(stringResource(R.string.terms), HiTechCloudMailIcon.File, "https://hitechcloud.vn/tos/", open)
        }
    }
}

/**
 * A row that opens [address] in the browser, as iOS's `Link`: TalkBack reads it as a link
 * (its title carries the address), then the [value] it shows, if any.
 */
@Composable
private fun LinkRow(title: String, icon: HiTechCloudMailIcon, address: String, open: (String) -> Unit, value: String? = null, divider: Boolean = true) {
    ListRow(
        title,
        icon = icon,
        divider = divider,
        onClick = { open(address) },
        modifier = Modifier.clearAndSetSemantics {
            text = buildAnnotatedString {
                withLink(LinkAnnotation.Url(address)) { append(title) }
                if (value != null) append(", $value")
            }
            onClick {
                open(address)
                true
            }
        },
    ) {
        if (value != null) ListRowValue(value)
        ListRowChevron()
    }
}
