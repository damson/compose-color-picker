# Changelog

All notable changes to this project are documented here, in the format of
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/). This project follows
[semantic versioning](https://semver.org/spec/v2.0.0.html) from 0.1.0, which means the public API
may change in any 0.x release.

## [Unreleased]

### Changed

- `ColorPickerStrings`, `ColorPickerColors`, `ColorPickerShapes` and `ColorPickerDimensions` are
  plain classes rather than data classes, so a field can be added later without breaking a library
  compiled against an earlier version. Equality, `copy` with named arguments and `toString` are
  unchanged; destructuring them (`componentN`) is gone.

## [0.1.0] - 2026-12-22

### Added

- `SaturationValueArea`, `HueSlider`, `AlphaSlider` and `GradientSlider`, usable on their own.
- `ColorPickerDialog`, the whole sheet, seated by the window it gets: a bottom sheet, an end sheet,
  a dialog, a side sheet, one page of a foldable, or a popover for a mouse or trackpad.
- `HsvColor` and its conversions to and from packed ARGB.
- `ThumbTrack`, the geometry that keeps a thumb inside its control.
- `ColorPickerStrings` for words, and `ColorPickerDefaults` building the `ColorPickerColors`,
  `ColorPickerShapes` and `ColorPickerDimensions` that set colors, shapes and sizes.
