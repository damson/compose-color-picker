package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.robolectric.annotation.Config

class ColorPickerSheetLayoutTest : ColorPickerDialogTestBase() {

    /**
     * The turned screen is the short one: a colour field area sized from the width alone
     * pushes everything under it, the buttons last, out of the window.
     */
    @Test
    @Config(qualifiers = "w891dp-h411dp-land")
    fun `Should keep the buttons inside a turned window`() {
        setPicker()

        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w891dp-h240dp-land")
    fun `Should keep the buttons inside a window nearly too short for anything`() {
        setPicker()

        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).assertIsDisplayed()
    }

    @Test
    fun `Should keep the buttons inside an upright window`() {
        setPicker()

        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).assertIsDisplayed()
    }

    /** A narrow window's line beside the buttons holds under two recents, so the three go on
     *  a line of their own and pick keeps its one line of text. */
    @Test
    @Config(qualifiers = "w320dp-h640dp")
    fun `Should keep pick whole in a narrow window with every recent shown`() {
        setPicker(recentColors = THREE_RECENTS)

        assertThat(placedRecents()).describedAs("the recents shown").hasSize(THREE_RECENTS.size)

        val pick = composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm)
        pick.assertIsDisplayed()
        val pickDpRect = pick.getBoundsInRoot()
        val cancelDpRect = composeContentTestRule.onNodeWithText(
            TEST_STRINGS.cancel,
        ).getBoundsInRoot()
        assertThat(pickDpRect.bottom - pickDpRect.top)
            .describedAs("pick on one line, as tall as Cancel")
            .isEqualTo(cancelDpRect.bottom - cancelDpRect.top)
    }

    /** Beside the buttons, the recents leave the colour field area the line they would
     *  otherwise take. */
    @Test
    @Config(qualifiers = "w800dp-h1280dp-port")
    fun `Should seat the recents beside the buttons Where the sheet is wide enough`() {
        setPicker(recentColors = THREE_RECENTS)

        val recent = composeContentTestRule.onAllNodesWithContentDescription(
            TEST_STRINGS.recent,
        )[0]
            .getBoundsInRoot()
        val pickDpRect = composeContentTestRule.onNodeWithText(
            TEST_STRINGS.confirm,
        ).getBoundsInRoot()
        assertThat(
            recent.top,
        ).describedAs("recent top above pick's bottom").isLessThan(pickDpRect.bottom)
        assertThat(
            recent.bottom,
        ).describedAs("recent bottom below pick's top").isGreaterThan(pickDpRect.top)
        val cancelDpRect = composeContentTestRule.onNodeWithText(
            TEST_STRINGS.cancel,
        ).getBoundsInRoot()
        assertThat(
            cancelDpRect.left - placedRecents().maxOf {
                it.right
            },
        ).describedAs("the gap before Cancel")
            .isGreaterThanOrEqualTo(48.dp)
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should answer a touch across 48dp on the sliders and the recents, however small they are drawn`() {
        setPicker(recentColors = THREE_RECENTS)

        val controls = listOf(
            composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hue),
            composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.opacity),
        ) + List(THREE_RECENTS.size) {
            composeContentTestRule.onAllNodesWithContentDescription(
                TEST_STRINGS.recent,
            )[it]
        }

        controls.forEach { control ->
            val bounds = control.getBoundsInRoot()
            assertThat(bounds.bottom - bounds.top).isGreaterThanOrEqualTo(48.dp)
        }
        controls.drop(2).forEach { recent ->
            val bounds = recent.getBoundsInRoot()
            assertThat(bounds.right - bounds.left).isGreaterThanOrEqualTo(48.dp)
        }
    }

    /** One dp under Material's compact height, the tallest window that seats an end sheet. The
     *  sheet does not choose the arrangement: beside leaves the larger area here, as it does
     *  in the window just over that height below. */
    @Test
    @Config(qualifiers = "w600dp-h479dp-land")
    fun `Should keep the colour field area beside the controls and the pick button on screen in an end sheet`() {
        setPicker(recentColors = FOUR_RECENTS)

        assertBeside(largerThanDp = 200.dp)
        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).assertIsDisplayed()
    }

    /** Just over the compact height, where beside leaves the larger area. */
    @Test
    @Config(qualifiers = "w800dp-h500dp-land")
    fun `Should put the colour field area beside the controls Where that leaves it larger than stacking`() {
        setPicker(recentColors = FOUR_RECENTS)

        assertBeside(largerThanDp = 400.dp)
    }

    /** Short and narrow, a split screen, where beside still leaves the larger area. */
    @Test
    @Config(qualifiers = "w599dp-h400dp")
    fun `Should put the colour field area beside the controls in a short split screen`() {
        setPicker(recentColors = FOUR_RECENTS)

        assertBeside(largerThanDp = 250.dp)
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp-port")
    fun `Should stack the colour field area over the controls Where that leaves it larger`() {
        setPicker(recentColors = FOUR_RECENTS)

        assertStacked()
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should stack the colour field area over the controls in an expanded window from the compact height up`() {
        setPicker(recentColors = FOUR_RECENTS)

        assertStacked()
    }

    /** A tablet split top and bottom: beside, the colour field area takes the sheet's whole
     *  368dp inside height, which stacked it would share with the controls. */
    @Test
    @Config(qualifiers = "w1280dp-h400dp-land")
    fun `Should put the colour field area beside the controls in an expanded window under the compact height`() {
        setPicker(recentColors = FOUR_RECENTS)

        assertBeside(largerThanDp = 300.dp)
    }

    /** Too short for the controls beside the colour field area with the swatches on lines of
     *  their own: they keep to the buttons' line, as many as it holds a swatch clear of Cancel. */
    @Test
    @Config(qualifiers = "w891dp-h240dp-land")
    fun `Should keep the swatches on the buttons' line a swatch clear of Cancel in a window nearly too short`() {
        setPicker(recentColors = FOUR_RECENTS)

        val rootDpRect = composeContentTestRule.onRoot().getBoundsInRoot()
        val cancelDpRect = composeContentTestRule.onNodeWithText(
            TEST_STRINGS.cancel,
        ).getBoundsInRoot()
        listOf(TEST_STRINGS.confirm, TEST_STRINGS.cancel).forEach {
            val button = composeContentTestRule.onNodeWithText(it).getBoundsInRoot()
            assertThat(
                button.bottom,
            ).describedAs("%s's bottom", it).isLessThanOrEqualTo(rootDpRect.bottom)
            assertThat(
                button.bottom - button.top,
            ).describedAs("%s's height", it).isGreaterThanOrEqualTo(40.dp)
        }
        val shown = placedRecents()
        assertThat(
            shown,
        ).describedAs("the recents the line holds").isNotEmpty.hasSizeLessThan(FOUR_RECENTS.size)
        assertThat(
            cancelDpRect.left - shown.maxOf {
                it.right
            },
        ).describedAs("the gap before Cancel")
            .isGreaterThanOrEqualTo(48.dp)
        assertThat(
            shown.first().bottom,
        ).describedAs("a recent's bottom, on Cancel's line").isGreaterThan(cancelDpRect.top)
        val selected = composeContentTestRule.onNodeWithContentDescription(
            TEST_STRINGS.selected,
        ).getBoundsInRoot()
        assertThat(selected.right).describedAs("the colour being mixed, first")
            .isLessThanOrEqualTo(shown.minOf { it.left })
        composeContentTestRule.onNodeWithText(
            TEST_STRINGS.title,
        ).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w640dp-h360dp-land")
    fun `Should keep the buttons inside a small turned phone with every recent shown`() {
        setPicker(recentColors = FOUR_RECENTS)

        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).assertIsDisplayed()
        assertThat(
            placedRecents(),
        ).describedAs("the recents shown, with height to spare").hasSize(4)
    }

    @Test
    @Config(qualifiers = "w891dp-h411dp-land", fontScale = 1.3f)
    fun `Should keep the buttons inside a turned window in large text`() {
        setPicker(recentColors = FOUR_RECENTS)

        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).assertIsDisplayed()
    }

    /** The cap is the sheet's, padding included. Only a dialog, an end sheet or a popover
     *  takes it, so this window seats a stacked dialog, which uncapped runs wider than 560dp. */
    @Test
    @Config(qualifiers = "w800dp-h1280dp-port")
    fun `Should cap the stacked sheet's whole width`() {
        setPicker(recentColors = FOUR_RECENTS)

        assertStacked()
        val sheetDpRect = sheetBounds()
        assertThat(sheetDpRect.right - sheetDpRect.left).isLessThanOrEqualTo(560.dp)
    }

    /** A short split window has no height for a line of swatches above the buttons, so they
     *  keep to the buttons' line though it holds fewer than two recents. */
    @Test
    @Config(qualifiers = "w560dp-h240dp-land")
    fun `Should keep the swatches on the buttons' line Where the height has no line for them`() {
        setPicker(recentColors = FOUR_RECENTS)

        val pickDpRect = composeContentTestRule.onNodeWithText(
            TEST_STRINGS.confirm,
        ).getBoundsInRoot()
        val shown = placedRecents()
        assertThat(shown).describedAs("the recents the line holds").isNotEmpty.hasSizeLessThan(2)
        assertThat(
            shown.single().bottom,
        ).describedAs("the recent, on pick's line").isGreaterThan(pickDpRect.top)
    }

    /** A side sheet's line beside the buttons holds two recents or more but not four, so the
     *  swatches are on it with none, one or four. The sheet holds its footer at its foot, so
     *  the buttons stay put either way: the colour being mixed is what would move. */
    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should keep the swatches where they are As the recents fill up`() {
        val recentColorsMutableState = mutableStateOf(emptyList<Int>())
        composeContentTestRule.setContent {
            ColorPickerDialog(
                initialColor = RED,
                recentColors = recentColorsMutableState.value,
                onColorPick = {},
                onDismissRequest = {},
                colorPickerStrings = TEST_STRINGS,
            )
        }
        val withNone = selectedSwatch()
        val pickDpRect = composeContentTestRule.onNodeWithText(
            TEST_STRINGS.confirm,
        ).getBoundsInRoot()
        assertThat(
            withNone.bottom,
        ).describedAs("the colour being mixed, on pick's line").isGreaterThan(pickDpRect.top)

        for (shown in listOf(listOf(TEAL), FOUR_RECENTS)) {
            recentColorsMutableState.value = shown
            composeContentTestRule.waitForIdle()
            assertThat(
                selectedSwatch(),
            ).describedAs("the colour being mixed, with ${shown.size}").isEqualTo(withNone)
            assertThat(
                placedRecents(),
            ).describedAs("the recents shown, of ${shown.size}").isNotEmpty
                .allSatisfy {
                    assertThat(
                        it.bottom,
                    ).describedAs("a recent, on pick's line").isGreaterThan(pickDpRect.top)
                }
        }
    }
}

private const val RED = 0xFFFF0000.toInt()
private const val TEAL = 0xFF17A2B8.toInt()
private val THREE_RECENTS = listOf(TEAL, 0xFF8E4585.toInt(), 0xFFE0A100.toInt())
private val FOUR_RECENTS = THREE_RECENTS + 0xFF2E7D32.toInt()
