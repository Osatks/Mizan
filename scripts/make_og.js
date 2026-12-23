#!/usr/bin/env node
/* صورتا المشاركة (og:image) بالعربية والإنجليزية: سماء ميزان قبيل الغروب، والاسم، وشاشة التطبيق.
   python3 build.py ثم node scripts/make_og.js ثم python3 build.py */
const { chromium } = require("playwright");
const fs = require("fs"), path = require("path"), http = require("http");
const ROOT = path.join(__dirname, "..", "dist"), OUT = path.join(__dirname, "..", "src", "assets", "img");
const TEXT = {
  ar: ["ميزان", "كل ما يحتاجه المسلم في مكان واحد", "المصحف · الأذكار · مواقيت الصلاة · الزكاة والمواريث", "/"],
  en: ["Mizan", "Everything a Muslim needs,<br>in one place", "Quran · Adhkar · Prayer times · Zakat & inheritance", "/en/"],
};
const TYPES = { html: "text/html", css: "text/css", js: "text/javascript", svg: "image/svg+xml", woff2: "font/woff2", webp: "image/webp" };
(async () => {
  const server = http.createServer((q, r) => {
    let f = path.join(ROOT, q.url.split("?")[0]); if (f.endsWith("/")) f += "index.html";
    if (!f.startsWith(ROOT) || !fs.existsSync(f)) { r.writeHead(404); return r.end(); }
    r.writeHead(200, { "content-type": TYPES[path.extname(f).slice(1)] || "application/octet-stream" }); fs.createReadStream(f).pipe(r);
  }).listen(0);
  const base = `http://localhost:${server.address().port}`;
  const browser = await chromium.launch();
  for (const [lang, [name, line, tools, url]] of Object.entries(TEXT)) {
    const page = await browser.newPage({ viewport: { width: 1200, height: 630 }, timezoneId: "Asia/Riyadh", reducedMotion: "reduce", colorScheme: "light", serviceWorkers: "block" });
    await page.clock.install({ time: new Date("2026-12-23T17:18:00+03:00") });
    await page.route((u) => !u.href.startsWith(base), (r) => r.abort());
    await page.goto(base + url);
    await page.clock.runFor(2000);
    await page.evaluate(([lang, name, line, tools]) => {
      const hero = document.querySelector(".home-hero");
      document.querySelectorAll("body > *").forEach((e) => { if (!e.contains(hero)) e.remove(); });
      hero.querySelector(".container").innerHTML = `<div class="og"><div><h1><img class="logo" src="/assets/img/favicon.svg">${name}</h1><p>${line}</p><small>${tools}</small></div>
        <div class="phone"><img src="/assets/img/app/${lang}/home.webp"></div></div><div class="sky-band"></div>`;
      const s = document.createElement("style");
      s.textContent = `.home-hero{height:630px;padding:0!important}.home-hero .container{max-width:none;padding:0}.og{position:absolute;inset:0;z-index:2;display:flex;align-items:flex-start;justify-content:space-between;padding:64px 84px 0}.og>div:first-child{padding-top:44px}
        .og .logo{width:104px;height:104px;flex:none}:root .home-hero .og h1{font-size:118px!important;line-height:1.3!important;margin:0 0 6px;text-align:start;display:flex;align-items:center;gap:26px}.og p{font-size:39px;font-weight:700;line-height:1.5;margin:0;max-width:640px;color:#fff}.og small{display:block;font-size:25px;margin-top:14px;color:#ffe2a0}
        .og .phone{width:276px;margin-top:-6px;border-radius:40px;padding:9px;flex:none}.og .phone img{border-radius:32px;width:100%;display:block}.sky-band{position:absolute;inset:auto 0 0;height:190px!important}`;
      document.head.append(s);
      window.dispatchEvent(new Event("resize"));
    }, [lang, name, line, tools]);
    await page.evaluate(() => Promise.all([document.fonts.ready, ...[...document.images].map((i) => i.decode().catch(() => 0))]));
    await page.waitForTimeout(400);
    await page.screenshot({ path: path.join(OUT, `og-${lang}.jpg`), type: "jpeg", quality: 88 });
    await page.close();
  }
  await browser.close(); server.close();
})();
