# フォーク元のアイコンに帯を付けて、自家版のアイコンを作る。リポジトリの直下で実行する:
# uv run --no-project --with pillow -- python -I home/icon.py
from PIL import Image, ImageDraw, ImageFont

BAND, COLOR, TEXT = 54, "#2E7D32", "自家版"
src = Image.open("app/src/main/res/drawable-xhdpi/icon.png").convert("RGB")
size = src.width
out = Image.new("RGB", src.size, src.getpixel((0, 0)))
art = size - BAND
out.paste(src.resize((art, art), Image.LANCZOS), ((size - art) // 2, 0))
draw = ImageDraw.Draw(out)
draw.rectangle((0, art, size, size), fill=COLOR)
font = ImageFont.truetype("C:/Windows/Fonts/BIZ-UDGothicB.ttc", 36)
draw.text((size / 2, art + BAND / 2 - 2), TEXT, font=font, fill="white", anchor="mm")
out.save("home/res/drawable-xhdpi/icon.png")
