"""Adds a caption bar to the showcase screenshots for the CurseForge gallery (made with AI assistance)."""
import sys
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

CAPTIONS = {
    "createfixes-scene.png": "Threshold Switch on a chest with swords and ender pearls",
    "createfixes-threshold-switch.png": "Stacks mode counts real stacks: 1 sword or 16 ender pearls = 1 stack",
}

src, dst = Path(sys.argv[1]), Path(sys.argv[2])
dst.mkdir(parents=True, exist_ok=True)
font = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 28)
for png in sorted(src.glob("*.png")):
    img = Image.open(png).convert("RGB")
    caption = CAPTIONS.get(png.name)
    if caption:
        draw = ImageDraw.Draw(img, "RGBA")
        draw.rectangle([0, img.height - 64, img.width, img.height], fill=(20, 20, 24, 200))
        draw.text((img.width // 2, img.height - 32), caption, font=font, fill=(242, 196, 106), anchor="mm")
    img.save(dst / png.name)
    print("captioned", png.name)
