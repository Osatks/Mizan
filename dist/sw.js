/* عامل الخدمة لتطبيق ميزان — يُولَّد تلقائياً بواسطة build.py */
const VERSION = "mizan-8e6a22abd6";
const PRECACHE = ["/", "/404.html", "/about/", "/age-calculator/", "/app/", "/articles/after-prayer-adhkar/", "/articles/faraid-basics/", "/articles/gold-jewelry-zakat/", "/articles/hijri-months/", "/articles/", "/articles/prayer-times-calculation/", "/articles/zakat-nisab/", "/contact/", "/disclaimer/", "/fidya-kaffarah/", "/hijri-converter/", "/inheritance-calculator/", "/islamic-events/", "/prayer-times/", "/privacy-policy/", "/qibla-direction/", "/tasbih/", "/terms/", "/zakat-al-fitr/", "/zakat-calculator/", "/assets/css/style.f3a9865f.css", "/assets/fonts/amiri-arabic-400.106756ad.woff2", "/assets/fonts/amiri-arabic-700.e23d275f.woff2", "/assets/fonts/amiri-latin-400.40bf0115.woff2", "/assets/fonts/amiri-latin-700.a73a7c3b.woff2", "/assets/fonts/tajawal-arabic-400.86dcc015.woff2", "/assets/fonts/tajawal-arabic-500.bd45ba01.woff2", "/assets/fonts/tajawal-arabic-700.18fca0c1.woff2", "/assets/fonts/tajawal-arabic-800.2e9470a6.woff2", "/assets/fonts/tajawal-latin-400.a9e8e937.woff2", "/assets/fonts/tajawal-latin-500.abeac1b7.woff2", "/assets/fonts/tajawal-latin-700.aba40d14.woff2", "/assets/fonts/tajawal-latin-800.0bda7570.woff2", "/assets/img/app/play-qr.svg", "/assets/img/favicon.svg", "/assets/img/icon-180.png", "/assets/img/icon-192.png", "/assets/img/icon-512.png", "/assets/img/icon-maskable-512.png", "/assets/js/age.2ec4b2f3.js", "/assets/js/app.16c559bc.js", "/assets/js/events.d0e10746.js", "/assets/js/fidya.97894251.js", "/assets/js/fitr.eb29487d.js", "/assets/js/hijri.f545f586.js", "/assets/js/home.c41ca88e.js", "/assets/js/inheritance.ffee3e13.js", "/assets/js/main.1c2b96e1.js", "/assets/js/prayer.f43dda90.js", "/assets/js/praytimes.9103502e.js", "/assets/js/qibla.f27d9d2d.js", "/assets/js/sky.f992c278.js", "/assets/js/tasbih.7aafeeb5.js", "/assets/js/zakat.53b234ae.js"];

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
