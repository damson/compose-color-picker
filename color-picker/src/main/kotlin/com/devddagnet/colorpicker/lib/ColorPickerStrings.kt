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
 * @param selected announces the swatch showing the color chosen so far.
 * @param recent announces one of the previously picked colors offered beside
 *   that swatch. Each carries the same words, there being no name for a color
 *   to read out.
 * @param useRecent what picking one of those recent colors is announced as.
 * @param moreSaturated the color field area's step towards the pure hue, for a reader who
 *   cannot drag across it.
 * @param lessSaturated its step towards grey.
 * @param lighter its step towards full value, the area's top edge.
 * @param darker its step towards black.
 * @param confirm the button that hands the color back.
 * @param cancel the button that dismisses without one.
 * @param hexField announces the field the color is typed into as hex, which shows only its digits.
 * @param invalidHex what that field announces, and shows as its error, when text that is not six
 *   or eight hex digits is submitted from it, so it says what the field takes.
 */
@Immutable
class ColorPickerStrings(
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
    val hexField: String,
    val invalidHex: String,
) {

    /** @return these words, with the ones named replaced. */
    fun copy(
        title: String = this.title,
        colorFieldArea: String = this.colorFieldArea,
        hue: String = this.hue,
        opacity: String = this.opacity,
        selected: String = this.selected,
        recent: String = this.recent,
        useRecent: String = this.useRecent,
        moreSaturated: String = this.moreSaturated,
        lessSaturated: String = this.lessSaturated,
        lighter: String = this.lighter,
        darker: String = this.darker,
        confirm: String = this.confirm,
        cancel: String = this.cancel,
        hexField: String = this.hexField,
        invalidHex: String = this.invalidHex,
    ): ColorPickerStrings = ColorPickerStrings(
        title = title,
        colorFieldArea = colorFieldArea,
        hue = hue,
        opacity = opacity,
        selected = selected,
        recent = recent,
        useRecent = useRecent,
        moreSaturated = moreSaturated,
        lessSaturated = lessSaturated,
        lighter = lighter,
        darker = darker,
        confirm = confirm,
        cancel = cancel,
        hexField = hexField,
        invalidHex = invalidHex,
    )

    override fun equals(other: Any?): Boolean =
        this === other || (other is ColorPickerStrings && words == other.words)

    override fun hashCode(): Int = hashOf(*words.toTypedArray())

    override fun toString(): String = "ColorPickerStrings(title=$title, " +
        "colorFieldArea=$colorFieldArea, hue=$hue, opacity=$opacity, selected=$selected, " +
        "recent=$recent, useRecent=$useRecent, moreSaturated=$moreSaturated, " +
        "lessSaturated=$lessSaturated, lighter=$lighter, darker=$darker, confirm=$confirm, " +
        "cancel=$cancel, hexField=$hexField, invalidHex=$invalidHex)"

    /** Every word, in the constructor's order: one `&&` a word in `equals` outgrows detekt's
     *  complexity limit. */
    private val words: List<String>
        get() = listOf(
            title, colorFieldArea, hue, opacity, selected, recent, useRecent, moreSaturated,
            lessSaturated, lighter, darker, confirm, cancel, hexField, invalidHex,
        )
}
