"""Stitch the README's animation, docs/media/adaptive.webp, from the screenshot goldens.

Run from the repository root with Pillow 10.1 or later, after recording the goldens again:

    python3 docs/media/make-adaptive-animation.py

The goldens are the six containers the picker chooses, each in light and dark, recorded at
mdpi by the tests in ColorPickerScreenshotTest.kt. Each window is scaled to fit the same
canvas, light then dark, under a caption naming the window and the container it got.
"""

from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

GOLDENS = Path("color-picker/src/test/screenshots")
OUTPUT = Path("docs/media/adaptive.webp")

CANVAS = (960, 600)
CAPTION_HEIGHT = 64
MARGIN = 24
CORNER_RADIUS = 14
FRAME_MILLIS = 1600

# Prefix of each frame pair, and its caption.
LAYOUTS = [
    ("1-bottom-sheet", "Phone: a bottom sheet"),
    ("2-end-sheet", "Phone held sideways: an end sheet"),
    ("3-dialog", "Small tablet: a dialog"),
    ("4-side-sheet", "Tablet held sideways: a side sheet"),
    ("5-fold-page", "Open foldable: the page past the fold"),
    ("6-popover", "Mouse or trackpad: a popover"),
]

# The hinge in 5-fold-page, in pixels at mdpi, where ColorPickerFoldPagePreview places it.
FOLD_X = (336, 340)

MODES = {
    "light": {"canvas": (236, 236, 242), "text": (28, 27, 31), "edge": (196, 196, 204)},
    "dark": {"canvas": (28, 27, 31), "text": (230, 225, 229), "edge": (72, 70, 78)},
}


def window(prefix: str, mode: str) -> Image.Image:
    path = GOLDENS / f"color-picker-{prefix}-{mode}.png"
    if not path.exists():
        raise SystemExit(f"{path} is missing: the tests in ColorPickerScreenshotTest.kt record it.")
    image = Image.open(path).convert("RGB")
    if prefix == "5-fold-page":
        draw = ImageDraw.Draw(image)
        for y in range(0, image.height, 12):
            draw.rectangle((FOLD_X[0], y, FOLD_X[1] - 1, y + 5), fill=MODES[mode]["edge"])
    return image


def frame(prefix: str, caption: str, mode: str, font: ImageFont.FreeTypeFont) -> Image.Image:
    colors = MODES[mode]
    canvas = Image.new("RGB", CANVAS, colors["canvas"])
    shot = window(prefix, mode)

    box_width = CANVAS[0] - 2 * MARGIN
    box_height = CANVAS[1] - CAPTION_HEIGHT - MARGIN
    scale = min(box_width / shot.width, box_height / shot.height)
    size = (round(shot.width * scale), round(shot.height * scale))
    shot = shot.resize(size, Image.LANCZOS)

    left = (CANVAS[0] - size[0]) // 2
    top = MARGIN + (box_height - size[1]) // 2
    mask = Image.new("L", size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, size[0] - 1, size[1] - 1), CORNER_RADIUS, fill=255)
    canvas.paste(shot, (left, top), mask)

    draw = ImageDraw.Draw(canvas)
    draw.rounded_rectangle(
        (left - 1, top - 1, left + size[0], top + size[1]),
        CORNER_RADIUS,
        outline=colors["edge"],
        width=2,
    )
    text = f"{caption}  ·  {mode}"
    text_width = draw.textlength(text, font=font)
    draw.text(
        ((CANVAS[0] - text_width) / 2, CANVAS[1] - CAPTION_HEIGHT + 18),
        text,
        font=font,
        fill=colors["text"],
    )
    return canvas


def main() -> None:
    font = ImageFont.load_default(size=22)
    frames = [
        frame(prefix, caption, mode, font)
        for prefix, caption in LAYOUTS
        for mode in ("light", "dark")
    ]
    # Animated WebP rather than GIF: a GIF frame holds 256 colors, which the photograph behind
    # the picker uses up, and the hue slider and the color field band or speckle with what is left.
    frames[0].save(
        OUTPUT,
        save_all=True,
        append_images=frames[1:],
        duration=FRAME_MILLIS,
        loop=0,
        quality=85,
        method=6,
    )
    print(f"{OUTPUT}: {len(frames)} frames, {OUTPUT.stat().st_size // 1024} KiB")


if __name__ == "__main__":
    main()
