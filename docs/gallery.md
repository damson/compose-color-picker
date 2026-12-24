# Gallery

The picker in each container it chooses, in text twice the size, its controls focused by a
keyboard, and its hex field, in light and dark mode. These are the screenshot goldens
themselves, so they show what the current `main` draws: CI fails a change that alters any pixel
beyond a slight color tolerance until the images are recorded again.

Behind each picker, a photograph stands in for the app's own screen:
[Trunk Bay on St John, US Virgin Islands](https://commons.wikimedia.org/wiki/File:StJohnTrunkBay.jpg),
by Ben Whitney, who released it into the public domain. Select an image to open it at full size,
one pixel per dp. Which container a window gets, and in what order the rules apply, is in the
README's [whole sheet section](../README.md#the-whole-sheet).

## A bottom sheet on a phone

A window narrower than 600dp and at least 480dp tall.

| Light | Dark |
|---|---|
| <a href="../color-picker/src/test/screenshots/color-picker-1-bottom-sheet-light.png"><img src="../color-picker/src/test/screenshots/color-picker-1-bottom-sheet-light.png" width="300" alt="A 411 by 891 dp phone window in light mode. The picker is a bottom sheet across its full width: the title Pick a color with the color's hex, #24DEF2, in an outlined field at the end of its line, a saturation and value field, a hue slider, an opacity slider, the current color beside two recent colors, and Cancel and Pick buttons. Above it, the top of the photograph that stands in for the app's screen, hills over the sea, dimmed by a scrim."></a> | <a href="../color-picker/src/test/screenshots/color-picker-1-bottom-sheet-dark.png"><img src="../color-picker/src/test/screenshots/color-picker-1-bottom-sheet-dark.png" width="300" alt="The same bottom sheet on a phone, in dark mode."></a> |

## An end sheet on a phone held sideways

A window shorter than 480dp. The field sits beside the controls rather than above them, and the
space the sheet leaves free shows the color being picked as a stroke.

| Light | Dark |
|---|---|
| <a href="../color-picker/src/test/screenshots/color-picker-2-end-sheet-light.png"><img src="../color-picker/src/test/screenshots/color-picker-2-end-sheet-light.png" width="420" alt="An 891 by 411 dp phone window held sideways, in light mode. The picker is a sheet along the end edge, filling most of the window, with the saturation and value field on its left and the title and hex field, sliders, swatches and buttons on its right. A stroke in the picked cyan is drawn in the narrow space before the sheet."></a> | <a href="../color-picker/src/test/screenshots/color-picker-2-end-sheet-dark.png"><img src="../color-picker/src/test/screenshots/color-picker-2-end-sheet-dark.png" width="420" alt="The same end sheet on a phone held sideways, in dark mode."></a> |

## A dialog on a small tablet

A window from 600dp to under 840dp wide, and at least 480dp tall.

| Light | Dark |
|---|---|
| <a href="../color-picker/src/test/screenshots/color-picker-3-dialog-light.png"><img src="../color-picker/src/test/screenshots/color-picker-3-dialog-light.png" width="320" alt="A 640 by 800 dp window in light mode. The picker is a centered dialog with rounded corners, held clear of every edge, over the dimmed photograph."></a> | <a href="../color-picker/src/test/screenshots/color-picker-3-dialog-dark.png"><img src="../color-picker/src/test/screenshots/color-picker-3-dialog-dark.png" width="320" alt="The same dialog on a small tablet, in dark mode."></a> |

## A side sheet on a tablet held sideways

A window 840dp wide or more, and at least 480dp tall. The space the sheet leaves free shows the
color being picked, here tinting a picture and a stroke.

| Light | Dark |
|---|---|
| <a href="../color-picker/src/test/screenshots/color-picker-4-side-sheet-light.png"><img src="../color-picker/src/test/screenshots/color-picker-4-side-sheet-light.png" width="420" alt="A 1280 by 800 dp tablet window in light mode. The picker is a full-height sheet along the end edge. The rest of the window, the dimmed photograph, shows a silhouette of a sun over two hills and a short stroke, both in the picked cyan."></a> | <a href="../color-picker/src/test/screenshots/color-picker-4-side-sheet-dark.png"><img src="../color-picker/src/test/screenshots/color-picker-4-side-sheet-dark.png" width="420" alt="The same side sheet on a tablet held sideways, in dark mode."></a> |

## The page past the fold of an open foldable

A fold down the window, with room past it for the controls. The sheet fills that page and never
spans the hinge; the page before it shows the color being picked.

| Light | Dark |
|---|---|
| <a href="../color-picker/src/test/screenshots/color-picker-5-fold-page-light.png"><img src="../color-picker/src/test/screenshots/color-picker-5-fold-page-light.png" width="320" alt="A 673 by 841 dp foldable window, open, in light mode. The picker fills the right half, from the fold in the middle to the end edge, with its title and hex field, color field, sliders, swatches and buttons stacked. The left half, the dimmed photograph, shows the picture and stroke in the picked cyan."></a> | <a href="../color-picker/src/test/screenshots/color-picker-5-fold-page-dark.png"><img src="../color-picker/src/test/screenshots/color-picker-5-fold-page-dark.png" width="320" alt="The same page past the fold of an open foldable, in dark mode."></a> |

## A popover for a mouse or a trackpad

A window 840dp wide or more and at least 480dp tall, with a mouse or a trackpad attached. The
popover floats at the bottom start corner with smaller targets, and a lighter scrim keeps the
screen beside it readable.

| Light | Dark |
|---|---|
| <a href="../color-picker/src/test/screenshots/color-picker-6-popover-light.png"><img src="../color-picker/src/test/screenshots/color-picker-6-popover-light.png" width="420" alt="A 1280 by 800 dp window in light mode. The picker is a compact popover with rounded corners near the bottom left corner. The rest of the window, the photograph lightly dimmed, shows the picture and stroke in the picked cyan."></a> | <a href="../color-picker/src/test/screenshots/color-picker-6-popover-dark.png"><img src="../color-picker/src/test/screenshots/color-picker-6-popover-dark.png" width="420" alt="The same popover for a mouse or a trackpad, in dark mode."></a> |

## In text twice the size

A small phone, 360 by 640 dp, with the font scale at 200%. The hex field is measured in that text,
and the title wraps between its words beside it; where the field would leave it too narrow for a
word, the field goes under the title instead.

| Light | Dark |
|---|---|
| <a href="../color-picker/src/test/screenshots/color-picker-large-text-light.png"><img src="../color-picker/src/test/screenshots/color-picker-large-text-light.png" width="300" alt="A 360 by 640 dp phone window in light mode, its text twice the size. The bottom sheet fills nearly all of it: the title Pick a color on two lines beside a wider hex field reading #24DEF2, then the saturation and value field, the two sliders, the current color, and Cancel and Pick in large type."></a> | <a href="../color-picker/src/test/screenshots/color-picker-large-text-dark.png"><img src="../color-picker/src/test/screenshots/color-picker-large-text-dark.png" width="300" alt="The same sheet in text twice the size, in dark mode."></a> |

## The controls, focused by a keyboard

Tab or an arrow key moves focus onto a control, and a ring in the theme's `secondary` marks it,
standing clear of the control so whatever hue is under the thumb cannot swallow it. Nothing is
drawn until a keyboard focuses a control, so the containers above are unchanged.

| Light | Dark |
|---|---|
| <a href="../color-picker/src/test/screenshots/controls-keyboard-focus-light.png"><img src="../color-picker/src/test/screenshots/controls-keyboard-focus-light.png" width="320" alt="The saturation and value field, the hue slider and the opacity slider on a light surface. A thin purple ring, separated from it by a narrow gap, follows the rounded outline of the hue slider, marking it as focused."></a> | <a href="../color-picker/src/test/screenshots/controls-keyboard-focus-dark.png"><img src="../color-picker/src/test/screenshots/controls-keyboard-focus-dark.png" width="320" alt="The same controls on a dark surface, the ring around the hue slider in a pale lilac."></a> |

## The hex field

The color as hex digits, six while it is opaque and eight with its alpha first while it is
translucent, in an outlined field as wide as eight digits stand. Text submitted that is not six or
eight hex digits is refused: the outline and the cursor turn to the theme's `error`, and the reason
shows under the field, in the sheet under the title's line, and is announced.

| Light | Dark |
|---|---|
| <a href="../color-picker/src/test/screenshots/hex-field-light.png"><img src="../color-picker/src/test/screenshots/hex-field-light.png" width="320" alt="An outlined text field on a light surface reading #24DEF2, in a thin grey outline with small rounded corners."></a> | <a href="../color-picker/src/test/screenshots/hex-field-dark.png"><img src="../color-picker/src/test/screenshots/hex-field-dark.png" width="320" alt="The same hex field on a dark surface."></a> |
| <a href="../color-picker/src/test/screenshots/hex-field-translucent-light.png"><img src="../color-picker/src/test/screenshots/hex-field-translucent-light.png" width="320" alt="The hex field reading #8024DEF2 for the same color at half opacity, the eight digits inside the outline with room to spare."></a> | <a href="../color-picker/src/test/screenshots/hex-field-translucent-dark.png"><img src="../color-picker/src/test/screenshots/hex-field-translucent-dark.png" width="320" alt="The same translucent color's hex field on a dark surface."></a> |
| <a href="../color-picker/src/test/screenshots/hex-field-invalid-light.png"><img src="../color-picker/src/test/screenshots/hex-field-invalid-light.png" width="320" alt="The hex field focused, holding the five digits 1FD8F with the cursor after them, its thicker outline and the cursor in red, and under it, in small red text over three lines: Not a hex color. Type 6 or 8 digits, 0 to 9 and A to F."></a> | <a href="../color-picker/src/test/screenshots/hex-field-invalid-dark.png"><img src="../color-picker/src/test/screenshots/hex-field-invalid-dark.png" width="320" alt="The same refused hex field and its reason on a dark surface, in a pale red."></a> |
