package vn.hitechcloud.mail.features.spaces

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The Spaces row's places and targets. */
class SpacesBarGeometryTest {
    // A 368 dp phone: 328 across, 258 for the wide side, 210 for the row's window.
    private val bar = SpacesBarGeometry(328f)

    private fun row(count: Int, highlighted: Int = 0, named: Float = 100f) =
        SpacesRow(List(count) { named }, bar.view) { if (it == highlighted) 1f else 0f }

    private fun near(expected: Float, actual: Float) = assertEquals(expected, actual, 0.01f)

    @Test fun theTwoSidesTradePlaces() {
        assertEquals(BarPlace(0f, 258f), bar.tabs(0f))
        assertEquals(BarPlace(266f, 62f), bar.spaces(0f))
        assertEquals(BarPlace(0f, 62f), bar.tabs(1f))
        assertEquals(BarPlace(70f, 258f), bar.spaces(1f))
        // The gap and the bar's end hold all the way, past the ends of the spring too.
        for (progress in listOf(-0.04f, 0f, 0.3f, 0.7f, 1f, 1.04f)) {
            val spaces = bar.spaces(progress)
            near(bar.tabs(progress).width + 8f, spaces.start)
            near(328f, spaces.start + spaces.width)
        }
    }

    @Test fun namesArriveWithTheRow() {
        assertEquals(0f, bar.arriving(0f))
        assertEquals(1f, bar.arriving(1f))
    }

    @Test fun theWashIsBehindTheShownSpace() {
        val row = row(5, highlighted = 2)
        assertEquals(BarPlace(4f, 54f), bar.highlight(row, { if (it == 2) 1f else 0f }, 30f, 0f))
        assertEquals(BarPlace(row.start(2) - 30f, 100f), bar.highlight(row, { if (it == 2) 1f else 0f }, 30f, 1f))
    }

    @Test fun theHighlightPassesBetweenTwoSpaces() {
        val weights = listOf(0.5f, 0.5f, 0f)
        val row = SpacesRow(List(3) { 100f }, bar.view, weights::get)
        near(72f, row.width(0))
        near(44f, row.width(2))
        val wash = bar.highlight(row, weights::get, 0f, 1f)
        near((row.start(0) + row.start(1)) / 2, wash.start)
        near(72f, wash.width)
    }

    @Test fun theRowScrollsOnlyWhenItOverflows() {
        assertEquals(0f, row(3).maxScroll)
        // 4 + 100 + 4 × (4 + 44) + 4 = 300, less the window.
        val row = row(5)
        near(90f, row.maxScroll)
        assertEquals(0f, row.clamp(-20f))
        near(90f, row.clamp(500f))
        assertEquals(0f, row.centered(0))
        near(90f, row(5, highlighted = 4).centered(4))
        // One past the window's end comes in whole; one in view moves nothing.
        near(90f, row(5, highlighted = 4).showingEnd(4, 0f))
        assertEquals(20f, row.showingEnd(0, 20f))
        val middle = row(9, highlighted = 4)
        near(bar.view / 2, middle.start(4) + middle.width(4) / 2 - middle.centered(4))
    }

    @Test fun aNameIsCutAtWhatTheRowHas() {
        assertEquals(168f, bar.named)
        assertTrue(SpacesBarGeometry(288f).named <= SpacesBarGeometry(288f).view - 8f)
    }

    @Test fun aFingerFindsWhatItIsOver() {
        val row = row(5, highlighted = 1)
        // The row's window starts at 70; items at 4, 52 (100 wide), 156…
        assertEquals(BarTarget.Space(0), bar.target(70f + 10f, 31f, row, 0f))
        assertEquals(BarTarget.Space(1), bar.target(70f + 53f, 31f, row, 0f))
        // The far end of a wide item is still that item.
        assertEquals(BarTarget.Space(1), bar.target(70f + 151f, 31f, row, 0f))
        assertEquals(BarTarget.Space(2), bar.target(70f + 157f, 31f, row, 0f))
        assertEquals(BarTarget.Space(3), bar.target(70f + 157f, 31f, row, 48f))
        assertEquals(BarTarget.Add, bar.target(300f, 31f, row, 0f))
        // Short of the row's end, past the last Space, it is the last one.
        assertEquals(BarTarget.Space(1), bar.target(70f + 200f, 31f, row(2, highlighted = 1), 0f))
        assertEquals(BarTarget.Space(0), bar.target(80f, -60f, row, 0f))
        assertEquals(BarTarget.Away, bar.target(80f, -71f, row, 0f))
    }

    @Test fun rightToLeftIsMeasuredFromTheRight() {
        // The Space button is at the left there: its middle is 31 from that side.
        near(297f, logicalX(31f, 328f, isRtl = true))
        near(31f, logicalX(31f, 328f, isRtl = false))
        assertTrue(logicalX(31f, 328f, isRtl = true) >= bar.spaces(0f).start)
        assertEquals(BarTarget.Add, bar.target(logicalX(20f, 328f, isRtl = true), 31f, row(5), 0f))
        assertEquals(BarTarget.Space(0), bar.target(logicalX(250f, 328f, isRtl = true), 31f, row(5), 0f))
    }
}
