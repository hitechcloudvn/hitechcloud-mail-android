package vn.hitechcloud.mail.features.gatekeeper

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.ThreadRow
import vn.hitechcloud.mail.design.GlassIconButton
import vn.hitechcloud.mail.design.Icon
import vn.hitechcloud.mail.design.NavTitle
import vn.hitechcloud.mail.design.HiTechCloudMailIcon
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.PullToCheckBox
import vn.hitechcloud.mail.design.SenderAvatar
import vn.hitechcloud.mail.features.inbox.ChromeRow
import vn.hitechcloud.mail.model.AppModel
import vn.hitechcloud.mail.model.AppState
import vn.hitechcloud.mail.model.MailDate
import vn.hitechcloud.mail.model.ThreadKey
import vn.hitechcloud.mail.model.answerSender
import vn.hitechcloud.mail.model.checkWaiting
import vn.hitechcloud.mail.model.showGatekeeper
import vn.hitechcloud.mail.model.waiting
import vn.hitechcloud.mail.model.waitingKey
import vn.hitechcloud.mail.model.waitingName

/**
 * Gatekeeper's list (iOS: GatekeeperView): the first mail of the people who wait for an answer,
 * an account's ([accountId]) or every account's, newest first. A row opens its mail, and its two
 * buttons answer right away. Once the last one is answered here, [onBack]; with nobody left for
 * another reason, it says so. [selection], beside a list, is the thread shown there.
 */
@Composable
fun GatekeeperScreen(
    model: AppModel,
    state: AppState,
    accountId: String?,
    bottomInset: Dp,
    onOpen: (ThreadKey) -> Unit,
    onBack: () -> Unit,
    selection: ThreadKey? = null,
) {
    val colors = HiTechCloudMailTheme.colors
    val rows = state.waiting(accountId)
    LaunchedEffect(accountId) { model.showGatekeeper(accountId) }
    fun answer(row: ThreadRow, accept: Boolean) {
        if (model.answerSender(row.waitingKey, accept) && model.state.value.waiting(accountId).isEmpty()) onBack()
    }
    Column(Modifier.fillMaxSize().background(colors.bgList).statusBarsPadding()) {
        ChromeRow(
            modifier = Modifier.padding(top = 6.dp),
            leading = { GlassIconButton(HiTechCloudMailIcon.Back, stringResource(R.string.back), onBack) },
            title = { NavTitle(stringResource(R.string.gatekeeper)) },
        )
        PullToCheckBox(onCheck = { model.checkWaiting(accountId) }, modifier = Modifier.weight(1f)) {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 8.dp, bottom = bottomInset)) {
                if (rows.isEmpty()) {
                    item(key = "empty") { NobodyWaits(Modifier.padding(top = 200.dp)) }
                } else {
                    item(key = "intro") {
                        Text(
                            stringResource(R.string.gatekeeper_intro),
                            style = HiTechCloudMailTextStyle.Subhead.style,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 10.dp),
                        )
                    }
                    items(rows, key = { "${it.accountId}/${it.id}" }) { row ->
                        WaitingRow(row, { onOpen(row.waitingKey) }, { answer(row, it) }, Modifier.animateItem(), isSelected = row.waitingKey == selection)
                    }
                }
            }
        }
    }
}

/** Nobody waits (any more): what this list is for. */
@Composable
private fun NobodyWaits(modifier: Modifier = Modifier) {
    val colors = HiTechCloudMailTheme.colors
    Column(
        modifier.fillMaxWidth().padding(horizontal = 40.dp).semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(stringResource(R.string.gatekeeper_empty_title), style = HiTechCloudMailTextStyle.Headline.style, color = colors.textPrimary, textAlign = TextAlign.Center)
        Text(stringResource(R.string.gatekeeper_empty_line), style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textTertiary, textAlign = TextAlign.Center)
    }
}

/** A waiting mail: who, when and what, which opens it, then Block and Accept. */
@Composable
private fun WaitingRow(row: ThreadRow, onOpen: () -> Unit, onAnswer: (accept: Boolean) -> Unit, modifier: Modifier = Modifier, isSelected: Boolean = false) {
    val colors = HiTechCloudMailTheme.colors
    val name = row.waitingName
    Row(
        modifier.fillMaxWidth().background(if (isSelected) colors.surfaceSelected else Color.Transparent).padding(end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .weight(1f)
                .clickable(role = Role.Button, onClick = onOpen)
                .semantics(mergeDescendants = true) { if (isSelected) selected = true }
                .padding(start = 20.dp, end = 4.dp, top = 11.dp, bottom = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SenderAvatar(name, row.senderAddress.orEmpty(), authenticity = row.authenticity)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(
                        name,
                        style = HiTechCloudMailTextStyle.Sender.style,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false).alignByBaseline(),
                    )
                    Text(
                        MailDate.short(row.timestampMs, stringResource(R.string.yesterday)),
                        style = HiTechCloudMailTextStyle.Footnote.style,
                        color = colors.textTertiary,
                        maxLines = 1,
                        modifier = Modifier.alignByBaseline(),
                    )
                }
                Text(
                    row.subject.ifEmpty { stringResource(R.string.no_subject) },
                    style = HiTechCloudMailTextStyle.SubheadMedium.style,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(row.snippet, style = HiTechCloudMailTextStyle.Subhead.style, color = colors.textTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        AnswerButton(HiTechCloudMailIcon.Ban, stringResource(R.string.gatekeeper_block), name, colors.accentRose) { onAnswer(false) }
        AnswerButton(HiTechCloudMailIcon.Check, stringResource(R.string.gatekeeper_accept), name, colors.accent) { onAnswer(true) }
    }
}

/** An answer on a row: its glyph on a small round tint, in a 48 dp target, read with the sender's name. */
@Composable
private fun AnswerButton(icon: HiTechCloudMailIcon, answer: String, name: String, tint: Color, onClick: () -> Unit) {
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "$answer, $name" },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(36.dp).background(answerTint(tint), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, size = 17.dp, tint = tint)
        }
    }
}

/** An answer's light tint of its colour, as strong as a selected row's; opaque, so the same on the question's violet. */
@Composable
private fun answerTint(color: Color): Color =
    color.copy(alpha = if (HiTechCloudMailTheme.colors.isDark) 0.16f else 0.1f).compositeOver(HiTechCloudMailTheme.colors.bgList)

/**
 * Above a mail opened from Gatekeeper: who writes for the first time, and the two answers.
 */
@Composable
fun GatekeeperQuestion(name: String, onAnswer: (accept: Boolean) -> Unit, modifier: Modifier = Modifier) {
    val colors = HiTechCloudMailTheme.colors
    Column(
        modifier.fillMaxWidth().background(colors.surfaceSelected, RoundedCornerShape(22.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(R.string.gatekeeper_ask, name),
            style = HiTechCloudMailTextStyle.Subhead.style,
            color = colors.textPrimary,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuestionButton(stringResource(R.string.gatekeeper_block), answerTint(colors.accentRose), colors.accentRose, Modifier.weight(1f)) { onAnswer(false) }
            QuestionButton(stringResource(R.string.gatekeeper_accept), colors.accent, colors.onAccent, Modifier.weight(1f)) { onAnswer(true) }
        }
    }
}

@Composable
private fun QuestionButton(title: String, fill: Color, text: Color, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(CircleShape).background(fill).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 14.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(title, style = HiTechCloudMailTextStyle.Sender.style, color = text, textAlign = TextAlign.Center)
    }
}
