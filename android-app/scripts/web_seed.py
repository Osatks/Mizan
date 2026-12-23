#!/usr/bin/env python3
"""بيانات تجريبية للقطات الموقع (ONLY=web في screenshots.sh): يكتبها في ملف إعدادات التطبيق المسحوب من المحاكي.

web_seed.py mizan.xml <ar|en>
اليوم في اللقطات الأربعاء 23 ديسمبر 2026 بين العصر والمغرب: ثلاث صلوات مسجّلة، ونصف الورد، وأذكار الصباح.
"""
import base64
import sys
import xml.etree.ElementTree as ET
from datetime import date

path, lang = sys.argv[1], sys.argv[2]
TODAY = date(2026, 12, 23)
tree = ET.parse(path)
root = tree.getroot()


def put(kind, key, value):
    for e in [e for e in root if e.get("name") == key]:
        root.remove(e)
    e = ET.SubElement(root, kind, name=key)
    if kind == "string":
        e.text = str(value)
    else:
        e.set("value", str(value))


# سجل الصلاة: شهر كامل، أكثره في وقته وبعضه في جماعة، وثلاث صلوات اليوم
month = ""
for d in range(1, TODAY.day + 1):
    day = ["p"] * 5
    if d % 3:
        day[1] = day[4] = "j"
    if d in (4, 11):
        day[0] = "l"
    if d == 8:
        day[2] = "l"
    if d == TODAY.day:
        day = ["p", "j", "p", "0", "0"]
    month += "".join(day)
put("string", "pl_log", "2026-12=" + month)
put("string", "pl_qada", "3,0,2,0,0")

# الختمة: 286 صفحة منها 12 اليوم
bits = bytearray(76)
for p in range(1, 287):
    bits[p // 8] |= 1 << (p % 8)
put("string", "k_read", base64.b64encode(bytes(bits)).decode())
put("int", "k_plan", 30)
put("string", "k_start", "2026-12-10")
put("string", "k_today_date", TODAY.isoformat())
put("int", "k_today", 12)
put("int", "k_before", 274)
put("int", "k_streak", 13)
put("string", "k_last", TODAY.isoformat())
put("int", "adhkar_done_morning", TODAY.toordinal() - date(1970, 1, 1).toordinal())

# رمضان الماضي: صيم كله إلا ثلاثة أيام، قُضي منها يومان. ونجوم ركن الأطفال
put("string", "fast_ramadan", "1447:" + "".join("m" if d in (9, 10, 17) else "f" for d in range(1, 31)))
put("int", "fast_qada", 1)
put("string", "kids_stars", "1,114,113,112,111,110,108,103")

NOTES = {
    "ar": [("67_2", "", "أسأل نفسي آخر كل يوم: أيّ عمل اليوم كان أحسن؟"),
           ("13_28", "g", "قرأتها بعد الفجر فهدأ قلبي. سأجعل لي ورداً من الذكر قبل النوم."),
           ("94_5", "b", "رافقتني هذه الآية في أيام صعبة، وأعود إليها كلما ضاق صدري."),
           ("2_186", "v", "«فإني قريب»: أدعو وأنا أعلم أنه يسمعني.")],
    "en": [("67_2", "", "A question for the end of each day: which of today's deeds was the best one?"),
           ("13_28", "g", "I read this after Fajr and my heart settled. I will keep some dhikr before sleep."),
           ("94_5", "b", "This ayah stayed with me through hard days, and I keep coming back to it."),
           ("2_186", "v", "“I am near.” I make dua knowing that I am heard.")],
}
now = 1798033500000  # 2026-12-23 16:45 بتوقيت الرياض
for i, (key, color, text) in enumerate(NOTES[lang]):
    t = now - i * 86_400_000
    put("string", "qn_" + key, f"1|{t}|{t}|{color}|{text}")

tree.write(path, encoding="utf-8", xml_declaration=True)
print("seeded", lang, len(root), "keys")
