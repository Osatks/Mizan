import SwiftUI
import UIKit
import CoreText
import Shared

/// الرئيسية بواجهة النظام (SwiftUI) بدل رئيسية Compose: «سماء ميزان» وبطاقة اليوم وأذكار الوقت والصلاة القادمة،
/// ومواقيت اليوم، و«يومك»، وأدوات كل يوم، والقرآن الكريم، وآية اليوم وحديثه — كما في HomeScreen.kt.
/// الحالة من Kotlin (NativeHome.ios.kt) كل دقيقة وعند كل تغيّر، مع الإشعار MizanHomeState؛ والعدّادات تتقدم هنا كل ثانية
/// من أوقات الصلاة (epoch) دون أن يُعاد شيء في Compose. اللمس يعود إلى Kotlin فيفتح الشاشة نفسها كما من رئيسية Compose.
enum NativeHomeScreen {
    /// يُستدعى مرة عند التشغيل، قبل إنشاء MainViewController
    static func install() {
        registerQuranFont()
        NativeHome.shared.attach { session in HomeHostController(session: session) }
    }

    /// خط المصحف (Amiri Quran) لاسم اليوم والآية واسم السورة، من الملف نفسه الذي يستعمله Compose
    private static func registerQuranFont() {
        guard let root = Bundle.main.resourcePath else { return }
        let url = URL(fileURLWithPath: root + "/assets/fonts/amiri_quran.ttf")
        _ = CTFontManagerRegisterFontsForURL(url as CFURL, .process, nil)
    }
}

final class HomeHostController: UIHostingController<HomeRoot> {
    init(session: NativeHomeSession) {
        let model = HomeModel(session: session)
        super.init(rootView: HomeRoot(model: model))
        view.backgroundColor = .clear
        model.onStyle = { [weak self] dark, rtl in self?.applyAppStyle(dark: dark, rtl: rtl) }
        if let s = model.state { applyAppStyle(dark: s.dark, rtl: s.rtl) }
        // الهوامش من Kotlin (شريط الحالة والتبويبات) لا من المنطقة الآمنة لهذا المتحكم
        if #available(iOS 16.4, *) { safeAreaRegions = [] }
    }

    @MainActor required dynamic init?(coder aDecoder: NSCoder) { fatalError() }
}


extension UIViewController {
    /// مظهر التطبيق واتجاه لغته على ما يرسمه UIKit داخل الواجهة (القوائم، والأوراق، والمفاتيح، والعدّادات):
    /// قد يخالفان مظهر النظام ولغته (الإعدادات: فاتح أو داكن دائماً، ولغة التطبيق)
    func applyAppStyle(dark: Bool, rtl: Bool) {
        overrideUserInterfaceStyle = dark ? .dark : .light
        view.semanticContentAttribute = rtl ? .forceRightToLeft : .forceLeftToRight
    }
}

// MARK: - الحالة

struct HomeState: Decodable {
    struct Day: Decodable { let weekday, hMonth, hDay, hYear, gMonth, gDay, gYear: String }
    struct Adhkar: Decodable { let title, section: String }
    struct Next: Decodable { let key, name: String; let at: Double; let today: Bool }
    struct Prayer: Decodable, Identifiable { let key, name, time: String; let start: Double; var id: String { key } }
    struct Tool: Decodable, Identifiable { let key, name: String; var id: String { key } }
    struct Quran: Decodable { let kind, label, title, sub, arabic, route: String; let focusLabel, focusRoute: String? }
    struct Ayah: Decodable { let text, ref, route: String }
    struct Hadith: Decodable { let ar: String; let tr: String?; let meta: String }
    /// السماء الآن (skyAt في Sky.kt): التدرج، والنجوم، والشمس أو القمر وموضعه على القوس، وأوقات الصلاة عليه
    struct Sky: Decodable {
        struct Tick: Decodable { let pos: Double; let passed: Bool }
        let colors: [String]
        let stops: [Double]
        let stars: Double
        let day: Bool
        let pos: Double
        let orb, glow: String
        let glowAlpha: Double
        let far, ink, inkSoft: String
        /// وجه القمر: الجهة المضيئة (1 يمين و-1 يسار) وحد الظل (MoonFace)
        let lit: Int
        let edge: Double
        let ticks: [Tick]
        /// ارتفاع السماء تحت البطاقات، والأرض تحت الأفق، وما يظهر من لون السطح في الشرائح
        let band, ground, chip: Double
    }
    /// «يومك» (DayRings في Kotlin): الحلقات وأسطرها
    struct YourDay: Decodable {
        struct Ring: Decodable, Identifiable { let key: String; let value: Double; var id: String { key } }
        struct Line: Decodable, Identifiable { let key, route, title, sub: String; let done: Bool; var id: String { key } }
        let title, message: String
        /// اكتمل اليوم، والنجمة لم تتفتح بعد
        let complete, bloom: Bool
        let tint: String
        let rings: [Ring]
        let lines: [Line]
    }
    struct Colors: Decodable {
        let primary, primaryContainer, onPrimaryContainer, background, surface, onSurface, onSurfaceVariant,
            outlineVariant, gold, goldDeep, hero1, hero2: String
    }

    let rtl: Bool
    let lang: String
    let dark: Bool
    let top, bottom, start, end: Double
    /// عرض المحتوى بين الهامشين (نقاط)
    let width: Double
    let appName, tagline, search, language, prayersTitle, place, daily, sinceAdhan, ayahTitle, tafsir, hadithTitle, explanation: String
    let day: Day
    /// الصفحة ظاهرة في الأعلى (تبقى حية تحت غيرها)
    let active: Bool
    let sky: Sky
    let yourDay: YourDay
    let adhkar: Adhkar?
    let next: Next
    let prayers: [Prayer]
    let tools: [Tool]
    let quran: Quran
    let ayah: Ayah?
    let hadith: Hadith?
    let c: Colors

    static func decode(_ json: String) -> HomeState? {
        guard !json.isEmpty, let data = json.data(using: .utf8) else { return nil }
        return try? JSONDecoder().decode(HomeState.self, from: data)
    }
}

final class HomeModel: ObservableObject {
    let session: NativeHomeSession
    @Published private(set) var state: HomeState? { didSet { if let s = state { onStyle?(s.dark, s.rtl) } } }
    var onStyle: ((Bool, Bool) -> Void)?
    private var token: NSObjectProtocol?

    init(session: NativeHomeSession) {
        self.session = session
        state = HomeState.decode(session.state)
        token = NotificationCenter.default.addObserver(forName: Notification.Name("MizanHomeState"), object: session, queue: .main) { [weak self] _ in
            guard let self = self, let s = HomeState.decode(self.session.state) else { return }
            self.state = s
        }
    }

    deinit { if let t = token { NotificationCenter.default.removeObserver(t) } }

    func open(_ route: String) { session.open(route: route) }
    func language() { session.language() }
    func adhkar(_ section: String) { session.adhkar(section: section) }
    func barSolid(_ on: Bool) { session.barSolid(on: on) }
    func starBloomed() { session.starBloomed() }

    private var art: (width: CGFloat, art: SkyArtwork)?

    /// رسم الأفق والنجوم بعرض الترويسة: يُطلب من Kotlin مرة لكل عرض
    func skyArt(_ width: CGFloat) -> SkyArtwork {
        if let a = art, a.width == width { return a.art }
        let made = SkyArtwork(json: session.skyArt(width: Double(width)))
        art = (width, made)
        return made
    }
}

/// ألوان التطبيق كما في MaterialTheme (بلون التطبيق المختار ومظهره)
struct HomePalette {
    let primary, primaryContainer, onPrimaryContainer, background, surface, onSurface, onSurfaceVariant,
        outlineVariant, gold, goldDeep, hero1, hero2: Color

    init(_ c: HomeState.Colors) {
        primary = Self.color(c.primary); primaryContainer = Self.color(c.primaryContainer)
        onPrimaryContainer = Self.color(c.onPrimaryContainer); background = Self.color(c.background)
        surface = Self.color(c.surface); onSurface = Self.color(c.onSurface); onSurfaceVariant = Self.color(c.onSurfaceVariant)
        outlineVariant = Self.color(c.outlineVariant); gold = Self.color(c.gold); goldDeep = Self.color(c.goldDeep)
        hero1 = Self.color(c.hero1); hero2 = Self.color(c.hero2)
    }

    /// "#AARRGGBB"
    static func color(_ hex: String) -> Color {
        let v = UInt32(hex.dropFirst(), radix: 16) ?? 0xFF000000
        return Color(.sRGB, red: Double((v >> 16) & 0xFF) / 255, green: Double((v >> 8) & 0xFF) / 255,
                     blue: Double(v & 0xFF) / 255, opacity: Double((v >> 24) & 0xFF) / 255)
    }
}

// MARK: - أدوات صغيرة

/// خط النظام بمقاس يتبع حجم النص في الإعدادات (كما تتبعه sp في Compose)، وأقصاه 1.8 ضعفاً كما في Compose
func sys(_ size: CGFloat, _ weight: Font.Weight = .regular) -> Font {
    .system(size: min(UIFontMetrics.default.scaledValue(for: size), size * 1.8), weight: weight)
}

func quranFont(_ size: CGFloat) -> Font { .custom("AmiriQuran-Regular", size: size, relativeTo: .body) }

/// بداية الثانية الحالية: العدّادات كلها تتقدم معاً على حدود الثواني (كأوقات الصلاة بالثواني)
func wholeSecond() -> Date { Date(timeIntervalSince1970: Date().timeIntervalSince1970.rounded(.down)) }

/// ساعات:دقائق:ثوانٍ بأرقام لاتينية (PrayerUtil.hms)
func hms(_ seconds: Double) -> String {
    let s = max(0, Int(seconds))
    return String(format: "%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60)
}

/// رموز الأوقات: الفجر نجوم، والشروق والمغرب أفق، والظهر شمس، والعصر شمس مائلة، والعشاء قمر
func prayerSymbol(_ key: String) -> String {
    switch key {
    case "fajr": return "sparkles"
    case "sunrise": return "sunrise"
    case "dhuhr": return "sun.max"
    case "asr": return "sun.min"
    case "maghrib": return "sunset"
    case "isha": return "moon.stars"
    default: return "clock"
    }
}

private func toolSymbol(_ key: String) -> String {
    switch key {
    case "adhkar": return "sparkles"
    case "tasbih": return "hand.tap"
    case "qibla": return "safari"
    case "prayer": return "clock"
    default: return "square.grid.2x2"
    }
}

/// يصغر قليلاً تحت الإصبع ثم يرتد
struct PressScale: ButtonStyle {
    var scale: CGFloat = 0.97
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? scale : 1)
            .animation(.spring(response: 0.25, dampingFraction: 0.7), value: configuration.isPressed)
    }
}

/// نجمة ثمانية من مربعين متراكبين (drawStar8 في Emblem.kt)
struct Star8: Shape {
    func path(in rect: CGRect) -> Path {
        var p = Path()
        let c = CGPoint(x: rect.midX, y: rect.midY), r = min(rect.width, rect.height) / 2
        for sq in 0..<2 {
            for i in 0..<4 {
                let a = (Double(sq) * 45 + Double(i) * 90 - 90) * .pi / 180
                let pt = CGPoint(x: c.x + r * CGFloat(cos(a)), y: c.y + r * CGFloat(sin(a)))
                if i == 0 { p.move(to: pt) } else { p.addLine(to: pt) }
            }
            p.closeSubpath()
        }
        return p
    }
}

/// النجمة الزخرفية الباهتة خلف الترويسة والبطاقات البارزة (بحلقتيها)
struct StarEmblem: View {
    let color: Color
    let radius: CGFloat
    let stroke: CGFloat
    var body: some View {
        ZStack {
            Star8().stroke(color, lineWidth: stroke)
            Circle().stroke(color, lineWidth: stroke * 0.8).frame(width: radius * 1.04, height: radius * 1.04)
            Circle().stroke(color, lineWidth: stroke * 0.8).frame(width: radius * 0.36, height: radius * 0.36)
        }
        .frame(width: radius * 2, height: radius * 2)
        .accessibilityHidden(true)
    }
}

/// الأرقام تتدحرج عند تغيّرها (iOS 17)، وتثبت قبله؛ value هو النص المعروض (بدونه لا حركة)
struct NumericRoll: ViewModifier {
    var value: String? = nil
    func body(content: Content) -> some View {
        if #available(iOS 17.0, *) {
            content.contentTransition(.numericText(countsDown: true))
                .animation(value == nil || UIAccessibility.isReduceMotionEnabled ? nil : .easeOut(duration: 0.3), value: value)
        } else { content }
    }
}

private struct HeaderBottomKey: PreferenceKey {
    static var defaultValue: CGFloat = .greatestFiniteMagnitude
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) { value = nextValue() }
}

// MARK: - الشاشة

struct HomeRoot: View {
    @ObservedObject var model: HomeModel

    var body: some View {
        Group {
            if let s = model.state { HomeView(s: s, p: HomePalette(s.c), model: model) } else { Color.clear }
        }
        .ignoresSafeArea()
    }
}

struct HomeView: View {
    let s: HomeState
    let p: HomePalette
    let model: HomeModel
    /// شفافية الشريط الزجاجي: 0 والصفحة في أعلاها، و1 حين يمر طرف الترويسة السفلي تحته (GlassTopBar)
    @State private var glass: Double = 0
    @State private var appeared = false

    /// تُكتب الشفافية حين تتغير فقط، فلا يُعاد بناء الصفحة مع كل إطار تمرير
    private func track(_ headerBottom: CGFloat) {
        let bar = CGFloat(s.top) + 52, ramp: CGFloat = 36
        let g = Double(min(max((bar + ramp - headerBottom) / ramp, 0), 1))
        if g != glass {
            // حروف شريط الحالة: بحسب السماء تحتها، ثم بحسب مظهر التطبيق حين يصير الشريط زجاجاً
            if (g > 0.5) != (glass > 0.5) { model.barSolid(g > 0.5) }
            glass = g
        }
    }

    var body: some View {
        ZStack(alignment: .top) {
            p.background
            ScrollView(.vertical, showsIndicators: false) {
                VStack(spacing: 0) {
                    HomeHeader(s: s, p: p, model: model, visible: glass < 1, appeared: appeared)
                        .background(GeometryReader { g in
                            Color.clear.preference(key: HeaderBottomKey.self, value: g.frame(in: .named("home")).maxY)
                        })
                    VStack(spacing: 0) {
                        SectionTitle(title: s.prayersTitle, p: p, trailing: s.place, symbol: "mappin.and.ellipse") { model.open("prayer") }
                            .padding(.top, 10).reveal(appeared, 2)
                        PrayerGrid(s: s, p: p) { model.open("prayer") }
                            .padding(.top, 4).reveal(appeared, 3)
                        YourDayCard(d: s.yourDay, p: p, dark: s.dark, wide: s.width >= 640, model: model)
                            .padding(.top, 14).reveal(appeared, 4)
                        SectionTitle(title: s.daily, p: p).padding(.top, 22).reveal(appeared, 4)
                        DailyRow(tools: s.tools, p: p, dark: s.dark, open: model.open)
                            .padding(.top, 6).reveal(appeared, 5)
                        QuranCard(q: s.quran, p: p, open: model.open).padding(.top, 18).reveal(appeared, 6)
                        if let a = s.ayah {
                            AyahCard(a: a, s: s, p: p) { model.open(a.route) }.padding(.top, 14).reveal(appeared, 7)
                        }
                        if let h = s.hadith {
                            HadithCard(h: h, s: s, p: p) { model.open("hadith") }.padding(.top, 14).reveal(appeared, 7)
                        }
                    }
                    .padding(.leading, CGFloat(s.start))
                    .padding(.trailing, CGFloat(s.end))
                }
                .padding(.bottom, CGFloat(s.bottom))
            }
            .coordinateSpace(name: "home")
            .onPreferenceChange(HeaderBottomKey.self) { track($0) }
            GlassBar(title: s.appName, top: CGFloat(s.top), p: p, amount: glass)
        }
        .environment(\.layoutDirection, s.rtl ? .rightToLeft : .leftToRight)
        .environment(\.colorScheme, s.dark ? .dark : .light)
        .onAppear { appeared = true }
    }
}

private extension View {
    /// ظهور متتابع عند أول عرض (كما في reveal بـ Compose)، ولا حركة مع «تقليل الحركة»
    func reveal(_ on: Bool, _ step: Int) -> some View {
        let still = UIAccessibility.isReduceMotionEnabled
        return self
            .opacity(on || still ? 1 : 0)
            .offset(y: on || still ? 0 : 14)
            .animation(still ? nil : .easeOut(duration: 0.45).delay(Double(step) * 0.05), value: on)
    }
}

/// الشريط الزجاجي العلوي باسم التطبيق حين تمر الترويسة تحته
private struct GlassBar: View {
    let title: String
    let top: CGFloat
    let p: HomePalette
    let amount: Double
    var body: some View {
        Text(title)
            .font(sys(16, .medium))
            .foregroundColor(p.onSurface)
            .lineLimit(1)
            .frame(maxWidth: .infinity)
            .frame(height: 52)
            .padding(.top, top)
            .background(.ultraThinMaterial)
            .overlay(Rectangle().fill(p.outlineVariant.opacity(0.8)).frame(height: 1), alignment: .bottom)
            .opacity(amount)
            .allowsHitTesting(amount > 0.5)
            .accessibilityHidden(true)
    }
}

// MARK: السماء

/// مسارات الأفق (قباب ومآذن مرسومة في SkyArt.kt) والنجوم، كما ترسمها رئيسية أندرويد نفسها
struct SkyArtwork {
    struct Star { let x, y, r, alpha: CGFloat; let group: Int }
    private struct Raw: Decodable { let near, far, stars: String }
    /// مجموعات الوميض (SkyArt.GROUPS)
    static let groups = 3

    let near: Path
    let far: Path
    let stars: [Star]

    init(json: String) {
        let raw = json.data(using: .utf8).flatMap { try? JSONDecoder().decode(Raw.self, from: $0) }
        near = Self.path(raw?.near ?? "")
        far = Self.path(raw?.far ?? "")
        stars = (raw?.stars ?? "").split(separator: ";").compactMap { item -> Star? in
            let v = item.split(separator: " ").compactMap { Double($0) }
            guard v.count == 5 else { return nil }
            return Star(x: CGFloat(v[0]), y: CGFloat(v[1]), r: CGFloat(v[2]), alpha: CGFloat(v[3]), group: Int(v[4]))
        }
    }

    /// «M x y L x y C x1 y1 x2 y2 x y Z» (TextPen في SkyArt.kt)
    private static func path(_ text: String) -> Path {
        var p = Path()
        let t = text.split(separator: " ")
        var i = 0
        func pt(_ k: Int) -> CGPoint {
            guard k + 1 < t.count, let x = Double(t[k]), let y = Double(t[k + 1]) else { return .zero }
            return CGPoint(x: x, y: y)
        }
        while i < t.count {
            switch t[i] {
            case "M": p.move(to: pt(i + 1)); i += 3
            case "L": p.addLine(to: pt(i + 1)); i += 3
            case "C": p.addCurve(to: pt(i + 5), control1: pt(i + 1), control2: pt(i + 3)); i += 7
            case "Z": p.closeSubpath(); i += 1
            default: i += 1
            }
        }
        return p
    }
}

/// «سماء ميزان» خلف الترويسة: التدرج ونجمة ثمانية تكاد لا تُرى، ثم النجوم بوميض بطيء، ثم القوس والشمس أو القمر والأفق.
/// الألوان والمواضع من Kotlin كل دقيقة؛ هنا الحركة وحدها، ولا حركة مع «تقليل الحركة»
private struct SkyView: View {
    let sky: HomeState.Sky
    let art: SkyArtwork
    let page: Color
    let rtl: Bool
    /// السماء على الشاشة الآن: تومض نجومها
    let live: Bool
    @State private var pos: Double
    @State private var shown: Double
    private let still = UIAccessibility.isReduceMotionEnabled

    init(sky: HomeState.Sky, art: SkyArtwork, page: Color, rtl: Bool, live: Bool) {
        self.sky = sky; self.art = art; self.page = page; self.rtl = rtl; self.live = live
        let calm = UIAccessibility.isReduceMotionEnabled
        _pos = State(initialValue: calm ? sky.pos : max(0, sky.pos - 0.16))
        _shown = State(initialValue: calm ? 1 : 0)
    }

    private var stops: [Gradient.Stop] {
        zip(sky.colors, sky.stops).map { Gradient.Stop(color: HomePalette.color($0), location: CGFloat($1)) }
    }

    var body: some View {
        ZStack {
            LinearGradient(gradient: Gradient(stops: stops), startPoint: .top, endPoint: .bottom)
            Canvas { ctx, size in
                // نجمة كبيرة مركزها زاوية البداية (drawStar8 بحلقتيها)
                let c = CGPoint(x: rtl ? size.width : 0, y: 4)
                let line = GraphicsContext.Shading.color(.white.opacity(0.055))
                func box(_ r: CGFloat) -> CGRect { CGRect(x: c.x - r, y: c.y - r, width: r * 2, height: r * 2) }
                ctx.stroke(Star8().path(in: box(150)), with: line, lineWidth: 1.3)
                ctx.stroke(Path(ellipseIn: box(78)), with: line, lineWidth: 1.1)
                ctx.stroke(Path(ellipseIn: box(27)), with: line, lineWidth: 1.1)
            }
            if sky.stars > 0.01 {
                if live && !still {
                    TimelineView(.periodic(from: Date(), by: 0.165)) { t in
                        SkyStars(art: art, amount: sky.stars, phase: t.date.timeIntervalSinceReferenceDate / 9)
                    }
                } else {
                    SkyStars(art: art, amount: sky.stars, phase: 0)
                }
            }
            SkyFront(sky: sky, art: art, page: page, rtl: rtl, pos: pos, shown: shown)
        }
        .clipped()
        .onAppear {
            guard !still else { return }
            withAnimation(.easeOut(duration: 1.5)) { pos = sky.pos }
            withAnimation(.easeOut(duration: 0.9)) { shown = 1 }
        }
        .onChange(of: sky.pos) { v in
            if still || abs(v - pos) < 0.004 { pos = v; return }
            if v < pos - 0.1 {
                // شروق أو غروب والصفحة مفتوحة: القرص الجديد يظهر من طرفه
                pos = v; shown = 0
                withAnimation(.easeOut(duration: 0.9)) { shown = 1 }
            } else {
                withAnimation(.easeOut(duration: 1.5)) { pos = v }
            }
        }
    }
}

private struct SkyStars: View {
    let art: SkyArtwork
    let amount: Double
    let phase: Double
    var body: some View {
        Canvas { ctx, size in
            let dim = (0..<SkyArtwork.groups).map { g -> Double in
                amount * (0.84 + 0.16 * sin(2 * Double.pi * (phase + Double(g) / Double(SkyArtwork.groups))))
            }
            let white = Color(.sRGB, red: 1, green: 0.98, blue: 0.93, opacity: 1)
            for s in art.stars {
                let a = Double(s.alpha) * dim[s.group % SkyArtwork.groups]
                let r = CGRect(x: s.x * size.width - s.r, y: s.y * size.height - s.r, width: s.r * 2, height: s.r * 2)
                ctx.fill(Path(ellipseIn: r), with: .color(white.opacity(min(max(a, 0), 1))))
            }
        }
    }
}

/// القوس وما عليه والأفق. [pos] و[shown] متحركان، فيُعاد الرسم وحده مع كل إطار من حركة القرص
private struct SkyFront: View, Animatable {
    let sky: HomeState.Sky
    let art: SkyArtwork
    let page: Color
    let rtl: Bool
    var pos: Double
    var shown: Double

    var animatableData: AnimatablePair<Double, Double> {
        get { AnimatablePair(pos, shown) }
        set { pos = newValue.first; shown = newValue.second }
    }

    var body: some View {
        Canvas { ctx, size in draw(ctx, size) }
    }

    private func draw(_ ctx: GraphicsContext, _ size: CGSize) {
        let horizon = size.height - CGFloat(sky.ground)
        let rise = CGFloat(sky.band - sky.ground - 14)
        let x0: CGFloat = 26, x1 = size.width - 26
        /// نقطة على القوس من اليسار إلى اليمين؛ وفي العربية يُعكس الرسم كله فيسير اليوم من اليمين إلى اليسار
        func on(_ t: Double) -> CGPoint {
            CGPoint(x: x0 + (x1 - x0) * CGFloat(t), y: horizon - rise * CGFloat(sin(Double.pi * t)))
        }
        var m = ctx
        if rtl { m.translateBy(x: size.width, y: 0); m.scaleBy(x: -1, y: 1) }
        let along = on(pos)
        let o = CGPoint(x: rtl ? size.width - along.x : along.x, y: along.y)

        // الوهج: يتسع كلما اقترب القرص من الأفق
        let low = 1 - sin(Double.pi * min(max(pos, 0), 1))
        let glow = HomePalette.color(sky.glow)
        let a = sky.glowAlpha * shown
        let g = Gradient(stops: [
            .init(color: glow.opacity(a), location: 0), .init(color: glow.opacity(a * 0.38), location: 0.35), .init(color: glow.opacity(0), location: 1),
        ])
        ctx.fill(Path(CGRect(origin: .zero, size: size)), with: .radialGradient(g, center: o, startRadius: 0, endRadius: CGFloat(70 + 150 * low)))

        // القوس: ما قُطع منه أوضح مما بقي
        var arc = Path()
        arc.move(to: on(0))
        for i in 1...72 { arc.addLine(to: on(Double(i) / 72)) }
        m.stroke(arc, with: .color(.white.opacity(0.32)), style: StrokeStyle(lineWidth: 1.1, lineCap: .round))
        var past = m
        past.clip(to: Path(CGRect(x: 0, y: 0, width: max(along.x, 0), height: size.height)))
        past.stroke(arc, with: .color(.white.opacity(0.8)), style: StrokeStyle(lineWidth: 1.5, lineCap: .round))
        let ahead = Color(.sRGB, red: 0.949, green: 0.835, blue: 0.541, opacity: 1)
        for t in sky.ticks {
            let c = on(t.pos)
            m.fill(Star8().path(in: CGRect(x: c.x - 3.6, y: c.y - 3.6, width: 7.2, height: 7.2)), with: .color(t.passed ? .white : ahead))
        }

        // الشمس أو القمر
        let r: CGFloat = 9.5
        let orb = HomePalette.color(sky.orb)
        func disc(_ r: CGFloat) -> Path { Path(ellipseIn: CGRect(x: o.x - r, y: o.y - r, width: r * 2, height: r * 2)) }
        if sky.day {
            ctx.fill(disc(17), with: .color(orb.opacity(0.28 * shown)))
            ctx.fill(disc(r), with: .color(orb.opacity(shown)))
        } else {
            // جسمه المظلم يحجب القوس والنجوم خلفه، ويُرى خافتاً كما في الليالي الأولى
            ctx.fill(disc(r), with: .color(color(at: Double(o.y / size.height)).opacity(shown)))
            ctx.fill(disc(r), with: .color(orb.opacity(0.18 * shown)))
            var moon = ctx
            moon.translateBy(x: o.x, y: o.y)
            moon.rotate(by: .degrees(-18))
            moon.fill(face(r), with: .color(orb.opacity(shown)))
        }

        // الأفق البعيد بلون السماء عنده، والقريب بلون الصفحة نفسها
        m.translateBy(x: 0, y: horizon)
        m.fill(art.far, with: .color(HomePalette.color(sky.far).opacity(0.55)))
        m.fill(art.near, with: .color(page))
    }

    /// المضيء من القمر: نصف دائرة من جهته، يحدّه من الداخل حدّ الظل (Path.moon في LivingSky.kt)
    private func face(_ r: CGFloat) -> Path {
        let k: CGFloat = 0.5523
        let out = r * CGFloat(sky.lit), inn = r * CGFloat(sky.edge) * CGFloat(sky.lit)
        var p = Path()
        p.move(to: CGPoint(x: 0, y: -r))
        p.addCurve(to: CGPoint(x: out, y: 0), control1: CGPoint(x: out * k, y: -r), control2: CGPoint(x: out, y: -r * k))
        p.addCurve(to: CGPoint(x: 0, y: r), control1: CGPoint(x: out, y: r * k), control2: CGPoint(x: out * k, y: r))
        p.addCurve(to: CGPoint(x: inn, y: 0), control1: CGPoint(x: inn * k, y: r), control2: CGPoint(x: inn, y: r * k))
        p.addCurve(to: CGPoint(x: 0, y: -r), control1: CGPoint(x: inn, y: -r * k), control2: CGPoint(x: inn * k, y: -r))
        p.closeSubpath()
        return p
    }

    /// لون التدرج عند ارتفاع [y] (0 أعلى السماء و1 الأفق)
    private func color(at y: Double) -> Color {
        let n = min(sky.colors.count, sky.stops.count)
        guard n > 1 else { return .clear }
        let i = (1..<n).first { y <= sky.stops[$0] } ?? (n - 1)
        let t = min(max((y - sky.stops[i - 1]) / (sky.stops[i] - sky.stops[i - 1]), 0), 1)
        let a = UInt32(sky.colors[i - 1].dropFirst(), radix: 16) ?? 0, b = UInt32(sky.colors[i].dropFirst(), radix: 16) ?? 0
        func ch(_ s: UInt32) -> Double {
            let x = Double((a >> s) & 0xFF), z = Double((b >> s) & 0xFF)
            return (x + (z - x) * t) / 255
        }
        return Color(.sRGB, red: ch(16), green: ch(8), blue: ch(0), opacity: 1)
    }
}

// MARK: الترويسة

private struct HomeHeader: View {
    let s: HomeState
    let p: HomePalette
    let model: HomeModel
    /// شيء من الترويسة على الشاشة (لم يغطّها الشريط الزجاجي)
    let visible: Bool
    let appeared: Bool

    private var chip: Color { p.surface.opacity(s.sky.chip) }

    var body: some View {
        VStack(spacing: 0) {
            HStack(alignment: .center, spacing: 10) {
                VStack(alignment: .leading, spacing: 0) {
                    Text(s.appName).font(sys(30, .heavy)).foregroundColor(HomePalette.color(s.sky.ink)).lineLimit(1)
                    Text(s.tagline).font(sys(14)).foregroundColor(HomePalette.color(s.sky.inkSoft)).lineLimit(1)
                }
                Spacer(minLength: 8)
                RoundButton(symbol: "magnifyingglass", label: s.search, tint: p.primary, back: chip) { model.open("search") }
                RoundButton(symbol: "globe", label: s.language, tint: p.primary, back: chip) { model.language() }
            }
            .reveal(appeared, 0)
            HStack(alignment: .center, spacing: 14) {
                // بطاقة اليوم وعمود أذكار الوقت بنسبة 1 : 1.15 كما في رئيسية Compose (عنوان الأذكار الطويل لا يُقص)
                DayCard(d: s.day, arabic: s.lang == "ar", p: p)
                    .frame(width: max(120, (CGFloat(s.width) - 8 - 14) / 2.15))
                VStack(spacing: 10) {
                    if let a = s.adhkar {
                        Button { model.adhkar(a.section) } label: {
                            HStack(spacing: 8) {
                                Image(systemName: "sparkles").font(.system(size: 16, weight: .semibold)).foregroundColor(p.gold).accessibilityHidden(true)
                                Text(a.title).font(sys(14, .bold)).foregroundColor(p.onSurface).lineLimit(1).minimumScaleFactor(0.75)
                                Spacer(minLength: 0)
                            }
                            .padding(.horizontal, 14).padding(.vertical, 13)
                            .background(Capsule().fill(p.surface).shadow(color: .black.opacity(0.07), radius: 4, y: 1))
                        }
                        .buttonStyle(PressScale())
                    }
                    NextChip(next: s.next, p: p, back: chip)
                }
                .frame(maxWidth: .infinity)
            }
            .padding(.top, 16)
            .reveal(appeared, 1)
        }
        .padding(.leading, CGFloat(s.start) + 4)
        .padding(.trailing, CGFloat(s.end) + 4)
        .padding(.top, CGFloat(s.top) + 14)
        // تحت البطاقات سماء مفتوحة: قوس الشمس أو القمر فوق الأفق
        .padding(.bottom, CGFloat(s.sky.band))
        .frame(maxWidth: .infinity)
        .background(
            GeometryReader { g in
                SkyView(sky: s.sky, art: model.skyArt(g.size.width), page: p.background, rtl: s.rtl, live: visible && s.active)
                    // لون السمت يمتد فوق الترويسة عند سحب الصفحة إلى الأسفل
                    .background(HomePalette.color(s.sky.colors.first ?? "#FF1D5680").frame(height: 800).offset(y: -799), alignment: .top)
            }
            // المواضع في الرسم باليسار واليمين صراحةً (لا تنقلب مع اتجاه اللغة)
            .environment(\.layoutDirection, .leftToRight)
            .allowsHitTesting(false)
            .accessibilityHidden(true)
        )
    }
}

private struct RoundButton: View {
    let symbol: String
    let label: String
    let tint: Color
    let back: Color
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            Image(systemName: symbol)
                .font(.system(size: 19, weight: .semibold))
                .foregroundColor(tint)
                .frame(width: 46, height: 46)
                .background(Circle().fill(back).shadow(color: .black.opacity(0.08), radius: 3, y: 1))
        }
        .buttonStyle(PressScale(scale: 0.9))
        .accessibilityLabel(label)
    }
}

/// بطاقة اليوم: اسم اليوم (بخط المصحف بالعربية)، وتحته الهجري والميلادي: الشهر، فاليوم كبيراً، فالسنة
private struct DayCard: View {
    let d: HomeState.Day
    let arabic: Bool
    let p: HomePalette
    var body: some View {
        VStack(spacing: 0) {
            Text(d.weekday)
                .font(arabic ? quranFont(30) : sys(24, .heavy))
                .foregroundColor(p.primary)
                .lineLimit(1).minimumScaleFactor(0.7)
            Rectangle().fill(p.outlineVariant).frame(height: 1).padding(.vertical, 8)
            HStack(spacing: 0) {
                DateColumn(month: d.hMonth, day: d.hDay, year: d.hYear, p: p)
                Rectangle().fill(p.outlineVariant).frame(width: 1)
                DateColumn(month: d.gMonth, day: d.gDay, year: d.gYear, p: p)
            }
            .fixedSize(horizontal: false, vertical: true)
        }
        .padding(12)
        .background(RoundedRectangle(cornerRadius: 22, style: .continuous).fill(p.surface).shadow(color: .black.opacity(0.08), radius: 6, y: 2))
        .accessibilityElement(children: .combine)
    }
}

private struct DateColumn: View {
    let month, day, year: String
    let p: HomePalette
    var body: some View {
        VStack(spacing: 0) {
            Text(month).font(sys(11, .medium)).foregroundColor(p.onSurfaceVariant).lineLimit(1).minimumScaleFactor(0.8)
            Text(day).font(sys(24, .heavy)).foregroundColor(p.onSurface).lineLimit(1).minimumScaleFactor(0.5)
            Text(year).font(sys(12, .medium)).foregroundColor(p.onSurfaceVariant).lineLimit(1).minimumScaleFactor(0.5)
        }
        .padding(.horizontal, 4)
        .frame(maxWidth: .infinity)
    }
}

/// الصلاة القادمة والعدّ إليها كل ثانية، في شريحة بطراز أذكار الوقت فوقها فتُقرأ على السماء في كل وقت
private struct NextChip: View {
    let next: HomeState.Next
    let p: HomePalette
    let back: Color
    var body: some View {
        TimelineView(.periodic(from: wholeSecond(), by: 1)) { ctx in
            let left = hms(next.at - ctx.date.timeIntervalSince1970)
            HStack(spacing: 6) {
                Image(systemName: prayerSymbol(next.key))
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundColor(p.primary)
                    .accessibilityHidden(true)
                Text(next.name).font(sys(14)).foregroundColor(p.onSurfaceVariant).lineLimit(1).minimumScaleFactor(0.65)
                Spacer(minLength: 0)
                Text(left)
                    .font(sys(14, .heavy)).monospacedDigit()
                    .foregroundColor(p.onSurface)
                    .lineLimit(1).minimumScaleFactor(0.5)
                    .modifier(NumericRoll(value: left))
                    .padding(.horizontal, 8).padding(.vertical, 5)
                    .background(RoundedRectangle(cornerRadius: 12, style: .continuous).fill(p.gold.opacity(0.22)))
                    .environment(\.layoutDirection, .leftToRight)
                    .layoutPriority(1)
            }
            .padding(.leading, 14).padding(.trailing, 8).padding(.vertical, 7)
            .background(Capsule().fill(back))
            .accessibilityElement(children: .combine)
        }
    }
}

// MARK: المواقيت

private struct SectionTitle: View {
    let title: String
    let p: HomePalette
    var trailing: String? = nil
    var symbol: String? = nil
    var action: (() -> Void)? = nil
    var body: some View {
        HStack(alignment: .center) {
            Text(title).font(sys(22, .heavy)).foregroundColor(p.primary).accessibilityAddTraits(.isHeader)
            Spacer(minLength: 8)
            if let t = trailing {
                Button { action?() } label: {
                    HStack(spacing: 4) {
                        Text(t).font(sys(14)).foregroundColor(p.onSurfaceVariant).lineLimit(1)
                        if let sym = symbol { Image(systemName: sym).font(.system(size: 14)).foregroundColor(p.onSurfaceVariant).accessibilityHidden(true) }
                    }
                    .padding(6)
                }
                .buttonStyle(PressScale(scale: 0.95))
                .disabled(action == nil)
            }
        }
        .padding(.horizontal, 4).padding(.vertical, 2)
    }
}

/// مواقيت اليوم: ستة أوقات في شبكة، والحاضرة مظللة بلون التطبيق ومعها ما مضى على أذانها، والقادمة بحدّ ذهبي ومعها العدّ إليها
private struct PrayerGrid: View {
    let s: HomeState
    let p: HomePalette
    let action: () -> Void

    var body: some View {
        TimelineView(.periodic(from: wholeSecond(), by: 1)) { ctx in
            let now = ctx.date.timeIntervalSince1970
            let list = s.prayers
            let current: String? = {
                guard let i = list.lastIndex(where: { $0.key != "sunrise" && $0.start <= now }) else { return nil }
                // الحاضرة حتى الوقت الذي بعدها (الشروق ينهي الفجر)
                return (i + 1 < list.count && now >= list[i + 1].start) ? nil : list[i].key
            }()
            VStack(spacing: 10) {
                ForEach(Array(stride(from: 0, to: list.count, by: 3)), id: \.self) { from in
                    HStack(spacing: 10) {
                        ForEach(list[from..<min(from + 3, list.count)]) { pr in
                            let isCur = pr.key == current
                            let isNext = pr.key == s.next.key && s.next.today
                            PrayerCell(
                                pr: pr, p: p, current: isCur, next: isNext,
                                label: isCur ? s.sinceAdhan : nil,
                                value: isCur ? hms(now - pr.start) : (isNext ? hms(s.next.at - now) : nil),
                                action: action
                            )
                        }
                        ForEach(0..<(3 - min(3, list.count - from)), id: \.self) { _ in Color.clear.frame(maxWidth: .infinity) }
                    }
                    .fixedSize(horizontal: false, vertical: true)
                }
            }
        }
    }
}

private struct PrayerCell: View {
    let pr: HomeState.Prayer
    let p: HomePalette
    let current: Bool
    let next: Bool
    let label: String?
    let value: String?
    let action: () -> Void

    var body: some View {
        let fg = current ? p.onPrimaryContainer : p.onSurface
        Button(action: action) {
            VStack(spacing: 0) {
                Image(systemName: prayerSymbol(pr.key))
                    .font(.system(size: 17, weight: .regular))
                    .foregroundColor(current || next ? p.gold : p.onSurfaceVariant)
                    .frame(height: 20)
                    .accessibilityHidden(true)
                Text(pr.name).font(sys(14)).foregroundColor(fg.opacity(0.8)).lineLimit(1).padding(.top, 6)
                Text(pr.time).font(sys(16, .heavy)).foregroundColor(fg).lineLimit(1).minimumScaleFactor(0.8)
                if let v = value {
                    if let l = label { Text(l).font(sys(11, .medium)).foregroundColor(fg.opacity(0.7)).lineLimit(1).padding(.top, 4) }
                    Text(v).font(sys(14, .bold)).monospacedDigit()
                        .foregroundColor(current ? p.primary : p.goldDeep)
                        .lineLimit(1).minimumScaleFactor(0.5)
                        .modifier(NumericRoll(value: v))
                        .padding(.top, label == nil ? 4 : 0)
                        .environment(\.layoutDirection, .leftToRight)
                }
                Spacer(minLength: 0)
            }
            .padding(.horizontal, 10).padding(.vertical, 12)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(
                RoundedRectangle(cornerRadius: 20, style: .continuous)
                    .fill(current ? p.primaryContainer : p.surface)
                    .shadow(color: .black.opacity(current ? 0.08 : 0), radius: 4, y: 1)
            )
            .overlay(
                RoundedRectangle(cornerRadius: 20, style: .continuous)
                    .strokeBorder(next ? p.gold : p.outlineVariant.opacity(0.6), lineWidth: next ? 1.5 : 1)
            )
        }
        .buttonStyle(PressScale(scale: 0.96))
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .accessibilityElement(children: .combine)
    }
}

// MARK: يومك

/// «يومك»: ثلاث حلقات متداخلة (الصلوات بلون التطبيق، والورد بالذهبي، والأذكار بأزرق الشفق) وبجانبها أسطرها، كل سطر
/// يفتح مكانه. حين تكتمل كلها تتفتح في الوسط نجمة ذهبية مرة في اليوم ثم تبقى (كما في YourDayCard.kt)
private struct YourDayCard: View {
    let d: HomeState.YourDay
    let p: HomePalette
    let dark: Bool
    let wide: Bool
    let model: HomeModel

    private func ring(_ key: String) -> Color {
        switch key { case "prayers": return p.primary; case "quran": return p.gold; default: return HomePalette.color(d.tint) }
    }
    /// الذهبي على سطح أبيض أغمق في الرمز ليُرى
    private func icon(_ key: String) -> Color { key == "quran" && !dark ? p.goldDeep : ring(key) }

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(d.title).font(sys(17, .heavy)).foregroundColor(p.primary).accessibilityAddTraits(.isHeader)
            Text(d.message).font(sys(13)).foregroundColor(p.onSurfaceVariant)
            HStack(alignment: .center, spacing: 10) {
                DayRingsView(d: d, faint: p.onSurfaceVariant.opacity(0.28), gold: p.gold, color: ring, bloomed: model.starBloomed)
                    .frame(width: 116, height: 116)
                    .accessibilityHidden(true)
                if wide {
                    HStack(spacing: 8) { lines }
                } else {
                    VStack(spacing: 0) { lines }
                }
            }
            .padding(.top, 8)
        }
        .padding(.leading, 16).padding(.trailing, 10).padding(.top, 14).padding(.bottom, 12)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: 22, style: .continuous).fill(p.surface))
        .overlay(RoundedRectangle(cornerRadius: 22, style: .continuous).strokeBorder(p.outlineVariant.opacity(0.6), lineWidth: 1))
    }

    private var lines: some View {
        ForEach(d.lines) { l in
            Button { model.open(l.route) } label: {
                HStack(spacing: 10) {
                    Image(systemName: symbol(l.key)).font(.system(size: 16, weight: .semibold)).foregroundColor(icon(l.key))
                        .frame(width: 20).accessibilityHidden(true)
                    VStack(alignment: .leading, spacing: 0) {
                        Text(l.title).font(sys(15, .bold)).foregroundColor(p.onSurface).lineLimit(1).minimumScaleFactor(0.8)
                        Text(l.sub).font(sys(13)).foregroundColor(p.onSurfaceVariant).lineLimit(2).multilineTextAlignment(.leading)
                    }
                    Spacer(minLength: 0)
                    if l.done {
                        Image(systemName: "checkmark").font(.system(size: 13, weight: .bold)).foregroundColor(icon(l.key)).accessibilityHidden(true)
                    }
                }
                .padding(.horizontal, 8).padding(.vertical, 4)
                .frame(maxWidth: .infinity, minHeight: 48, alignment: .leading)
                .contentShape(Rectangle())
            }
            .buttonStyle(PressScale())
            .accessibilityElement(children: .combine)
            .accessibilityAddTraits(.isButton)
        }
    }

    private func symbol(_ key: String) -> String {
        switch key { case "prayers": return "building.columns"; case "quran": return "book"; default: return "sparkles" }
    }
}

private struct DayRingsView: View {
    let d: HomeState.YourDay
    let faint: Color
    let gold: Color
    let color: (String) -> Color
    let bloomed: () -> Void
    @State private var grown = UIAccessibility.isReduceMotionEnabled
    /// تفتّح النجمة: 0 برعم و1 مفتوحة
    @State private var bloom: CGFloat = 0
    private let still = UIAccessibility.isReduceMotionEnabled

    var body: some View {
        ZStack {
            ForEach(Array(d.rings.enumerated()), id: \.element.id) { i, r in
                let inset = 5 + CGFloat(i) * 14
                Circle().stroke(color(r.key).opacity(0.15), lineWidth: 10).padding(inset)
                Circle().trim(from: 0, to: grown ? CGFloat(min(max(r.value, 0), 1)) : 0)
                    .stroke(color(r.key), style: StrokeStyle(lineWidth: 10, lineCap: .round))
                    .rotationEffect(.degrees(-90))
                    .padding(inset)
                    // طرف الخط المدوّر نقطة حتى عند الصفر
                    .opacity(r.value > 0.002 ? 1 : 0)
                    .animation(still ? nil : .easeInOut(duration: 0.9).delay(Double(i) * 0.12), value: grown ? r.value : 0)
            }
            Star8().stroke(faint, lineWidth: 1.2).frame(width: 18, height: 18).opacity(d.complete && bloom >= 1 ? 0 : 1)
            if d.complete {
                Circle().fill(gold.opacity(0.3 * Double(1 - min(bloom, 1)))).frame(width: 22, height: 22).scaleEffect(1 + 1.6 * bloom)
                Star8().fill(gold).frame(width: 22, height: 22)
                    .rotationEffect(.degrees(45 * Double(1 - bloom)))
                    .scaleEffect(max(bloom, 0.001))
            }
        }
        // الحلقات تمتلئ مع عقارب الساعة في كل اللغات
        .environment(\.layoutDirection, .leftToRight)
        .onAppear { grown = true; open() }
        .onChange(of: d.complete) { _ in open() }
    }

    private func open() {
        guard d.complete else { bloom = 0; return }
        guard bloom == 0 else { return }
        if d.bloom { bloomed() }
        if still || !d.bloom { bloom = 1; return }
        withAnimation(.spring(response: 0.9, dampingFraction: 0.62).delay(0.9)) { bloom = 1 }
    }
}

// MARK: الأدوات والبطاقات

/// أدوات كل يوم في دوائر ملوّنة هادئة: الأذكار، والمسبحة، والقبلة، والمواقيت
private struct DailyRow: View {
    let tools: [HomeState.Tool]
    let p: HomePalette
    let dark: Bool
    let open: (String) -> Void

    private func tint(_ key: String) -> Color {
        let light: [String: UInt32] = ["adhkar": 0xDDEFE3, "tasbih": 0xF1EBDD, "qibla": 0xE9E3F3, "prayer": 0xFBE3E3]
        let deep: [String: UInt32] = ["adhkar": 0x26443A, "tasbih": 0x4A4232, "qibla": 0x3E3550, "prayer": 0x523234]
        let v = (dark ? deep[key] : light[key]) ?? 0xEEEEEE
        return Color(.sRGB, red: Double((v >> 16) & 0xFF) / 255, green: Double((v >> 8) & 0xFF) / 255, blue: Double(v & 0xFF) / 255, opacity: 1)
    }

    var body: some View {
        HStack(alignment: .top, spacing: 0) {
            ForEach(tools) { t in
                Button { open(t.key) } label: {
                    VStack(spacing: 6) {
                        Image(systemName: toolSymbol(t.key))
                            .font(.system(size: 24, weight: .regular))
                            .foregroundColor(p.primary)
                            .frame(width: 66, height: 66)
                            .background(Circle().fill(tint(t.key)))
                            .accessibilityHidden(true)
                        Text(t.name).font(sys(14, .medium)).foregroundColor(p.onSurface)
                            .multilineTextAlignment(.center).lineLimit(2).minimumScaleFactor(0.8).padding(.horizontal, 2)
                    }
                    .frame(maxWidth: .infinity)
                }
                .buttonStyle(PressScale(scale: 0.92))
            }
        }
    }
}

/// القرآن الكريم: متابعة القراءة من آخر موضع (ووضع التركيز)، أو البدء
private struct QuranCard: View {
    let q: HomeState.Quran
    let p: HomePalette
    let open: (String) -> Void

    var body: some View {
        Button { open(q.route) } label: {
            VStack(alignment: .leading, spacing: 12) {
                HStack(alignment: .center, spacing: 14) {
                    if q.kind == "start" {
                        Image(systemName: "book.fill")
                            .font(.system(size: 19)).foregroundColor(p.gold)
                            .frame(width: 46, height: 46)
                            .background(RoundedRectangle(cornerRadius: 14, style: .continuous).fill(Color.white.opacity(0.14)))
                            .accessibilityHidden(true)
                    }
                    VStack(alignment: .leading, spacing: 1) {
                        if q.kind == "start" {
                            Text(q.title).font(sys(16, .medium)).foregroundColor(.white)
                            Text(q.label).font(sys(14, .bold)).foregroundColor(p.gold)
                        } else {
                            Text(q.label).font(sys(14, .bold)).foregroundColor(p.gold)
                            Text(q.title).font(sys(16, .medium)).foregroundColor(.white)
                            Text(q.sub).font(sys(12)).foregroundColor(.white.opacity(0.8))
                        }
                    }
                    Spacer(minLength: 4)
                    Text(q.arabic).font(quranFont(26)).foregroundColor(.white).lineLimit(1)
                    if q.kind != "start" {
                        Image(systemName: "chevron.forward").font(.system(size: 15, weight: .semibold)).foregroundColor(.white.opacity(0.8)).accessibilityHidden(true)
                    }
                }
                if let label = q.focusLabel, let route = q.focusRoute {
                    Button { open(route) } label: {
                        HStack(spacing: 8) {
                            Image(systemName: "arrow.up.left.and.arrow.down.right").font(.system(size: 14, weight: .semibold)).foregroundColor(p.gold).accessibilityHidden(true)
                            Text(label).font(sys(14, .medium)).foregroundColor(.white).lineLimit(1)
                        }
                        .padding(.leading, 12).padding(.trailing, 14).padding(.vertical, 7)
                        .background(Capsule().fill(Color.white.opacity(0.14)))
                        .overlay(Capsule().strokeBorder(p.gold.opacity(0.55), lineWidth: 1))
                    }
                    .buttonStyle(PressScale(scale: 0.95))
                }
            }
            .padding(18)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(
                ZStack(alignment: .trailing) {
                    LinearGradient(colors: [p.hero1, p.hero2], startPoint: .topLeading, endPoint: .bottomTrailing)
                    StarEmblem(color: .white.opacity(0.07), radius: 60, stroke: 1).offset(x: 30)
                }
            )
            .clipShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
        }
        .buttonStyle(PressScale())
    }
}

/// آية اليوم بخط المصحف ومعناها؛ لمسها يفتح تفسيرها
private struct AyahCard: View {
    let a: HomeState.Ayah
    let s: HomeState
    let p: HomePalette
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            VStack(spacing: 10) {
                CardHead(symbol: "book", title: s.ayahTitle, more: s.tafsir, p: p)
                Text(a.text)
                    .font(quranFont(22)).foregroundColor(p.onSurface)
                    .multilineTextAlignment(.center).lineLimit(6).lineSpacing(6)
                    .frame(maxWidth: .infinity)
                    .environment(\.layoutDirection, .rightToLeft)
                Text(a.ref).font(sys(12, .medium)).foregroundColor(p.onSurfaceVariant)
            }
            .padding(18)
            .background(RoundedRectangle(cornerRadius: 22, style: .continuous).fill(p.surface))
            .overlay(RoundedRectangle(cornerRadius: 22, style: .continuous).strokeBorder(p.outlineVariant.opacity(0.6), lineWidth: 1))
        }
        .buttonStyle(PressScale(scale: 0.98))
    }
}

/// حديث اليوم: طرفه بالعربية وترجمته بلغة الواجهة؛ لمسه يفتح الحديث وشرحه
private struct HadithCard: View {
    let h: HomeState.Hadith
    let s: HomeState
    let p: HomePalette
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            VStack(spacing: 6) {
                CardHead(symbol: "quote.opening", title: s.hadithTitle, more: s.explanation, p: p).padding(.bottom, 4)
                Text("«\(h.ar)»")
                    .font(sys(16, .medium)).foregroundColor(p.onSurface)
                    .multilineTextAlignment(.center).lineLimit(4).lineSpacing(8)
                    .frame(maxWidth: .infinity)
                    .environment(\.layoutDirection, .rightToLeft)
                if let tr = h.tr {
                    Text(tr).font(sys(14)).foregroundColor(p.onSurfaceVariant)
                        .multilineTextAlignment(.center).lineLimit(3).frame(maxWidth: .infinity)
                }
                if !h.meta.isEmpty {
                    Text(h.meta).font(sys(12, .medium)).foregroundColor(p.onSurfaceVariant).lineLimit(1)
                }
            }
            .padding(18)
            .background(RoundedRectangle(cornerRadius: 22, style: .continuous).fill(p.surface))
            .overlay(RoundedRectangle(cornerRadius: 22, style: .continuous).strokeBorder(p.outlineVariant.opacity(0.6), lineWidth: 1))
        }
        .buttonStyle(PressScale(scale: 0.98))
    }
}

private struct CardHead: View {
    let symbol: String
    let title: String
    let more: String
    let p: HomePalette
    var body: some View {
        HStack(spacing: 8) {
            Image(systemName: symbol).font(.system(size: 15, weight: .semibold)).foregroundColor(p.gold).accessibilityHidden(true)
            Text(title).font(sys(14, .bold)).foregroundColor(p.primary)
            Spacer(minLength: 8)
            Text(more).font(sys(14, .bold)).foregroundColor(p.goldDeep)
        }
    }
}
