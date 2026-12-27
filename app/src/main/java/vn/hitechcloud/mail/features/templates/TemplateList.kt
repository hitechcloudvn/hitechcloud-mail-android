package vn.hitechcloud.mail.features.templates

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.MailTemplate
import vn.hitechcloud.mail.design.Icon
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.RowDivider
import vn.hitechcloud.mail.design.text
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.TemplateEntry
import vn.hitechcloud.mail.model.Words
import vn.hitechcloud.mail.model.deleteTemplate
import vn.hitechcloud.mail.model.forgetDeletedTemplate
import vn.hitechcloud.mail.model.undoDeletedTemplate

/**
 * The templates' rows, in the composer's panel and on their page (iOS: TemplateRows): a tap uses
 * one ([onPick]), its ⋯ renames ([onRename]) or deletes it, and Undo takes a deleted one's place.
 * [lines]: how much of its text shows.
 */
fun LazyListScope.templateRows(
    entries: List<TemplateEntry>,
    model: AppModel,
    lines: Int,
    onPick: (MailTemplate) -> Unit,
    onRename: (MailTemplate) -> Unit,
) {
    items(entries, key = { if (it is TemplateEntry.Saved) it.saved.template.id else "deleted" }) { entry ->
        when (entry) {
            is TemplateEntry.Saved -> TemplateRow(
                name = entry.saved.template.name,
                preview = entry.saved.preview,
                lines = lines,
                onPick = { onPick(entry.saved.template) },
                onMenu = { model.forgetDeletedTemplate() },
                onRename = { onRename(entry.saved.template) },
                onDelete = { model.deleteTemplate(entry.saved.template.id) },
            )
            is TemplateEntry.Deleted -> DeletedRow(entry.name, entry.refused) { model.undoDeletedTemplate() }
        }
    }
    if (entries.isEmpty()) {
        item(key = "none") {
            Text(
                stringResource(R.string.template_not_found),
                style = HiTechCloudMailTextStyle.Subhead.style,
                color = HiTechCloudMailTheme.colors.textSecondary,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            )
        }
    }
}

/** A template: its name over the start of its text, and its menu. */
@Composable
private fun LazyItemScope.TemplateRow(
    name: String,
    preview: String,
    lines: Int,
    onPick: () -> Unit,
    onMenu: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = HiTechCloudMailTheme.colors
    Box(Modifier.animateItem()) {
        // On the page the menu stays level with the name.
        Row(Modifier.fillMaxWidth().padding(end = 10.dp), verticalAlignment = if (lines > 1) Alignment.Top else Alignment.CenterVertically) {
            Column(
                Modifier
                    .weight(1f)
                    .clickable(role = Role.Button, onClick = onPick)
                    .semantics(mergeDescendants = true) {}
                    .heightIn(min = 57.dp)
                    .padding(start = 20.dp, end = 4.dp, top = if (lines > 1) 12.dp else 8.dp, bottom = if (lines > 1) 12.dp else 8.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(name, style = HiTechCloudMailTextStyle.BodyMedium.style, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (preview.isNotEmpty()) {
                    Text(preview, style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textTertiary, maxLines = lines, overflow = TextOverflow.Ellipsis)
                }
            }
            TemplateMenu(name, onMenu, onRename, onDelete, Modifier.padding(top = if (lines > 1) 4.dp else 0.dp))
        }
        RowDivider(Modifier.align(Alignment.TopStart))
    }
}

/** A template's ⋯: Rename and Delete template. */
@Composable
private fun TemplateMenu(name: String, onOpen: () -> Unit, onRename: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val colors = HiTechCloudMailTheme.colors
    val label = "${stringResource(R.string.more)}, $name"
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button) {
                    onOpen()
                    open = true
                }
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            Icon(HiTechCloudMailIcon.More, size = 19.dp, tint = colors.textSecondary)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = colors.surfaceRaised) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.template_rename), style = HiTechCloudMailTextStyle.Body.style, color = colors.textPrimary) },
                leadingIcon = { Icon(HiTechCloudMailIcon.Pencil) },
                onClick = {
                    open = false
                    onRename()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.template_delete), style = HiTechCloudMailTextStyle.Body.style, color = colors.accentRose) },
                leadingIcon = { Icon(HiTechCloudMailIcon.Trash, tint = colors.accentRose) },
                onClick = {
                    open = false
                    onDelete()
                },
            )
        }
    }
}

/** Where a template was: that it is deleted, Undo, and why Undo could not bring it back. */
@Composable
private fun LazyItemScope.DeletedRow(name: String, refused: Words?, onUndo: () -> Unit) {
    val colors = HiTechCloudMailTheme.colors
    Box(Modifier.animateItem()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(start = 20.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
                Text(
                    stringResource(R.string.template_deleted, name),
                    style = HiTechCloudMailTextStyle.Body.style,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (refused != null) Text(refused.text(), style = HiTechCloudMailTextStyle.Subhead.style, color = colors.accentRose)
            }
            Text(
                stringResource(R.string.undo),
                style = HiTechCloudMailTextStyle.SubheadMedium.style,
                color = colors.accent,
                maxLines = 1,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceSelected, CircleShape)
                    .clickable(role = Role.Button, onClick = onUndo)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        RowDivider(Modifier.align(Alignment.TopStart))
    }
}

/** No template yet: how to make one. */
@Composable
fun NoTemplates(modifier: Modifier = Modifier) {
    val colors = HiTechCloudMailTheme.colors
    Column(modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.template_none), style = HiTechCloudMailTextStyle.Headline.style, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
        Text(stringResource(R.string.template_how), style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textSecondary)
    }
}
