#!/usr/bin/env python3
"""يجلب خطوط الموقع (رخصة SIL OFL) من Google Fonts مرة واحدة ليُقدّمها الموقع من نطاقه.

يكتب src/assets/fonts/*.woff2 و src/assets/css/fonts.css، وbuild.py يضمّ الأخير إلى style.css.
الخطوط المتغيّرة ملف واحد لكل الأوزان، فتُدمج أوزانها في مدى واحد. يُشغَّل عند إضافة لغة أو خط فقط.
ويُقتطع من الخطوط الكبيرة ما لا تستعمله لغات الموقع (pip install fonttools brotli)، فيصير بعضها نصف حجمه أو عُشره.
"""
import re
import subprocess
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
FONTS = ROOT / "src" / "assets" / "fonts"
UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Safari/537.36"
# الخط ← أوزانه، ومجموعات الحروف التي تحتاجها لغات الموقع
FAMILIES = {
    "Noto Sans": ("400;500;700;800", ["latin", "latin-ext", "cyrillic", "cyrillic-ext"]),
    "Noto Serif": ("700", ["latin", "latin-ext", "cyrillic", "cyrillic-ext"]),
    "Noto Naskh Arabic": ("400;500;700", ["arabic", "latin"]),
    "Vazirmatn": ("400;500;700;800", ["arabic", "latin"]),
    "Noto Sans Bengali": ("400;500;700;800", ["bengali", "latin"]),
}
# ما يُبقى من المجموعات الكبيرة: حروف العربية وعلامات المصحف، وحروف التركية والأوزبكية والنقحرة، والأوكرانية والكازاخية
_ARABIC = ("U+0600-060C,U+0610-0614,U+061B-061C,U+061F,U+0621-063A,U+0640-0656,U+0660-0671,U+06CC,U+06D4,U+06D6-06ED,"
           "U+200C-200F,U+2010-2011,U+25CC,U+FD3E-FD3F,U+FDFA-FDFB")
_LATIN_EXT = "U+0100-017F,U+0218-021B,U+02BB-02BF,U+1E0C-1E0D,U+1E24-1E25,U+1E62-1E63,U+1E6C-1E6D,U+1E92-1E93,U+20BA"
_CYR_EXT = "U+0490-0493,U+049A-049B,U+04A2-04A3,U+04AE-04B1,U+04BA-04BB,U+04D8-04D9,U+04E8-04E9,U+20B4,U+2116"
KEEP = {
    ("Amiri", "arabic"): _ARABIC,
    ("Noto Naskh Arabic", "arabic"): _ARABIC + ",U+0679,U+067E,U+0686,U+0688,U+0691,U+0698,U+06A9,U+06AF,U+06BA,U+06BE,U+06C0-06C3,U+06D2-06D3,U+06F0-06F9",
    ("Noto Sans", "latin-ext"): _LATIN_EXT, ("Noto Serif", "latin-ext"): _LATIN_EXT,
    ("Noto Sans", "cyrillic-ext"): _CYR_EXT, ("Noto Serif", "cyrillic-ext"): _CYR_EXT,
}

# خطّا الصفحات العربية ملف واحد لكل وزن (العربية واللاتينية معًا)، فلا يطلب المتصفح ثمانية ملفات صغيرة
_LATIN = "U+0020-007E,U+00A0,U+00A9,U+00AB,U+00B0,U+00B7,U+00BB,U+00D7,U+00E9,U+2013-2014,U+2018-201E,U+2022,U+2026,U+20AC,U+2212"
WHOLE = {("Amiri", 400): "amiri/Amiri-Regular", ("Amiri", 700): "amiri/Amiri-Bold",
         ("Tajawal", 400): "tajawal/Tajawal-Regular", ("Tajawal", 700): "tajawal/Tajawal-Bold"}


def subset(file, ranges):
    subprocess.run(["pyftsubset", str(file), f"--unicodes={ranges},U+0020", "--layout-features=*", "--flavor=woff2",
                    f"--output-file={file}.new"], check=True)
    Path(f"{file}.new").replace(file)
    return file.read_bytes()


def face(name, weight, file, ranges):
    return (f'@font-face{{font-family:"{name}";font-style:normal;font-weight:{weight};font-display:swap;'
            f'src:url("/assets/fonts/{file}") format("woff2");unicode-range:{ranges.replace(", ", ",")}}}')


def get(url):
    with urllib.request.urlopen(urllib.request.Request(url, headers={"User-Agent": UA}), timeout=60) as r:
        return r.read()


def main():
    FONTS.mkdir(parents=True, exist_ok=True)
    for f in FONTS.glob("*.woff2"):
        f.unlink()
    query = "&".join(f"family={n.replace(' ', '+')}:wght@{w}" for n, (w, _) in FAMILIES.items())
    css = get(f"https://fonts.googleapis.com/css2?{query}&display=swap").decode()
    faces = {}  # الرابط ← (الخط، المجموعة، الأوزان، المدى)
    for group, block in re.findall(r"/\* ([\w-]+) \*/\s*@font-face \{(.*?)\}", css, re.S):
        name = re.search(r"font-family: '([^']+)'", block).group(1)
        if group not in FAMILIES[name][1]:
            continue
        url = re.search(r"url\((\S+?)\)", block).group(1)
        f = faces.setdefault(url, (name, group, [], re.search(r"unicode-range: ([^;]+);", block).group(1)))
        f[2].append(int(re.search(r"font-weight: (\d+)", block).group(1)))
    out, total = ["/* يولَّد بواسطة scripts/fetch_fonts.py — الرخصة: src/assets/fonts/OFL.txt */"], 0
    for (name, weight), src in WHOLE.items():
        file = f"{name.lower()}-{weight}.woff2"
        (FONTS / file).write_bytes(get(f"https://raw.githubusercontent.com/google/fonts/main/ofl/{src}.ttf"))
        ranges = _ARABIC + "," + _LATIN
        data = subset(FONTS / file, ranges)
        total += len(data)
        out.append(face(name, weight, file, ranges))
        print(f"{len(data) / 1024:7.1f} KB  {file}")
    for url, (name, group, weights, ranges) in faces.items():
        slug = name.lower().replace(" ", "-")
        file = f"{slug}-{group}" + (f"-{weights[0]}" if len(weights) == 1 else "") + ".woff2"
        data = get(url)
        (FONTS / file).write_bytes(data)
        if (name, group) in KEEP:
            ranges = KEEP[name, group]
            data = subset(FONTS / file, ranges)
        total += len(data)
        weight = f"{min(weights)} {max(weights)}" if len(weights) > 1 else weights[0]
        out.append(face(name, weight, file, ranges))
        print(f"{len(data) / 1024:7.1f} KB  {file}")
    # بدائل مؤقتة من الخط الذي يُحمَّل أولاً، بعرض الخط الأصلي، فلا تقفز الصفحة حين يصل (النسب مقيسة على عناوين الموقع)
    for name, weight, file, adjust, ranges in (
            ("Amiri Base", "400 700", "tajawal-400.woff2", 81.5, _ARABIC + "," + _LATIN),
            ("Tajawal Base", "700 900", "tajawal-400.woff2", 107, _ARABIC + "," + _LATIN),
            ("Noto Serif Base", "400 700", "noto-sans-latin.woff2", 102.4, "U+0000-00FF,U+2000-206F"),
            ("Noto Serif Base", "400 700", "noto-sans-cyrillic.woff2", 102.4, "U+0400-045F")):
        out.append(face(name, weight, file, ranges)[:-1] + f";size-adjust:{adjust}%}}")
    (ROOT / "src" / "assets" / "css" / "fonts.css").write_text("\n".join(out) + "\n", encoding="utf-8")
    print(f"{len(faces) + len(WHOLE)} ملفاً، {total / 1024:.0f} KB")


if __name__ == "__main__":
    main()
