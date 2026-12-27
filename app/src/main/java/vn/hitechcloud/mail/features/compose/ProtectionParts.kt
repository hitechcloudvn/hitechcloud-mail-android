package vn.hitechcloud.mail.features.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.MessageProtection
import vn.hitechcloud.mail.design.Icon
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.PillButton
import vn.hitechcloud.mail.design.SealChip
import vn.hitechcloud.mail.design.WarningCard
import vn.hitechcloud.mail.design.text
import vn.hitechcloud.mail.engine.MailError
import vn.hitechcloud.mail.model.Composer
import vn.hitechcloud.mail.model.ProtectionBlock
import vn.hitechcloud.mail.model.SealTone
import kotlin.math.sign

/** What the message asks for, as the seal in From says it. */
@get:StringRes
internal val MessageProtection?.label: Int
    get() = when {
        this == null || (!sign && !encrypt) -> R.string.protection_off
        sign && encrypt -> R.string.sign_and_encrypt
        encrypt -> R.string.encrypt
        else -> R.string.sign
    }

/** Whether Compose shows Sign and Encrypt: the account has something to do them with, or the message asks for them. */
internal val Composer.showsProtection: Boolean get() = protection != null || security?.scheme != null

/**
 * The seal at the end of From (22 · Compose · Menu): what the message asks for, and the menu to
 * change it: Sign, Encrypt, both or Off, and Attach my public key.
 */
@Composable
fun ProtectionSeal(composer: Composer, set: (sign: Boolean, encrypt: Boolean) -> Unit, attach: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val colors = HiTechCloudMailTheme.colors
    val asked = composer.protection
    var isOpen by remember { mutableStateOf(false) }
    Box(modifier) {
        SealChip(
            stringResource(asked.label),
            if (asked == null) SealTone.Neutral else SealTone.Accent,
            icon = if (asked == null) HiTechCloudMailIcon.LockOpen else HiTechCloudMailIcon.Lock,
            hint = stringResource(R.string.security),
        ) { isOpen = true }
        DropdownMenu(expanded = isOpen, onDismissRequest = { isOpen = false }, containerColor = colors.surfaceRaised) {
            val sign = asked?.sign == true
            val encrypt = asked?.encrypt == true
            // Only once the account in From is read: its defaults come first.
            val enabled = composer.defaultsOf == composer.from && !composer.isSending
            val choose: (Boolean, Boolean) -> Unit = { signs, encrypts ->
                isOpen = false
                set(signs, encrypts)
            }
            Choice(R.string.sign, HiTechCloudMailIcon.ShieldCheck, sign && !encrypt, enabled) { choose(true, false) }
            Choice(R.string.encrypt, HiTechCloudMailIcon.Lock, encrypt && !sign, enabled) { choose(false, true) }
            Choice(R.string.sign_and_encrypt, HiTechCloudMailIcon.Shield, sign && encrypt, enabled) { choose(true, true) }
            Choice(R.string.protection_off, HiTechCloudMailIcon.LockOpen, !sign && !encrypt, enabled) { choose(false, false) }
            if (composer.security?.hasOpenpgpKey == true || composer.attachesKey) {
                HorizontalDivider(color = colors.borderSubtle)
                Choice(R.string.attach_my_public_key, HiTechCloudMailIcon.Key, composer.attachesKey, enabled) {
                    isOpen = false
                    attach(!composer.attachesKey)
                }
            }
        }
    }
}

/** A choice of the menu: a check before it when chosen, its glyph after. */
@Composable
private fun Choice(@StringRes text: Int, icon: HiTechCloudMailIcon, chosen: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    DropdownMenuItem(
        text = { Text(stringResource(text), style = HiTechCloudMailTextStyle.Body.style, color = colors.textPrimary) },
        leadingIcon = { Box(Modifier.size(18.dp)) { if (chosen) Icon(HiTechCloudMailIcon.Check, size = 18.dp, tint = colors.accent) } },
        trailingIcon = { Icon(icon, size = 18.dp, tint = colors.textSecondary) },
        enabled = enabled,
        onClick = onClick,
        modifier = Modifier.semantics { selected = chosen },
    )
}

/**
 * Why the message was not sent as it asks, over Subject (22 · Compose · No key): Find key, for
 * OpenPGP keys that are missing, then keys.openpgp.org if their domains have none, and Send
 * unencrypted. Nothing here is done unless it is tapped.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProtectionCard(block: ProtectionBlock, look: (onServer: Boolean) -> Unit, sendWithout: () -> Unit, modifier: Modifier = Modifier) {
    val colors = HiTechCloudMailTheme.colors
    val count = block.missing.size.coerceAtLeast(1)
    val problem = MailError.Protection(block.problem).words.text()
    val text = when (val step = block.step) {
        ProtectionBlock.Step.Ask -> problem
        ProtectionBlock.Step.Finding, ProtectionBlock.Step.Searching -> pluralStringResource(R.plurals.finding_key, count)
        ProtectionBlock.Step.NoneOnDomain -> problem + "\n" + pluralStringResource(R.plurals.no_key_on_domain, count)
        ProtectionBlock.Step.NoneOnServer -> problem + "\n" + pluralStringResource(R.plurals.no_key_on_server, count)
        is ProtectionBlock.Step.Failed -> problem + "\n" + stringResource(R.string.key_search_failed, step.why.text())
    }
    WarningCard(modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (block.isLooking) {
                CircularProgressIndicator(Modifier.size(20.dp), color = colors.accentAmber, strokeWidth = 2.dp)
            } else {
                Icon(HiTechCloudMailIcon.ShieldAlert, tint = colors.accentAmber)
            }
            Text(
                text,
                style = HiTechCloudMailTextStyle.Subhead.style,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (block.canFind && block.step != ProtectionBlock.Step.NoneOnServer) {
                PillButton(
                    if (block.asksServer) stringResource(R.string.search_keyserver) else pluralStringResource(R.plurals.find_key, count),
                    accent = true,
                    enabled = !block.isLooking,
                ) { look(block.asksServer) }
            }
            PillButton(
                stringResource(if (block.isEncrypting) R.string.send_unencrypted else R.string.send_unsigned),
                accent = false,
                enabled = !block.isLooking,
                onClick = sendWithout,
            )
        }
    }
}
