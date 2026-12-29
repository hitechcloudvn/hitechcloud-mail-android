package vn.hitechcloud.mail.features.thread

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.EncryptionState
import vn.hitechcloud.mail.core.KnownOpenPgpKey
import vn.hitechcloud.mail.core.MessageSecurity
import vn.hitechcloud.mail.core.SecurityScheme
import vn.hitechcloud.mail.core.VerifiedMark
import vn.hitechcloud.mail.design.GroupCard
import vn.hitechcloud.mail.design.Icon
import vn.hitechcloud.mail.design.ListRow
import vn.hitechcloud.mail.design.ListRowChevron
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.PillButton
import vn.hitechcloud.mail.design.RowDivider
import vn.hitechcloud.mail.design.SealChip
import vn.hitechcloud.mail.design.SheetLeading
import vn.hitechcloud.mail.design.SheetNavBar
import vn.hitechcloud.mail.design.WarningCard
import vn.hitechcloud.mail.design.color
import vn.hitechcloud.mail.design.fill
import vn.hitechcloud.mail.design.icon
import vn.hitechcloud.mail.features.mailboxes.title
import vn.hitechcloud.mail.features.settings.FactsBlock
import vn.hitechcloud.mail.features.settings.FingerprintBlock
import vn.hitechcloud.mail.features.settings.detail
import vn.hitechcloud.mail.features.settings.keyDate
import vn.hitechcloud.mail.features.settings.label
import vn.hitechcloud.mail.features.settings.tone
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.Seal
import vn.hitechcloud.mail.model.SettingsOpening
import vn.hitechcloud.mail.model.addresses
import vn.hitechcloud.mail.model.bookKey
import vn.hitechcloud.mail.model.openSettings
import vn.hitechcloud.mail.model.seals

/** A message's seals, under its sender (23 · Thread · Seal): tapping one opens what it means ([SecuritySheet]). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MessageSeals(security: MessageSecurity, open: () -> Unit, modifier: Modifier = Modifier) {
    val seals = security.seals
    if (seals.isEmpty()) return
    val hint = stringResource(R.string.security)
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (seal in seals) SealChip(stringResource(seal.title), seal.tone, hint = hint, onClick = open)
    }
}

/** After the name of a sender whose logo a certificate proves to be theirs: a filled badge, unlike a signature's seal. */
@Composable
fun VerifiedBadge(modifier: Modifier = Modifier) =
    Icon(HiTechCloudMailIcon.BadgeCheckFill, modifier, size = 16.dp, tint = HiTechCloudMailTheme.colors.accentSky, contentDescription = stringResource(R.string.verified_sender))

/** What the badge says, in the message's details: whose the logo is, and who checked it. */
@Composable
fun VerifiedDetail(mark: VerifiedMark) {
    val colors = HiTechCloudMailTheme.colors
    Row(Modifier.semantics(mergeDescendants = true) {}, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(HiTechCloudMailIcon.BadgeCheckFill, Modifier.padding(top = 2.dp), size = 16.dp, tint = colors.accentSky)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(R.string.verified_sender), style = HiTechCloudMailTextStyle.SubheadMedium.style, color = colors.textPrimary)
            Text(
                stringResource(R.string.verified_sender_detail, mark.issuer, mark.domain, mark.organisation),
                style = HiTechCloudMailTextStyle.Footnote.style, color = colors.textTertiary,
            )
        }
    }
}

/** The key a message was signed with took the place of another for its sender: compared before it is trusted. */
@Composable
fun ChangedKeyNotice(address: String, compare: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    WarningCard {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(HiTechCloudMailIcon.ShieldAlert, tint = colors.accentAmber)
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.key_changed), style = HiTechCloudMailTextStyle.SubheadMedium.style, color = colors.textPrimary)
                Text(stringResource(R.string.key_changed_detail, address), style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textSecondary)
            }
        }
        PillButton(stringResource(R.string.compare_fingerprint), accent = true, onClick = compare)
    }
}

/** An OpenPGP key came with the message: Add key puts it in the key book, not verified. */
@Composable
fun AttachedKeyNotice(enabled: Boolean, add: () -> Unit) =
    KeyNotice(HiTechCloudMailIcon.Key, stringResource(R.string.attached_key), stringResource(R.string.add_key), enabled, add)

/** The message could not be decrypted: why, in place of its body, and the account's Security. */
@Composable
fun LockedNotice(scheme: SecurityScheme, settings: () -> Unit) =
    KeyNotice(HiTechCloudMailIcon.Lock, stringResource(Seal.Locked.detail(scheme)), stringResource(R.string.security), enabled = true, action = settings)

@Composable
private fun KeyNotice(icon: HiTechCloudMailIcon, text: String, button: String, enabled: Boolean, action: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier.fillMaxWidth().background(colors.surfaceHover, shape).border(1.dp, colors.borderSubtle, shape).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, tint = colors.accent)
            Text(text, style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textPrimary, modifier = Modifier.weight(1f))
        }
        PillButton(button, accent = true, enabled = enabled, onClick = action)
    }
}

/**
 * Security (23 · Seal details): what a message's seal means, who signed it and with what: an
 * OpenPGP key's fingerprint, to compare in Settings, or a certificate's subject, issuer and end.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecuritySheet(model: AppModel, security: MessageSecurity, onDismiss: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    val seal = security.seals.firstOrNull() ?: return
    val signer = security.signature?.signer
    val openpgp = security.scheme == SecurityScheme.OPEN_PGP
    val known by produceState<KnownOpenPgpKey?>(null, signer) {
        value = if (openpgp && signer != null) model.bookKey(signer.fingerprint)?.known else null
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surfaceRaised,
        contentColor = colors.textPrimary,
        scrimColor = colors.scrim,
    ) {
        SheetNavBar(stringResource(R.string.security), SheetLeading.Close, onDismiss)
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.size(56.dp).background(seal.tone.fill, CircleShape), contentAlignment = Alignment.Center) {
                Icon(seal.tone.icon, size = 26.dp, tint = seal.tone.color)
            }
            Text(stringResource(seal.title), style = HiTechCloudMailTextStyle.Headline.style, color = colors.textPrimary, textAlign = TextAlign.Center)
            Text(
                stringResource(seal.detail(security.scheme)), style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textSecondary,
                textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 8.dp),
            )
            val facts = mutableListOf<Pair<String, String>>()
            if (signer != null) {
                facts += stringResource(R.string.signed_by) to (listOf(signer.name) + signer.addresses).filter(String::isNotBlank).distinct().joinToString("\n")
                if (!openpgp) {
                    facts += stringResource(R.string.issued_by) to signer.issuer
                    facts += stringResource(R.string.valid_until) to keyDate(signer.expiresMs)
                }
            }
            known?.let { facts += stringResource(R.string.signing_key) to stringResource(it.origin.label) + " · " + stringResource(it.trust.label) }
            if (security.encryption == EncryptionState.DECRYPTED && seal != Seal.Encrypted) {
                facts += stringResource(R.string.seal_encrypted) to stringResource(R.string.seal_encrypted_detail)
            }
            if (facts.isNotEmpty()) {
                GroupCard {
                    FactsBlock(facts, labelWidth = 80.dp)
                    if (openpgp && signer != null) {
                        RowDivider()
                        FingerprintBlock(signer.fingerprint, details = null)
                        // Only a key the book has can be compared and marked there.
                        if (known != null) {
                            ListRow(stringResource(R.string.compare_fingerprint), icon = HiTechCloudMailIcon.ShieldCheck, onClick = {
                                onDismiss()
                                model.openSettings(SettingsOpening.Key(signer.fingerprint))
                            }) { ListRowChevron() }
                        }
                    }
                }
            }
        }
    }
}
