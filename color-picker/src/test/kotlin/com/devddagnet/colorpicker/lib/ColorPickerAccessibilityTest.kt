package com.devddagnet.colorpicker.lib

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.within
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Every control in the picker can be worked by someone who cannot drag it: the
 * actions a screen reader or a switch performs reach the same colour a finger
 * would. Each test hands the colour back through the confirm button, so what
 * is asserted is what the caller receives rather than what a node claims.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ColorPickerAccessibilityTest {

    @get:Rule
    val composeContentTestRule = createComposeRule()

    private var picked = 0

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should hand back a recent colour When its click action is performed`() {
        setPicker(recentColors = listOf(TEAL, 0xFF123456.toInt()))
        val recent = composeContentTestRule.onAllNodesWithContentDescription(
            TEST_STRINGS.recent,
        )[0]

        recent.assertIsDisplayed()
        assertThat(recent.config(SemanticsProperties.Role)).isEqualTo(Role.Button)
        assertThat(recent.config(SemanticsActions.OnClick)?.label)
            .isEqualTo(TEST_STRINGS.useRecent)
        recent.performSemanticsAction(SemanticsActions.OnClick)

        assertThat(pick()).isEqualTo(TEAL)
    }

    @Test
    fun `Should move the hue When its progress is set`() {
        setPicker()
        val hue = composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hue)

        hue.performSemanticsAction(SemanticsActions.SetProgress) { it(HALF) }

        assertThat(hue.config(SemanticsProperties.ProgressBarRangeInfo))
            .isEqualTo(ProgressBarRangeInfo(HALF, 0f..1f))
        assertThat(pick().toHsvColor().hue).isCloseTo(HALF_HUE, within(HUE_TOLERANCE))
    }

    @Test
    fun `Should change the opacity When its progress is set`() {
        setPicker()

        composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.opacity)
            .performSemanticsAction(SemanticsActions.SetProgress) { it(QUARTER) }

        assertThat(pick().toHsvColor().alpha).isCloseTo(QUARTER, within(CHANNEL_TOLERANCE))
    }

    @Test
    fun `Should step the shade up When the more saturated and lighter actions are performed`() {
        setPicker()

        perform(TEST_STRINGS.moreSaturated)
        perform(TEST_STRINGS.lighter)

        val shade = pick().toHsvColor()
        assertThat(shade.saturation).isCloseTo(MIDDLE + STEP, within(CHANNEL_TOLERANCE))
        assertThat(shade.value).isCloseTo(MIDDLE + STEP, within(CHANNEL_TOLERANCE))
    }

    @Test
    fun `Should step the shade down When the less saturated and darker actions are performed`() {
        setPicker()

        perform(TEST_STRINGS.lessSaturated)
        perform(TEST_STRINGS.darker)

        val shade = pick().toHsvColor()
        assertThat(shade.saturation).isCloseTo(MIDDLE - STEP, within(CHANNEL_TOLERANCE))
        assertThat(shade.value).isCloseTo(MIDDLE - STEP, within(CHANNEL_TOLERANCE))
    }

    private fun perform(label: String) {
        val colorFieldArea = composeContentTestRule.onNodeWithContentDescription(
            TEST_STRINGS.colorFieldArea,
        )
        val actions = colorFieldArea.config(SemanticsActions.CustomActions).orEmpty()
        val named = actions.singleOrNull { it.label == label }
        assertThat(named).describedAs("the colour field area's action %s", label).isNotNull
        composeContentTestRule.runOnIdle { named!!.action() }
    }

    private fun <T> SemanticsNodeInteraction.config(
        key: androidx.compose.ui.semantics.SemanticsPropertyKey<T>,
    ): T? = fetchSemanticsNode().config.getOrNull(key)

    private fun pick(): Int {
        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).performClick()
        composeContentTestRule.waitForIdle()
        return picked
    }

    private fun setPicker(recentColors: List<Int> = emptyList()) {
        composeContentTestRule.setContent {
            ColorPickerDialog(
                initialColor = MIDDLE_BLUE.toArgb(),
                recentColors = recentColors,
                onColorPick = { picked = it },
                onDismissRequest = {},
                colorPickerStrings = TEST_STRINGS,
            )
        }
    }
}

private const val TEAL = 0xFF17A2B8.toInt()
private const val HALF = 0.5f
private const val HALF_HUE = 180f
private const val QUARTER = 0.25f
private const val MIDDLE = 0.5f

/** What one action moves the colour field area by, from the step the picker uses. */
private const val STEP = 0.05f

/** A channel survives the trip through ARGB to within one of 255 steps. */
private const val CHANNEL_TOLERANCE = 0.01f
private const val HUE_TOLERANCE = 2f

/** Away from every end, so a step either way has room to show. */
private val MIDDLE_BLUE = HsvColor(hue = 210f, saturation = MIDDLE, value = MIDDLE, alpha = 1f)
