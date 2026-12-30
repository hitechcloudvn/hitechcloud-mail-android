package vn.hitechcloud.mail.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp

/** One of the thread's actions: its glyph, what TalkBack says, and what it does. */
data class BarAction(val icon: HiTechCloudMailIcon, val label: String, val run: () -> Unit)

/** The thread's answers at the screen's foot: Reply, Reply all where it reaches others, and Forward, in words. */
@Composable
fun ThreadAnswerBar(actions: List<BarAction>, modifier: Modifier = Modifier) {
    val colors = HiTechCloudMailTheme.colors
    Column(modifier.fillMaxWidth().background(colors.bgList)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(colors.borderSubtle))
        AnswersRow(Modifier.navigationBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
            for (action in actions) {
                Row(
                    Modifier
                        .clip(CircleShape)
                        .border(1.dp, colors.borderStrong, CircleShape)
                        .clickable(role = Role.Button, onClick = action.run)
                        .heightIn(min = 44.dp)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(action.icon, size = 18.dp)
                    Text(
                        action.label,
                        style = HiTechCloudMailTextStyle.SubheadMedium.style,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** The answers side by side across the width: each as wide as its words, with an equal share of what is left over. */
@Composable
private fun AnswersRow(modifier: Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier.fillMaxWidth()) { answers, constraints ->
        val gap = 8.dp.roundToPx()
        val room = constraints.maxWidth - gap * (answers.size - 1)
        val words = answers.map { it.maxIntrinsicWidth(constraints.maxHeight) }
        val all = words.sum().coerceAtLeast(1)
        val placed = answers.mapIndexed { index, answer ->
            val width = if (all <= room) words[index] + (room - all) / answers.size else words[index] * room / all
            answer.measure(Constraints(minWidth = width, maxWidth = width))
        }
        layout(constraints.maxWidth, placed.maxOfOrNull { it.height } ?: 0) {
            var x = 0
            for (answer in placed) {
                answer.placeRelative(x, 0)
                x += answer.width + gap
            }
        }
    }
}

/** The answers' height over the system's navigation bar. */
val ThreadAnswerBarHeight = 61.dp
