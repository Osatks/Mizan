/* عامل الخدمة لتطبيق ميزان — يُولَّد تلقائياً بواسطة build.py */
const VERSION = "mizan-f9d39751ae";
const PRECACHE = ["/", "/404.html", "/about/", "/age-calculator/", "/app/", "/articles/after-prayer-adhkar/", "/articles/faraid-basics/", "/articles/gold-jewelry-zakat/", "/articles/hijri-months/", "/articles/", "/articles/prayer-times-calculation/", "/articles/zakat-nisab/", "/contact/", "/disclaimer/", "/fidya-kaffarah/", "/hijri-converter/", "/inheritance-calculator/", "/islamic-events/", "/prayer-times/", "/privacy-policy/", "/qibla-direction/", "/tasbih/", "/terms/", "/zakat-al-fitr/", "/zakat-calculator/", "/assets/css/style.7f7cc8b5.css", "/assets/fonts/amiri-400.faf5c9dd.woff2", "/assets/fonts/amiri-700.f0743478.woff2", "/assets/fonts/tajawal-400.0fa9a04d.woff2", "/assets/fonts/tajawal-700.bd127486.woff2", "/assets/img/app/play-qr.svg", "/assets/img/favicon.svg", "/assets/img/icon-180.png", "/assets/img/icon-192.png", "/assets/img/icon-512.png", "/assets/img/icon-maskable-512.png", "/assets/js/age.2ec4b2f3.js", "/assets/js/app.16c559bc.js", "/assets/js/events.d0e10746.js", "/assets/js/fidya.97894251.js", "/assets/js/fitr.eb29487d.js", "/assets/js/hijri.f545f586.js", "/assets/js/home.96116788.js", "/assets/js/inheritance.ffee3e13.js", "/assets/js/main.4177ae58.js", "/assets/js/prayer.019bf6d8.js", "/assets/js/praytimes.9103502e.js", "/assets/js/qibla.1f41a5d0.js", "/assets/js/sky.f992c278.js", "/assets/js/tasbih.7aafeeb5.js", "/assets/js/zakat.53b234ae.js"];

self.addEventListener("install", (e) => {
  e.waitUntil(caches.open(VERSION).then((c) => c.addAll(PRECACHE)).then(() => self.skipWaiting()));
});

self.addEventListener("activate", (e) => {
  e.waitUntil(
    caches.keys()
      .then((keys) => Promise.all(keys.filter((k) => k !== VERSION).map((k) => caches.delete(k))))
      .then(() => self.clients.claim())
  );
});

self.addEventListener("fetch", (e) => {
  const req = e.request;
  if (req.method !== "GET") return;
  const url = new URL(req.url);

  if (url.origin !== location.origin) return; // الإعلانات والتحليلات تمر مباشرة
  if (/^\/(download|adhan|content|lang)\//.test(url.pathname)) return; // ملفات التطبيق كبيرة ولا تُخزَّن هنا

  // الصفحات: الشبكة أولاً (لأحدث محتوى) ثم النسخة المخزنة عند انقطاع الإنترنت
  if (req.mode === "navigate") {
    e.respondWith(
      fetch(req)
        .then((res) => {
          if (res.ok) { const copy = res.clone(); caches.open(VERSION).then((c) => c.put(req, copy)); }
          return res;
        })
        .catch(() =>
          caches.match(req, { ignoreSearch: true })
            .then((hit) => hit || caches.match(url.pathname.endsWith("/") ? url.pathname : url.pathname + "/"))
            .then((hit) => hit || caches.match("/404.html"))
        )
    );
    return;
  }

  // الملفات الثابتة: من التخزين فوراً، وما لا تحمل أسماؤه بصمة المحتوى يُحدَّث في الخلفية
  const fixed = /^\/assets\/(css|js|fonts)\//.test(url.pathname);
  e.respondWith(
    caches.open(VERSION).then((c) =>
      c.match(req, { ignoreSearch: true }).then((hit) => {
        if (hit && fixed) return hit;
        const net = fetch(req).then((res) => { if (res.ok) c.put(req, res.clone()); return res; }).catch(() => hit);
        return hit || net;
      })
    )
  );
});
