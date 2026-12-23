#!/usr/bin/env python3
"""يحوّل لقطات تشغيل android-screenshots.yml (only=web) إلى صور صفحة التطبيق.
python3 -I scripts/web_shots.py <مجلد اللقطات>   ثم python3 build.py"""
import sys
from pathlib import Path
from PIL import Image

OUT = Path(__file__).resolve().parent.parent / "src" / "assets" / "img" / "app"
SHOTS = "home day log month fasting kids note notes mushaf tafsir quran adhkar prayer tasbih inheritance dark".split()


def shot(src, dst):
    im = Image.open(src).convert("RGB")
    # الساعة ملاصقة لحافة الشاشة فيقصّها إطار الهاتف المستدير: تُزاح إلى الداخل على خلفيتها نفسها
    y0, y1, w, move = 12, 54, 104, 44
    clock = im.crop((0, y0, w, y1))
    im.paste(im.crop((w + 4, y0, w + 6, y1)).resize((w + move, y1 - y0)), (0, y0))
    im.paste(clock, (move, y0))
    im.resize((540, round(540 * im.height / im.width)), Image.LANCZOS).save(dst, "WEBP", quality=82, method=6)


src = Path(sys.argv[1])
for lang in ("ar", "en"):
    for name in SHOTS:
        f = src / f"web-{lang}-{name}.png"
        if f.exists():
            shot(f, OUT / lang / f"{name}.webp")
        else:
            print("ناقصة:", f.name)
