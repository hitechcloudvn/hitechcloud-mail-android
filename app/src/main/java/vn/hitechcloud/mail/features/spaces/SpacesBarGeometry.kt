package vn.hitechcloud.mail.features.spaces

import vn.hitechcloud.mail.design.TabBarMeasures
import kotlin.math.abs
import kotlin.math.max

// The folding Spaces bar's arithmetic, apart from Compose so it can be tested: where everything
// is for how far the bar is open, what is under a finger, and what a touch means. All of it is in
// dp, measured from the bar's start edge (the right one in a right-to-left language), so nothing
// here knows about direction except [logicalX].

/** The bar's measures (Figma: Android/Spaces Bar and the kit's Space Bar Item; iOS: SpacesBar). */
object SpacesBarMeasures {
    val height = TabBarMeasures.height.value
    /** From the screen's sides. */
    val margin = TabBarMeasures.margin.value
    /** Between the tabs and the Spaces. */
    const val gap = 8f
    /** The widest the bar gets (a phone on its side), so its tabs stay together. */
    const val maxWidth = 480f
    /** The highlight's distance from the edges, and an item's from the row's ends. */
    const val inset = 4f
    /** A Space in the open row with its glyph alone. */
    const val item = 44f
    const val itemGap = 4f
    /** A Space with its name, at the widest. */
    const val named = 168f
    /** The glyph, its distance from the name, and from the item's sides when it has one. */
    const val glyph = 22f
    const val glyphGap = 8f
    const val itemStart = 14f
    const val itemEnd = 18f
    /** What an item with a name has beside the name itself. */
    const val aroundName = itemStart + glyph + glyphGap + itemEnd
    /** What a tab has beside its name, at the least. */
    const val aroundTab = 8f
    /** The end of the row "+" keeps, [inset] short of the bar's end. */
    const val add = 48f
    /** The open tab's icon, alone in the circle. */
    const val foldedGlyph = 24f
    /** How far the row can be pulled past its ends. */
    const val stretch = 30f
    /** How far above the bar a finger lets go of the Spaces. */
    const val cancelAbove = 70f
}

internal fun mix(from: Float, to: Float, by: Float): Float = from + (to - from) * by

/** A point's distance from the bar's start edge, for a touch at [x] from its left. */
internal fun logicalX(x: Float, width: Float, isRtl: Boolean): Float = if (isRtl) width - x else x

/** Where something is along the bar, and how much it shows. */
data class BarPlace(val start: Float, val width: Float, val alpha: Float = 1f)

/** What is under a finger. */
sealed interface BarTarget {
    data class Space(val index: Int) : BarTarget
    data object Add : BarTarget
    /** Well above the bar: letting go there changes nothing. */
    data object Away : BarTarget
}

/**
 * The open row: each Space [named] wide when it is the highlighted one, [SpacesBarMeasures.item]
 * when it is not, and between the two as the highlight moves ([weight], 0 to 1, summing to 1),
 * seen through a window [view] wide.
 */
class SpacesRow(private val named: List<Float>, private val view: Float, private val weight: (Int) -> Float) {
    val count: Int get() = named.size

    fun width(index: Int): Float = mix(SpacesBarMeasures.item, named[index], weight(index))

    /** An item's start, before scrolling. */
    fun start(index: Int): Float {
        var at = SpacesBarMeasures.inset
        for (i in 0 until index) at += width(i) + SpacesBarMeasures.itemGap
        return at
    }

    /** How far the row scrolls; 0 when every Space fits. */
    val maxScroll: Float
        get() = if (count == 0) 0f else max(0f, start(count - 1) + width(count - 1) + SpacesBarMeasures.inset - view)

    fun clamp(scroll: Float): Float = scroll.coerceIn(0f, maxScroll)

    /** The scroll that puts [index] in the middle, or as near as the row goes. */
    fun centered(index: Int): Float =
        if (index !in named.indices) 0f else clamp(start(index) + width(index) / 2 - view / 2)

    /** The nearest scroll to [scroll] that shows all of [index] at the row's far end. */
    fun showingEnd(index: Int, scroll: Float): Float =
        clamp(max(scroll, start(index) + width(index) + SpacesBarMeasures.inset - view))

    /** The Space at [x] in the window, the gaps shared between neighbours; the last one past the end. */
    fun at(x: Float, scroll: Float): Int {
        for (i in 0 until count - 1) {
            if (x + scroll < start(i) + width(i) + SpacesBarMeasures.itemGap / 2) return i
        }
        return count - 1
    }
}

/** The bar [width] wide, for any progress: 0 the tabs open and the Spaces a button, 1 the other way round. */
class SpacesBarGeometry(val width: Float) {
    private val height = SpacesBarMeasures.height

    /** The tabs' width while they are the wide one, and the Spaces' once they are. */
    val wide: Float = width - height - SpacesBarMeasures.gap

    /** The open row's window: what "+" leaves of it. */
    val view: Float = wide - SpacesBarMeasures.add

    /** The widest a Space's name makes its item here: in view whole, with some of a neighbour. */
    val named: Float = SpacesBarMeasures.named.coerceAtMost(max(SpacesBarMeasures.item, view - SpacesBarMeasures.inset * 2))

    fun tabs(progress: Float): BarPlace = BarPlace(0f, mix(wide, height, progress).coerceAtLeast(0f))

    fun spaces(progress: Float): BarPlace {
        val start = tabs(progress).width + SpacesBarMeasures.gap
        return BarPlace(start, (width - start).coerceAtLeast(0f))
    }

    /** The Spaces' names and the ones not shown: from the middle on. */
    fun arriving(progress: Float): Float = (progress * 1.9f - 0.9f).coerceIn(0f, 1f)

    /** The wash behind the highlighted Space, between two of them while it moves. */
    fun highlight(row: SpacesRow, weight: (Int) -> Float, scroll: Float, progress: Float): BarPlace {
        var start = 0f
        var width = 0f
        for (i in 0 until row.count) {
            start += weight(i) * (row.start(i) - scroll)
            width += weight(i) * row.width(i)
        }
        val inset = SpacesBarMeasures.inset
        return BarPlace(mix(inset, start, progress), mix(height - inset * 2, width, progress.coerceIn(0f, 1f)))
    }

    /** What is at [x], [y] (from the bar's start and top) with the row open. */
    fun target(x: Float, y: Float, row: SpacesRow, scroll: Float): BarTarget {
        val inRow = x - spaces(1f).start
        return when {
            y < -SpacesBarMeasures.cancelAbove || row.count == 0 -> BarTarget.Away
            inRow > view -> BarTarget.Add
            else -> BarTarget.Space(row.at(inRow, scroll))
        }
    }

    companion object {
        /** Where the open row starts, after the folded tabs. */
        val rowStart = SpacesBarMeasures.height + SpacesBarMeasures.gap

        /** For an open row [width] wide with no tabs beside it (the sidebar's): a point in it is [rowStart] further along. */
        fun ofRow(width: Float) = SpacesBarGeometry(width + rowStart)
    }
}
