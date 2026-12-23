/* «سماء ميزان»: سماء حيّة خلف رأس الصفحة، لونها من وقت الزائر ومواقيت مدينته، كما في رئيسية التطبيق.
   منقولة من التطبيق نفسه: الألوان والمراسي من core/Sky.kt، ورسم الأفق من ui/SkyArt.kt، والقوس والقمر من ui/LivingSky.kt.
   الرسم SVG واحد: طبقة ثابتة (النجوم والأفق) تُبنى لكل عرض، وطبقة تتغير كل دقيقة (اللون وموضع الشمس أو القمر). */
(function () {
  "use strict";
  const M = window.Mizan, P = window.PrayTimes;
  const NS = "http://www.w3.org/2000/svg";

  /* ---------- الألوان: مزج في OKLab ---------- */
  const lin = (c) => (c <= 0.04045 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4);
  const gam = (c) => (c <= 0.0031308 ? 12.92 * c : 1.055 * c ** (1 / 2.4) - 0.055);
  const clamp = (v, a, b) => Math.min(b, Math.max(a, v));
  function lab(hex) {
    const r = lin((hex >> 16 & 255) / 255), g = lin((hex >> 8 & 255) / 255), b = lin((hex & 255) / 255);
    const l = Math.cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b);
    const m = Math.cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b);
    const s = Math.cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b);
    return [0.2104542553 * l + 0.793617785 * m - 0.0040720468 * s,
      1.9779984951 * l - 2.428592205 * m + 0.4505937099 * s,
      0.0259040371 * l + 0.7827717662 * m - 0.808675766 * s];
  }
  const mix = (a, b, t) => a.map((v, i) => v + (b[i] - v) * t);
  function rgb([L, A, B]) {
    const x = (L + 0.3963377774 * A + 0.2158037573 * B) ** 3;
    const y = (L - 0.1055613458 * A - 0.0638541728 * B) ** 3;
    const z = (L - 0.0894841775 * A - 1.291485548 * B) ** 3;
    return [4.0767416621 * x - 3.3077115913 * y + 0.2309699292 * z,
      -1.2684380046 * x + 2.6097574011 * y - 0.3413193965 * z,
      -0.0041960863 * x - 0.7034186147 * y + 1.707614701 * z].map((v) => Math.round(gam(clamp(v, 0, 1)) * 255));
  }
  const css = (c) => "rgb(" + c.join(",") + ")";
  const luminance = (c) => 0.2126 * lin(c[0] / 255) + 0.7152 * lin(c[1] / 255) + 0.0722 * lin(c[2] / 255);
  const onWhite = (c) => 1.05 / (luminance(c) + 0.05);

  const tone = (stars, light, orb, glow, ga, ...colors) => ({ stars, light, orb: lab(orb), glow: lab(glow), ga, colors: colors.map(lab) });
  const NIGHT = tone(1, 0, 0xF3EBD3, 0x8FA6CC, 0.2, 0x070C1F, 0x0D1732, 0x152544, 0x1F3657, 0x2F4A68);
  const FAJR = tone(0.62, 0, 0xF3EBD3, 0xC9B9B4, 0.28, 0x0C1532, 0x172850, 0x2A4369, 0x53698D, 0xA7A4B0);
  const DAWN = tone(0.12, 0.15, 0xFFE3BE, 0xFFC79A, 0.55, 0x1A2954, 0x30457A, 0x66699B, 0xBD8E9F, 0xF1BF9C);
  const SUNRISE = tone(0, 0.6, 0xFFE9C4, 0xFFD9A0, 0.75, 0x28497A, 0x3F6793, 0x8199B3, 0xE3B797, 0xFBDFAE);
  const MORNING = tone(0, 0.9, 0xFFF3D2, 0xFFEBC0, 0.55, 0x20567F, 0x326D8C, 0x6EA0B6, 0xB4CFD0, 0xEFE7D0);
  const DAY = tone(0, 1, 0xFFF8E2, 0xFFF4D4, 0.5, 0x1D5680, 0x2D6E96, 0x639CBB, 0xA3C8D4, 0xDDEAE5);
  const ASR = tone(0, 0.9, 0xFFEFC6, 0xFFE2A6, 0.6, 0x275877, 0x3D6E87, 0x83A3A8, 0xCDC4A6, 0xF2DDAE);
  const GOLDEN = tone(0, 0.7, 0xFFDFA0, 0xFFCB7E, 0.75, 0x304C72, 0x4F6788, 0x9A8F92, 0xDFAF82, 0xF8D092);
  const SUNSET = tone(0.05, 0.35, 0xFFC07A, 0xFFA867, 0.8, 0x282C5C, 0x51447A, 0x9F5B7C, 0xE08663, 0xFABD72);
  const DUSK = tone(0.4, 0.1, 0xF6E6C8, 0xD98F86, 0.4, 0x151D46, 0x282D5F, 0x4F4177, 0x8D5B82, 0xCD8A7C);
  const ISHA = tone(0.85, 0, 0xF3EBD3, 0x8E8FB4, 0.24, 0x0A112B, 0x121F42, 0x1F3256, 0x36466B, 0x5E6080);
  const DEEP = lab(0x0B1220);
  const blend = (a, b, t) => (t <= 0 ? a : t >= 1 ? b : {
    stars: a.stars + (b.stars - a.stars) * t, light: a.light + (b.light - a.light) * t, ga: a.ga + (b.ga - a.ga) * t,
    orb: mix(a.orb, b.orb, t), glow: mix(a.glow, b.glow, t), colors: a.colors.map((c, i) => mix(c, b.colors[i], t)),
  });
  const mod = (a, n) => ((a % n) + n) % n;

  /** السماء عند الساعة now (كسرية) بمواقيت اليوم times: دالة خالصة، نظير skyAt في التطبيق */
  function skyAt(now, times) {
    const noon = isNaN(times.dhuhr) ? 12 : times.dhuhr;
    const wrap = (h) => noon - 12 + mod(h - noon + 12, 24);
    const at = (k) => (isNaN(times[k]) ? NaN : wrap(times[k]));
    const sunrise = at("sunrise"), sunset = at("maghrib"), fajr = at("fajr"), isha = at("isha"), asr = at("asr");
    const hasDay = sunrise < noon && sunset > noon;
    const midnightSun = !hasDay && isNaN(times.fajr);
    let start = noon - 12;
    const anchors = [];
    const add = (h, t) => anchors.push([clamp(h, anchors.length ? anchors[anchors.length - 1][0] : start, start + 24), t]);
    if (hasDay) {
      const length = sunrise + 24 - sunset;
      const depth = clamp((length - 3) / 5, 0, 1), twilight = Math.min(1, length * 0.25);
      const high = clamp((sunset - sunrise - 1) / 5, 0, 1);
      const f = Math.min(fajr < sunrise ? fajr : sunrise - Math.min(1.5, length * 0.35), sunrise - twilight);
      const i = Math.max(isha > sunset ? isha : sunset + Math.min(1.5, length * 0.35), sunset + twilight);
      const first = blend(DAWN, FAJR, depth), last = blend(DUSK, ISHA, depth);
      const span = Math.max(0, f + 24 - i);
      const darkest = blend(blend(last, first, 0.5), blend(DUSK, NIGHT, depth), Math.min(1, span / 3));
      start = i + span / 2 - 24;
      const a = asr > noon && asr < sunset ? asr : noon + (sunset - noon) * 0.6;
      add(start, darkest);
      add(f - Math.min(1.1, (f - start) * 0.5), darkest);
      add(f, first);
      add(f + (sunrise - f) * 0.55, DAWN);
      add(sunrise, SUNRISE);
      add(sunrise + Math.min(1.3, (noon - sunrise) * 0.3), blend(SUNRISE, MORNING, high));
      add(noon, blend(GOLDEN, DAY, high));
      add(a, blend(GOLDEN, ASR, high));
      add(sunset - Math.min(0.8, (sunset - a) * 0.35), GOLDEN);
      add(sunset, SUNSET);
      add(sunset + (i - sunset) * 0.42, DUSK);
      add(i, last);
      add(i + Math.min(1.2, (start + 24 - i) * 0.5), darkest);
      add(start + 24, darkest);
    } else if (midnightSun) {
      add(start, GOLDEN); add(noon - 8, SUNRISE); add(noon - 5, MORNING); add(noon, DAY);
      add(asr > noon ? asr : noon + 5, ASR); add(start + 24, GOLDEN);
    } else {
      const f = fajr < noon ? fajr : noon - 4, i = isha > noon ? isha : noon + 4;
      add(start, NIGHT); add(f - Math.min(1.1, (f - start) * 0.5), NIGHT); add(f, FAJR);
      add(noon - (noon - f) * 0.3, DAWN); add(noon + (i - noon) * 0.3, DUSK); add(i, ISHA);
      add(i + Math.min(1.2, (start + 24 - i) * 0.5), NIGHT); add(start + 24, NIGHT);
    }
    const t = start + mod(now - start, 24);
    let n = anchors.findIndex((a, i) => i > 0 && t <= a[0]);
    if (n < 0) n = anchors.length - 1;
    const [t0, a] = anchors[n - 1], [t1, b] = anchors[n];
    const tn = blend(a, b, t1 - t0 < 1e-9 ? 1 : clamp((t - t0) / (t1 - t0), 0, 1));

    const w = wrap(now);
    const day = hasDay ? w >= sunrise && w <= sunset : midnightSun;
    const night = hasDay ? sunrise + 24 - sunset : 24;
    const place = (h) => (!hasDay ? (midnightSun ? (wrap(h) - noon + 12) / 24 : mod(wrap(h) - noon, 24) / 24)
      : day ? (wrap(h) - sunrise) / (sunset - sunrise) : mod(wrap(h) - sunset, 24) / night);
    const pos = clamp(place(now), 0, 1);
    const keys = !hasDay ? ["fajr", "dhuhr", "asr", "maghrib", "isha"]
      : day ? ["sunrise", "dhuhr", "asr", "maghrib"] : ["maghrib", "isha", "fajr", "sunrise"];
    const ticks = keys.filter((k) => !isNaN(times[k])).map((k) => {
      const p = hasDay && k === (day ? "sunrise" : "maghrib") ? 0 : hasDay && k === (day ? "maghrib" : "sunrise") ? 1 : place(times[k]);
      return { pos: p, passed: p <= pos };
    }).filter((x) => x.pos >= 0 && x.pos <= 1);

    /* نص الصفحة أبيض فوق السماء في كل وقت: يُعمَّق أعلاها بقدر ما يكفي للقراءة (4.5:1)، ويبقى الأفق مضيئاً */
    const share = [1, 1, 1, 0.42, 0.16];
    let k = 0, lb;
    do { lb = tn.colors.map((c, i) => mix(c, DEEP, k * share[i])); k += 0.03; } while (k < 0.9 && onWhite(rgb(lb[2])) < 4.6);
    return {
      colors: lb.map(rgb), stars: tn.stars, day, pos, orb: rgb(tn.orb), glow: rgb(tn.glow), ga: tn.ga,
      far: rgb(mix(lb[4], lb[2], 0.42)), ticks,
    };
  }

  /* ---------- رسم الأفق: قباب ومآذن مبسّطة (ليست مبنى بعينه) ---------- */
  function rng(seed) { let s = seed * 7919 + 13; return () => { s = (s * 1664525 + 1013904223) % 4294967296; return s / 4294967296; }; }
  function pen() {
    const o = [], f = (v) => Math.round(v * 10) / 10;
    return {
      M: (x, y) => o.push("M" + f(x) + " " + f(y)), L: (x, y) => o.push("L" + f(x) + " " + f(y)),
      C: (...a) => o.push("C" + a.map(f).join(" ")), Z: () => o.push("Z"), toString: () => o.join(""),
    };
  }
  const box = (p, x0, x1, b, t) => { p.M(x0, b); p.L(x0, t); p.L(x1, t); p.L(x1, b); p.Z(); };
  function circle(p, x, y, r) {
    const k = r * 0.5523;
    p.M(x - r, y); p.C(x - r, y - k, x - k, y - r, x, y - r); p.C(x + k, y - r, x + r, y - k, x + r, y);
    p.C(x + r, y + k, x + k, y + r, x, y + r); p.C(x - k, y + r, x - r, y + k, x - r, y); p.Z();
  }
  function dome(p, x, b, r, h, top = true) {
    p.M(x - r, b); p.C(x - r * 1.05, b - h * 0.5, x - r * 0.46, b - h * 0.82, x, b - h);
    p.C(x + r * 0.46, b - h * 0.82, x + r * 1.05, b - h * 0.5, x + r, b); p.Z();
    if (!top) return;
    const f = Math.max(3.2, r * 0.34);
    p.M(x - 0.55, b - h + 1.2); p.L(x - 0.3, b - h - f); p.L(x + 0.3, b - h - f); p.L(x + 0.55, b - h + 1.2); p.Z();
    circle(p, x, b - h - f * 0.42, 0.95);
  }
  function minaret(p, x, b, h, w) {
    const q = w / 2, y = b - h * 0.62, y2 = b - h * 0.84;
    p.M(x - q * 1.12, b + 8); p.L(x - q * 0.92, y); p.L(x + q * 0.92, y); p.L(x + q * 1.12, b + 8); p.Z();
    p.M(x - q * 0.9, y + w * 0.55); p.L(x - q * 1.75, y - w * 0.1); p.L(x - q * 1.75, y - w * 0.5);
    p.L(x + q * 1.75, y - w * 0.5); p.L(x + q * 1.75, y - w * 0.1); p.L(x + q * 0.9, y + w * 0.55); p.Z();
    box(p, x - q * 0.66, x + q * 0.66, y, y2); box(p, x - q, x + q, y2 + w * 0.12, y2 - w * 0.16);
    dome(p, x, y2, q * 0.78, h * 0.115, false);
    p.M(x - 0.42, b - h * 0.94); p.L(x - 0.2, b - h - 1); p.L(x + 0.2, b - h - 1); p.L(x + 0.42, b - h * 0.94); p.Z();
  }
  function mosque(p, x, b, k) {
    box(p, x - 44 * k, x + 58 * k, b + 8, b - 12 * k); box(p, x - 22 * k, x + 22 * k, b, b - 17 * k);
    box(p, x - 17.5 * k, x + 17.5 * k, b, b - 21 * k); dome(p, x, b - 20.6 * k, 17.5 * k, 21 * k);
    dome(p, x + 31 * k, b - 11.6 * k, 9.4 * k, 11.5 * k); dome(p, x + 48.5 * k, b - 11.6 * k, 6.4 * k, 8 * k, false);
    dome(p, x - 32 * k, b - 11.6 * k, 7.6 * k, 9.4 * k, false); minaret(p, x - 48 * k, b, 68 * k, 5.4 * k);
  }
  function small(p, x, b, k) {
    box(p, x - 24 * k, x + 20 * k, b + 8, b - 11 * k); box(p, x - 11.5 * k, x + 11.5 * k, b, b - 14 * k);
    dome(p, x, b - 13.6 * k, 11 * k, 13.5 * k); dome(p, x - 17.5 * k, b - 10.6 * k, 5 * k, 6 * k, false);
    minaret(p, x + 26 * k, b, 50 * k, 4.8 * k);
  }
  function town(p, from, to, b, seed, lo, hi) {
    const r = rng(seed);
    for (let x = from - 4; x < to;) {
      const w = 12 + 18 * r(), h = lo + (hi - lo) * r();
      box(p, x, x + w, b + 8, b - h);
      if (r() < 0.22) dome(p, x + w / 2, b - h + 0.4, w * 0.26, w * 0.34, false);
      x += w - 0.3;
    }
  }
  function hills(p, w, b, a, phase) {
    const n = Math.max(6, Math.round(w / 65)), y = (i) => b - a * (0.5 + 0.5 * Math.sin(phase + i * 1.9));
    p.M(-2, b + 40); p.L(-2, y(0)); p.L(0, y(0));
    for (let i = 0; i < n; i++) { const x0 = (w * i) / n, x1 = (w * (i + 1)) / n, m = (x0 + x1) / 2; p.C(m, y(i), m, y(i + 1), x1, y(i + 1)); }
    p.L(w + 2, b + 40); p.Z();
  }
  const GROUND = 16;
  function near(w) {
    const p = pen(), wide = w > 620, u = wide ? Math.min(1.35, 1 + (w - 620) / 1900) : 1;
    hills(p, w, 4, 5, 2.6);
    town(p, 0, wide ? w * 0.05 : w * 0.1, 4, 3, 3, 6);
    if (!wide) { mosque(p, w * 0.205, 2, 0.74); small(p, w * 0.915, 3, 0.62); }
    else { mosque(p, w * 0.13, 2, 0.86 * u); small(p, w * 0.3, 3, 0.6 * u); small(p, w * 0.74, 3, 0.56 * u); mosque(p, w * 0.9, 3, 0.7 * u); }
    return p.toString();
  }
  function far(w) {
    const p = pen();
    hills(p, w, 0, 7, 1); town(p, 0, w, 0, 5, 5, 13);
    for (let x = 0; x < w; x += 390) { small(p, x + 183, -3, 0.62); mosque(p, x + 289, -4, 0.5); }
    return p.toString();
  }
  function star8(r) {
    let d = "";
    for (let sq = 0; sq < 2; sq++) {
      for (let i = 0; i < 4; i++) {
        const a = ((sq * 45 + i * 90 - 90) * Math.PI) / 180;
        d += (i ? "L" : "M") + (r * Math.cos(a)).toFixed(2) + " " + (r * Math.sin(a)).toFixed(2);
      }
      d += "Z";
    }
    return d;
  }

  /* ---------- وجه القمر في ليلة الشهر الهجري ---------- */
  function moonPath(night, south, r) {
    const age = clamp(night, 1, 30) / 29.53, lit = (age < 0.5) !== south ? 1 : -1;
    const w = r * Math.min(0.84, Math.cos(2 * Math.PI * age)) * lit, k = 0.5523;
    return `M0 ${-r}A${r} ${r} 0 0 ${lit > 0 ? 1 : 0} 0 ${r}C${w * k} ${r} ${w} ${r * k} ${w} 0C${w} ${-r * k} ${w * k} ${-r} 0 ${-r}Z`;
  }

  /* ---------- التركيب في الصفحة ---------- */
  let uid = 0;
  function mount(host) {
    const id = "sky" + ++uid, rtl = document.documentElement.dir === "rtl";
    const calm = matchMedia("(prefers-reduced-motion: reduce)").matches;
    const svg = document.createElementNS(NS, "svg");
    svg.setAttribute("class", "sky-art"); svg.setAttribute("aria-hidden", "true"); svg.setAttribute("focusable", "false");
    host.prepend(svg);
    let W = 0, H = 0, B = 0, sky = null, moon = "", shown = null, raf = 0, pick = null;
    const $ = (q) => svg.querySelector(q);
    const horizon = () => H - GROUND;
    const on = (t) => [26 + (W - 52) * t, horizon() - (B - GROUND - 14) * Math.sin(Math.PI * t)];

    function build() {
      W = Math.round(host.clientWidth); H = Math.round(host.clientHeight);
      const band = host.querySelector(".sky-band");
      B = band ? band.offsetHeight : 120;
      svg.setAttribute("viewBox", `0 0 ${W} ${H}`);
      let arc = "";
      for (let i = 0; i <= 72; i++) { const [x, y] = on(i / 72); arc += (i ? "L" : "M") + x.toFixed(1) + " " + y.toFixed(1); }
      const r = rng(7), g = ["", "", ""], n = clamp(Math.round(W / 5), 80, 240);
      for (let i = 0; i < n; i++) {
        const x = r() * W, u = r(), y = u * (0.55 + 0.45 * u) * 0.92 + 0.01, q = r();
        g[i % 3] += `<circle cx="${x.toFixed(1)}" cy="${(y * H).toFixed(1)}" r="${(0.45 + 0.95 * q ** 4).toFixed(2)}" opacity="${((0.45 + 0.55 * r()) * (1 - 0.75 * y)).toFixed(2)}"/>`;
      }
      // مواضع الألوان: الأفق المضيء في شريط أسفل السماء، وما فوقه للنص
      const s3 = 1 - (B * 0.42) / H, s2 = 1 - (B * 1.02) / H, stops = [0, s2 * 0.55, s2, s3, 1];
      const flip = rtl ? ` transform="translate(${W} 0) scale(-1 1)"` : "";
      svg.innerHTML =
        `<defs><linearGradient id="${id}g" x1="0" y1="0" x2="0" y2="1">${stops.map((s) => `<stop offset="${s.toFixed(3)}"/>`).join("")}</linearGradient>` +
        `<radialGradient id="${id}w"><stop offset="0"/><stop offset=".35"/><stop offset="1"/></radialGradient>` +
        `<clipPath id="${id}c"><rect x="0" y="0" height="${H}" width="0"/></clipPath></defs>` +
        `<rect width="${W}" height="${H}" fill="url(#${id}g)"/>` +
        `<path d="${star8(Math.min(230, W * 0.4))}" transform="translate(${rtl ? W : 0} 4)" fill="none" stroke="#fff" stroke-opacity=".055" stroke-width="1.3"/>` +
        `<g class="sky-stars" fill="#fffaed">${g.map((x) => `<g>${x}</g>`).join("")}</g>` +
        `<circle class="sky-glow" fill="url(#${id}w)"/>` +
        `<g${flip}><path d="${arc}" fill="none" stroke="#fff" stroke-opacity=".32" stroke-width="1.1"/>` +
        `<path d="${arc}" clip-path="url(#${id}c)" fill="none" stroke="#fff" stroke-opacity=".8" stroke-width="1.5"/><g class="sky-ticks"></g></g>` +
        `<g class="sky-orb"></g>` +
        `<g${flip}><g transform="translate(0 ${horizon()})"><path class="sky-far" d="${far(W)}" opacity=".55"/><path class="sky-near" d="${near(W)}"/></g></g>`;
    }

    function place(t) {
      const p = on(t), x = rtl ? W - p[0] : p[0], low = 1 - Math.sin(Math.PI * clamp(t, 0, 1));
      const glow = $(".sky-glow");
      glow.setAttribute("cx", x.toFixed(1)); glow.setAttribute("cy", p[1].toFixed(1)); glow.setAttribute("r", (80 + 170 * low).toFixed(0));
      $(".sky-orb").setAttribute("transform", `translate(${x.toFixed(1)} ${p[1].toFixed(1)})`);
      $(`#${id}c rect`).setAttribute("width", p[0].toFixed(1));
    }

    function paint() {
      const loc = P.getLocation(), now = P.nowAt(loc), day = new Date(now.getFullYear(), now.getMonth(), now.getDate());
      const times = P.timesAt(day, loc), h = pick == null ? now.getHours() + now.getMinutes() / 60 + now.getSeconds() / 3600 : pick;
      const s = skyAt(h, times);
      svg.querySelectorAll(`#${id}g stop`).forEach((e, i) => e.setAttribute("stop-color", css(s.colors[i])));
      [s.ga, s.ga * 0.38, 0].forEach((a, i) => { const e = svg.querySelectorAll(`#${id}w stop`)[i]; e.setAttribute("stop-color", css(s.glow)); e.setAttribute("stop-opacity", a.toFixed(3)); });
      $(".sky-stars").style.opacity = s.stars.toFixed(2);
      $(".sky-stars").style.display = s.stars > 0.01 ? "" : "none";
      $(".sky-far").setAttribute("fill", css(s.far));
      $(".sky-ticks").innerHTML = s.ticks.map((t) => { const [x, y] = on(t.pos); return `<path d="${star8(3.8)}" transform="translate(${x.toFixed(1)} ${y.toFixed(1)})" fill="${t.passed ? "#fff" : "#f2d58a"}"/>`; }).join("");
      const orb = css(s.orb);
      if (s.day) $(".sky-orb").innerHTML = `<circle r="18" fill="${orb}" opacity=".28"/><circle r="10" fill="${orb}"/>`;
      else {
        const eve = h >= times.maghrib ? new Date(day.getFullYear(), day.getMonth(), day.getDate() + 1) : day;
        moon = moonPath(M.toHijri(eve).d, loc.lat < 0, 10);
        $(".sky-orb").innerHTML = `<circle r="10" fill="${css(s.colors[2])}"/><circle r="10" fill="${orb}" opacity=".18"/><path d="${moon}" transform="rotate(-18)" fill="${orb}"/>`;
      }
      sky = s;
      cancelAnimationFrame(raf);
      // عند الفتح تصعد الشمس (أو القمر) إلى موضعها
      if (shown == null && pick == null && !calm && document.visibilityState === "visible") {
        const from = Math.max(0, s.pos - 0.16), t0 = performance.now();
        const step = (t) => { const x = clamp((t - t0) / 1400, 0, 1); shown = from + (s.pos - from) * (1 - (1 - x) ** 3); place(shown); if (x < 1) raf = requestAnimationFrame(step); };
        raf = requestAnimationFrame(step); place(from);
      } else { shown = s.pos; place(s.pos); }
      host.classList.add("sky-on");
      return { times, h };
    }

    build();
    if (host.dataset.sky === "demo") slider(); else paint();

    /* صفحة التطبيق: شريط يحرّك الوقت في يوم المدينة، فتُرى السماء من الفجر إلى الليل */
    function slider() {
      const input = host.parentElement.querySelector("input"), out = host.parentElement.querySelector("output");
      const NAMES = { fajr: t("الفجر"), sunrise: t("الشروق"), dhuhr: t("الظهر"), asr: t("العصر"), maghrib: t("المغرب"), isha: t("العشاء") };
      const show = () => {
        pick = input.value / 60;
        const { times, h } = paint(), h12 = P.prefs(P.getLocation()).fmt === "12";
        const k = Object.keys(NAMES).filter((x) => times[x] <= h).pop() || "isha";
        out.textContent = NAMES[k] + " · " + P.fmtTime(h, h12);
        input.setAttribute("aria-valuetext", out.textContent);
      };
      // يبدأ قبيل الغروب: أجمل ساعات السماء
      const loc = P.getLocation(), d = P.nowAt(loc);
      input.value = Math.round(P.timesAt(new Date(d.getFullYear(), d.getMonth(), d.getDate()), loc).maghrib * 60) - 22;
      input.addEventListener("input", show); show();
    }

    let timer = 0;
    new ResizeObserver(() => {
      if (Math.abs(host.clientWidth - W) < 2 && Math.abs(host.clientHeight - H) < 2) return;
      clearTimeout(timer); timer = setTimeout(() => { build(); shown = sky ? sky.pos : 0; paint(); }, 80);
    }).observe(host);
    setInterval(() => { if (document.visibilityState === "visible") paint(); }, 60000);
    document.addEventListener("visibilitychange", () => { if (document.visibilityState === "visible") paint(); });
    document.addEventListener("mizan:place", paint);
  }

  window.MizanSky = { skyAt, moonPath, onWhite, rgbOf: (s) => s.colors };
  document.querySelectorAll("[data-sky]").forEach(mount);
})();
