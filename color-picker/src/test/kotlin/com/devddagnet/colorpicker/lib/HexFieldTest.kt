package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The field on its own, with the host holding the color as a host would, then in the sheet.
 *  `NATIVE`, because the width test measures text, which the legacy graphics only pretend to. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HexFieldTest {

    @get:Rule
    val composeContentTestRule = createComposeRule()

    private var hsvColor by mutableStateOf(START)

    private val changes = mutableListOf<HsvColor>()

    @Test
    fun `Should hand back the color typed`() {
        setField()

        field().performTextReplacement("#00ff00")

        assertThat(changes.single().toArgb()).isEqualTo(0xFF00FF00.toInt())
    }

    @Test
    fun `Should keep the hue it had When a grey is typed`() {
        setField()

        field().performTextReplacement("808080")

        assertThat(changes.single().hue).isEqualTo(START.hue)
        assertThat(changes.single().toArgb()).isEqualTo(0xFF808080.toInt())
    }

    @Test
    fun `Should hand back nothing and announce nothing While the text is not yet a color`() {
        setField()

        field().performTextReplacement("1FD8F")

        assertThat(changes).isEmpty()
        assertThat(field().config(SemanticsProperties.Error)).isNull()
    }

    @Test
    fun `Should announce the error and leave the color When text that is not a color is submitted`() {
        setField()

        field().performTextReplacement("1FD8F")
        field().performImeAction()

        assertThat(changes).isEmpty()
        assertThat(field().config(SemanticsProperties.Error)).isEqualTo(TEST_STRINGS.invalidHex)
    }

    @Test
    fun `Should show the error under the field, inside a live region, only once text is refused`() {
        setField()
        field().performTextReplacement("1FD8F")
        composeContentTestRule.onNodeWithText(TEST_STRINGS.invalidHex).assertDoesNotExist()

        field().performImeAction()

        composeContentTestRule.onNode(
            hasText(TEST_STRINGS.invalidHex) and
                hasAnyAncestor(
                    SemanticsMatcher.expectValue(
                        SemanticsProperties.LiveRegion,
                        LiveRegionMode.Polite,
                    ),
                ),
        ).assertIsDisplayed()
        assertThat(
            composeContentTestRule.onNodeWithText(TEST_STRINGS.invalidHex).getBoundsInRoot().top,
        ).describedAs("the error's top").isGreaterThanOrEqualTo(field().getBoundsInRoot().bottom)
    }

    @Test
    fun `Should keep the text and the error Across a configuration change`() {
        val stateRestorationTester = StateRestorationTester(composeContentTestRule)
        stateRestorationTester.setContent {
            HexField(hsvColor = hsvColor, onColorChange = {
                hsvColor = it
            }, colorPickerStrings = TEST_STRINGS)
        }
        field().performTextReplacement("1FD8F")
        field().performImeAction()

        stateRestorationTester.emulateSavedInstanceStateRestore()

        assertThat(field().editableText()).isEqualTo("1FD8F")
        assertThat(field().config(SemanticsProperties.Error)).isEqualTo(TEST_STRINGS.invalidHex)
    }

    /** A 32dp touch target, a fine pointer's, under text twice the size: the field grows to the
     *  line its text takes, as the theme sets it at this font scale. */
    @Test
    @Config(fontScale = 2f)
    fun `Should stand as tall as its text When that is taller than the touch target`() {
        var lineHeightDp = 0.dp
        composeContentTestRule.setContent {
            lineHeightDp =
                with(LocalDensity.current) { MaterialTheme.typography.bodyLarge.lineHeight.toDp() }
            HexField(
                hsvColor = hsvColor,
                onColorChange = {},
                colorPickerStrings = TEST_STRINGS,
                dimensions = ColorPickerDefaults.finePointerDimensions(),
            )
        }

        val fieldDpRect = field().getBoundsInRoot()

        assertThat(lineHeightDp).describedAs("the line").isGreaterThan(32.dp)
        assertThat(fieldDpRect.bottom - fieldDpRect.top).isGreaterThanOrEqualTo(lineHeightDp)
    }

    @Test
    fun `Should clear the error When the text is changed again`() {
        setField()
        field().performTextReplacement("1FD8F")
        field().performImeAction()

        field().performTextReplacement("1FD8F2")

        assertThat(field().config(SemanticsProperties.Error)).isNull()
    }

    @Test
    fun `Should keep the error When only the cursor moves`() {
        setField()
        field().performTextReplacement("1FD8F")
        field().performImeAction()

        field().performTextInputSelection(TextRange(0))

        assertThat(field().config(SemanticsProperties.Error)).isEqualTo(TEST_STRINGS.invalidHex)
    }

    @Test
    fun `Should leave the digits as typed When the host hands the typed color back`() {
        setField()

        field().performTextReplacement("00ff00")
        composeContentTestRule.waitForIdle()

        assertThat(hsvColor.toArgb()).isEqualTo(0xFF00FF00.toInt())
        assertThat(field().editableText()).isEqualTo("00ff00")
    }

    @Test
    fun `Should show a color picked elsewhere`() {
        setField()

        hsvColor = HsvColor(hue = 0f, saturation = 1f, value = 1f, alpha = 0.5f)
        composeContentTestRule.waitForIdle()

        assertThat(field().editableText()).isEqualTo("#80FF0000")
    }

    @Test
    fun `Should replace digits half typed When a color is picked elsewhere`() {
        setField()
        field().performTextReplacement("1F")

        hsvColor = HsvColor(hue = 0f, saturation = 1f, value = 1f, alpha = 1f)
        composeContentTestRule.waitForIdle()

        assertThat(field().editableText()).isEqualTo("#FF0000")
    }

    @Test
    fun `Should put the color's digits back When focus leaves text that was refused`() {
        setField()
        field().requestFocus()
        field().performTextReplacement("1FD8F")
        field().performImeAction()

        composeContentTestRule.onNodeWithTag(ELSEWHERE).requestFocus()
        composeContentTestRule.waitForIdle()

        assertThat(field().editableText()).isEqualTo(START.toHex())
        assertThat(field().config(SemanticsProperties.Error)).isNull()
        assertThat(changes).isEmpty()
    }

    /** Wide capitals rather than the narrow digits a color mostly shows, so the width is
     *  measured for the widest of each. */
    @Test
    fun `Should fit a hash and eight digits inside its padding`() {
        setField()
        field().performTextReplacement("#DDDDDDDD")

        val textLayoutResults = mutableListOf<TextLayoutResult>()
        field().performSemanticsAction(SemanticsActions.GetTextLayoutResult) {
            it(textLayoutResults)
        }
        val textWidthDp = with(composeContentTestRule.density) {
            textLayoutResults.single().getLineRight(0).toDp()
        }
        val fieldDpRect = field().getBoundsInRoot()

        assertThat(fieldDpRect.right - fieldDpRect.left - FIELD_PADDING_DP * 2)
            .isGreaterThanOrEqualTo(textWidthDp)
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should hand back the color typed into the sheet When it is picked`() {
        var picked = 0
        setSheet(isAlphaAdjustable = true, onColorPick = { picked = it })

        field().performTextReplacement("#801FD8F2")
        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).performClick()

        assertThat(picked).isEqualTo(0x801FD8F2.toInt())
    }

    /** The sheet keeps its opacity, so the eight digits change nothing once the color is already
     *  that opaque one; submitted, the field spells the color the sheet holds rather than them. */
    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should show the color the sheet holds When eight digits are submitted to a sheet that takes no opacity`() {
        setSheet(isAlphaAdjustable = false, onColorPick = {})
        field().performTextReplacement("1FD8F2")

        field().performTextReplacement("801FD8F2")
        field().performImeAction()

        assertThat(field().editableText()).isEqualTo("#1FD8F2")
    }

    @Test
    @Config(qualifiers = ROOM_FOR_EVERY_RECENT)
    fun `Should keep the opacity In a sheet that takes none When eight digits are typed`() {
        var picked = 0
        setSheet(isAlphaAdjustable = false, onColorPick = { picked = it })

        field().performTextReplacement("801FD8F2")
        composeContentTestRule.onNodeWithText(TEST_STRINGS.confirm).performClick()

        assertThat(picked).isEqualTo(0xFF1FD8F2.toInt())
    }

    private fun setField() = composeContentTestRule.setContent {
        Column {
            HexField(
                hsvColor = hsvColor,
                onColorChange = {
                    changes += it
                    hsvColor = it
                },
                colorPickerStrings = TEST_STRINGS,
            )
            Box(Modifier.size(48.dp).testTag(ELSEWHERE).focusable())
        }
    }

    private fun setSheet(isAlphaAdjustable: Boolean, onColorPick: (Int) -> Unit) =
        composeContentTestRule.setContent {
            ColorPickerSheet(
                initialColor = START.toArgb(),
                onColorPick = onColorPick,
                onDismissRequest = {},
                isAlphaAdjustable = isAlphaAdjustable,
                colorPickerStrings = TEST_STRINGS,
            )
        }

    private fun field() = composeContentTestRule.onNodeWithContentDescription(TEST_STRINGS.hexField)
}

internal fun SemanticsNodeInteraction.editableText(): String? =
    fetchSemanticsNode().config.getOrNull(SemanticsProperties.EditableText)?.text

private fun <T> SemanticsNodeInteraction.config(
    key: androidx.compose.ui.semantics.SemanticsPropertyKey<T>,
): T? = fetchSemanticsNode().config.getOrNull(key)

private const val ELSEWHERE = "elsewhere"

/** Material's outlined text field padding, either side of the text. */
private val FIELD_PADDING_DP = 16.dp

private val START = HsvColor(hue = 200f, saturation = 0.5f, value = 0.5f, alpha = 1f)
