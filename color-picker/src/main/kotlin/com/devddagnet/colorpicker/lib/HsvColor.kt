package com.devddagnet.colorpicker.lib

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.alpha
import androidx.core.graphics.blue
import androidx.core.graphics.green
import androidx.core.graphics.red
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * A color in the form the picker manipulates: hue, saturation, value and alpha
 * are each an independent control, where packed ARGB is a single integer.
 *
 * The conversions are hand-rolled rather than delegated to `android.graphics.Color`
 * so this stays plain Kotlin, and testing it does not need Robolectric.
 */
data class HsvColor(
    /** Degrees, `0f..360f`. */
    val hue: Float,
    /** `0f..1f`. */
    val saturation: Float,
    /** `0f..1f`. */
    val value: Float,
    /** `0f..1f`. */
    val alpha: Float,
) {

    /** @return the color packed as ARGB, the form `android.graphics.Color` uses. */
    fun toArgb(): Int {
        val chroma = value * saturation
        val secondary = chroma * (1f - abs((hue / SECTOR_DEGREES) % 2f - 1f))
        val match = value - chroma

        // One entry per SECTOR_DEGREES of hue, red through yellow to magenta.
        val sectors = listOf(
            Triple(chroma, secondary, 0f),
            Triple(secondary, chroma, 0f),
            Triple(0f, chroma, secondary),
            Triple(0f, secondary, chroma),
            Triple(secondary, 0f, chroma),
            Triple(chroma, 0f, secondary),
        )
        val (red, green, blue) =
            sectors[(hue / SECTOR_DEGREES).toInt().coerceIn(0, sectors.lastIndex)]

        return pack(alpha) shl ALPHA_SHIFT or
            (pack(red + match) shl RED_SHIFT) or
            (pack(green + match) shl GREEN_SHIFT) or
            pack(blue + match)
    }

    private fun pack(channel: Float): Int = (channel.coerceIn(0f, 1f) * MAX_CHANNEL).roundToInt()
}

/**
 * This packed ARGB color as separate controls. Any grey arrives with
 * [HsvColor.hue] `0`, there being no hue in it to recover, so a round trip
 * through a picker cannot give one back.
 */
fun Int.toHsvColor(): HsvColor {
    val alpha = this.alpha / MAX_CHANNEL
    val red = this.red / MAX_CHANNEL
    val green = this.green / MAX_CHANNEL
    val blue = this.blue / MAX_CHANNEL

    val max = maxOf(red, green, blue)
    val min = minOf(red, green, blue)
    val delta = max - min

    val hue = when {
        delta == 0f -> 0f
        max == red -> SECTOR_DEGREES * (((green - blue) / delta) % 6f)
        max == green -> SECTOR_DEGREES * (((blue - red) / delta) + 2f)
        else -> SECTOR_DEGREES * (((red - green) / delta) + 4f)
    }

    return HsvColor(
        // The red branch above goes negative for hues in the magenta
        // sector, where green < blue.
        hue = (hue + FULL_TURN_DEGREES) % FULL_TURN_DEGREES,
        saturation = if (max == 0f) 0f else delta / max,
        value = max,
        alpha = alpha,
    )
}

/** This color as Compose draws it, in sRGB. */
fun HsvColor.toColor(): Color = Color(toArgb())

/**
 * This color as separate controls, converted to sRGB first when it is in another color space, and
 * rounded to 8 bits a channel on the way, as packed ARGB is. Any grey arrives with
 * [HsvColor.hue] `0`, as from [Int.toHsvColor], and [Color.Unspecified] as transparent black.
 */
fun Color.toHsvColor(): HsvColor = toArgb().toHsvColor()

/**
 * Saves an [HsvColor] across a configuration change or process death, for
 * `rememberSaveable(stateSaver = HsvColorSaver)`. It keeps all four components rather than packed
 * ARGB: a color with no saturation has no hue in ARGB, so a grey being mixed would come back with
 * its hue gone.
 */
val HsvColorSaver: Saver<HsvColor, Any> = listSaver(
    save = { listOf(it.hue, it.saturation, it.value, it.alpha) },
    // A list of another length is not one this saved, so it restores nothing and
    // `rememberSaveable` falls back on its initial value rather than crashing.
    restore = { saved ->
        if (saved.size == HSV_COMPONENTS) {
            HsvColor(hue = saved[0], saturation = saved[1], value = saved[2], alpha = saved[3])
        } else {
            null
        }
    },
)

private const val MAX_CHANNEL = 255f
private const val HSV_COMPONENTS = 4
private const val SECTOR_DEGREES = 60f
private const val ALPHA_SHIFT = 24
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8

/** Here rather than beside the other turns in common.geometry: the picker is leaving for a
 *  library of its own, which reaches nothing of the app. */
internal const val FULL_TURN_DEGREES = 360f
