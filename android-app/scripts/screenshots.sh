#!/usr/bin/env bash
# يلتقط صوراً لشاشات التطبيق على المحاكي (يُشغَّل من GitHub Actions)
set -u
PKG=com.mizan.almuslim
# وصف زر إعداد العرض في صفحة السورة بالعربية (s.displayTitle)
DISPLAY_DESC="العرض"
# اسم الملف يحمل رقم الإصدار (mizan-2.1.N-debug.apk)
APK=$(ls android-app/app/build/outputs/apk/debug/*.apk 2>/dev/null | head -1)
OUT=screenshots
mkdir -p "$OUT"

[ -z "$APK" ] || adb install -r "$APK"
adb logcat -c || true
adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS || true
adb shell settings put system screen_off_timeout 600000 || true
adb shell input keyevent KEYCODE_WAKEUP || true
# تنبيه «ملء الشاشة» الذي يظهر أول مرة يغطي لقطة وضع التركيز
adb shell settings put secure immersive_mode_confirmations confirmed || true

# shot <route> <name> [lang] [accent] [tone]: اللغة الافتراضية للقطات هي العربية، واللون الزمردي، ولون صفحة المصحف حسب المظهر.
# النشاط باسمه الكامل: معرّف التطبيق com.mizan.almuslim و MainActivity في الحزمة com.osatks.mizan
shot() {
  # المسار بين علامتي اقتباس: صدفة الجهاز تقطع النص عند "&"
  adb shell am start -W -S -n $PKG/com.osatks.mizan.MainActivity --es route "'$1'" --es lang "${3:-ar}" --es accent "${4:-emerald}" ${5:+--es tone "$5"} --ez demo true > /dev/null
  sleep "${WAIT:-8}"
  adb exec-out screencap -p > "$OUT/$2.png"
  # نصوص الشاشة من شجرة الوصول: تبيّن أي شاشة ظهرت فعلاً
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1 && adb exec-out cat /sdcard/ui.xml > "$OUT/$2.xml" || true
  echo "captured $2 ($(adb shell dumpsys window | grep -m1 mCurrentFocus | tr -d '\r'))"
}

# يضغط وسط أول عنصر يحمل هذا الوصف (content-desc) من شجرة الوصول
tap_desc() {
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
  b=$(adb exec-out cat /sdcard/ui.xml | grep -o "content-desc=\"$1\"[^>]*bounds=\"[^\"]*\"" | head -1 | grep -o 'bounds="[^"]*"' | grep -o '[0-9]\+')
  set -- $b
  [ $# -eq 4 ] && adb shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
}

# يضغط وسط أول عنصر يحمل هذا النص (من شجرة الوصول)
tap_text() {
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
  b=$(adb exec-out cat /sdcard/ui.xml | grep -o "text=\"$1\"[^>]*bounds=\"[^\"]*\"" | head -1 | grep -o 'bounds="[^"]*"' | grep -o '[0-9]\+')
  set -- $b
  [ $# -eq 4 ] && adb shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
}

# ---------- ONLY=perf: قياس السرعة ----------
# سرعة الفتح من إغلاق تام (TotalTime من am start -W)، وتقطّع الإطارات (dumpsys gfxinfo) في تمرير الرئيسية وعشر صفحات من
# المصحف، والذاكرة. لا يعتمد إلا على ما في النسخ السابقة أيضاً (الوسيطان route و demo)، فيُقارن به القديم بالجديد:
#   ONLY=perf bash android-app/scripts/screenshots.sh                         النسخة المثبتة
#   ONLY=perf PERF_APKS="old.apk new.apk" bash android-app/scripts/screenshots.sh   كل نسخة بعد تثبيتها من جديد
# نسخة release هي المقياس (نسخة debug بلا R8 ولا ترجمة مسبقة)؛ وغير الموقَّعة منها تُوقَّع هنا بمفتاح تجريبي.
PERF_RUNS="${PERF_RUNS:-12}"
stats() { sort -n | awk '{ v[NR]=$1 } END { if (!NR) { print "no data"; exit } m = NR % 2 ? v[(NR+1)/2] : (v[NR/2]+v[NR/2+1])/2; printf "median %s  min %s  max %s  (n=%d)", m, v[1], v[NR], NR }'; }
perf_start() { adb shell am start -W -S -n $PKG/com.osatks.mizan.MainActivity --es route "'$1'" --es lang ar --ez demo true | tr -d '\r'; }
perf_frames() {
  adb shell dumpsys gfxinfo $PKG | tr -d '\r' | grep -E '^(Total frames rendered|Janky frames|50th percentile|90th percentile|95th percentile|99th percentile|Number Missed Vsync|Number Slow UI thread|Number Slow issue draw commands|Number Frame deadline missed)' | sed 's/^/    /'
  # عمل خيط الواجهة لكل إطار: لا يتأثر برسم المحاكي (GPU برمجي يُبطئ كل الإطارات، فأرقام التقطّع فوقه لا تُقارن بجهاز)
  adb shell dumpsys gfxinfo $PKG framestats | tr -d '\r' | python3 -c '
import sys
names=("HandleInputStart","AnimationStart","PerformTraversalsStart","DrawStart","SyncQueued"); h=None; v=[]
for l in sys.stdin:
    c=l.strip().rstrip(",").split(",")
    if "HandleInputStart" in c and "SyncQueued" in c: h=[c.index(n) for n in names]+[c.index("Flags")]; continue
    if h and len(c)>max(h) and c[0].isdigit() and c[h[5]]=="0":
        t=[int(c[i])/1e6 for i in h[:5]]; v.append((t[4]-t[0],t[1]-t[0],t[2]-t[1],t[3]-t[2],t[4]-t[3]))
v.sort()
if not v: print("    UI thread work per frame: no data"); sys.exit()
w=[x[0] for x in v]
print("    UI thread work per frame (ms): median %.1f  90%% %.1f  max %.1f  (n=%d)"%(w[len(w)//2],w[int(len(w)*.9)],w[-1],len(w)))
print("    slowest (total = input + animation + layout and window + draw):")
for x in v[-12:][::-1]: print("      %6.1f = %5.1f + %5.1f + %5.1f + %5.1f"%x)'
}
# نسخة بلا توقيع لا تُثبَّت: تُوقَّع بمفتاح تجريبي (الأداتان من Android SDK و JDK)
perf_install() {
  apk="$1"
  signer=$(command -v apksigner || ls "${ANDROID_HOME:-/opt/sdk}"/build-tools/*/apksigner 2>/dev/null | sort -V | tail -1)
  if [ -n "$signer" ] && ! "$signer" verify "$apk" > /dev/null 2>&1; then
    ks="$OUT/perf.keystore"
    [ -f "$ks" ] || keytool -genkeypair -keystore "$ks" -storepass android -keypass android -alias perf -keyalg RSA -keysize 2048 -validity 1000 -dname CN=perf > /dev/null 2>&1
    "$signer" sign --ks "$ks" --ks-pass pass:android --out "$OUT/perf-signed.apk" "$apk" && apk="$OUT/perf-signed.apk"
  fi
  adb uninstall $PKG > /dev/null 2>&1 || true
  # بلا تثبيت تدريجي: الحزمة المثبتة تدريجياً لا تُترجم (status=run-from-apk) فتبدو أبطأ وليست كذلك
  adb install --no-incremental "$apk"
  adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS > /dev/null 2>&1 || true
}
perf() {
  size=$(adb shell wm size | tr -d '\r' | grep -o '[0-9]*x[0-9]*' | tail -1); W=${size%x*}; H=${size#*x}
  echo "== $1 ($(adb shell dumpsys package $PKG | tr -d '\r' | grep -m1 -o 'versionName=[^ ]*'))"
  # كما يفعل متجر Play عند التثبيت: القواعد المضمّنة في الحزمة (assets/dexopt) تُثبَّت ثم تُترجم بها
  perf_start home > /dev/null; sleep 8
  adb shell am broadcast -a androidx.profileinstaller.action.INSTALL_PROFILE -n $PKG/androidx.profileinstaller.ProfileInstallReceiver > /dev/null 2>&1
  sleep 2; adb shell am force-stop $PKG
  echo "  compile: $(adb shell cmd package compile -f -m speed-profile $PKG | tr -d '\r' | tail -1), $(adb shell dumpsys package dexopt | tr -d '\r' | grep -A3 "\[$PKG\]" | grep -m1 -o 'status=[^]]*')"
  adb shell dumpsys package dexopt | tr -d '\r' | grep -A3 "\[$PKG\]" | grep -q 'status=speed-profile' || echo "  !! غير مترجمة: لا تُقارن بغيرها"
  # أول فتح بعد الترجمة لا يُحسب
  perf_start home > /dev/null; sleep 5
  : > "$OUT/perf-times.txt"
  for i in $(seq "$PERF_RUNS"); do
    adb shell am force-stop $PKG; sleep 2
    r=$(perf_start home)
    echo "$r" | grep -q 'LaunchState: \(WARM\|HOT\)' && continue
    echo "$r" | sed -n 's/^TotalTime: *//p' >> "$OUT/perf-times.txt"
    sleep 3
  done
  echo "  cold start TotalTime (ms): $(stats < "$OUT/perf-times.txt")   [$(tr '\n' ' ' < "$OUT/perf-times.txt")]"

  # المظهر الداكن: أيقونات شريط الحالة فاتحة دائماً، فلا يتبدل لونها مع التمرير (الفرق بين القياسين كلفة تبديلها)
  for night in no yes; do
    adb shell cmd uimode night $night > /dev/null 2>&1 || true
    adb shell am force-stop $PKG; perf_start home > /dev/null; sleep 6
    adb shell dumpsys gfxinfo $PKG reset > /dev/null
    for i in 1 2 3 4 5; do
      adb shell input swipe $((W / 2)) $((H * 3 / 4)) $((W / 2)) $((H / 4)) 250; sleep 1
      adb shell input swipe $((W / 2)) $((H / 4)) $((W / 2)) $((H * 3 / 4)) 250; sleep 1
    done
    echo "  Home scroll (10 swipes, dark: $night):"; perf_frames
  done
  adb shell cmd uimode night no > /dev/null 2>&1 || true
  [ -n "${PERF_HOME:-}" ] && return 0

  # الصفحات تُقلَّب من اليسار إلى اليمين. مرة أولى تُنزَّل فيها خطوط الصفحات فلا تدخل الشبكة في القياس، ثم من بداية جديدة
  for pass in warm measured; do
    perf_start "surah/2" > /dev/null; sleep $([ $pass = warm ] && echo 16 || echo 6)
    adb shell dumpsys gfxinfo $PKG reset > /dev/null
    for i in 1 2 3 4 5 6 7 8 9 10; do
      adb shell input swipe $((W / 5)) $((H / 2)) $((W * 4 / 5)) $((H / 2)) 180; sleep $([ $pass = warm ] && echo 3 || echo 1)
    done
  done
  echo "  Mushaf (10 pages):"; perf_frames
  echo "  memory: $(adb shell dumpsys meminfo $PKG | tr -d '\r' | grep -m1 -E 'TOTAL PSS|TOTAL ' | tr -s ' ')"
}
# نص حقل الكتابة الظاهر
field() { adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1; adb exec-out cat /sdcard/ui.xml | grep -o 'text="[^"]*"[^>]*class="android.widget.EditText"' | head -1 | cut -d'"' -f2; }
# لمس أزرار لوحة المفاتيح نفسها كما يكتب المستخدم (Gboard على شاشة 1080×2400): «adb input text» يصل كلوحة مفاتيح
# خارجية فيعيد Compose تشغيل لوحة المفاتيح بعد كل حرف، وليس ذلك ما يحدث للمستخدم
keys() { python3 - "$1" <<'PY'
import sys
xy={' ':(590,2180)}
for row,x0,y in (("qwertyuiop",66,1730),("asdfghjkl",112,1885),("zxcvbnm",227,2035)):
    for i,c in enumerate(row): xy[c]=(x0+round(i*107.3),y)
print(";".join("input tap %d %d"%xy[c] for c in sys.argv[1]))
PY
}
restarts() { grep -c 'LatinIme.onActivate()' "$1" || true; }
# ONLY=typing: كتابة متصلة بلا توقف في محرر التدبّر، وفي البحث للمقارنة: لا يضيع حرف
if [ "${ONLY:-}" = "typing" ]; then
  LINE="one two three four five six seven eight nine ten eleven twelve"
  report() { echo "$1 | $(field) | keyboard restarts: $(restarts "$OUT/typing-log.txt"), stale: $(grep -c 'event because it is stale' "$OUT/typing-log.txt" || true)" | tee -a "$OUT/typing.txt"; }
  echo "typed | $LINE" | tee "$OUT/typing.txt"
  for n in 1 2 3; do
    WAIT=14 shot "surah/67?ayah=$n&from=note" typing-note-$n; adb logcat -c
    t=$(date +%s%N); adb shell "$(keys "$LINE")"; ms=$((($(date +%s%N) - t) / 1000000)); sleep 4
    adb logcat -d > "$OUT/typing-log.txt"; adb exec-out screencap -p > "$OUT/typing-note-$n-after.png"; report "note $n touch ($((ms / ${#LINE})) ms/key)"
  done
  WAIT=14 shot search typing-search; adb logcat -c; adb shell "$(keys "$LINE")"; sleep 4; adb logcat -d > "$OUT/typing-log.txt"; report "search touch"
  # لوحة مفاتيح خارجية: دفعة واحدة أسرع من أي كاتب، للمعرفة لا للحكم
  WAIT=14 shot "surah/67?ayah=5&from=note" typing-note-5; adb logcat -c; adb shell input text "$(echo "$LINE" | sed 's/ /%s/g')"; sleep 6; adb logcat -d > "$OUT/typing-log.txt"; report "note hardware burst"
  shot reflections typing-all
  exit 0
fi
# ONLY=trace: ما يشغل خيط الواجهة في فتح الرئيسية وتمريرها (عيّنات ART من نسخة debug، تُفتح في Android Studio أو perfetto)
if [ "${ONLY:-}" = "trace" ]; then
  size=$(adb shell wm size | tr -d '\r' | grep -o '[0-9]*x[0-9]*' | tail -1); W=${size%x*}; H=${size#*x}
  perf_start home > /dev/null; sleep 12
  adb shell cmd package compile -f -m speed $PKG | tail -1
  perf_start home > /dev/null; sleep 12
  adb shell am profile start --sampling 1000 $PKG /data/local/tmp/scroll.trace; sleep 1
  for i in 1 2 3; do
    adb shell input swipe $((W / 2)) $((H * 3 / 4)) $((W / 2)) $((H / 4)) 250; sleep 1
    adb shell input swipe $((W / 2)) $((H / 4)) $((W / 2)) $((H * 3 / 4)) 250; sleep 1
  done
  adb shell am profile stop $PKG; sleep 4
  adb pull /data/local/tmp/scroll.trace "$OUT/scroll-trace.txt"
  exit 0
fi
# ONLY=perf-home: الفتح (بمرات أقل) وتمرير الرئيسية فقط
if [ "${ONLY:-}" = "perf-home" ]; then ONLY=perf; PERF_HOME=1; PERF_RUNS=5; fi
if [ "${ONLY:-}" = "perf" ]; then
  adb shell cmd uimode night no > /dev/null 2>&1 || true
  if [ -n "${PERF_APKS:-}" ]; then
    # مرتين بالتناوب: فروق المحاكي مع الوقت لا تُحسب لإحدى النسختين
    for a in $PERF_APKS $PERF_APKS; do perf_install "$a"; perf "$a"; done
  else perf "installed"; fi | tee "$OUT/perf.txt"
  rm -f "$OUT/perf-times.txt" "$OUT/perf-signed.apk" "$OUT/perf.keystore"
  exit 0
fi

# ONLY=new: لقطات ميزات 2.5.0 وحدها (Actions ← Android Screenshots ← only=new)
swipe_up() { adb shell input swipe 540 1900 540 700 500; sleep 2; }
cap() { adb exec-out screencap -p > "$OUT/$1.png"; echo "captured $1"; }
# ONLY=pages: اختيار رقم الصفحة (تبويب «الصفحات» ولوحة «انتقل إلى صفحة» في المصحف)
# ONLY=v254: سجل الصلاة، وسماء الرئيسية في أوقات اليوم، و«يومك»، وتدبّراتي
if [ "${ONLY:-}" = "v254" ]; then
  # موقع الإصدار التجريبي ثابت (المدينة المنورة)؛ ساعة الجهاز تُغيَّر لتُرى السماء في أوقات اليوم
  adb root > /dev/null 2>&1; sleep 3; adb wait-for-device
  adb shell settings put global auto_time 0; adb shell settings put global auto_time_zone 0
  adb shell setprop persist.sys.timezone Asia/Riyadh
  at() { adb shell "date $1" > /dev/null 2>&1; adb shell am broadcast -a android.intent.action.TIME_SET > /dev/null 2>&1; sleep 1; }
  adb shell cmd uimode night no || true
  at 122014302026.00
  shot prayerlog log-01-empty
  tap_text "الفجر"; sleep 2; tap_text "الظهر"; sleep 2; cap log-02-two
  swipe_up; cap log-03-progress; swipe_up; swipe_up; cap log-04-qada
  shot prayer log-05-prayer
  i=0
  for t in 0330 0545 0650 1000 1210 1530 1725 1745 1830 2200; do
    i=$((i+1)); at "1220${t}2026.00"; shot home "sky-$(printf %02d $i)-$t"
  done
  at 122017252026.00
  shot home sky-20-en en
  shot home sky-21-pink ar pink
  shot home sky-22-scrolled; swipe_up; cap sky-22-scrolled
  adb shell cmd uimode night yes || true; sleep 2
  shot home sky-30-dark-sunset
  at 122010002026.00; shot home sky-31-dark-day
  shot prayerlog log-10-dark
  shot prayerlog log-11-en en
  adb shell cmd uimode night no || true; sleep 2
  shot reflections notes-01-empty
  WAIT=12 shot "surah/67?ayah=2&from=note" notes-02-editor
  # الكتابة: adb لا يكتب العربية، فيكفي نص لاتيني لحفظ التدبّر ورؤية علامته
  adb shell input tap 540 1150; sleep 2
  # كلمة كلمة مع وقفات تتجاوز مهلة الحفظ التلقائي: لا يضيع حرف حين يُحفظ في أثناء الكتابة
  for w in Life and death are a test of deeds; do adb shell input text "$w%s"; sleep 0.8; done; sleep 3; cap notes-03-typed
  { echo "note, word by word: $(field)"
    # ودفعة واحدة، وفي حقل بحث التطبيق للمقارنة: إن ضاع فيهما معاً فمن لوحة مفاتيح المحاكي
    adb shell input text "one%stwo%sthree%sfour%sfive%ssix%sseven%seight%snine%sten"; sleep 4; echo "note, in one burst: $(field)"; } > "$OUT/typing.txt"
  adb shell input keyevent KEYCODE_BACK; sleep 1; adb shell input keyevent KEYCODE_BACK; sleep 3; cap notes-04-mark
  shot reflections notes-05-all
  WAIT=14 shot "surah/67" notes-06-mushaf
  WAIT=12 shot "surah/67?ayah=2&from=tafsir" notes-07-tafsir-night ar emerald night
  shot quran notes-08-quran; tap_text "المحفوظة"; sleep 4; cap notes-08-saved
  shot search typing-search; adb shell input tap 540 420; sleep 2
  adb shell input text "one%stwo%sthree%sfour%sfive%ssix%sseven%seight%snine%sten"; sleep 4; cap typing-search-2; echo "search, in one burst: $(field)" >> "$OUT/typing.txt"
  shot guide guide-01
  adb logcat -d -b crash > "$OUT/logcat-crash.txt" || true
  exit 0
fi

# ONLY=web: لقطات صفحة التطبيق في الموقع (بالعربية والإنجليزية): بيانات تجريبية ليوم وشهر حقيقيين، وشريط حالة نظيف
if [ "${ONLY:-}" = "web" ]; then
  adb root > /dev/null 2>&1; sleep 3; adb wait-for-device
  adb shell settings put global auto_time 0; adb shell settings put global auto_time_zone 0
  adb shell setprop persist.sys.timezone Asia/Riyadh
  adb shell cmd uimode night no || true
  adb shell cmd overlay enable com.android.internal.systemui.navbar.gestural || true
  bar() { adb shell am broadcast -a com.android.systemui.demo -e command "$@" > /dev/null 2>&1; }
  at() {
    adb shell "date 1223${1}2026.00" > /dev/null 2>&1; adb shell am broadcast -a android.intent.action.TIME_SET > /dev/null 2>&1
    bar clock -e hhmm "$1"; sleep 1
  }
  adb shell settings put global sysui_demo_allowed 1; bar enter
  bar notifications -e visible false; bar battery -e level 100 -e plugged false; bar network -e wifi show -e level 4 -e fully true; bar network -e mobile hide
  D=/data/data/$PKG/shared_prefs/mizan.xml
  # يملأ الإعدادات والتطبيق متوقف: سجل صلاة الشهر، وورد اليوم، وتدبّرات بلغة اللقطات
  seed() {
    adb shell am start -W -n $PKG/com.osatks.mizan.MainActivity --es lang "$1" --ez demo true > /dev/null; sleep 8
    adb shell am force-stop $PKG; sleep 2
    adb exec-out cat "$D" > mizan.xml
    python3 android-app/scripts/web_seed.py mizan.xml "$1" || return 1
    O=$(adb shell stat -c %U:%G "$D" | tr -d '\r'); adb push mizan.xml "$D" > /dev/null; adb shell chown "$O" "$D"; adb shell chmod 660 "$D"
  }
  at 1652
  for L in ar en; do
    seed $L
    shot home "web-$L-home" $L; swipe_up; cap "web-$L-day"
    shot prayerlog "web-$L-log" $L; swipe_up; adb shell input swipe 540 1700 540 900 600; sleep 2; cap "web-$L-month"
    shot prayer "web-$L-prayer" $L
    shot reflections "web-$L-notes" $L
    WAIT=14 shot "surah/67?ayah=2&from=note" "web-$L-note" $L
    WAIT=14 shot "surah/18" "web-$L-mushaf" $L
    WAIT=12 shot "surah/67?ayah=2&from=tafsir" "web-$L-tafsir" $L
    shot quran "web-$L-quran" $L
    shot adhkar "web-$L-adhkar" $L
    shot fasting "web-$L-fasting" $L
    shot kids "web-$L-kids" $L
    shot tasbih "web-$L-tasbih" $L
    shot inheritance "web-$L-inheritance" $L
    shot tools "web-$L-tools" $L
    at 2140; shot home "web-$L-night" $L
    adb shell cmd uimode night yes || true; sleep 2; shot home "web-$L-dark" $L; adb shell cmd uimode night no || true; sleep 2
    at 1652
  done
  shot home web-ar-pink ar pink
  adb logcat -d -b crash > "$OUT/logcat-crash.txt" || true
  exit 0
fi

# ONLY=guide: دليل التطبيق الجديد في الإعدادات
if [ "${ONLY:-}" = "guide" ]; then
  adb shell cmd uimode night no || true
  shot guide guide-01
  swipe_up; cap guide-02
  swipe_up; cap guide-03
  swipe_up; cap guide-04
  shot guide guide-05-try
  tap_text "جرّبها"; sleep 5; cap guide-06-opened
  adb shell input keyevent KEYCODE_BACK; sleep 3; cap guide-07-back-tried
  adb shell cmd uimode night yes || true; sleep 2
  shot guide guide-08-dark
  shot guide guide-09-en en
  adb logcat -d -b crash > "$OUT/logcat-crash.txt" || true
  exit 0
fi

if [ "${ONLY:-}" = "pages" ]; then
  adb shell cmd uimode night no || true
  shot quran pages-01-quran-tab
  tap_text "الصفحات"; sleep 4; cap pages-02-pages-tab
  swipe_up; cap pages-03-pages-tab-juz-grid
  WAIT=14 shot "surah/7?ayah=171" pages-04-mushaf
  tap_desc "انتقل إلى صفحة"; sleep 4; cap pages-05-mushaf-sheet
  # رحلة الانتقال: اختيار جزء بعيد ثم «اذهب»، ولقطات أثناء التقليب وبعد الوصول
  tap_text "الجزء 11"; sleep 2; cap pages-05b-sheet-juz11
  tap_text "اذهب"; sleep 0.35; cap pages-05c-journey-a
  sleep 0.35; cap pages-05d-journey-b
  sleep 2; cap pages-05e-arrived
  # الرحلة كاملة: المحاكي يبدأ بالحركة مطفأة (فيعدّها التطبيق «تقليل الحركة»)، نشغّلها ونسجّل فيديو قصيراً
  adb shell settings put global animator_duration_scale 1
  adb shell settings put global transition_animation_scale 1
  adb shell settings put global window_animation_scale 1
  WAIT=14 shot "surah/7?ayah=171" pages-06a-mushaf-anim
  tap_desc "انتقل إلى صفحة"; sleep 5
  tap_text "الجزء 11"; sleep 3
  tap_text "الجزء 11"; sleep 2
  cap pages-06a2-sheet-before-go
  adb shell screenrecord --time-limit 8 --bit-rate 6000000 /sdcard/journey.mp4 &
  REC=$!
  sleep 1
  tap_text "اذهب"
  for i in 1 2 3 4 5 6; do sleep 0.2; cap "pages-06b-journey-$i"; done
  wait $REC 2>/dev/null || sleep 7
  adb pull /sdcard/journey.mp4 "$OUT/journey.mp4" || true
  adb shell settings put global animator_duration_scale 0
  adb shell settings put global transition_animation_scale 0
  adb shell settings put global window_animation_scale 0
  adb shell cmd uimode night yes || true
  sleep 2
  shot quran pages-06-quran-tab-dark
  tap_text "الصفحات"; sleep 4; cap pages-07-pages-tab-dark
  WAIT=14 shot "surah/7?ayah=171" pages-08-mushaf-dark
  tap_desc "انتقل إلى صفحة"; sleep 4; cap pages-09-mushaf-sheet-dark
  shot quran pages-10-quran-en en
  tap_text "Pages"; sleep 4; cap pages-11-pages-tab-en
  adb logcat -d -b crash > "$OUT/logcat-crash.txt" || true
  ls -la "$OUT"
  exit 0
fi

if [ "${ONLY:-}" = "new" ]; then
  adb shell cmd uimode night no || true
  # الترحيب التفاعلي: أول تشغيل بعد مسح بيانات التطبيق
  adb shell pm clear $PKG > /dev/null
  adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS || true
  adb shell am start -W -n $PKG/com.osatks.mizan.MainActivity --es lang ar > /dev/null
  sleep 10; cap new-01-welcome-language
  tap_text "التالي"; sleep 4; cap new-02-welcome-location
  tap_text "التالي"; sleep 4; cap new-03-welcome-adhan
  tap_text "التالي"; sleep 4; cap new-04-welcome-style
  tap_text "التالي"; sleep 4; cap new-05-welcome-try
  for i in 1 2 3; do adb shell input tap 540 1200; sleep 1; done; sleep 2; cap new-06-welcome-try-done
  tap_text "التالي"; sleep 4; cap new-07-welcome-done
  shot tools        new-10-tools
  WAIT=16 shot mosques new-11-mosques
  shot fasting      new-12-fasting
  swipe_up; cap new-13-fasting-sunnah
  shot kids         new-14-kids
  swipe_up; cap new-15-kids-more
  shot kids         new-16a-kids-open
  tap_text "الإخلاص"; sleep 6; cap new-16-kids-surah
  shot adhan        new-17-adhan
  swipe_up; swipe_up; cap new-18-adhan-end-alerts
  shot settings     new-19-settings
  swipe_up; cap new-20-settings-backup
  swipe_up; cap new-21-settings-more
  shot downloads    new-22-downloads
  shot tafsirs      new-23-tafsir-library
  shot fasting      new-30-fasting-en en
  shot kids         new-31-kids-en en
  WAIT=16 shot mosques new-32-mosques-en en
  shot settings     new-33-settings-en en
  swipe_up; cap new-34-settings-backup-en
  adb shell cmd uimode night yes || true
  sleep 2
  shot fasting      new-40-fasting-dark
  shot kids         new-41-kids-dark
  adb logcat -d -b crash > "$OUT/logcat-crash.txt" || true
  ls -la "$OUT"
  exit 0
fi

adb shell cmd uimode night no || true
shot home        01-home
shot prayer      02-prayer
shot qibla       03-qibla
shot tasbih      04-tasbih
shot zakat       05-zakat
shot inheritance 06-inheritance
shot hijri       07-hijri
shot events      08-events
shot age         09-age
shot settings    10-settings
shot adhkar      17-adhkar
shot "surah/2?ayah=255&from=focus" 18-focus-mode

adb shell cmd uimode night yes || true
sleep 2
shot home        11-home-dark
shot prayer      12-prayer-dark
shot inheritance 13-inheritance-dark

# القرآن الكريم: الفهرس وصفحة سورة
adb shell cmd uimode night no || true
sleep 2
shot quran          14-quran
shot "surah/18"     15-surah-kahf
# النمل (ص 377): «طسٓ» منفصلة عن «تِلۡكَ» والفراغ بين الكلمات، ثم الوضع ثلاثي الأبعاد (ظل الكلمات على الورقة)
shot "surah/27"     15b-naml-377
shot "surah/27"     15c-naml-377-depth ar emerald depth
shot "surah/27"     15d-naml-377-depth-night ar emerald depthNight
# إعداد العرض: ألوان الصفحة صفحاتٍ مصغّرة (زر الإعداد في رأس صفحة السورة)
tap_desc "$DISPLAY_DESC"; sleep 3
adb exec-out screencap -p > "$OUT/15e-display-options.png"; echo "captured 15e-display-options"
adb shell input keyevent KEYCODE_BACK; sleep 1
# الضغط المطوّل على آية: شريط خياراتها، ثم التفسير في لوحته
adb shell input swipe 540 1250 540 1250 900
sleep 2
adb exec-out screencap -p > "$OUT/19-ayah-actions.png"; echo "captured 19-ayah-actions"
tap_text "التفسير"
sleep 3
adb exec-out screencap -p > "$OUT/19b-tafsir-panel.png"; echo "captured 19b-tafsir-panel"
# «استماع» من الشريط يفتح إعدادات التلاوة
adb shell input keyevent KEYCODE_BACK; sleep 1
adb shell input swipe 540 1250 540 1250 900; sleep 2
tap_text "استماع"
sleep 3
adb exec-out screencap -p > "$OUT/19c-listen-options.png"; echo "captured 19c-listen-options"
# مشاركة الآية صورة: لوحة البطاقة، ثم قائمة المشاركة بالصورة نفسها (PNG عبر FileProvider)
adb shell input keyevent KEYCODE_BACK; sleep 1
adb shell input swipe 540 1250 540 1250 900; sleep 2
tap_text "مشاركة"
sleep 4
adb exec-out screencap -p > "$OUT/19d-share-card.png"; echo "captured 19d-share-card"
tap_text "قصة"
sleep 3
adb exec-out screencap -p > "$OUT/19h-share-story.png"; echo "captured 19h-share-story"
tap_text "صورة"
sleep 5
adb exec-out screencap -p > "$OUT/19e-share-sheet.png"; echo "captured 19e-share-sheet"
adb shell input keyevent KEYCODE_BACK; sleep 1
# بالإنجليزية: البطاقة ومعنى الآية تحتها
shot "surah/2?ayah=255&from=row" 19f-surah-en en
adb shell input swipe 540 1250 540 1250 900; sleep 2
tap_text "Share"
sleep 4
adb exec-out screencap -p > "$OUT/19g-share-card-en.png"; echo "captured 19g-share-card-en"
adb shell input keyevent KEYCODE_BACK; sleep 1
shot quran          16-quran-en en

# صور Google Play (تُؤطَّر بعدها بـ iosApp/fastlane/frame/frame.py بمقاس 1080×1920): بالعربية والإنجليزية
adb shell cmd uimode night no || true; sleep 2
for lang in ar en; do
  WAIT=10 shot home                           "store-$lang-01_home"       "$lang"
  WAIT=16 shot "surah/18?ayah=0&from=row"     "store-$lang-02_quran_page" "$lang"
  WAIT=10 shot hadith                         "store-$lang-03_hadith"     "$lang"
  WAIT=10 shot prayer                         "store-$lang-04_prayer"     "$lang"
  WAIT=10 shot adhkar                         "store-$lang-05_adhkar"     "$lang"
  WAIT=10 shot tools                          "store-$lang-06_tools"      "$lang"
  WAIT=16 shot "surah/2?ayah=255&from=tafsir" "store-$lang-07_tafsir"     "$lang"
  WAIT=10 shot qibla                          "store-$lang-08_qibla"      "$lang"
done

# مصحف المدينة: الفاتحة، وأول البقرة، وأول المائدة (خط الصفحة يُنزَّل عند فتحها)
WAIT=14 shot "surah/1"          21-madinah-fatiha
WAIT=14 shot "surah/2"          21b-madinah-baqara
WAIT=14 shot "surah/5?ayah=1"   21c-madinah-maidah
adb shell cmd uimode night yes || true; sleep 2
WAIT=14 shot "surah/2"          21d-madinah-baqara-dark
adb shell cmd uimode night no || true; sleep 2
shot tools       22-tools

# حديث اليوم: الحديث وشرحه وفوائده، ثم صورة القصة
shot hadith      20-hadith
adb shell input swipe 540 1700 540 500 400; sleep 2
adb exec-out screencap -p > "$OUT/20b-hadith-benefits.png"; echo "captured 20b-hadith-benefits"
adb shell input swipe 540 1700 540 300 300; sleep 2
tap_text "مشاركة صورة"
sleep 4
adb exec-out screencap -p > "$OUT/20c-hadith-story.png"; echo "captured 20c-hadith-story"
adb shell input keyevent KEYCODE_BACK; sleep 1
shot hadith      20d-hadith-en en
shot home        20e-home-scrolled
adb shell input swipe 540 1800 540 400 500; sleep 2
adb exec-out screencap -p > "$OUT/20f-home-cards.png"; echo "captured 20f-home-cards"

# ألوان التطبيق
adb shell cmd uimode night no || true
sleep 2
shot settings 70-accent-settings ar pink
shot home     71-accent-pink     ar pink
shot home     72-accent-purple   ar purple
shot home     73-accent-blue     ar blue
shot home     74-accent-honey    ar honey
shot tasbih   75-accent-maroon   ar maroon
adb shell cmd uimode night yes || true
sleep 2
shot prayer   76-accent-purple-dark ar purple
shot home     77-accent-teal-dark   ar teal

# لغات أخرى: الرئيسية والمواقيت والمسبحة
adb shell cmd uimode night no || true
sleep 2
n=20
for lang in en fr tr ur id ms fa bn ru de es uk uz kk; do
  shot home     "$n-$lang-home" "$lang"
  shot prayer   "$((n+1))-$lang-prayer" "$lang"
  shot tasbih   "$((n+2))-$lang-tasbih" "$lang"
  n=$((n+3))
done

ls -la "$OUT"
adb logcat -d -b crash > "$OUT/logcat-crash.txt" || true
adb logcat -d > "$OUT/logcat.txt" || true

# لقطات متطابقة كلها تعني أن الشاشة لم تُرسم: نُفشل الخطوة بدل نتيجة خضراء مضلِّلة
if [ "$(md5sum "$OUT"/*.png | awk '{print $1}' | sort -u | wc -l)" -le 1 ]; then
  echo "All screenshots are identical; the display was not captured." >&2
  cat "$OUT/logcat-crash.txt" >&2
  exit 1
fi
