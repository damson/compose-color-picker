# compose-color-picker

[![JitPack](https://jitpack.io/v/damson/compose-color-picker.svg)](https://jitpack.io/#damson/compose-color-picker)
[![CI](https://github.com/damson/compose-color-picker/actions/workflows/ci.yml/badge.svg)](https://github.com/damson/compose-color-picker/actions/workflows/ci.yml)
[![API 23+](https://img.shields.io/badge/API-23%2B-brightgreen)](#supported)
[![Licence](https://img.shields.io/github/license/damson/compose-color-picker)](LICENSE)
[![API reference](https://img.shields.io/badge/API-reference-blue)](https://damson.github.io/compose-color-picker/)

A Jetpack Compose color picker whose pieces are public. Put a hue slider in your own toolbar, or a
saturation and value field in your own panel. You can also open the whole sheet, which seats itself
in whatever window it gets: a bottom sheet on a phone, a side sheet on a tablet, one page of a
foldable, or a popover when there is a mouse.

<img src="docs/media/adaptive.webp" width="720" alt="The picker in six windows, each over a photograph of a Caribbean bay and shown in light and then dark mode: a bottom sheet on a phone, an end sheet on a phone held sideways, a dialog on a small tablet, a side sheet on a tablet held sideways with a picture and a stroke drawn in the color being picked beside it, the page past the fold of an open foldable, and a popover at the bottom start of a tablet with a mouse">

Every layout in both modes, one at a time: [the gallery](docs/gallery.md).

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        maven("https://jitpack.io")
    }
}

// build.gradle.kts
dependencies {
    implementation("com.github.damson:compose-color-picker:0.1.0")
}
```

## The pieces in your own layout

Every control takes an `HsvColor` and hands back a new one, so the color stays in your state.
`HsvColorSaver` keeps it across a rotation, a grey's hue included, which packed ARGB would lose:

```kotlin
var color by rememberSaveable(stateSaver = HsvColorSaver) {
    mutableStateOf(HsvColor(hue = 210f, saturation = 0.7f, value = 0.9f, alpha = 1f))
}

Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    SaturationValueArea(
        hsvColor = color,
        onColorChange = { color = it },
        colorPickerStrings = myPickerStrings(),
        modifier = Modifier.fillMaxWidth().aspectRatio(1.5f),
    )
    HueSlider(hsvColor = color, onColorChange = { color = it })
    AlphaSlider(hsvColor = color, onColorChange = { color = it })
    HexField(
        hsvColor = color,
        onColorChange = { color = it },
        colorPickerStrings = myPickerStrings(),
    )
}
```

`HexField` shows the color as `#RRGGBB`, or `#AARRGGBB` while it is translucent, and takes either,
with or without the `#`, in either case. A color typed in full is handed back at once; text that is
not one is refused when submitted and announced, and the color is left as it was. Typing a grey
keeps the hue the color had, which packed ARGB cannot carry.

`GradientSlider` is the track the hue and opacity sliders are built on: give it any `Brush` and a
fraction and you have a brightness slider, a temperature slider, or anything else along a gradient.
The [sample](sample/) builds a brightness slider this way. `ThumbTrack` is the geometry beneath it,
public for a control drawn from scratch: it keeps the thumb inside the control's rounded clip at
both ends, and maps a touch back to the value without the thumb lagging the finger.

## The whole sheet

```kotlin
if (isPickerOpen) {
    ColorPickerSheet(
        initialColor = argb,
        onColorPick = { picked ->
            argb = picked
            isPickerOpen = false
        },
        onDismissRequest = { isPickerOpen = false },
        recentColors = recents,
        colorPickerStrings = myPickerStrings(),
    )
}
```

Confirming does not close the sheet: `onColorPick` hands the color back and the caller closes it,
as above. Cancel, a tap outside the sheet and the back gesture all call `onDismissRequest`.

To preview the color on your own content while it is picked, pass `onColorChange`: it is called
each time the color changes. Dismissing does not call it back with the color the sheet opened on,
so restore your own in `onDismissRequest`.

**It composes into your window, not into a `Dialog` window of its own.** A new window takes no
input until its first frame is committed, so the tap straight after opening, which is usually the
picking tap, would be dropped. Place the call where it can cover your content, at the root of the
screen.

Where the sheet goes is decided from the window, in this order:

1. On a foldable, the page past the hinge, so the sheet never spans it, or the near page where only
   that one fits.
2. A popover at the bottom start, when a mouse or trackpad is attached and the window is from the
   expanded width and the compact height.
3. Otherwise by Material's window size classes: an end sheet under the compact height, a bottom
   sheet under the medium width, a dialog under the expanded width, and a side sheet from it.

The hex field sits at the top of the sheet, on the title's line. **The sheet does not lift above the
soft keyboard**: the keyboard rising for the field can cover the swatches and the buttons while you
type, and submitting a color, or the back gesture, lowers it again. The sheet leaves the keyboard out of the insets
it is seated by, and keeps its arrangement while the field has focus, so a host window that resizes
for the keyboard does not re-arrange it under the field either.

Pass `showcasePainter` and the space the sheet leaves free shows that picture, and a stroke, in the
color being picked.

## What it does that a plain picker does not

- **Its pieces are usable on their own.** A library whose only export is a full-screen sheet is no
  use to someone who wants a hue slider in a layout of their own.
- **It is operable without dragging.** The sliders expose their range and a `setProgress` action,
  so an accessibility service such as TalkBack can set them. The field offers four named steps
  (more and less saturated, lighter and darker) as custom accessibility actions. An exact color can
  be typed as hex, on the title's line.
- **It is operable by keyboard.** Tab reaches the hex field, the saturation and value field and
  each slider, the arrow keys step the field and the sliders (Shift for a larger step, Home and End
  for a slider's ends), and Escape dismisses the sheet. The open sheet holds keyboard focus, so keys never reach the host's controls behind it. A key that
  would not move the value moves focus instead, so a D-pad is never held on one control. A ring in
  the theme's `secondary` marks the focused control, set by
  `ColorPickerDefaults.colors(focusRing = ...)`.
- **Every touch target is 48dp**, the sliders and the recent swatches included, even where what is
  drawn is smaller.
- **Thumbs stay inside their control.** A thumb at either end of a track is not half clipped.
- **It does not recompose on every frame of a drag.** Only what draws the color reads it.

## Words, colors, shapes and sizes

`ColorPickerStrings` carries every word the picker shows or announces, and it has no defaults on
purpose: a fallback in one language is what a host forgets to replace. Fill it from your own
resources, so it is translated along with the rest of your app.

`ColorPickerDefaults.colors()`, `shapes()` and `dimensions()` follow Material 3's defaults idiom.
The thumb ring defaults to white around a black core, which stays legible on the field's white
corner and on the opacity track's transparent end; pass a pair that contrasts with your own sheet if
you change its color. `finePointerDimensions()` sizes the popover, for a pointer more precise than
a finger.

## Supported

- **minSdk 23**, Compose's own floor.
- **compileSdk 37 for consumers.** The library exports Compose as `api`, and the Compose release it
  is built with declares 37 as its minimum.
- **Kotlin 2.3.0 or later in the consuming build.** It is built with Kotlin 2.4, whose metadata a
  2.2 compiler cannot read.
- The host supplies a `MaterialTheme`: the sheet's surface, title and buttons take their colors and
  type from it.

## Testing approach

JVM tests under Robolectric, the screenshot ones comparing goldens with Roborazzi; those goldens
are also [the gallery](docs/gallery.md). The layout tests run the picker in each window
class with a Robolectric qualifier, and pass a hinge in directly, so no foldable is needed to run
them. CI fails a screenshot run that compared zero images, because a Roborazzi check whose tests
did not run reports success. `HsvColor` and `ThumbTrack` are gated at 100% of lines and branches,
the library at 90% of lines.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). One command runs everything CI runs.

## Licence

Apache 2.0. See [LICENSE](LICENSE).
