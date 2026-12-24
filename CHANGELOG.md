# Changelog

All notable changes to this project are documented here, in the format of
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/). This project follows
[semantic versioning](https://semver.org/spec/v2.0.0.html) from 0.1.0, which means the public API
may change in any 0.x release.

## [Unreleased]

### Added

- `HexField`, for reading the color as hex or typing an exact one: `RRGGBB` or `AARRGGBB`, with or
  without `#`, in either case. The sheet shows it on the title's line in every container. Text
  submitted that is not a color is refused and announced, and a typed grey keeps its hue.
  `ColorPickerStrings` takes two new words for it, `hexField` and `invalidHex`, which changes its
  constructor and `copy`. The sheet now leaves the soft keyboard out of the insets it is seated
  by, and keeps its arrangement while the field has focus, so the keyboard rising for the field
  does not re-arrange it. It does not lift above the keyboard either: while typing, the keyboard
  can cover the swatches and the buttons.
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

### Changed

- `ColorPickerStrings`, `ColorPickerColors`, `ColorPickerShapes` and `ColorPickerDimensions` are
  plain classes rather than data classes, so a field can be added later without breaking a library
  compiled against an earlier version. Equality, `copy` with named arguments and `toString` are
  unchanged; destructuring them (`componentN`) is gone.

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
