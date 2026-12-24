# Working on this library

Two Gradle modules, `color-picker` and `sample`, and one package, `com.devddagnet.colorpicker.lib`.

## The one command

```
./gradlew check apiCheck koverVerify :color-picker:koverVerify :color-picker:verifyRoborazziDebug
```

**JDK 21 is required.** Robolectric loads the Android jar for the emulated SDK and the API 36 jar
refuses to load under anything earlier. Under JDK 17 every test fails in setup with `Failed to
create a Robolectric sandbox`, which looks like broken tests rather than a wrong JDK.

**`check` does not compare screenshots.** Roborazzi's assertions are inert under a plain test run,
so the goldens are compared only by `verifyRoborazziDebug`, and recorded by
`recordRoborazziDebug`. A test that reads pixels needs `@GraphicsMode(NATIVE)`, or every `Canvas`
call is a no-op and the test passes against an empty image.

## Style

`./gradlew formatKotlin` fixes most of what ktlint reports; detekt findings want a hand edit. The
rules are in `.editorconfig` and `config/detekt/detekt.yml`. The optional pre-commit hook and its
traps: [`docs/kotlin-style.md`](docs/kotlin-style.md).
`color`, never `colour`, except in the sample's `values-en-rGB` strings.

## What each file answers

Paths are under `color-picker/src/main/kotlin/com/devddagnet/colorpicker/lib/`.

| File | Question it answers |
|---|---|
| `ColorPicker.kt` | The whole sheet: its state, the scrim, and the previews of each arrangement |
| `ColorControls.kt` | The public pieces: the field, the hue, opacity and gradient sliders |
| `HexField.kt` | The hex field: what text it takes, and how it keeps up with the color |
| `PickerFrame.kt` | Which container the sheet takes for a window and a fold, and where it sits |
| `PickerLayout.kt` | Whether the field goes beside the controls or above them, by measuring both |
| `PickerParts.kt` | The sheet's title, sliders, swatches and buttons, and how the swatches share a line |
| `ColorShowcase.kt` | The picture and stroke drawn in the picked color beside the sheet |
| `HsvColor.kt` | The color type, its conversions to and from packed ARGB and Compose's `Color`, and its saver |
| `ThumbTrack.kt` | Where a thumb sits for a value and which value a touch means |
| `FinePointer.kt` | Whether a mouse or trackpad is attached |
| `ColorPickerDefaults.kt`, `ColorPickerStrings.kt` | What a host can change |

## Rules that will cost you if you miss them

- **The sheet composes into the host window, never a `Dialog`.** A new window takes no input until
  its first frame commits, so the picking tap right after opening would be dropped.
  `ColorPickerSheetTest` holds this.
- **`ColorPickerStrings` has no defaults, on purpose.** A fallback in one language is what a host
  forgets to replace. Do not add a resource-backed default.
- **A comment earns its place only as a platform trap, the derivation behind a number, or a decision
  the code cannot show.** KDoc on a public declaration has a different, higher bar: whatever a caller
  reading only the signature would still be missing, such as what a value is packed as.
- **A test that has never failed is not known to test anything.** Break what a new test guards,
  watch it go red, put it back.
- **`./gradlew apiDump` after any public API change**, and commit `color-picker/api/*.api`.
  `apiCheck` fails otherwise.
- **A golden is re-recorded deliberately, never to make a run green.** Look at the new image before
  committing it.

## Things deliberately not done

- The opacity slider has no checkerboard behind it: a translucent position reads against whatever is
  behind the slider.
- The sliders take no keyboard input yet. TalkBack can set them through `setProgress`.
- There is one container per window. Choosing a bottom sheet or an inline panel regardless of the
  window is not offered; the pieces are the way to build either.
- `explicitApi()` is not switched on. The API dump is what guards the surface.
