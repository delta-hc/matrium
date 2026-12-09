#!/usr/bin/env python3
"""Generate flat legacy launcher icons for Matrium (no gradients)."""

from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "app" / "src" / "main" / "res"

BG = (243, 231, 207, 255)
BORDER = (224, 210, 182, 255)
COLORS = [
    (217, 93, 57, 255),    # coral
    (217, 166, 46, 255),   # mustard
    (42, 127, 120, 255),   # teal
    (61, 110, 158, 255),   # blue
    (115, 90, 140, 255),   # plum
]
PATTERN = [
    (0, 0), (1, 0), (2, 0), (3, 0), (4, 0),
    (0, 4), (1, 4), (2, 4), (3, 4), (4, 4),
    (1, 1), (1, 3),
    (2, 2),
]

DENSITIES = {
    "mdpi": 48,
    "hdpi": 72,
    "xhdpi": 96,
    "xxhdpi": 144,
    "xxxhdpi": 192,
}


def render(size: int, round_icon: bool) -> Image.Image:
    scale = 4
    s = size * scale
    image = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)

    if round_icon:
        draw.ellipse((0, 0, s - 1, s - 1), fill=BG, outline=BORDER, width=max(1, scale))
    else:
        radius = int(s * 0.22)
        draw.rounded_rectangle(
            (0, 0, s - 1, s - 1),
            radius=radius,
            fill=BG,
            outline=BORDER,
            width=max(1, scale),
        )

    total = s * 0.60
    gap = total * 0.045
    cell = (total - 4 * gap) / 5
    start = (s - total) / 2
    cell_radius = cell * 0.16

    for row, col in PATTERN:
        x = start + col * (cell + gap)
        y = start + row * (cell + gap)
        draw.rounded_rectangle(
            (x, y, x + cell, y + cell),
            radius=cell_radius,
            fill=COLORS[col],
        )

    return image.resize((size, size), Image.LANCZOS)


def main() -> None:
    for density, size in DENSITIES.items():
        folder = RES / f"mipmap-{density}"
        folder.mkdir(parents=True, exist_ok=True)
        render(size, False).save(folder / "ic_launcher.png")
        render(size, True).save(folder / "ic_launcher_round.png")

    preview = render(512, False)
    preview.save(ROOT / "icon-preview.png")
    print("icons generated")


if __name__ == "__main__":
    main()
