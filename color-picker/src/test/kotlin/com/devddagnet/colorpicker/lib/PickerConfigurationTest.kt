package com.devddagnet.colorpicker.lib

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

/**
 * The configuration types write their own `equals`, `hashCode`, `toString` and `copy`, so a field
 * left out of any of them, or `copy` passing two fields of one type in each other's place, is the
 * mistake to catch. Each field is changed through `copy` on its own: the result has to differ from
 * the original in equality and hash, and print the new value under that field's name.
 */
class PickerConfigurationTest {

    @Test
    fun `Should tell colors apart by each field alone`() = assertEveryFieldCounts(
        ColorPickerDefaults.colors(),
        "thumb=$RED" to { it.copy(thumb = RED) },
        "thumbCore=$RED" to { it.copy(thumbCore = RED) },
        "scrim=$RED" to { it.copy(scrim = RED) },
        "popoverScrim=$RED" to { it.copy(popoverScrim = RED) },
        "focusRing=$RED" to { it.copy(focusRing = RED) },
    ) { ColorPickerDefaults.colors() }

    @Test
    fun `Should tell shapes apart by each field alone`() = assertEveryFieldCounts(
        SHAPES,
        "sheet=$CircleShape" to { it.copy(sheet = CircleShape) },
        "area=$CircleShape" to { it.copy(area = CircleShape) },
        "control=$CircleShape" to { it.copy(control = CircleShape) },
    ) { ColorPickerShapes(sheet = RectangleShape, area = ROUNDED, control = ROUNDED) }

    @Test
    fun `Should tell dimensions apart by each field alone`() = assertEveryFieldCounts(
        ColorPickerDefaults.dimensions(),
        "sheetPadding=$ONE_DP" to { it.copy(sheetPadding = ONE_DP) },
        "betweenControls=$ONE_DP" to { it.copy(betweenControls = ONE_DP) },
        "windowMargin=$ONE_DP" to { it.copy(windowMargin = ONE_DP) },
        "sheetWidthCap=$ONE_DP" to { it.copy(sheetWidthCap = ONE_DP) },
        "sliderHeight=$ONE_DP" to { it.copy(sliderHeight = ONE_DP) },
        "smallestArea=$ONE_DP" to { it.copy(smallestArea = ONE_DP) },
        "swatch=$ONE_DP" to { it.copy(swatch = ONE_DP) },
        "recentSwatch=$ONE_DP" to { it.copy(recentSwatch = ONE_DP) },
        "thumbRadius=$ONE_DP" to { it.copy(thumbRadius = ONE_DP) },
        "thumbCoreRatio=0.1" to { it.copy(thumbCoreRatio = 0.1f) },
        "touchTarget=$ONE_DP" to { it.copy(touchTarget = ONE_DP) },
        "recentsShown=1" to { it.copy(recentsShown = 1) },
        "focusRingWidth=$ONE_DP" to { it.copy(focusRingWidth = ONE_DP) },
    ) { ColorPickerDefaults.dimensions() }

    @Test
    fun `Should tell strings apart by each field alone`() = assertEveryFieldCounts(
        TEST_STRINGS,
        "title=$CHANGED" to { it.copy(title = CHANGED) },
        "colorFieldArea=$CHANGED" to { it.copy(colorFieldArea = CHANGED) },
        "hue=$CHANGED" to { it.copy(hue = CHANGED) },
        "opacity=$CHANGED" to { it.copy(opacity = CHANGED) },
        "selected=$CHANGED" to { it.copy(selected = CHANGED) },
        "recent=$CHANGED" to { it.copy(recent = CHANGED) },
        "useRecent=$CHANGED" to { it.copy(useRecent = CHANGED) },
        "moreSaturated=$CHANGED" to { it.copy(moreSaturated = CHANGED) },
        "lessSaturated=$CHANGED" to { it.copy(lessSaturated = CHANGED) },
        "lighter=$CHANGED" to { it.copy(lighter = CHANGED) },
        "darker=$CHANGED" to { it.copy(darker = CHANGED) },
        "confirm=$CHANGED" to { it.copy(confirm = CHANGED) },
        "cancel=$CHANGED" to { it.copy(cancel = CHANGED) },
        "hexField=$CHANGED" to { it.copy(hexField = CHANGED) },
        "invalidHex=$CHANGED" to { it.copy(invalidHex = CHANGED) },
    ) { TEST_STRINGS.copy() }

    @Test
    fun `Should equal itself with a ratio that is not a number`() {
        val dimensions = ColorPickerDefaults.dimensions(thumbCoreRatio = Float.NaN)

        assertThat(dimensions).isEqualTo(dimensions.copy())
    }

    /**
     * [original] equals and hashes as a separately built [twin] does, and each of [changes],
     * replacing one field, gives a value that is neither equal to it nor hashed alike, and that
     * prints the `name=value` its key names, as the whole field rather than the end of a longer name.
     */
    private fun <T : Any> assertEveryFieldCounts(
        original: T,
        vararg changes: Pair<String, (T) -> T>,
        twin: () -> T,
    ) {
        val built = twin()
        assertThat(built).isNotSameAs(original).isEqualTo(original)
        assertThat(built.hashCode()).isEqualTo(original.hashCode())
        changes.forEach { (field, change) ->
            val changed = change(original)
            assertThat(changed).describedAs(field).isNotEqualTo(original)
            assertThat(changed.hashCode()).describedAs(field).isNotEqualTo(original.hashCode())
            assertThat(changed.toString()).describedAs(field)
                .startsWith("${original::class.simpleName}(")
                .containsPattern("[(\\s]${Regex.escape(field)}[,)]")
        }
    }
}

private const val CHANGED = "changed"
private val RED = Color.Red
private val ONE_DP = 1.dp
private val ROUNDED = RoundedCornerShape(4.dp)
private val SHAPES = ColorPickerShapes(sheet = RectangleShape, area = ROUNDED, control = ROUNDED)
