"""Convert app-icon.png to multi-size Windows .ico."""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
PNG = ROOT / "src" / "main" / "resources" / "icon" / "app-icon.png"
ICO = ROOT / "src" / "main" / "resources" / "icon" / "app-icon.ico"
SIZES = [(16, 16), (24, 24), (32, 32), (48, 48), (64, 64), (128, 128), (256, 256)]


def main() -> None:
    img = Image.open(PNG).convert("RGBA")
    side = min(img.size)
    left = (img.width - side) // 2
    top = (img.height - side) // 2
    img = img.crop((left, top, left + side, top + side))
    img = img.resize((512, 512), Image.Resampling.LANCZOS)
    img.save(PNG, format="PNG")
    img.save(ICO, format="ICO", sizes=SIZES)
    print(f"Wrote {ICO} ({ICO.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
