"""Render three-screen comparison sheets from four NavigationUiTest runs.

Requires Pillow and Poppler's pdftoppm. Each input directory is the app-home
folder copied after a successful test run, including its viewport.txt.
"""
import argparse
from pathlib import Path
import subprocess
from tempfile import TemporaryDirectory

from PIL import Image, ImageDraw, ImageOps

from check_redesign import CAPTURES, COUNT, DESIGN, VIEWPORTS, check_captures, require, rows


def render_row(sheet, offset, index, inputs, work):
    name = CAPTURES[index]
    top = offset * 454
    draw = ImageDraw.Draw(sheet)
    labels = ("PDF", "390 x 844", "320 x 640", "1024 x 900 (center)", "150%")
    for side, theme in enumerate(("Light", "Dark")):
        number = str(index + 1)
        subprocess.run([
            "pdftoppm", "-singlefile", "-f", number, "-l", number,
            "-scale-to-x", "390", "-scale-to-y", "844",
            str(DESIGN / (theme.lower() + ".pdf")), str(work / "page"),
        ], check=True)
        paths = [work / "page.ppm"] + [
            directory / f"{theme}-{name}.png" for directory in inputs
        ]
        for column, (label, path) in enumerate(zip(labels, paths)):
            left = side * 1000 + column * 200
            if column == 0:
                label = f"{index + 1:03}  {name}  PDF"
            draw.text((left + 4, top + 6), label, fill="#1b2041")
            if not path.exists() and index + 1 in (51, 66) and column:
                draw.text((left + 6, top + 130), "No verified receipt", fill="#3a3c46")
                continue
            with Image.open(path) as image:
                preview = image.crop((252, 0, 772, 900)) if column == 3 else image
                sheet.paste(ImageOps.contain(preview, (195, 422)), (left + 2, top + 25))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    for viewport in VIEWPORTS:
        parser.add_argument("--" + viewport, type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True, help="New directory for the sheets")
    args = parser.parse_args()
    status = rows((DESIGN / "IMPLEMENTATION_STATUS.md").read_text(encoding="utf-8"))
    blocked = [int(row[0]) for row in status if "مسدود" in row[6:8]]
    for viewport in VIEWPORTS:
        directory = getattr(args, viewport)
        require((directory / "viewport.txt").is_file(), f"Missing run marker in {directory}")
        check_captures(directory, blocked, viewport)
    inputs = [args.reference, args.compact, args.wide, args.largeText]
    require(not args.output.exists(), f"Output exists: {args.output}")
    args.output.parent.mkdir(parents=True, exist_ok=True)
    with TemporaryDirectory(dir=args.output.parent) as temp:
        work = Path(temp)
        output = work / "sheets"
        output.mkdir()
        for start in range(0, COUNT, 3):
            sheet = Image.new("RGB", (2000, 1362), "#dfdfef")
            for offset in range(min(3, COUNT - start)):
                render_row(sheet, offset, start + offset, inputs, work)
            sheet.save(output / f"{start + 1:03}.jpg", quality=89, optimize=True)
        output.rename(args.output)


if __name__ == "__main__":
    main()
