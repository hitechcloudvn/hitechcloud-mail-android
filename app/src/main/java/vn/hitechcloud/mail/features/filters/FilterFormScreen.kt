package vn.hitechcloud.mail.features.filters

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.design.GroupCard
import vn.hitechcloud.mail.design.Icon
import vn.hitechcloud.mail.design.ListRow
import vn.hitechcloud.mail.design.ListRowChevron
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailSwitch
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.PrimaryButton
import vn.hitechcloud.mail.design.RowDivider
import vn.hitechcloud.mail.design.SheetLeading
import vn.hitechcloud.mail.design.SheetNavBar
import vn.hitechcloud.mail.design.ToggleRow
import vn.hitechcloud.mail.features.settings.SettingsHeader
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.displayName
import vn.hitechcloud.mail.model.FilterAction
import vn.hitechcloud.mail.model.FilterCount
import vn.hitechcloud.mail.model.FilterForm
import vn.hitechcloud.mail.model.FilterRefusal
import vn.hitechcloud.mail.model.closeCaught
import vn.hitechcloud.mail.model.deleteFilter
import vn.hitechcloud.mail.model.labels
import vn.hitechcloud.mail.model.saveFilter
import vn.hitechcloud.mail.model.showCaught

/** Under this height (a phone on its side, or the keyboard up in one) the foot scrolls with the page. */
private val FootNeeds = 440.dp

/**
 * A filter being made or changed (iOS: FilterFormView), one page for the three ways in: what
 * mail it looks for, how much it catches now, what it does, and at the foot whether to do it to
 * the mail already there. [leading]: Back in Settings, Close over a conversation. The mail it
 * catches is a page over it.
 */
@Composable
fun FilterFormScreen(model: AppModel, state: AppState, form: FilterForm, leading: SheetLeading, onLeading: () -> Unit) {
    BackHandler(enabled = form.caught != null) { closeCaught(form) }
    AnimatedContent(
        targetState = form.caught != null,
        transitionSpec = {
            val way = if (targetState) 1 else -1
            (slideInHorizontally(tween(260)) { it / 4 * way } + fadeIn(tween(260))) togetherWith (slideOutHorizontally(tween(260)) { -it / 4 * way } + fadeOut(tween(160)))
        },
        label = "caught mail",
    ) { showsCaught -> if (showsCaught) CaughtMailScreen(state, form) { closeCaught(form) } else Form(model, state, form, leading, onLeading) }
}

@Composable
private fun Form(model: AppModel, state: AppState, form: FilterForm, leading: SheetLeading, onLeading: () -> Unit) {
    var picksPlaces by remember { mutableStateOf(false) }
    val account = state.account(form.accountId)
    BoxWithConstraints(Modifier.fillMaxSize().imePadding()) {
        val footStays = maxHeight >= FootNeeds
        Column(Modifier.fillMaxSize()) {
            SheetNavBar(
                stringResource(if (form.isNew) R.string.filters_new else R.string.filters_edit), leading, onLeading,
                subtitle = account?.displayName?.takeIf { state.accounts.size > 1 },
            )
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SettingsHeader(stringResource(R.string.filters_when))
                if (form.lines.isNotEmpty()) {
                    GroupCard(Modifier.animateContentSize()) {
                        form.lines.forEachIndexed { index, line -> key(line.id) { FilterLineRow(form, line, isFirst = index == 0) } }
                    }
                }
                Addable(form)
                Refusal(form, FilterRefusal.NeedsMatch, FilterRefusal.CannotUse)
                Count(form) { model.showCaught(form) }
                SettingsHeader(stringResource(R.string.filters_do))
                Actions(state, form) { picksPlaces = true }
                Refusal(form, FilterRefusal.NeedsAction)
                form.filter?.let { filter ->
                    GroupCard(Modifier.padding(top = 10.dp)) {
                        ListRow(
                            stringResource(R.string.filters_delete), icon = HiTechCloudMailIcon.Trash, titleColor = HiTechCloudMailTheme.colors.accentRose,
                            iconColor = HiTechCloudMailTheme.colors.accentRose, divider = false, onClick = { model.deleteFilter(form.accountId, filter.id) },
                        )
                    }
                }
                if (!footStays) Foot(form) { model.saveFilter(form) }
            }
            if (footStays) {
                RowDivider()
                Box(Modifier.navigationBarsPadding().padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp)) { Foot(form) { model.saveFilter(form) } }
            }
        }
    }
    if (picksPlaces) FilterPlacesSheet(state.labels(form.accountId), form) { picksPlaces = false }
}

/** "+ To", "+ Subject"…: what can be added; "+ More" alone, on a filter made from a mail, until it is tapped. */
@Composable
private fun Addable(form: FilterForm) {
    FlowRow(
        Modifier.padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!form.showsMore) {
            AddPill(stringResource(R.string.more)) { form.showMore() }
        } else {
            for (field in form.addable) key(field) { AddPill(stringResource(field.label)) { form.add(field) } }
        }
    }
}

@Composable
private fun AddPill(title: String, onClick: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    Row(
        Modifier
            .heightIn(min = 38.dp)
            .clip(CircleShape)
            .border(1.dp, colors.borderSubtle, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 11.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(HiTechCloudMailIcon.Plus, size = 14.dp, tint = colors.accent)
        Text(title, style = HiTechCloudMailTextStyle.Subhead.style, color = colors.accent)
    }
}

/** Why it is not saved, when it is for one of [reasons]: brought into sight and read out. */
@Composable
private fun Refusal(form: FilterForm, vararg reasons: FilterRefusal, modifier: Modifier = Modifier) {
    val why = form.refusal?.takeIf { it in reasons } ?: return
    val bringer = remember { BringIntoViewRequester() }
    LaunchedEffect(form.refusals) { bringer.bringIntoView() }
    Text(
        stringResource(
            when (why) {
                FilterRefusal.NeedsMatch -> R.string.filters_needs_match
                FilterRefusal.CannotUse -> R.string.filters_cannot_use
                FilterRefusal.NeedsAction -> R.string.filters_needs_action
                FilterRefusal.TooMany -> R.string.filters_too_many
                FilterRefusal.NotSaved -> R.string.filters_not_saved
            },
        ),
        style = HiTechCloudMailTextStyle.SubheadMedium.style,
        color = HiTechCloudMailTheme.colors.accentRose,
        modifier = modifier.bringIntoViewRequester(bringer).padding(horizontal = 4.dp).semantics { liveRegion = LiveRegionMode.Assertive },
    )
}

/** How much mail it catches now; a tap lists it ([onShow]). */
@Composable
private fun Count(form: FilterForm, onShow: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    val count = form.count
    if (count == FilterCount.Unknown) return
    val found = (count as? FilterCount.Known)?.count ?: 0
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (found > 0) Modifier.clickable(role = Role.Button, onClick = onShow) else Modifier)
            .heightIn(min = 48.dp)
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (count == FilterCount.Counting) {
            CircularProgressIndicator(Modifier.size(16.dp), color = colors.accent, strokeWidth = 2.dp)
        } else {
            Text(
                when {
                    found >= FilterCount.MOST -> stringResource(R.string.filters_many)
                    found == 0 -> stringResource(R.string.filters_zero)
                    else -> pluralStringResource(R.plurals.filters_match, found, found)
                },
                style = if (found > 0) HiTechCloudMailTextStyle.SubheadMedium.style else HiTechCloudMailTextStyle.Subhead.style,
                color = if (found > 0) colors.accent else colors.textTertiary,
                modifier = Modifier.weight(1f, fill = false).semantics { liveRegion = LiveRegionMode.Polite },
            )
            if (found > 0) Icon(HiTechCloudMailIcon.Next, size = 16.dp, tint = colors.accent)
        }
    }
}

/** What it does. Trash takes mail everywhere else out; a folder, out of the inbox already. */
@Composable
private fun Actions(state: AppState, form: FilterForm, pickPlaces: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    val known = state.labels(form.accountId)
    val names = form.places.mapNotNull { id -> known.firstOrNull { it.id == id }?.name }
    val skipsAnyway = !form.hasLabels && form.places.isNotEmpty()
    GroupCard(Modifier.animateContentSize()) {
        if (!skipsAnyway) {
            ToggleRow(
                stringResource(R.string.filters_archive), form.archive && !form.trash, { form.turn(FilterAction.Archive, it) },
                icon = HiTechCloudMailIcon.Archive, divider = false, enabled = !form.trash,
            )
        }
        ToggleRow(stringResource(R.string.filters_read), form.read, { form.turn(FilterAction.Read, it) }, icon = HiTechCloudMailIcon.MailOpen, divider = !skipsAnyway)
        ToggleRow(stringResource(R.string.filters_star), form.star, { form.turn(FilterAction.Star, it) }, icon = HiTechCloudMailIcon.Star)
        ListRow(
            stringResource(if (form.hasLabels) R.string.filters_label else R.string.filters_move),
            icon = if (form.hasLabels) HiTechCloudMailIcon.Tag else HiTechCloudMailIcon.Folder,
            enabled = !form.trash,
            onClick = pickPlaces,
        ) {
            Text(
                names.joinToString(", ").ifEmpty { stringResource(R.string.filters_place_none) },
                style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textTertiary, maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 150.dp),
            )
            ListRowChevron()
        }
        if (known.isNotEmpty() && names.size < form.places.size) {
            Text(
                stringResource(R.string.filters_gone), style = HiTechCloudMailTextStyle.Footnote.style, color = colors.accentRose,
                modifier = Modifier.padding(start = 48.dp, end = 16.dp, bottom = 12.dp),
            )
        }
        ToggleRow(stringResource(R.string.filters_trash), form.trash, { form.turn(FilterAction.Trash, it) }, icon = HiTechCloudMailIcon.Trash)
    }
}

/** What concerns all of it: why it is not kept, whether to do it to the mail already there, and Create filter or Save. */
@Composable
private fun Foot(form: FilterForm, save: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    // Only what comes and goes is animated: animating a size clips, and would cut the button's glow.
    Column {
        Column(Modifier.fillMaxWidth().animateContentSize()) {
            Refusal(form, FilterRefusal.TooMany, FilterRefusal.NotSaved, modifier = Modifier.padding(bottom = 8.dp))
            val count = form.count
            if (form.query.isNotEmpty() && count != FilterCount.Known(0)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .toggleable(value = form.alsoExisting, role = Role.Switch) { form.alsoExisting = it }
                        .padding(start = 4.dp, end = 4.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        if (count is FilterCount.Known && count.count < FilterCount.MOST) pluralStringResource(R.plurals.filters_apply, count.count, count.count)
                        else stringResource(R.string.filters_also),
                        style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textPrimary, modifier = Modifier.weight(1f),
                    )
                    HiTechCloudMailSwitch(form.alsoExisting, onCheckedChange = null, modifier = Modifier.padding(vertical = 6.dp))
                }
            }
        }
        PrimaryButton(stringResource(if (form.isNew) R.string.filters_create else R.string.filters_save), save)
    }
}
