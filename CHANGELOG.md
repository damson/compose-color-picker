# Changelog

All notable changes to this project are documented here, in the format of
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/). This project follows
[semantic versioning](https://semver.org/spec/v2.0.0.html) from 0.1.0, which means the public API
may change in any 0.x release.

## [Unreleased]

### Added

- Keyboard control. The field and the sliders take focus, the arrow keys step them (Shift for a
  larger step, Home and End for a slider's ends), and Escape dismisses the sheet. The open sheet
  holds keyboard focus, so keys never reach the host's controls behind it. A key that would not
  move the value moves focus instead. A ring marks the focused control, in
  `ColorPickerColors.focusRing` (the theme's `secondary` by default) and
  `ColorPickerDimensions.focusRingWidth` wide. Both are new parameters of
  `ColorPickerDefaults.colors()` and `dimensions()` and of the types' constructors and `copy`,
  which changes their JVM signatures.
- `HsvColorSaver`, for keeping an `HsvColor` in `rememberSaveable`. It saves all four components,
  so a grey keeps its hue, which packed ARGB would lose.
- `HsvColor.toColor()` and `Color.toHsvColor()`, converting to and from Compose's `Color` in sRGB.
- `onColorChange` on `ColorPickerSheet`, reporting the color each time it changes while the sheet
  is open, so a host can preview it on its own content. It changes the sheet's JVM signature, so a
  library compiled against 0.1.0 has to be rebuilt. It sits after `onDismissRequest`, so a call
  that passed `isAlphaAdjustable` and the parameters after it by position needs them named.
- `presetColors` on `ColorPickerSheet`, the host's own colors packed as ARGB, offered on at most
  two lines of their own above the recents, each swatch a touch target across; presets past the
  second line are left out. The field gives up height for those lines, down to its least size, and
  they keep to one line where two do not fit. Only a window too short for even one has them follow
  the recents on the buttons' line, as many as it holds. It is the sheet's
  last parameter, so positional calls are unaffected, but it changes the sheet's JVM signature.
  `ColorPickerStrings` gains `preset` and `usePreset`, required like every other word, which
  changes its constructor and `copy`. The deprecated `ColorPickerDialog` does not take presets.
- The recent and preset swatches take keyboard focus, ringed like the other controls, and Enter or
  Space picks the focused one.

### Changed

- `ColorPickerStrings`, `ColorPickerColors`, `ColorPickerShapes` and `ColorPickerDimensions` are
  plain classes rather than data classes, so a field can be added later without breaking a library
  compiled against an earlier version. Equality, `copy` with named arguments and `toString` are
  unchanged; destructuring them (`componentN`) is gone.
- Every swatch, the current color's, the recents' and the presets', has a 1dp hairline round its
  edge in the theme's `outlineVariant`, so a color as light or as dark as the sheet still shows
  where it ends.

### Deprecated

- `ColorPickerDialog`, renamed `ColorPickerSheet`. It composes into the host window rather than a
  `Dialog`, and a dialog is only one of the shapes it takes. The old name forwards to the new one,
  with a replacement the IDE applies, and goes in a later release.

### Removed

- `Density.saturationValueThumbRadiusPx` from the public API. It converted the field's thumb radius
  to pixels for the library's own drawing. Convert the radius in a `Density` scope instead:
  `with(density) { dimensions.thumbRadius.toPx() }`.

## [0.1.0] - 2026-12-22

### Added

- `SaturationValueArea`, `HueSlider`, `AlphaSlider` and `GradientSlider`, usable on their own.
- `ColorPickerDialog`, the whole sheet, seated by the window it gets: a bottom sheet, an end sheet,
  a dialog, a side sheet, one page of a foldable, or a popover for a mouse or trackpad.
- `HsvColor` and its conversions to and from packed ARGB.
- `ThumbTrack`, the geometry that keeps a thumb inside its control.
- `ColorPickerStrings` for words, and `ColorPickerDefaults` building the `ColorPickerColors`,
  `ColorPickerShapes` and `ColorPickerDimensions` that set colors, shapes and sizes.
