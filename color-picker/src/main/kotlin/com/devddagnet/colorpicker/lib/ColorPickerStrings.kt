package com.devddagnet.colorpicker.lib

import androidx.compose.runtime.Immutable

/**
 * Every word the picker shows or announces, so a host localises it through its
 * own resources rather than through whatever this file happens to ship. There
 * are no defaults: a fallback in one language is what a host forgets to replace.
 *
 * @param title names the sheet, both as its heading and as its accessibility pane.
 * @param colorFieldArea announces the saturation and value area, which has no text of its own.
 * @param hue announces the hue slider.
 * @param opacity announces the opacity slider.
 * @param selected announces the swatch showing the colour chosen so far.
 * @param recent announces one of the previously picked colours offered beside
 *   that swatch. Each carries the same words, there being no name for a colour
 *   to read out.
 * @param useRecent what picking one of those recent colours is announced as.
 * @param moreSaturated the colour field area's step towards the pure hue, for a reader who
 *   cannot drag across it.
 * @param lessSaturated its step towards grey.
 * @param lighter its step towards full value, the area's top edge.
 * @param darker its step towards black.
 * @param confirm the button that hands the colour back.
 * @param cancel the button that dismisses without one.
 */
@Immutable
data class ColorPickerStrings(
    val title: String,
    val colorFieldArea: String,
    val hue: String,
    val opacity: String,
    val selected: String,
    val recent: String,
    val useRecent: String,
    val moreSaturated: String,
    val lessSaturated: String,
    val lighter: String,
    val darker: String,
    val confirm: String,
    val cancel: String,
)
