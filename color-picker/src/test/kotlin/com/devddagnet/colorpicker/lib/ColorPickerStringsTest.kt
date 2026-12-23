package com.devddagnet.colorpicker.lib

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Every word the picker shows comes from the [ColorPickerStrings] it was handed,
 * the cancel button's included, though the framework offers a `cancel` of its own
 * that follows the device's language rather than the host's.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ColorPickerStringsTest {

    @get:Rule
    val composeContentTestRule = createComposeRule()

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should show only the words it was handed`() {
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = RED,
                recentColors = listOf(TEAL),
                presetColors = listOf(TEAL),
                onColorPick = {},
                onDismissRequest = {},
                colorPickerStrings = STRINGS,
            )
        }

        composeContentTestRule.onNodeWithText(STRINGS.title).assertIsDisplayed()
        composeContentTestRule.onNodeWithText(STRINGS.confirm).assertIsDisplayed()
        composeContentTestRule.onNodeWithText(STRINGS.cancel).assertIsDisplayed()
        listOf(
            STRINGS.colorFieldArea,
            STRINGS.hue,
            STRINGS.opacity,
            STRINGS.selected,
            STRINGS.recent,
            STRINGS.preset,
        )
            .forEach { composeContentTestRule.onNodeWithContentDescription(it).assertIsDisplayed() }
    }
}

private const val RED = 0xFFFF0000.toInt()
private const val TEAL = 0xFF17A2B8.toInt()

private val STRINGS = ColorPickerStrings(
    title = "TITLE",
    colorFieldArea = "COLOR_FIELD_AREA",
    hue = "HUE",
    opacity = "OPACITY",
    selected = "SELECTED",
    recent = "RECENT",
    useRecent = "USE RECENT",
    moreSaturated = "MORE SATURATED",
    lessSaturated = "LESS SATURATED",
    lighter = "LIGHTER",
    darker = "DARKER",
    confirm = "CONFIRM",
    cancel = "DISMISS",
    preset = "PRESET",
    usePreset = "USE PRESET",
)
