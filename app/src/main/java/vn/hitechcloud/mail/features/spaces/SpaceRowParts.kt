package vn.hitechcloud.mail.features.spaces

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import vn.hitechcloud.mail.R
import vn.hitechcloud.mail.core.Space
import vn.hitechcloud.mail.design.HiTechCloudMailTextStyle
import vn.hitechcloud.mail.design.HiTechCloudMailTheme
import vn.hitechcloud.mail.design.SpaceGlyph
import vn.hitechcloud.mail.design.SpaceUnreadDot
import vn.hitechcloud.mail.design.spaceColor
import vn.hitechcloud.mail.design.spaceInk
import vn.hitechcloud.mail.model.SpaceDot
import kotlin.math.roundToInt

/** [dp] of the geometry's in whole pixels, never less than none. */
internal fun Density.px(dp: Float): Int = (dp * density).roundToInt().coerceAtLeast(0)

/** Each Space's width with its name, cut at what the row has for one. */
@Composable
internal fun namedWidths(spaces: List<Space>, geometry: SpacesBarGeometry): List<Float> {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val names = spaces.map { it.name }
    return remember(names, geometry, density) {
        names.map { name ->
            val text = measurer.measure(name, HiTechCloudMailTextStyle.SubheadMedium.style, maxLines = 1).size.width / density.density
            // A pixel more, so a name that just fits is not cut for the rounding.
            (text + 1f + SpacesBarMeasures.aroundName).coerceAtMost(geometry.named)
        }
    }
}

/** The Spaces' colours by how much each is highlighted: one, or two on the way between them. */
internal fun blended(tints: List<Color>, weight: (Int) -> Float): Color {
    var red = 0f
    var green = 0f
    var blue = 0f
    tints.forEachIndexed { index, tint ->
        red += tint.red * weight(index)
        green += tint.green * weight(index)
        blue += tint.blue * weight(index)
    }
    return Color(red.coerceIn(0f, 1f), green.coerceIn(0f, 1f), blue.coerceIn(0f, 1f))
}

/** Fades out at the start with more [before] it and at the end with more [after] it, while it [fades] at all. */
internal fun Modifier.fadesAtEnds(fades: () -> Boolean, before: () -> Boolean, after: () -> Boolean, isRtl: Boolean): Modifier = this
    // A layer of its own only while there is something to fade.
    .graphicsLayer { compositingStrategy = if (fades()) CompositingStrategy.Offscreen else CompositingStrategy.Auto }
    .drawWithContent {
        drawContent()
        if (!fades()) return@drawWithContent
        val start = if (before()) Color.Transparent else Color.Black
        val end = if (after()) Color.Transparent else Color.Black
        val fade = (26.dp.toPx() / size.width).coerceAtMost(0.5f)
        drawRect(
            Brush.horizontalGradient(
                0f to if (isRtl) end else start,
                fade to Color.Black,
                1f - fade to Color.Black,
                1f to if (isRtl) start else end,
            ),
            blendMode = BlendMode.DstIn,
        )
    }

/** A Space's glyph, its name beside it when highlighted in the open row, and its unread dot when not. */
@Composable
internal fun SpaceFace(space: Space, dot: SpaceDot?, weight: () -> Float, progress: () -> Float, geometry: SpacesBarGeometry) {
    val colors = HiTechCloudMailTheme.colors
    val ink = spaceInk(spaceColor(space.color), colors.surfaceRaised, colors.isDark)
    Layout(
        content = {
            Box(Modifier.graphicsLayer { alpha = weight() }) { SpaceGlyph(space.icon, space.name, ink, SpacesBarMeasures.glyph.dp) }
            Box(Modifier.graphicsLayer { alpha = 1f - weight() }) { SpaceGlyph(space.icon, space.name, colors.textSecondary, SpacesBarMeasures.glyph.dp) }
            Text(
                space.name,
                style = HiTechCloudMailTextStyle.SubheadMedium.style,
                color = colors.textPrimary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.graphicsLayer { alpha = weight() * geometry.arriving(progress()) },
            )
            Box(Modifier.graphicsLayer { alpha = if (dot == null) 0f else (1f - weight()) * geometry.arriving(progress()) }) {
                SpaceUnreadDot(dot?.muted == true, ring = colors.bgList, size = 7.dp, stroke = 1.5.dp)
            }
        },
    ) { (lit, plain, title, unread), constraints ->
        val litGlyph = lit.measure(Constraints())
        val plainGlyph = plain.measure(Constraints())
        val words = title.measure(Constraints(maxWidth = px(geometry.named - SpacesBarMeasures.aroundName)))
        val dotPlaced = unread.measure(Constraints())
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        layout(width, height) {
            // The glyph in the middle, making room for the name as it comes.
            val named = weight() * progress().coerceIn(0f, 1f)
            val room = named * (SpacesBarMeasures.glyphGap.dp.toPx() + words.width)
            val glyphSide = SpacesBarMeasures.glyph.dp.toPx()
            // Its sides are uneven with a name, which stands further from the end.
            val uneven = named * (SpacesBarMeasures.itemEnd - SpacesBarMeasures.itemStart).dp.toPx()
            val middle = (width - room - uneven) / 2f
            for (glyph in listOf(litGlyph, plainGlyph)) {
                glyph.placeRelative((middle - glyph.width / 2f).roundToInt(), (height - glyph.height) / 2)
            }
            words.placeRelative((middle + glyphSide / 2 + SpacesBarMeasures.glyphGap.dp.toPx()).roundToInt(), (height - words.height) / 2)
            dotPlaced.placeRelative((middle + 6.5.dp.toPx()).roundToInt(), 13.5.dp.roundToPx())
        }
    }
}

/** "Work, 3 unread", as the switcher reads it. */
@Composable
internal fun spaceInRowName(space: Space, dot: SpaceDot?): String = when {
    dot == null -> space.name
    dot.muted -> pluralStringResource(R.plurals.spaces_item_unread_muted, dot.unread, space.name, dot.unread)
    else -> pluralStringResource(R.plurals.spaces_item_unread, dot.unread, space.name, dot.unread)
}
