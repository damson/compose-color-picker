# Gallery

The picker in each container it chooses, with a host's preset colors, and its controls focused by
a keyboard, in light and dark mode. These are the screenshot goldens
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
| <a href="../color-picker/src/test/screenshots/color-picker-1-bottom-sheet-light.png"><img src="../color-picker/src/test/screenshots/color-picker-1-bottom-sheet-light.png" width="300" alt="A 411 by 891 dp phone window in light mode. The picker is a bottom sheet across its full width: the title Pick a color, a saturation and value field, a hue slider, an opacity slider, the current color beside two recent colors, and Cancel and Pick buttons. Above it, the top of the photograph that stands in for the app's screen, hills over the sea, dimmed by a scrim."></a> | <a href="../color-picker/src/test/screenshots/color-picker-1-bottom-sheet-dark.png"><img src="../color-picker/src/test/screenshots/color-picker-1-bottom-sheet-dark.png" width="300" alt="The same bottom sheet on a phone, in dark mode."></a> |

## An end sheet on a phone held sideways

A window shorter than 480dp. The field sits beside the controls rather than above them, and the
space the sheet leaves free shows the color being picked as a stroke.

| Light | Dark |
|---|---|
| <a href="../color-picker/src/test/screenshots/color-picker-2-end-sheet-light.png"><img src="../color-picker/src/test/screenshots/color-picker-2-end-sheet-light.png" width="420" alt="An 891 by 411 dp phone window held sideways, in light mode. The picker is a sheet along the end edge, filling most of the window, with the saturation and value field on its left and the title, sliders, swatches and buttons on its right. A stroke in the picked cyan is drawn in the narrow space before the sheet."></a> | <a href="../color-picker/src/test/screenshots/color-picker-2-end-sheet-dark.png"><img src="../color-picker/src/test/screenshots/color-picker-2-end-sheet-dark.png" width="420" alt="The same end sheet on a phone held sideways, in dark mode."></a> |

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
| <a href="../color-picker/src/test/screenshots/color-picker-5-fold-page-light.png"><img src="../color-picker/src/test/screenshots/color-picker-5-fold-page-light.png" width="320" alt="A 673 by 841 dp foldable window, open, in light mode. The picker fills the right half, from the fold in the middle to the end edge, with its field, sliders, swatches and buttons stacked. The left half, the dimmed photograph, shows the picture and stroke in the picked cyan."></a> | <a href="../color-picker/src/test/screenshots/color-picker-5-fold-page-dark.png"><img src="../color-picker/src/test/screenshots/color-picker-5-fold-page-dark.png" width="320" alt="The same page past the fold of an open foldable, in dark mode."></a> |

## A popover for a mouse or a trackpad

A window 840dp wide or more and at least 480dp tall, with a mouse or a trackpad attached. The
popover floats at the bottom start corner with smaller targets, and a lighter scrim keeps the
screen beside it readable.

| Light | Dark |
|---|---|
| <a href="../color-picker/src/test/screenshots/color-picker-6-popover-light.png"><img src="../color-picker/src/test/screenshots/color-picker-6-popover-light.png" width="420" alt="A 1280 by 800 dp window in light mode. The picker is a compact popover with rounded corners near the bottom left corner. The rest of the window, the photograph lightly dimmed, shows the picture and stroke in the picked cyan."></a> | <a href="../color-picker/src/test/screenshots/color-picker-6-popover-dark.png"><img src="../color-picker/src/test/screenshots/color-picker-6-popover-dark.png" width="420" alt="The same popover for a mouse or a trackpad, in dark mode."></a> |

## A host's preset colors

Ten colors a host passes as `presetColors`, on lines of their own above the current color and the
recents, each swatch the size of a recent and spaced like one, so a preset stands in the same column
as the swatch below it, with a wider gap above the recents so the palette and the history read
apart. Two lines show at most: of forty presets, the phone shows fourteen and leaves the rest out.
In a window too short for even one line, they follow the recents on the buttons' line instead, as
many as it holds, as in the last row.

| Light | Dark |
|---|---|
| <a href="../color-picker/src/test/screenshots/color-picker-presets-bottom-sheet-light.png"><img src="../color-picker/src/test/screenshots/color-picker-presets-bottom-sheet-light.png" width="300" alt="The bottom sheet on a 411 by 891 dp phone in light mode. Between the opacity slider and the line holding the current color, two recent colors and the Cancel and Pick buttons, ten preset swatches in two rows: seven on the first, from navy through blue, teal, green, yellow and orange to red, and three on the second, a lilac grey, an off-white and a charcoal."></a> | <a href="../color-picker/src/test/screenshots/color-picker-presets-bottom-sheet-dark.png"><img src="../color-picker/src/test/screenshots/color-picker-presets-bottom-sheet-dark.png" width="300" alt="The same bottom sheet with ten preset colors, in dark mode."></a> |
| <a href="../color-picker/src/test/screenshots/color-picker-presets-popover-light.png"><img src="../color-picker/src/test/screenshots/color-picker-presets-popover-light.png" width="420" alt="The popover in a 1280 by 800 dp window in light mode, with the ten preset swatches at its smaller size above the current color and the recents: eight on the first row and two on the second. The rest of the window shows the picture and stroke in the picked cyan."></a> | <a href="../color-picker/src/test/screenshots/color-picker-presets-popover-dark.png"><img src="../color-picker/src/test/screenshots/color-picker-presets-popover-dark.png" width="420" alt="The same popover with ten preset colors, in dark mode."></a> |
| <a href="../color-picker/src/test/screenshots/color-picker-presets-capped-light.png"><img src="../color-picker/src/test/screenshots/color-picker-presets-capped-light.png" width="300" alt="The bottom sheet on a 411 by 891 dp phone in light mode, given forty presets: two full rows of seven preset swatches above the current color and the recents, the field still as wide as the sheet, and the other twenty-six presets left out."></a> | <a href="../color-picker/src/test/screenshots/color-picker-presets-capped-dark.png"><img src="../color-picker/src/test/screenshots/color-picker-presets-capped-dark.png" width="300" alt="The same bottom sheet with forty presets, two rows shown, in dark mode."></a> |
| <a href="../color-picker/src/test/screenshots/color-picker-presets-buttons-line-light.png"><img src="../color-picker/src/test/screenshots/color-picker-presets-buttons-line-light.png" width="420" alt="An 891 by 240 dp window held sideways, in light mode, too short for the presets' lines. The end sheet holds the field on its left and, on its right, the title, the two sliders and one line: the current color, a coral recent and a navy preset, then the Cancel and Pick buttons."></a> | <a href="../color-picker/src/test/screenshots/color-picker-presets-buttons-line-dark.png"><img src="../color-picker/src/test/screenshots/color-picker-presets-buttons-line-dark.png" width="420" alt="The same short window with a preset on the buttons' line, in dark mode."></a> |

## The controls, focused by a keyboard

Tab or an arrow key moves focus onto a control, and a ring in the theme's `secondary` marks it,
standing clear of the control so whatever hue is under the thumb cannot swallow it. Nothing is
drawn until a keyboard focuses a control, so the containers above are unchanged.

| Light | Dark |
|---|---|
| <a href="../color-picker/src/test/screenshots/controls-keyboard-focus-light.png"><img src="../color-picker/src/test/screenshots/controls-keyboard-focus-light.png" width="320" alt="The saturation and value field, the hue slider and the opacity slider on a light surface. A thin purple ring, separated from it by a narrow gap, follows the rounded outline of the hue slider, marking it as focused."></a> | <a href="../color-picker/src/test/screenshots/controls-keyboard-focus-dark.png"><img src="../color-picker/src/test/screenshots/controls-keyboard-focus-dark.png" width="320" alt="The same controls on a dark surface, the ring around the hue slider in a pale lilac."></a> |
