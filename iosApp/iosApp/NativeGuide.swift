import SwiftUI
import UIKit
import Shared

/// دليل التطبيق بواجهة النظام (SwiftUI) بطراز الرئيسية: شريط علوي بزر الرجوع، وترويسة بتدرج لون التطبيق ونجمته،
/// وشريط ما جُرِّب من الميزات، وبطاقة «حدّد موقعك» ما دام غير محدد، وبطاقة الجديد، ثم بطاقات الميزات بأقسامها:
/// لكل ميزة مربع أيقونة بإطار ذهبي وعنوانها ووصفها وزر «جرّبها» يفتح شاشتها، وما لا شاشة له يفتح ورقة بخطواته
/// — كما في GuideScreen.kt. البيانات والتقدم وطلب الموقع في Kotlin (NativeGuide.ios.kt).
enum NativeGuideScreen {
    static func install() {
        NativeGuide.shared.attach { session in GuideHostController(session: session) }
    }
}

final class GuideHostController: UIHostingController<GuideRoot> {
    init(session: NativeGuideSession) {
        let model = GuideModel(session: session)
        super.init(rootView: GuideRoot(model: model))
        view.backgroundColor = .clear
        model.onStyle = { [weak self] dark, rtl in self?.applyAppStyle(dark: dark, rtl: rtl) }
        if let s = model.state { applyAppStyle(dark: s.dark, rtl: s.rtl) }
        // الهوامش من Kotlin (شريط الحالة) لا من المنطقة الآمنة لهذا المتحكم
        if #available(iOS 16.4, *) { safeAreaRegions = [] }
    }

    @MainActor required dynamic init?(coder aDecoder: NSCoder) { fatalError() }
}

// MARK: - الحالة

struct GuideState: Decodable {
    struct Step: Decodable { let icon, text: String }
    /// screen: للميزة شاشة يفتحها «جرّبها»، وإلا فـ steps خطوات ورقتها
    struct Feature: Decodable, Identifiable {
        let key, title, desc: String
        let tried, new, screen: Bool
        let steps: [Step]
        var id: String { key }
    }
    struct Section: Decodable, Identifiable {
        let key, title: String
        let features: [Feature]
        var id: String { key }
    }

    let rtl, dark: Bool
    let top, bottom, start, end, lead: Double
    let back, title, subtitle: String
    let progress: String
    let done, total: Int
    let tryLabel, triedLabel, newLabel, gotIt: String
    let showLocation, locating: Bool
    let locTitle, locBody, useMyLocation, locatingText, pickCity: String
    let whatsNew: String
    let news: [Feature]
    let sections: [Section]
    let c: HomeState.Colors

    static func decode(_ json: String) -> GuideState? {
        guard !json.isEmpty, let data = json.data(using: .utf8) else { return nil }
        return try? JSONDecoder().decode(GuideState.self, from: data)
    }
}

final class GuideModel: ObservableObject {
    let session: NativeGuideSession
    @Published private(set) var state: GuideState? { didSet { if let s = state { onStyle?(s.dark, s.rtl) } } }
    var onStyle: ((Bool, Bool) -> Void)?
    private var token: NSObjectProtocol?

    init(session: NativeGuideSession) {
        self.session = session
        state = GuideState.decode(session.state)
        token = NotificationCenter.default.addObserver(forName: Notification.Name("MizanGuideState"), object: session, queue: .main) { [weak self] _ in
            guard let self = self, let s = GuideState.decode(self.session.state) else { return }
            self.state = s
        }
    }

    deinit { if let t = token { NotificationCenter.default.removeObserver(t) } }

    /// «جرّبها»: Kotlin يعلّمها مجرَّبة ويفتح شاشتها إن كان لها شاشة
    func tryFeature(_ key: String) { session.act(key: "try", value: key) }
    func locate() { session.act(key: "locate", value: "") }
    func pickCity() { session.act(key: "city", value: "") }
    func back() { session.act(key: "back", value: "") }
}

/// أيقونات الميزات (featureIcon في GuideScreen.kt) برموز النظام
private func guideFeatureSymbol(_ key: String) -> String {
    switch key {
    case "prayer": return "clock.fill"
    case "endAlerts": return "alarm.fill"
    case "qibla": return "safari.fill"
    case "mosques": return "mappin.and.ellipse"
    case "fasting": return "moon.stars.fill"
    case "prayerlog": return "checkmark.circle.fill"
    case "mushaf": return "book.fill"
    case "goPage": return "doc.text.magnifyingglass"
    case "tafsirs": return "books.vertical.fill"
    case "khatma": return "checkmark.seal.fill"
    case "reflections": return "square.and.pencil"
    case "memorize": return "brain.head.profile"
    case "adhkar": return "sparkles"
    case "tasbih": return "hand.tap.fill"
    case "hadith": return "quote.bubble.fill"
    case "calculators": return "plus.slash.minus"
    case "kids": return kidsSymbol()
    case "widgets": return "square.grid.2x2.fill"
    case "spotlight": return "magnifyingglass"
    case "backup": return "icloud.fill"
    case "share": return "square.and.arrow.up"
    default: return "star.fill"
    }
}

/// أيقونات خطوات الورقة (guideStepIcons في GuideTour.kt)
private func guideStepSymbol(_ key: String) -> String {
    switch key {
    case "touch": return "hand.point.up.left.fill"
    case "add": return "plus.circle.fill"
    case "lock": return "lock.fill"
    case "grid": return "square.grid.2x2.fill"
    case "drag": return "hand.draw.fill"
    case "list": return "list.bullet"
    case "search": return "magnifyingglass"
    case "type": return "keyboard"
    case "open": return "arrow.up.forward.app.fill"
    case "book": return "book.fill"
    case "share": return "square.and.arrow.up"
    case "palette": return "paintpalette.fill"
    default: return "star.fill"
    }
}

/// لون النص على الذهبي (0xFF1E1A14 في Compose)
private let guideInk = Color(.sRGB, red: 0x1E / 255.0, green: 0x1A / 255.0, blue: 0x14 / 255.0, opacity: 1)

private struct GuideHeaderKey: PreferenceKey {
    static var defaultValue: CGFloat = .greatestFiniteMagnitude
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) { value = nextValue() }
}

// MARK: - الشاشة

struct GuideRoot: View {
    @ObservedObject var model: GuideModel
    var body: some View {
        Group {
            if let s = model.state { GuideView(s: s, p: HomePalette(s.c), model: model) } else { Color.clear }
        }
        .ignoresSafeArea()
    }
}

struct GuideView: View {
    let s: GuideState
    let p: HomePalette
    let model: GuideModel
    /// شفافية الشريط العلوي: 0 والصفحة في أعلاها، و1 حين يمر طرف الترويسة السفلي تحته (GlassTopBar)
    @State private var glass: Double = 0
    /// الميزة التي تُعرض خطواتها في الورقة (لما لا شاشة له)
    @State private var howTo: GuideState.Feature?

    private func track(_ headerBottom: CGFloat) {
        let bar = CGFloat(s.top) + 52, ramp: CGFloat = 36
        let g = Double(min(max((bar + ramp - headerBottom) / ramp, 0), 1))
        if g != glass { glass = g }
    }

    /// «جرّبها» وحبوب الجديد: Kotlin يعلّمها ويفتح شاشتها، وما لا شاشة له تُعرض خطواته هنا
    private func tryIt(_ f: GuideState.Feature) {
        model.tryFeature(f.key)
        if !f.screen { howTo = f }
    }

    var body: some View {
        ZStack(alignment: .top) {
            p.background
            ScrollView(.vertical, showsIndicators: false) {
                VStack(spacing: 0) {
                    GuideHeader(s: s, p: p)
                        .background(GeometryReader { g in
                            Color.clear.preference(key: GuideHeaderKey.self, value: g.frame(in: .named("guide")).maxY)
                        })
                    // بلا LazyVStack: بطاقة الموقع وأزرارها تبقى حية وإن مُرِّرت الصفحة
                    VStack(alignment: .leading, spacing: 14) {
                        GuideProgressCard(s: s, p: p)
                        if s.showLocation {
                            GuideLocationCard(s: s, p: p, model: model)
                                .transition(.opacity)
                        }
                        if !s.news.isEmpty {
                            GuideNewsCard(s: s, p: p) { tryIt($0) }
                        }
                        ForEach(s.sections) { sec in
                            Text(sec.title)
                                .font(sys(13, .semibold)).foregroundColor(p.onSurfaceVariant)
                                .padding(.horizontal, 12).padding(.top, 6)
                                .accessibilityAddTraits(.isHeader)
                            ForEach(sec.features) { f in
                                GuideFeatureCard(f: f, s: s, p: p) { tryIt(f) }
                            }
                        }
                    }
                    .animation(UIAccessibility.isReduceMotionEnabled ? nil : .easeInOut(duration: 0.25), value: s.showLocation)
                    .padding(.leading, CGFloat(s.start))
                    .padding(.trailing, CGFloat(s.end))
                }
                .padding(.bottom, CGFloat(s.bottom))
            }
            .coordinateSpace(name: "guide")
            .onPreferenceChange(GuideHeaderKey.self) { track($0) }
            GuideTopBar(s: s, p: p, amount: glass) { model.back() }
        }
        .environment(\.layoutDirection, s.rtl ? .rightToLeft : .leftToRight)
        .environment(\.colorScheme, s.dark ? .dark : .light)
        .sheet(item: $howTo) { f in
            GuideHowToSheet(f: f, s: s, p: p) { howTo = nil }
                .environment(\.layoutDirection, s.rtl ? .rightToLeft : .leftToRight)
                .environment(\.colorScheme, s.dark ? .dark : .light)
        }
    }
}

/// بطاقة بيضاء بزوايا 22 وحد رفيع (كبطاقات التراخيص والإعدادات)
private struct GuideCardBackground: ViewModifier {
    let p: HomePalette
    func body(content: Content) -> some View {
        content
            .padding(16)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(RoundedRectangle(cornerRadius: 22, style: .continuous).fill(p.surface).shadow(color: .black.opacity(0.04), radius: 3, y: 1))
            .overlay(RoundedRectangle(cornerRadius: 22, style: .continuous).strokeBorder(p.outlineVariant.opacity(0.8), lineWidth: 1))
    }
}

/// مربع الأيقونة بإطار ذهبي رفيع
private struct GuideTile: View {
    let symbol: String
    let p: HomePalette
    var size: CGFloat = 46
    var body: some View {
        let shape = RoundedRectangle(cornerRadius: size * 0.3, style: .continuous)
        Image(systemName: symbol)
            .font(.system(size: size * 0.4, weight: .semibold)).foregroundColor(p.primary)
            .frame(width: size, height: size)
            .background(shape.fill(p.gold.opacity(0.14)))
            .overlay(shape.strokeBorder(p.gold.opacity(0.6), lineWidth: 1))
            .accessibilityHidden(true)
    }
}

/// شارة «جديد» ذهبية صغيرة
private struct GuideNewBadge: View {
    let label: String
    let p: HomePalette
    var body: some View {
        Text(label)
            .font(sys(11, .bold)).foregroundColor(guideInk)
            .padding(.horizontal, 8).padding(.vertical, 2)
            .background(Capsule().fill(p.gold))
            .fixedSize()
    }
}

/// «جرّبت 3 من 19» وشريط ذهبي يمتلئ
private struct GuideProgressCard: View {
    let s: GuideState
    let p: HomePalette
    var body: some View {
        let frac = s.total > 0 ? CGFloat(s.done) / CGFloat(s.total) : 0
        VStack(alignment: .leading, spacing: 10) {
            Text(s.progress).font(sys(15, .bold)).foregroundColor(p.onSurface)
            GeometryReader { g in
                ZStack(alignment: .leading) {
                    Capsule().fill(p.outlineVariant.opacity(0.5))
                    Capsule().fill(p.gold).frame(width: max(0, g.size.width * frac))
                }
            }
            .frame(height: 8)
            .animation(UIAccessibility.isReduceMotionEnabled ? nil : .easeOut(duration: 0.6), value: s.done)
            .accessibilityHidden(true)
        }
        .modifier(GuideCardBackground(p: p))
        .accessibilityElement(children: .combine)
    }
}

/// حدّد موقعك: «استعمل موقعي» (الإذن والتحديد في Kotlin كما في الترحيب) و«اختر مدينة» (قائمة المدن)
private struct GuideLocationCard: View {
    let s: GuideState
    let p: HomePalette
    let model: GuideModel
    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(spacing: 12) {
                GuideTile(symbol: "mappin.and.ellipse", p: p)
                Text(s.locTitle).font(sys(16, .bold)).foregroundColor(p.onSurface)
                    .fixedSize(horizontal: false, vertical: true)
                Spacer(minLength: 0)
            }
            Text(s.locBody).font(sys(13)).foregroundColor(p.onSurfaceVariant)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 8)
            VStack(spacing: 10) {
                Button(action: model.locate) {
                    HStack(spacing: 8) {
                        if s.locating {
                            ProgressView().progressViewStyle(CircularProgressViewStyle(tint: .white))
                        } else {
                            Image(systemName: "location.fill").font(.system(size: 16, weight: .semibold))
                        }
                        Text(s.locating ? s.locatingText : s.useMyLocation).font(sys(15, .bold))
                    }
                    .foregroundColor(.white)
                    .frame(maxWidth: .infinity, minHeight: 48)
                    .background(Capsule().fill(p.primary.opacity(s.locating ? 0.6 : 1)))
                }
                .buttonStyle(PressScale())
                .disabled(s.locating)
                Button(action: model.pickCity) {
                    HStack(spacing: 8) {
                        Image(systemName: "building.2.fill").font(.system(size: 16, weight: .semibold))
                        Text(s.pickCity).font(sys(15, .medium))
                    }
                    .foregroundColor(p.primary)
                    .frame(maxWidth: .infinity, minHeight: 48)
                    .overlay(Capsule().strokeBorder(p.outlineVariant, lineWidth: 1))
                    .contentShape(Capsule())
                }
                .buttonStyle(PressScale())
            }
            .padding(.top, 14)
        }
        .modifier(GuideCardBackground(p: p))
    }
}

/// الجديد في ميزان: حبوب بأسماء الميزات الأحدث، كل حبة تفتح ميزتها كما يفعل «جرّبها»
private struct GuideNewsCard: View {
    let s: GuideState
    let p: HomePalette
    let action: (GuideState.Feature) -> Void
    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 8) {
                Image(systemName: "sparkles").font(.system(size: 17, weight: .semibold)).foregroundColor(p.gold)
                    .accessibilityHidden(true)
                Text(s.whatsNew).font(sys(16, .bold)).foregroundColor(p.onSurface)
                    .accessibilityAddTraits(.isHeader)
                Spacer(minLength: 0)
                GuideNewBadge(label: s.newLabel, p: p)
            }
            // حبتان في كل صف (لا FlowLayout قبل iOS 16)
            let rows = stride(from: 0, to: s.news.count, by: 2).map { Array(s.news[$0..<min($0 + 2, s.news.count)]) }
            VStack(alignment: .leading, spacing: 8) {
                ForEach(Array(rows.enumerated()), id: \.offset) { _, row in
                    HStack(spacing: 8) {
                        ForEach(row) { f in
                            Button { action(f) } label: {
                                HStack(spacing: 6) {
                                    Image(systemName: f.tried ? "checkmark.circle.fill" : guideFeatureSymbol(f.key))
                                        .font(.system(size: 13, weight: .semibold)).foregroundColor(p.primary)
                                    Text(f.title).font(sys(13, .semibold)).foregroundColor(p.onSurface).lineLimit(1)
                                        .minimumScaleFactor(0.85)
                                }
                                .padding(.horizontal, 12)
                                .frame(maxWidth: .infinity, minHeight: 36)
                                .background(Capsule().fill(f.tried ? p.primary.opacity(0.10) : p.gold.opacity(0.14)))
                                .overlay(Capsule().strokeBorder(f.tried ? p.primary.opacity(0.3) : p.gold.opacity(0.55), lineWidth: 1))
                                .contentShape(Capsule())
                            }
                            .buttonStyle(PressScale(scale: 0.94))
                        }
                        if row.count < 2 { Color.clear.frame(maxWidth: .infinity, minHeight: 36) }
                    }
                }
            }
        }
        .modifier(GuideCardBackground(p: p))
    }
}

/// بطاقة ميزة: المربع الذهبي، والعنوان (وشارة «جديد» أو علامة الصح بعد التجربة)، وسطر الوصف، وزر «جرّبها»
private struct GuideFeatureCard: View {
    let f: GuideState.Feature
    let s: GuideState
    let p: HomePalette
    let action: () -> Void
    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(alignment: .top, spacing: 12) {
                GuideTile(symbol: guideFeatureSymbol(f.key), p: p)
                VStack(alignment: .leading, spacing: 3) {
                    HStack(spacing: 6) {
                        Text(f.title).font(sys(16, .bold)).foregroundColor(p.onSurface)
                            .lineLimit(2).fixedSize(horizontal: false, vertical: true)
                            .accessibilityAddTraits(.isHeader)
                        if f.new && !f.tried { GuideNewBadge(label: s.newLabel, p: p) }
                        if f.tried {
                            Image(systemName: "checkmark.circle.fill")
                                .font(.system(size: 18)).foregroundColor(p.primary)
                                .transition(.scale.combined(with: .opacity))
                                .accessibilityLabel(s.triedLabel)
                        }
                    }
                    Text(f.desc).font(sys(13)).foregroundColor(p.onSurfaceVariant)
                        .fixedSize(horizontal: false, vertical: true)
                }
                Spacer(minLength: 0)
            }
            HStack {
                Spacer(minLength: 0)
                Button(action: action) {
                    Text(s.tryLabel)
                        .font(sys(14, .bold)).foregroundColor(guideInk).lineLimit(1)
                        .padding(.horizontal, 22)
                        .frame(minHeight: 40)
                        .background(Capsule().fill(p.gold))
                }
                .buttonStyle(PressScale())
                .accessibilityLabel(s.tryLabel)
                .accessibilityHint(f.title)
            }
        }
        .animation(UIAccessibility.isReduceMotionEnabled ? nil : .spring(response: 0.35, dampingFraction: 0.6), value: f.tried)
        .modifier(GuideCardBackground(p: p))
    }
}

/// ورقة «كيف؟» لما لا شاشة له: خطوتان أو ثلاث، لكل خطوة رقمها وأيقونة بسيطة ونصها، ثم «فهمت»
private struct GuideHowToSheet: View {
    let f: GuideState.Feature
    let s: GuideState
    let p: HomePalette
    let onClose: () -> Void
    var body: some View {
        ScrollView(.vertical, showsIndicators: false) {
            VStack(alignment: .leading, spacing: 16) {
                HStack(spacing: 12) {
                    GuideTile(symbol: guideFeatureSymbol(f.key), p: p, size: 40)
                    Text(f.title).font(sys(18, .bold)).foregroundColor(p.onSurface)
                        .fixedSize(horizontal: false, vertical: true)
                        .accessibilityAddTraits(.isHeader)
                    Spacer(minLength: 0)
                }
                VStack(alignment: .leading, spacing: 14) {
                    ForEach(Array(f.steps.enumerated()), id: \.offset) { i, step in
                        HStack(spacing: 10) {
                            // رقم الخطوة في دائرة ذهبية
                            Text("\(i + 1)").font(sys(13, .bold)).foregroundColor(guideInk)
                                .frame(width: 26, height: 26)
                                .background(Circle().fill(p.gold))
                                .environment(\.layoutDirection, .leftToRight)
                                .accessibilityHidden(true)
                            GuideTile(symbol: guideStepSymbol(step.icon), p: p, size: 36)
                            Text(step.text).font(sys(15)).foregroundColor(p.onSurface)
                                .fixedSize(horizontal: false, vertical: true)
                            Spacer(minLength: 0)
                        }
                        .accessibilityElement(children: .combine)
                    }
                }
                .modifier(GuideCardBackground(p: p))
                Button(action: onClose) {
                    Text(s.gotIt).font(sys(16, .bold)).foregroundColor(guideInk)
                        .frame(maxWidth: .infinity, minHeight: 48)
                        .background(Capsule().fill(p.gold))
                }
                .buttonStyle(PressScale())
            }
            .padding(.horizontal, 22)
            .padding(.top, 26)
            .padding(.bottom, 18)
        }
        .background(p.background.ignoresSafeArea())
        .modifier(GuideHalfSheet())
    }
}

/// نصف الشاشة في iOS 16 فما بعد (وقبله ورقة كاملة)
private struct GuideHalfSheet: ViewModifier {
    func body(content: Content) -> some View {
        if #available(iOS 16.0, *) {
            content.presentationDetents([.medium, .large]).presentationDragIndicator(.visible)
        } else {
            content
        }
    }
}

/// ترويسة الصفحة بطراز ترويسة الرئيسية تحت الشريط العلوي: تدرج من لون التطبيق الفاتح، ونجمة باهتة، والأيقونة والعنوان
private struct GuideHeader: View {
    let s: GuideState
    let p: HomePalette
    var body: some View {
        HStack(spacing: 12) {
            Image(systemName: "safari.fill")
                .font(.system(size: 20, weight: .semibold)).foregroundColor(p.primary)
                .frame(width: 46, height: 46)
                .background(RoundedRectangle(cornerRadius: 14, style: .continuous).fill(p.surface.opacity(0.85)).shadow(color: .black.opacity(0.08), radius: 3, y: 1))
                .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 1) {
                Text(s.title).font(sys(28, .heavy)).foregroundColor(p.primary).lineLimit(2).minimumScaleFactor(0.8)
                Text(s.subtitle).font(sys(14)).foregroundColor(p.onSurfaceVariant).lineLimit(2)
            }
            Spacer(minLength: 0)
        }
        .padding(.leading, CGFloat(s.start) + 4)
        .padding(.trailing, CGFloat(s.end) + 4)
        .padding(.top, CGFloat(s.top) + 56)
        .padding(.bottom, 16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            ZStack(alignment: s.rtl ? .topTrailing : .topLeading) {
                GeometryReader { g in
                    VStack(spacing: 0) {
                        p.primaryContainer.frame(height: 800)
                        LinearGradient(colors: [p.primaryContainer, p.primaryContainer.opacity(0.55), p.background], startPoint: .top, endPoint: .bottom)
                            .frame(height: g.size.height)
                    }
                    .offset(y: -800)
                }
                StarEmblem(color: p.primary.opacity(0.07), radius: 150, stroke: 1.7)
                    .offset(x: s.rtl ? 220 : -220, y: -190)
            }
            .environment(\.layoutDirection, .leftToRight)
            .allowsHitTesting(false)
        )
        .accessibilityElement(children: .combine)
        .accessibilityAddTraits(.isHeader)
    }
}

/// الشريط العلوي الثابت: زر الرجوع دائماً، وزجاج وعنوان صغير حين تمر الترويسة تحته
private struct GuideTopBar: View {
    let s: GuideState
    let p: HomePalette
    let amount: Double
    let onBack: () -> Void

    var body: some View {
        let t = min(max((amount - 0.4) / 0.6, 0), 1)
        ZStack {
            Text(s.title)
                .font(sys(16, .medium)).foregroundColor(p.onSurface).lineLimit(1)
                .padding(.horizontal, 60)
                .opacity(t)
                .offset(y: CGFloat(1 - t) * 6)
                .accessibilityHidden(true)
            HStack(spacing: 0) {
                Button(action: onBack) {
                    Image(systemName: "chevron.backward")
                        .font(.system(size: 18, weight: .semibold)).foregroundColor(p.primary)
                        .frame(width: 44, height: 44)
                        .background(
                            ZStack {
                                Circle().fill(p.surface.opacity(0.85 * (1 - amount)))
                                    .shadow(color: .black.opacity(0.08 * (1 - amount)), radius: 3, y: 1)
                                Circle().fill(p.onSurface.opacity(0.06 * amount))
                            }
                        )
                }
                .buttonStyle(PressScale(scale: 0.88))
                .accessibilityLabel(s.back)
                Spacer(minLength: 0)
            }
            .padding(.leading, 10)
        }
        .frame(height: 52)
        .padding(.leading, CGFloat(s.lead))
        .padding(.top, CGFloat(s.top))
        .frame(maxWidth: .infinity)
        .background(
            Rectangle().fill(.ultraThinMaterial)
                .overlay(Rectangle().fill(p.outlineVariant.opacity(0.8)).frame(height: 1), alignment: .bottom)
                .opacity(amount)
                .allowsHitTesting(false)
        )
    }
}
