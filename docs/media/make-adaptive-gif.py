"""Stitch the README's animation, docs/media/adaptive.gif, from frames the tests render.

Run from the repository root, on JDK 21, with Pillow 10.1 or later installed:

    ./gradlew :color-picker:testDebugUnitTest --tests '*ReadmeMediaCapture*' \
        -Pcolorpicker.readmeMedia=true --rerun
    python3 docs/media/make-adaptive-gif.py

`--rerun` because the frames are not a declared output of the test task: without it, a
task Gradle reads as up to date, or restores from the build cache, writes no frames.

ReadmeMediaCapture writes one PNG per container and mode to color-picker/build/readme-media.
Each window is scaled to fit the same canvas, light then dark, under a caption naming the
window and the container the picker chose for it.
"""

from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

FRAMES = Path("color-picker/build/readme-media")
OUTPUT = Path("docs/media/adaptive.gif")

CANVAS = (960, 600)
CAPTION_HEIGHT = 64
MARGIN = 24
CORNER_RADIUS = 14
FRAME_MILLIS = 1600
# Of a GIF frame's 256 colors, how many the gradients get; the rest go to flat colors.
GRADIENT_COLORS = 224

# Prefix of each frame pair, and its caption.
LAYOUTS = [
    ("1-bottom-sheet", "Phone: a bottom sheet"),
    ("2-end-sheet", "Phone held sideways: an end sheet"),
    ("3-dialog", "Small tablet: a dialog"),
    ("4-side-sheet", "Tablet held sideways: a side sheet"),
    ("5-fold-page", "Open foldable: the page past the fold"),
    ("6-popover", "Mouse or trackpad: a popover"),
]

# The hinge in 5-fold-page, in pixels at mdpi, as ReadmeMediaCapture places it.
FOLD_X = (336, 340)

MODES = {
    "light": {"canvas": (236, 236, 242), "text": (28, 27, 31), "edge": (196, 196, 204)},
    "dark": {"canvas": (28, 27, 31), "text": (230, 225, 229), "edge": (72, 70, 78)},
}


def window(prefix: str, mode: str) -> Image.Image:
    path = FRAMES / f"{prefix}-{mode}.png"
    if not path.exists():
        raise SystemExit(f"{path} is missing: run the capture first, as this file's docstring says.")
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


def palette(image: Image.Image) -> Image.Image:
    """A GIF's 256 colors for [image]: a median cut for the gradients, topped up with the
    frame's most common exact colors. Without those, a flat swatch whose color the cut
    missed is dithered into noise."""
    cut = image.quantize(colors=GRADIENT_COLORS).getpalette()[: GRADIENT_COLORS * 3]
    entries = [tuple(cut[i : i + 3]) for i in range(0, len(cut), 3)]
    for _, color in sorted(image.getcolors(maxcolors=image.width * image.height), reverse=True):
        if len(entries) == 256:
            break
        if color not in entries:
            entries.append(color)
    result = Image.new("P", (1, 1))
    result.putpalette([value for entry in entries for value in entry])
    return result


def main() -> None:
    font = ImageFont.load_default(size=22)
    frames = [
        frame(prefix, caption, mode, font)
        for prefix, caption in LAYOUTS
        for mode in ("light", "dark")
    ]
    # Pillow dithers only when handed a palette, so a single quantize call bands the hue
    # slider and the color field.
    paletted = [f.quantize(palette=palette(f), dither=Image.Dither.FLOYDSTEINBERG) for f in frames]
    paletted[0].save(
        OUTPUT,
        save_all=True,
        append_images=paletted[1:],
        duration=FRAME_MILLIS,
        loop=0,
        optimize=True,
    )
    print(f"{OUTPUT}: {len(paletted)} frames, {OUTPUT.stat().st_size // 1024} KiB")


if __name__ == "__main__":
    main()
