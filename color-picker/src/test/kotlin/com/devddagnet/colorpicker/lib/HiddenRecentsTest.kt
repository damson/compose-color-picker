package com.devddagnet.colorpicker.lib

import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A recent the swatches' line leaves out, or a preset past the presets' last line, is composed but
 * never placed. What a screen reader walks is the accessibility nodes the view builds, so a
 * left-out swatch has to be missing from them.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w891dp-h240dp-land")
class HiddenRecentsTest {

    @get:Rule
    val androidComposeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `Should give a screen reader only the recents the line shows`() {
        androidComposeTestRule.setContent {
            ColorPickerSheet(
                initialColor = 0xFF3366CC.toInt(),
                recentColors = listOf(
                    0xFF17A2B8.toInt(),
                    0xFF8E4585.toInt(),
                    0xFFE0A100.toInt(),
                    0xFF2E7D32.toInt(),
                ),
                onColorPick = {},
                onDismissRequest = {},
                colorPickerStrings = TEST_STRINGS,
            )
        }
        val view =
            checkNotNull(
                composeView(androidComposeTestRule.activity.findViewById(android.R.id.content)),
            )
        val provider = view.accessibilityNodeProvider
        val recents = androidComposeTestRule.onAllNodesWithContentDescription(
            TEST_STRINGS.recent,
        )
            .fetchSemanticsNodes()

        val (placed, leftOut) = recents.partition { it.layoutInfo.isPlaced }
        assertThat(leftOut).describedAs("recents the line leaves out").isNotEmpty
        val label = TEST_STRINGS.recent
        assertThat(
            placed.map {
                provider.createAccessibilityNodeInfo(it.id)?.contentDescription?.toString()
            },
        )
            .describedAs("shown recents, as a screen reader reads them").containsOnly(label)
        // An id the view does not hold comes back as an empty node here, and as none with a screen reader on.
        val leftOutNodes = leftOut.map { provider.createAccessibilityNodeInfo(it.id) }
        assertThat(leftOutNodes.map { it?.contentDescription to it?.actionList.orEmpty() })
            .describedAs(
                "left-out recents, as a screen reader reads them",
            ).containsOnly(null to emptyList())
    }

    /** Two lines of presets on an upright phone, with the forty a host passes. */
    @Test
    @Config(qualifiers = "w411dp-h891dp-port")
    fun `Should give a screen reader only the presets the lines show`() {
        androidComposeTestRule.setContent {
            ColorPickerSheet(
                initialColor = 0xFF3366CC.toInt(),
                onColorPick = {},
                onDismissRequest = {},
                colorPickerStrings = TEST_STRINGS,
                presetColors = List(40) { 0xFF000000.toInt() or (it * 0x060504) },
            )
        }
        val provider = checkNotNull(
            composeView(androidComposeTestRule.activity.findViewById(android.R.id.content)),
        ).accessibilityNodeProvider
        val presets = androidComposeTestRule.onAllNodesWithContentDescription(TEST_STRINGS.preset)
            .fetchSemanticsNodes()

        val (placed, leftOut) = presets.partition { it.layoutInfo.isPlaced }
        assertThat(leftOut).describedAs("presets past the last line").isNotEmpty
        assertThat(
            placed.map {
                provider.createAccessibilityNodeInfo(it.id)?.contentDescription?.toString()
            },
        )
            .describedAs("shown presets, as a screen reader reads them")
            .containsOnly(TEST_STRINGS.preset)
        assertThat(
            leftOut.map { provider.createAccessibilityNodeInfo(it.id) }
                .map { it?.contentDescription to it?.actionList.orEmpty() },
        ).describedAs("left-out presets, as a screen reader reads them")
            .containsOnly(null to emptyList())
    }

    private fun composeView(view: View): View? =
        if (view.javaClass.name.endsWith("AndroidComposeView")) {
            view
        } else {
            (view as? ViewGroup)?.let { group ->
                (0 until group.childCount).firstNotNullOfOrNull {
                    composeView(group.getChildAt(it))
                }
            }
        }
}
