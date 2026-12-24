package com.devddagnet.colorpicker.lib

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.robolectric.annotation.Config

class PresetColorsTest : ColorPickerSheetTestBase() {

    private var picked = 0
    private val reported = mutableListOf<Int>()

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should offer every preset on lines of their own above the recents`() {
        setPresetPicker(TEN_PRESETS, recentColors = listOf(TEAL))

        val presets = composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.preset)
        val presetRects = presets.fetchSemanticsNodes().indices.map {
            presets[it].assertIsDisplayed().getBoundsInRoot()
        }
        val recentRect = composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.recent)
            .getBoundsInRoot()
        assertThat(presetRects).hasSize(TEN_PRESETS.size)
            .allMatch { it.bottom <= recentRect.top }
        assertThat(presetRects.map { it.top }.distinct()).describedAs("the presets' lines")
            .hasSizeGreaterThan(1)
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should offer no presets While the host gives none`() {
        setPresetPicker(emptyList(), recentColors = listOf(TEAL))

        assertThat(
            composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.preset)
                .fetchSemanticsNodes(),
        ).isEmpty()
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should hand back a preset on one tap`() {
        setPresetPicker(TEN_PRESETS)

        composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.preset)[2]
            .performTouchInput { click(center) }

        assertThat(pick()).isEqualTo(TEN_PRESETS[2])
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should report a preset on the tap that picks it`() {
        setPresetPicker(TEN_PRESETS)

        composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.preset)[3]
            .performTouchInput { click(center) }

        assertThat(reported).containsExactly(TEN_PRESETS[3])
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should hand back a preset When its click action is performed`() {
        setPresetPicker(TEN_PRESETS)
        val preset = composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.preset)[1]

        assertThat(preset.config(SemanticsProperties.Role)).isEqualTo(Role.Button)
        assertThat(preset.config(SemanticsActions.OnClick)?.label)
            .isEqualTo(TEST_STRINGS.usePreset)
        preset.performSemanticsAction(SemanticsActions.OnClick)

        assertThat(pick()).isEqualTo(TEN_PRESETS[1])
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should reach the first preset On Tab from the opacity slider`() {
        setPresetPicker(TEN_PRESETS)

        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.opacity)
            .requestFocus()
            .performKeyInput { pressKey(Key.Tab) }

        composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.preset)[0]
            .assertIsFocused()
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should pick a preset On Enter once a keyboard has focused it`() {
        setPresetPicker(TEN_PRESETS)

        composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.preset)[4]
            .requestFocus()
            .performKeyInput { pressKey(Key.Enter) }

        assertThat(reported).containsExactly(TEN_PRESETS[4])
    }

    /** A release whose press began elsewhere, as when Enter is held while focus moves onto the
     *  swatch, picks nothing. */
    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should pick nothing On an Enter released without its press on the preset`() {
        setPresetPicker(TEN_PRESETS)
        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.opacity)
            .requestFocus()
            .performKeyInput { keyDown(Key.Enter) }

        composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.preset)[4]
            .requestFocus()
            .performKeyInput { keyUp(Key.Enter) }

        assertThat(reported).isEmpty()
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should pick nothing On Enter with Ctrl held`() {
        setPresetPicker(TEN_PRESETS)

        composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.preset)[4]
            .requestFocus()
            .performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.Enter) } }

        assertThat(reported).isEmpty()
    }

    /** The buttons' line leaves most presets out here: composed, never placed, and so never
     *  focused however long Tab is pressed. */
    @Test
    @Config(qualifiers = "w891dp-h240dp-land")
    fun `Should focus only the presets the buttons' line shows On Tab`() {
        setPresetPicker(TEN_PRESETS, recentColors = listOf(TEAL))
        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.opacity).requestFocus()
        val focusedPresets = mutableSetOf<Int>()

        repeat(TABS_PAST_EVERY_PART) {
            composeContentTestRule.onRoot().performKeyInput { pressKey(Key.Tab) }
            val focused = composeContentTestRule.onNode(isFocused()).fetchSemanticsNode()
            assertThat(focused.layoutInfo.isPlaced).describedAs("the focused part is placed")
                .isTrue()
            if (TEST_STRINGS.preset in
                focused.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
            ) {
                focusedPresets += focused.id
            }
        }
        assertThat(focusedPresets).describedAs("the presets Tab reached").isNotEmpty
    }

    /** Too short for a line of presets: they join the buttons' line, and the field keeps the
     *  side it had without them. */
    @Test
    @Config(qualifiers = "w891dp-h240dp-land")
    fun `Should leave the field its side and the buttons inside In a window nearly too short`() =
        assertPresetsTakeNoField(hasFinePointer = false)

    /** Robolectric's own window, whose height decides a stacked field's side. */
    @Test
    fun `Should leave the field its side and the buttons inside In a short stacked window`() =
        assertPresetsTakeNoField(hasFinePointer = false)

    @Test
    @Config(qualifiers = "w1280dp-h480dp-land")
    fun `Should leave the field its side and the buttons inside In the shortest popover`() =
        assertPresetsTakeNoField(hasFinePointer = true)

    @Test
    @Config(qualifiers = "w891dp-h240dp-land")
    fun `Should keep the presets the buttons' line holds after the recents In a window nearly too short`() {
        setPresetPicker(TEN_PRESETS, recentColors = listOf(TEAL))

        val presets = composeContentTestRule.onAllNodesWithContentDescription(TEST_STRINGS.preset)
        val placed = presets.fetchSemanticsNodes().indices
            .filter { presets[it].fetchSemanticsNode().layoutInfo.isPlaced }
            .map { presets[it].getBoundsInRoot() }
        val recentDpRect = composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.recent)
            .getBoundsInRoot()
        val cancelDpRect = composeContentTestRule.onNodeWithText(TEST_STRINGS.cancel)
            .getBoundsInRoot()
        assertThat(placed).describedAs("the presets the line holds").isNotEmpty
            .hasSizeLessThan(TEN_PRESETS.size)
            .allMatch { it.left >= recentDpRect.right && it.bottom > cancelDpRect.top }
    }

    private fun assertPresetsTakeNoField(hasFinePointer: Boolean) {
        var presetColors by mutableStateOf(emptyList<Int>())
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = RED,
                onColorPick = {},
                onDismissRequest = {},
                recentColors = listOf(TEAL),
                presetColors = presetColors,
                colorPickerStrings = TEST_STRINGS,
                pickerFold = null,
                hasFinePointer = hasFinePointer,
            )
        }
        val withoutDp = fieldSide()

        presetColors = TEN_PRESETS
        composeContentTestRule.waitForIdle()

        assertThat(fieldSide()).describedAs("the field's side with presets").isEqualTo(withoutDp)
        assertThat(withoutDp).isGreaterThanOrEqualTo(ColorPickerDefaults.dimensions().smallestArea)
        // Read clipped, so a button the sheet cuts short shows as shorter than a button is.
        val confirmDpRect = composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm)
            .getBoundsInRoot()
        assertThat(confirmDpRect.bottom).describedAs("the pick button's bottom")
            .isLessThanOrEqualTo(composeContentTestRule.onRoot().getBoundsInRoot().bottom)
        assertThat(confirmDpRect.bottom - confirmDpRect.top).describedAs("the pick button's height")
            .isGreaterThanOrEqualTo(BUTTON_LEAST_HEIGHT_DP)
    }

    private fun fieldSide(): Dp = composeContentTestRule.onNodeWithContentDescription(
        TEST_STRINGS.colorFieldArea,
    ).getBoundsInRoot().run { bottom - top }

    private fun setPresetPicker(presetColors: List<Int>, recentColors: List<Int> = emptyList()) =
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = RED,
                onColorPick = { picked = it },
                onDismissRequest = {},
                onColorChange = { reported += it },
                recentColors = recentColors,
                presetColors = presetColors,
                colorPickerStrings = TEST_STRINGS,
            )
        }

    private fun <T> SemanticsNodeInteraction.config(key: SemanticsPropertyKey<T>): T? =
        fetchSemanticsNode().config.getOrNull(key)

    private fun pick(): Int {
        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).performClick()
        return picked
    }
}

private const val RED = 0xFFFF0000.toInt()

/** A text button's least height, Material's, under the touch target it is padded out to. */
private val BUTTON_LEAST_HEIGHT_DP = 40.dp
private const val TEAL = 0xFF17A2B8.toInt()

/** More than one line holds on an upright phone, and more than the buttons' line holds. */
private val TEN_PRESETS = listOf(
    0xFF1B3A5C,
    0xFF2F7DE1,
    0xFF3FA796,
    0xFF8BC34A,
    0xFFF2C14E,
    0xFFF28C38,
    0xFFD64550,
    0xFFB0A8B9,
    0xFFF4F1EA,
    0xFF3D3A40,
).map { it.toInt() }

/** More than the sheet's focusable parts on that line, so the sequence wraps round at least once. */
private const val TABS_PAST_EVERY_PART = 20
