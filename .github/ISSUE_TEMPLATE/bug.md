---
name: Bug
about: Something behaves differently from what it says
labels: bug
---

**What you expected, and what happened instead.**

**The window.** Device or emulator, its size and orientation, and whether it folds or has a mouse
or trackpad attached: the picker chooses its arrangement from all three. A screenshot says more
than a description.

**A failing test, if you can.** The tests set the window with a Robolectric qualifier, so a window
you do not own can usually be reproduced without the device. See `ColorPickerSheetLayoutTest`.
