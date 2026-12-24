package com.devddagnet.colorpicker.lib

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.robolectric.annotation.Config

class ColorPickerSheetLayoutTest : ColorPickerSheetTestBase() {

    /**
     * The turned screen is the short one: a color field area sized from the width alone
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

    /** Beside the buttons, the recents leave the color field area the line they would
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
    fun `Should keep the color field area beside the controls and the pick button on screen in an end sheet`() {
        setPicker(recentColors = FOUR_RECENTS)

        assertBeside(largerThanDp = 200.dp)
        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).assertIsDisplayed()
    }

    /** Just over the compact height, where beside leaves the larger area. */
    @Test
    @Config(qualifiers = "w800dp-h500dp-land")
    fun `Should put the color field area beside the controls Where that leaves it larger than stacking`() {
        setPicker(recentColors = FOUR_RECENTS)

        assertBeside(largerThanDp = 400.dp)
    }

    /** Short and narrow, a split screen, where beside still leaves the larger area. */
    @Test
    @Config(qualifiers = "w599dp-h400dp")
    fun `Should put the color field area beside the controls in a short split screen`() {
        setPicker(recentColors = FOUR_RECENTS)

        assertBeside(largerThanDp = 250.dp)
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp-port")
    fun `Should stack the color field area over the controls Where that leaves it larger`() {
        setPicker(recentColors = FOUR_RECENTS)

        assertStacked()
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should stack the color field area over the controls in an expanded window from the compact height up`() {
        setPicker(recentColors = FOUR_RECENTS)

        assertStacked()
    }

    /** A tablet split top and bottom: beside, the color field area takes the sheet's whole
     *  368dp inside height, which stacked it would share with the controls. */
    @Test
    @Config(qualifiers = "w1280dp-h400dp-land")
    fun `Should put the color field area beside the controls in an expanded window under the compact height`() {
        setPicker(recentColors = FOUR_RECENTS)

        assertBeside(largerThanDp = 300.dp)
    }

    /** Too short for the controls beside the color field area with the swatches on lines of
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
        assertThat(selected.right).describedAs("the color being mixed, first")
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
     *  the buttons stay put either way: the color being mixed is what would move. */
    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should keep the swatches where they are As the recents fill up`() {
        val recentColorsMutableState = mutableStateOf(emptyList<Int>())
        composeContentTestRule.setContent {
            ColorPickerSheet(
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
        ).describedAs("the color being mixed, on pick's line").isGreaterThan(pickDpRect.top)

        for (shown in listOf(listOf(TEAL), FOUR_RECENTS)) {
            recentColorsMutableState.value = shown
            composeContentTestRule.waitForIdle()
            assertThat(
                selectedSwatch(),
            ).describedAs("the color being mixed, with ${shown.size}").isEqualTo(withNone)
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

    /** The tightest window the sheet seats: the field shares the title's line, so it costs the
     *  controls no line of their own, and it shows every digit inside the sheet. */
    @Test
    @Config(qualifiers = "w891dp-h240dp-land")
    fun `Should show the hex field whole inside the sheet in a window nearly too short`() {
        setPicker(recentColors = FOUR_RECENTS)

        assertHexFieldWhole()
        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w891dp-h411dp-land")
    fun `Should show the hex field whole inside an end sheet`() {
        setPicker(recentColors = FOUR_RECENTS)

        assertBeside(largerThanDp = 300.dp)
        assertHexFieldWhole()
    }

    @Test
    @Config(qualifiers = "w673dp-h841dp-port")
    fun `Should show the hex field whole inside the page past a fold`() {
        setPicker(fold = PickerFold(DpRect(336.dp, 0.dp, 340.dp, 841.dp), isVertical = true))

        assertHexFieldWhole()
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should show the hex field whole inside the popover`() {
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = RED,
                onColorPick = {},
                onDismissRequest = {},
                recentColors = FOUR_RECENTS,
                colorPickerStrings = TEST_STRINGS,
                pickerFold = null,
                hasFinePointer = true,
            )
        }

        assertHexFieldWhole()
        val fieldDpRect = hexFieldBounds()
        assertThat(fieldDpRect.bottom - fieldDpRect.top)
            .describedAs("the field, a fine pointer's touch target tall")
            .isEqualTo(ColorPickerDefaults.finePointerDimensions().touchTarget)
    }

    /**
     * The keyboard rising for the hex field moves nothing: the sheet keeps its arrangement, so the
     * field it typed into is still the one composed, and still focused. Under `safeDrawing`, a
     * keyboard this tall turns the phone's stacked sheet to the color field area beside the controls.
     */
    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should keep the sheet as it was When the soft keyboard rises for the hex field`() {
        lateinit var view: View
        composeContentTestRule.setContent {
            view = LocalView.current
            ColorPickerSheet(RED, onColorPick = {
            }, onDismissRequest = {}, colorPickerStrings = TEST_STRINGS)
        }
        val field = composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hexField)
        field.requestFocus()
        val beforeArea = composeContentTestRule.onNodeWithContentDescription(
            TEST_STRINGS.colorFieldArea,
        ).getBoundsInRoot()

        composeContentTestRule.runOnIdle { view.riseSoftKeyboard(heightPx = view.height * 2 / 3) }
        composeContentTestRule.waitForIdle()

        assertThat(
            composeContentTestRule.onNodeWithContentDescription(
                TEST_STRINGS.colorFieldArea,
            ).getBoundsInRoot(),
        ).describedAs("the color field area").isEqualTo(beforeArea)
        field.assertIsFocused()
    }

    /** The error line under the title's line, in the tightest window the sheet seats: the
     *  buttons stay inside the window with it showing. */
    @Test
    @Config(qualifiers = "w891dp-h240dp-land")
    fun `Should keep the buttons inside a window nearly too short While the hex field shows its error`() {
        setPicker(recentColors = FOUR_RECENTS)

        refuseHexText()

        assertButtonsInsideWindow()
    }

    @Test
    @Config(qualifiers = "w640dp-h360dp-land")
    fun `Should keep the buttons inside a small turned phone While the hex field shows its error`() {
        setPicker(recentColors = FOUR_RECENTS)

        refuseHexText()

        assertButtonsInsideWindow()
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun `Should keep the color field area above its smallest in the popover While the hex field shows its error`() {
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = RED,
                onColorPick = {},
                onDismissRequest = {},
                recentColors = FOUR_RECENTS,
                colorPickerStrings = TEST_STRINGS,
                pickerFold = null,
                hasFinePointer = true,
            )
        }

        refuseHexText()

        val areaDpRect = composeContentTestRule.onNodeWithContentDescription(
            TEST_STRINGS.colorFieldArea,
        ).getBoundsInRoot()
        assertThat(areaDpRect.bottom - areaDpRect.top)
            .isGreaterThan(ColorPickerDefaults.finePointerDimensions().smallestArea)
        assertButtonsInsideWindow()
    }

    /**
     * A host that resizes its window for the soft keyboard, rather than reporting it as an inset,
     * hands the sheet a shorter window. While the hex field has focus the sheet keeps its
     * arrangement, so the field is not composed again and keeps the focus holding the keyboard up.
     */
    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should keep the arrangement and the hex field's focus When the window shrinks for the keyboard`() {
        var windowHeightDp by mutableStateOf(891.dp)
        composeContentTestRule.setContent {
            Box(Modifier.fillMaxWidth().height(windowHeightDp)) {
                ColorPickerSheet(RED, onColorPick = {
                }, onDismissRequest = {}, colorPickerStrings = TEST_STRINGS)
            }
        }
        val field = composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hexField)
        field.requestFocus()

        windowHeightDp = SHRUNK_FOR_KEYBOARD_DP
        composeContentTestRule.waitForIdle()

        field.assertIsFocused()
        assertStacked()
    }

    /** The same shorter window chooses the other arrangement once the field has no focus. */
    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should put the color field area beside the controls In the window shrunk for the keyboard`() {
        composeContentTestRule.setContent {
            Box(Modifier.fillMaxWidth().height(SHRUNK_FOR_KEYBOARD_DP)) {
                ColorPickerSheet(RED, onColorPick = {
                }, onDismissRequest = {}, colorPickerStrings = TEST_STRINGS)
            }
        }

        assertBeside(largerThanDp = 0.dp)
    }

    /**
     * Text twice the size on a small phone: the field, measured in that text, leaves the title too
     * little room beside it, so it goes under the title rather than breaking its words.
     */
    @Test
    @Config(qualifiers = "w360dp-h640dp-port", fontScale = 2f)
    fun `Should keep the title's words whole and the hex field inside the sheet in large text`() {
        setPicker()

        val textLayoutResults = mutableListOf<TextLayoutResult>()
        composeContentTestRule.onNodeWithText(TEST_STRINGS.title)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        val titleLayout = textLayoutResults.single()
        val text = titleLayout.layoutInput.text.text
        (0 until titleLayout.lineCount - 1).forEach { line ->
            val end = titleLayout.getLineEnd(line)
            assertThat(text[end - 1].isWhitespace() || text[end].isWhitespace())
                .describedAs("line %s of the title ends between words", line).isTrue
        }
        assertHexFieldWhole()
    }

    private fun refuseHexText() {
        val field = composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hexField)
        field.performTextReplacement("1FD8F")
        field.performImeAction()
        composeContentTestRule.onNodeWithText(TEST_STRINGS.invalidHex).assertIsDisplayed()
    }

    private fun assertButtonsInsideWindow() {
        val rootDpRect = composeContentTestRule.onRoot().getBoundsInRoot()
        listOf(TEST_STRINGS.confirm, TEST_STRINGS.cancel).forEach {
            assertThat(composeContentTestRule.onNodeWithText(it).getBoundsInRoot().bottom)
                .describedAs("%s's bottom", it).isLessThanOrEqualTo(rootDpRect.bottom)
        }
    }

    private fun hexFieldBounds() = composeContentTestRule.onNodeWithContentDescription(
        TEST_STRINGS.hexField,
    ).getBoundsInRoot()

    /** The field inside the sheet's bounds and the window's, and no narrower than it measures. */
    private fun assertHexFieldWhole() {
        val field = composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hexField)
        field.assertIsDisplayed()
        val fieldDpRect = hexFieldBounds()
        val sheetDpRect = sheetBounds()
        val rootDpRect = composeContentTestRule.onRoot().getBoundsInRoot()
        assertThat(
            fieldDpRect.left,
        ).describedAs("the field's start").isGreaterThanOrEqualTo(sheetDpRect.left)
        assertThat(
            fieldDpRect.right,
        ).describedAs("the field's end").isLessThanOrEqualTo(sheetDpRect.right)
        assertThat(
            fieldDpRect.top,
        ).describedAs("the field's top").isGreaterThanOrEqualTo(rootDpRect.top)
        assertThat(
            fieldDpRect.bottom,
        ).describedAs("the field's bottom").isLessThanOrEqualTo(rootDpRect.bottom)
        assertThat(field.editableText()).isEqualTo("#FF0000")
    }
}

/** Dispatches the insets a soft keyboard [heightPx] tall reports, the way the window does. */
private fun View.riseSoftKeyboard(heightPx: Int) {
    val insets = WindowInsetsCompat.Builder()
        .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, heightPx))
        .setVisible(WindowInsetsCompat.Type.ime(), true)
        .build()
    ViewCompat.dispatchApplyWindowInsets(this, insets)
}

/** An upright phone's window less a soft keyboard, where the color field area goes beside. */
private val SHRUNK_FOR_KEYBOARD_DP = 300.dp

private const val RED = 0xFFFF0000.toInt()
private const val TEAL = 0xFF17A2B8.toInt()
private val THREE_RECENTS = listOf(TEAL, 0xFF8E4585.toInt(), 0xFFE0A100.toInt())
private val FOUR_RECENTS = THREE_RECENTS + 0xFF2E7D32.toInt()
