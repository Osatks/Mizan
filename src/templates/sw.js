/* عامل الخدمة لتطبيق ميزان — يُولَّد تلقائياً بواسطة build.py */
const VERSION = "__VERSION__";
const PRECACHE = __PRECACHE__;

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
