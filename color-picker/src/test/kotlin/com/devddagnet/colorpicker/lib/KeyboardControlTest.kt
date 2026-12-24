package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.within
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** `NATIVE`, because the ring test reads the pixels the slider draws. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class KeyboardControlTest {

    @get:Rule
    val composeContentTestRule = createComposeRule()

    @Test
    fun `Should step the hue On an arrow key once the slider is focused`() {
        val changes = mutableListOf<HsvColor>()
        composeContentTestRule.setContent {
            HueSlider(START, onColorChange = { changes += it }, Modifier.testTag(CONTROL))
        }

        composeContentTestRule.onNodeWithTag(CONTROL).requestFocus()
            .performKeyInput { pressKey(Key.DirectionRight) }

        assertThat(changes.single().hue).isCloseTo(START.hue + 3.6f, within(0.01f))
    }

    @Test
    fun `Should step the value On an arrow key once the color field area is focused`() {
        val changes = mutableListOf<HsvColor>()
        composeContentTestRule.setContent {
            SaturationValueArea(
                START,
                onColorChange = { changes += it },
                TEST_STRINGS,
                Modifier
                    .size(200.dp)
                    .testTag(CONTROL),
            )
        }

        composeContentTestRule.onNodeWithTag(CONTROL).requestFocus()
            .performKeyInput { pressKey(Key.DirectionUp) }

        assertThat(changes.single().value).isCloseTo(START.value + KEY_STEP, within(0.0001f))
    }

    @Test
    fun `Should ring a slider in the theme's secondary only While it is focused`() {
        composeContentTestRule.setContent {
            MaterialTheme(colorScheme = lightColorScheme(secondary = RING)) {
                Box(Modifier.background(Color.White).padding(16.dp)) {
                    HueSlider(START, onColorChange = {}, Modifier.testTag(CONTROL))
                }
            }
        }

        val unfocused = ringPixel()
        composeContentTestRule.onNodeWithTag(CONTROL).requestFocus()
        composeContentTestRule.waitForIdle()

        assertThat(unfocused).describedAs("unfocused").isEqualTo(android.graphics.Color.WHITE)
        assertThat(ringPixel()).describedAs("focused").isEqualTo(RING_ARGB)
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should move focus from the color field area to the hue On Tab`() {
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = START.toArgb(),
                onColorPick = {},
                onDismissRequest = {},
                colorPickerStrings = TEST_STRINGS,
            )
        }

        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.colorFieldArea)
            .requestFocus()
            .performKeyInput { pressKey(Key.Tab) }

        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hue).assertIsFocused()
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should dismiss On Escape once a control in the sheet is focused`() {
        var isDismissed = false
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = START.toArgb(),
                onColorPick = {},
                onDismissRequest = { isDismissed = true },
                colorPickerStrings = TEST_STRINGS,
            )
        }

        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hue).requestFocus()
            .performKeyInput { pressKey(Key.Escape) }

        assertThat(isDismissed).isTrue()
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should move focus from the hex field to the color field area On Tab`() {
        setSheet(onDismissRequest = {})

        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hexField)
            .requestFocus()
            .performKeyInput { pressKey(Key.Tab) }

        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.colorFieldArea)
            .assertIsFocused()
    }

    /** The field takes the keys it edits with, and not Escape, which still dismisses the sheet. */
    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should dismiss On Escape once the hex field is focused`() {
        var isDismissed = false
        setSheet(onDismissRequest = { isDismissed = true })

        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hexField).requestFocus()
            .performKeyInput { pressKey(Key.Escape) }

        assertThat(isDismissed).isTrue()
    }

    /** Keys go to whatever holds focus, and the host's own control behind the sheet would take
     *  them: a hue changed there comes back as a new initial color and restarts the sheet. */
    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should keep keys from a host control behind the sheet once it opens`() {
        val hostChanges = mutableListOf<HsvColor>()
        var isSheetOpen by mutableStateOf(false)
        composeContentTestRule.setContent {
            HostWithSheet(isSheetOpen, onHostChange = { hostChanges += it })
        }
        composeContentTestRule.onNodeWithTag(HOST_CONTROL).requestFocus()

        isSheetOpen = true
        composeContentTestRule.waitForIdle()
        composeContentTestRule.onRoot().performKeyInput { pressKey(Key.DirectionRight) }

        composeContentTestRule.onNodeWithTag(HOST_CONTROL).assertIsNotFocused()
        assertThat(hostChanges).isEmpty()
    }

    /** The first Tab reaches the hex field, on the title's line above the color field area. */
    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should keep Tab inside the sheet While it is open`() {
        var isSheetOpen by mutableStateOf(false)
        composeContentTestRule.setContent { HostWithSheet(isSheetOpen, onHostChange = {}) }
        isSheetOpen = true
        composeContentTestRule.waitForIdle()

        composeContentTestRule.onRoot().performKeyInput { pressKey(Key.Tab) }
        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hexField)
            .assertIsFocused()
        repeat(TABS_PAST_EVERY_PART) {
            composeContentTestRule.onRoot().performKeyInput { pressKey(Key.Tab) }
            composeContentTestRule.onNodeWithTag(HOST_CONTROL).assertIsNotFocused()
        }
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should dismiss On Escape straight after opening`() {
        var isDismissed = false
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = START.toArgb(),
                onColorPick = {},
                onDismissRequest = { isDismissed = true },
                colorPickerStrings = TEST_STRINGS,
            )
        }

        composeContentTestRule.onRoot().performKeyInput { pressKey(Key.Escape) }

        assertThat(isDismissed).isTrue()
    }

    private fun setSheet(onDismissRequest: () -> Unit) = composeContentTestRule.setContent {
        ColorPickerSheet(
            initialColor = START.toArgb(),
            onColorPick = {},
            onDismissRequest = onDismissRequest,
            colorPickerStrings = TEST_STRINGS,
        )
    }

    /** A host as the sample is: its own focusable control, and the sheet over it while open. */
    @Composable
    private fun HostWithSheet(isSheetOpen: Boolean, onHostChange: (HsvColor) -> Unit) = Box {
        Column(Modifier.padding(16.dp)) {
            HueSlider(START, onColorChange = onHostChange, Modifier.testTag(HOST_CONTROL))
        }
        if (isSheetOpen) {
            ColorPickerSheet(
                initialColor = START.toArgb(),
                onColorPick = {},
                onDismissRequest = {},
                colorPickerStrings = TEST_STRINGS,
            )
        }
    }

    /**
     * The pixel at the middle of the ring above the track: the slider is a touch target tall with
     * its track centred, and the ring's stroke is centred one and a half widths outside the track.
     */
    private fun ringPixel(): Int {
        val dimensions = ColorPickerDefaults.dimensions()
        val ringDp = (dimensions.touchTarget - dimensions.sliderHeight) / 2 -
            dimensions.focusRingWidth * 1.5f
        val bitmap = composeContentTestRule.onNodeWithTag(
            CONTROL,
        ).captureToImage().asAndroidBitmap()
        val y = with(composeContentTestRule.density) { ringDp.toPx() }.toInt()
        return bitmap.getPixel(bitmap.width / 2, y)
    }
}

private const val CONTROL = "control"

private const val HOST_CONTROL = "host control"

/** More than the sheet's focusable parts, so the sequence reaches the end and would leave it. */
private const val TABS_PAST_EVERY_PART = 10

private val START = HsvColor(hue = 200f, saturation = 0.5f, value = 0.5f, alpha = 1f)

private const val RING_ARGB = 0xFFFF00FF.toInt()

private val RING = Color(RING_ARGB)
