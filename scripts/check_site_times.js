#!/usr/bin/env node
/* يقارن مواقيت الموقع (src/assets/js/praytimes.js) بالجداول الرسمية التي يُختبر بها التطبيق:
   android-app/shared/src/androidUnitTest/official/*.csv، بالحدود نفسها التي في OfficialTablesTest.kt.
   التشغيل: node scripts/check_site_times.js */
"use strict";
const fs = require("fs"), path = require("path"), vm = require("vm");
const root = path.join(__dirname, "..");
const read = (f) => fs.readFileSync(path.join(root, f), "utf8");

const ctx = { console, Intl, Date, Math, t: (s, v) => (v ? s.replace(/\{(\w+)\}/g, (_, k) => v[k]) : s.split("|")[0]) };
ctx.window = ctx;
vm.createContext(ctx);
vm.runInContext(read("src/assets/js/praytimes.js"), ctx);
const P = ctx.PrayTimes;

// مدينة الملف بمفتاح التطبيق ← مدينة الموقع بالإحداثيات نفسها
const cities = {};
const kt = read("android-app/shared/src/commonMain/kotlin/com/osatks/mizan/core/PrayTimes.kt");
for (const m of kt.matchAll(/City\("(\w+)", "\w\w", ([-\d.]+), ([-\d.]+), "([^"]+)", "(\w+)"(?:, elev = (\d+))?/g)) {
  const c = P.CITIES.find((x) => x.lat === +m[2] && x.lng === +m[3]);
  if (!c || c.tz !== m[4] || c.method !== m[5] || (c.elev || 0) !== +(m[6] || 0)) throw new Error(`city ${m[1]}: the site differs from the app`);
  cities[m[1]] = c;
}

const KEYS = ["fajr", "sunrise", "dhuhr", "asr", "maghrib", "isha"];
const all = (n) => Object.fromEntries(KEYS.map((k) => [k, n]));
function limits(f) {
  if (/^(GB_birmingham|FR_lyon|US_|CA_|AU_)/.test(f)) return null;
  if (f.startsWith("GB_london")) return { skip: ["fajr", "isha"] };
  if (f.startsWith("PK_")) return { skip: ["dhuhr"] };
  if (f.startsWith("PS_")) return { tol: { fajr: 3, sunrise: 2, maghrib: 2, isha: 2 } };
  if (/^(AT_|BE_|DE_|NL_|SE_)/.test(f)) return { tol: { fajr: 13, isha: 10 } };
  if (f.startsWith("MY_")) return { tol: { asr: 2 } };
  if (/^(BA_|SY_|LB_|QA_|BD_)/.test(f)) return { tol: all(2) };
  if (f.startsWith("RU_kazan")) return { odd: ["2026-05-05 fajr", "2026-08-08 isha"] };
  return {};
}
const hijri = new Intl.DateTimeFormat("en-u-ca-islamic-umalqura-nu-latn", { month: "numeric", timeZone: "UTC" });
const mins = (s) => (/^\d{1,2}:\d{2}$/.test((s || "").trim()) ? s.trim().split(":").reduce((h, m) => h * 60 + +m, 0) : null);

const dir = path.join(root, "android-app/shared/src/androidUnitTest/official");
let compared = 0, exact = 0, bad = 0, files = 0;
for (const f of fs.readdirSync(dir).filter((x) => x.endsWith(".csv")).sort()) {
  const lim = limits(f), c = cities[f.replace(".csv", "").split("_")[1]];
  if (!lim) continue;
  files++;
  for (const line of fs.readFileSync(path.join(dir, f), "utf8").split("\n")) {
    const m = line.trim().match(/^(\d{4})-(\d\d)-(\d\d),(.*)$/);
    if (!m) continue;
    const day = new Date(+m[1], +m[2] - 1, +m[3]);
    const month = parseInt(hijri.format(new Date(Date.UTC(+m[1], +m[2] - 1, +m[3]))), 10);
    // جداول المغرب بتوقيت غرينتش الدائم منذ 2026-09-20، وقد تسبقه بيانات المناطق الزمنية هنا
    const t = P.compute(day, { ...c, tz: f.startsWith("MA_") ? "UTC" : c.tz, asr: (P.METHODS[c.method] || {}).hanafi ? "hanafi" : "std", hijriMonth: month });
    m[4].split(",").forEach((cell, i) => {
      const official = mins(cell), k = KEYS[i];
      if (official == null || !k || (lim.skip || []).includes(k) || (lim.odd || []).includes(`${line.slice(0, 10)} ${k}`)) return;
      let d = mins(P.fmtTime(t[k], false)) - official;
      if (d > 720) d -= 1440; else if (d < -720) d += 1440;
      compared++;
      if (d === 0) exact++;
      if (Math.abs(d) > ((lim.tol || {})[k] ?? 1)) { if (bad++ < 20) console.log(`${f} ${line.slice(0, 10)} ${k}: ${d > 0 ? "+" : ""}${d} min`); }
    });
  }
}
console.log(`${Object.keys(cities).length} cities, ${files} official tables, ${compared} times: ${((exact / compared) * 100).toFixed(1)}% to the minute, ${bad} outside the limits`);
process.exit(bad ? 1 : 0);
