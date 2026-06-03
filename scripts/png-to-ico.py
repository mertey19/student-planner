"""Convert app-icon.png to multi-size Windows .ico."""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
PNG = ROOT / "src" / "main" / "resources" / "icon" / "app-icon.png"
ICO = ROOT / "src" / "main" / "resources" / "icon" / "app-icon.ico"
SIZES = [(16, 16), (24, 24), (32, 32), (48, 48), (64, 64), (128, 128), (256, 256)]


def main() -> None:
    img = Image.open(PNG).convert("RGBA")
    if img.size[0] < 256 or img.size[1] < 256:
        img = img.resize((256, 256), Image.Resampling.LANCZOS)
    icons = [img.resize(size, Image.Resampling.LANCZOS) for size in SIZES]
    icons[0].save(
        ICO,
        format="ICO",
        sizes=[(i.width, i.height) for i in icons],
        append_images=icons[1:],
    )
    print(f"Wrote {ICO} ({ICO.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
