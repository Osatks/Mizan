(function () {
  "use strict";
  const M = window.Mizan;
  const input = document.getElementById("tool-search");
  const cards = [...document.querySelectorAll("#tools .tool-card")];
  const empty = document.querySelector("#tools .no-results");
  const norm = (s) => s.replace(/[أإآ]/g, "ا").replace(/ة/g, "ه").replace(/ى/g, "ي").replace(/[ً-ْ]/g, "").toLowerCase();

  input?.addEventListener("input", () => {
    const q = norm(input.value.trim());
    let shown = 0;
    cards.forEach((c) => {
      const hit = !q || norm(c.textContent).includes(q);
      c.classList.toggle("hidden", !hit);
      if (hit) shown++;
    });
    empty.style.display = shown ? "none" : "block";
  });

  // مواقيت اليوم في رأس الصفحة: مدينة الزائر (المحفوظة، أو أول مدينة في منطقته الزمنية)
  const P = window.PrayTimes, $ = (id) => document.getElementById(id);
  if ($("today") && P) {
    const items = [...document.querySelectorAll("#td-list li")];
    const name = (k) => document.querySelector(`#td-list [data-p="${k}"] span`).textContent;
    let loc, times, day = "", next, target;

    function load(now) {
      const d = new Date(now.getFullYear(), now.getMonth(), now.getDate());
      times = P.timesAt(d, loc);
      day = now.toDateString();
      const h12 = P.prefs(loc).fmt === "12";
      items.forEach((li) => {
        // «5:38 ص» جزآن، ليأخذ «ص» سطراً تحت الوقت في الشاشات الضيقة
        const text = P.fmtTime(times[li.dataset.p], h12), clock = (text.match(/[\d:]+/) || [text])[0], b = li.lastElementChild;
        b.textContent = text === clock ? clock : clock + " ";
        if (text !== clock) b.append(Object.assign(document.createElement("small"), { textContent: text.replace(clock, "").trim() }));
      });
      $("td-city").textContent = loc.name;
      const d1 = new Date(d); d1.setDate(d.getDate() + 1);
      times.tomorrow = P.timesAt(d1, loc).fajr + 24;
    }
    function tick() {
      const now = P.nowAt(loc), h = now.getHours() + now.getMinutes() / 60 + now.getSeconds() / 3600;
      if (now.toDateString() !== day) { load(now); next = null; }
      const seq = ["fajr", "dhuhr", "asr", "maghrib", "isha"];
      const nx = seq.find((k) => times[k] > h);
      target = nx ? times[nx] : times.tomorrow;
      const secs = Math.max(0, Math.round((target - h) * 3600)), two = (n) => String(n).padStart(2, "0");
      $("td-left").textContent = `${two(Math.floor(secs / 3600))}:${two(Math.floor((secs % 3600) / 60))}:${two(secs % 60)}`;
      const key = (nx || "tomorrow");
      if (key === next) return;
      next = key;
      $("td-name").textContent = name(nx || "fajr");
      $("td-at").textContent = t("عند {time}", { time: P.fmtTime(target, P.prefs(loc).fmt === "12") });
      const passed = items.filter((li) => times[li.dataset.p] <= h).pop();
      items.forEach((li) => {
        li.classList.toggle("next", li.dataset.p === nx);
        li.classList.toggle("now", li === passed && li.dataset.p !== "sunrise");
        li.classList.toggle("past", times[li.dataset.p] <= h && li !== passed);
      });
    }
    function start() { loc = P.getLocation(); day = ""; next = null; tick(); }
    start();
    setInterval(() => { if (document.visibilityState === "visible") tick(); }, 1000);
    document.addEventListener("visibilitychange", () => { if (document.visibilityState === "visible") tick(); });

    $("td-gps").addEventListener("click", async () => {
      const b = $("td-gps"), label = b.textContent;
      b.disabled = true; b.textContent = t("جارٍ تحديد الموقع…");
      try {
        P.setLocation(await P.geolocate());
        start(); M.toast(t("تم تحديد موقعك ✓"));
        document.dispatchEvent(new Event("mizan:place"));
      } catch (e) { M.toast(e.message); }
      b.disabled = false; b.textContent = label;
    });
  }

  // أقرب مناسبة قادمة
  const pill = document.getElementById("hero-next-event");
  if (pill) {
    const today = new Date(); today.setHours(0, 0, 0, 0);
    const h = M.toHijri(today);
    const events = [[9, 1, t("رمضان")], [10, 1, t("عيد الفطر")], [12, 9, t("يوم عرفة")], [12, 10, t("عيد الأضحى")], [1, 1, t("رأس السنة الهجرية")]];
    let best = null;
    for (const [m, d, name] of events) {
      for (const y of [h.y, h.y + 1]) {
        const g = M.fromHijri(y, m, d);
        if (g && g >= today) {
          const days = Math.round((g - today) / 86400000);
          if (!best || days < best.days) best = { name, days };
          break;
        }
      }
    }
    if (best) {
      pill.innerHTML = best.days === 0 ? t("اليوم {name}", { name: `<b>${best.name}</b>` }) : t("{name} بعد {n} يوماً", { name: `<b>${best.name}</b>`, n: best.days });
      pill.hidden = false;
    }
  }
})();
