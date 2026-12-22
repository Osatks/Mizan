import SwiftUI
import UIKit
import Shared

/// سجل الصلاة بواجهة النظام (SwiftUI) بطراز متابعة الصيام (NativeFasting.swift): بطاقة اليوم بتدرج لون التطبيق وفيها حلقة
/// بخمسة أقواس حول نجمة ثمانية تُضاء حين يكتمل اليوم، والصلوات الخمس تُسجَّل بلمسة وتُختار حالها من القائمة أو بضغطة مطولة،
/// والتقدّم في آخر سبعة أيام (نجوم صغيرة) وفي الشهر (حلقة لكل يوم)، والقضاء — كما في PrayerLogScreen.kt.
/// الحالة كلها من Kotlin (NativePrayerLog.ios.kt) مع الإشعار MizanPrayerLogState، وكل لمس يعود إليه.
/// لغة الألوان: لون التطبيق لما صُلّي في وقته، والذهبي للجماعة، والمفرّغ لما بعد الوقت، والمحايد لما سوى ذلك (لا أحمر).
enum NativePrayerLogScreen {
    static func install() {
        NativePrayerLog.shared.attach { session in PrayerLogScreenHost(session: session) }
    }
}

final class PrayerLogScreenHost: UIHostingController<PrayerLogScreenRoot> {
    init(session: NativePrayerLogSession) {
        let model = PrayerLogScreenModel(session: session)
        super.init(rootView: PrayerLogScreenRoot(model: model))
        view.backgroundColor = .clear
        model.onStyle = { [weak self] dark, rtl in self?.applyAppStyle(dark: dark, rtl: rtl) }
        if let s = model.state { applyAppStyle(dark: s.dark, rtl: s.rtl) }
        if #available(iOS 16.4, *) { safeAreaRegions = [] }
    }

    @MainActor required dynamic init?(coder aDecoder: NSCoder) { fatalError() }
}

// MARK: - الحالة

struct PrayerLogScreenState: Decodable {
    /// خيار في قائمة الصلاة: رمز الحال (PrayerMark.code) واسمها
    struct Option: Decodable, Identifiable { let code, label: String; var id: String { code } }
    struct Row: Decodable, Identifiable {
        let key, name, mark, state: String
        let time: String?
        let entered: Bool
        let options: [Option]
        var id: String { key }
    }
    /// اليوم المعروض: marks رموز الصلوات الخمس بترتيبها، وshape: ‏empty أو partial أو full أو excused
    struct Day: Decodable {
        let epoch, done: Int
        let title, hijri, shape, marks, status: String
        let isToday, canPrev, canNext, excused, canExcuse: Bool
        let rows: [Row]
        let hint: String?
    }
    struct Intro: Decodable { let title, body: String }
    struct Cell: Decodable, Identifiable {
        let epoch, n: Int
        let weekday, marks, shape, label, state: String
        let future, selected, today: Bool
        var id: Int { epoch }
    }
    struct Tile: Decodable { let value, label: String }
    struct Progress: Decodable {
        let title, view, weekLabel, monthLabel, monthTitle, prevMonth, nextMonth: String
        let monthId, lead: Int
        let canBack, canForward: Bool
        let weekdays, prayers: [String]
        let days: [Cell]
        let onTime, jamaah, late, partial, full, excused: String
        let empty: String?
        let tiles: [Tile]
    }
    struct QadaItem: Decodable, Identifiable { let key, name: String; let count: Int; var id: String { key } }
    struct Qada: Decodable {
        let title, left, auto, done: String
        let total, max: Int
        let plan: String?
        let items: [QadaItem]
    }

    let rtl, dark, wide, canBack: Bool
    let top, bottom, start, end, lead: Double
    let back, title, subtitle: String
    let prevDay, nextDay, todayLabel, todayPrayers, optionsLabel: String
    let excuseDay, excuseUndo, excuseDesc: String
    let day: Day
    let intro: Intro?
    let progress: Progress
    let qada: Qada
    let c: HomeState.Colors
    let onPrimary: String

    static func decode(_ json: String) -> PrayerLogScreenState? {
        guard !json.isEmpty, let data = json.data(using: .utf8) else { return nil }
        return try? JSONDecoder().decode(PrayerLogScreenState.self, from: data)
    }
}

/// رموز صلوات يوم من نصها ("pj0m0")
private func plogMarks(_ text: String) -> [String] { text.map { String($0) } }

/// صُلّيت: في وقتها أو في جماعة أو بعده (PrayerMark.done)
private func plogDone(_ mark: String) -> Bool { mark == "p" || mark == "j" || mark == "l" }

/// اهتزاز التسجيل: تأكيد حين يكتمل اليوم، ونقرة حين تُسجَّل صلاة، وأخف منها حين تُرفع (كما في PrayerLogUi.kt)
func prayerLogHaptic(marked: Bool, dayFull: Bool) {
    if marked && dayFull {
        UINotificationFeedbackGenerator().notificationOccurred(.success)
    } else {
        UIImpactFeedbackGenerator(style: marked ? .rigid : .soft).impactOccurred()
    }
}

final class PrayerLogScreenModel: ObservableObject {
    let session: NativePrayerLogSession
    @Published private(set) var state: PrayerLogScreenState? { didSet { if let s = state { onStyle?(s.dark, s.rtl) } } }
    var onStyle: ((Bool, Bool) -> Void)?
    private var token: NSObjectProtocol?
    private var activeToken: NSObjectProtocol?
    private let tick = UISelectionFeedbackGenerator()

    init(session: NativePrayerLogSession) {
        self.session = session
        state = PrayerLogScreenState.decode(session.state)
        token = NotificationCenter.default.addObserver(forName: Notification.Name("MizanPrayerLogState"), object: session, queue: .main) { [weak self] _ in
            guard let self = self, let s = PrayerLogScreenState.decode(self.session.state) else { return }
            self.state = s
        }
        // بعد نوم الجهاز: مؤقّت الدقيقة في Kotlin متأخر، فتُطلب الحال الآن (اليوم وما دخل وقته)
        activeToken = NotificationCenter.default.addObserver(forName: UIApplication.didBecomeActiveNotification, object: nil, queue: .main) { [weak self] _ in
            self?.session.refresh()
        }
        tick.prepare()
    }

    deinit {
        if let t = token { NotificationCenter.default.removeObserver(t) }
        if let t = activeToken { NotificationCenter.default.removeObserver(t) }
    }

    /// يرسل إلى Kotlin بعد رسم اللمسة (كما في المسبحة)
    private func later(_ work: @escaping (NativePrayerLogSession) -> Void) {
        let session = self.session
        DispatchQueue.main.async { work(session) }
    }

    func back() { session.back() }
    func show(_ epoch: Int) { tick.selectionChanged(); session.show(day: Int32(epoch)) }
    func view(_ key: String) { session.view(key: key) }
    func month(_ delta: Int) { tick.selectionChanged(); session.month(delta: Int32(delta)) }

    /// هل يكتمل اليوم بتسجيل هذه الصلاة
    private func completes(_ d: PrayerLogScreenState.Day, _ key: String) -> Bool {
        d.rows.allSatisfy { $0.key == key || plogDone($0.mark) || $0.mark == "e" }
    }

    func toggle(_ d: PrayerLogScreenState.Day, _ row: PrayerLogScreenState.Row) {
        prayerLogHaptic(marked: row.mark == "0", dayFull: completes(d, row.key))
        later { $0.toggle(day: Int32(d.epoch), key: row.key) }
    }

    func mark(_ d: PrayerLogScreenState.Day, _ row: PrayerLogScreenState.Row, _ code: String) {
        guard code != row.mark else { return }
        prayerLogHaptic(marked: code != "0", dayFull: plogDone(code) && completes(d, row.key))
        later { $0.mark(day: Int32(d.epoch), key: row.key, code: code) }
    }

    func excuse(_ d: PrayerLogScreenState.Day, _ on: Bool) {
        prayerLogHaptic(marked: on, dayFull: false)
        later { $0.excuse(day: Int32(d.epoch), on: on) }
    }

    func setQada(_ key: String, _ value: Int, current: Int) {
        tick.selectionChanged()
        if value > current { later { $0.qadaPlus(key: key) } } else if value < current { later { $0.qadaDone(key: key) } }
    }

    func madeUp(_ key: String) {
        UINotificationFeedbackGenerator().notificationOccurred(.success)
        later { $0.qadaDone(key: key) }
    }
}

// MARK: - الشاشة

struct PrayerLogScreenRoot: View {
    @ObservedObject var model: PrayerLogScreenModel
    var body: some View {
        Group {
            if let s = model.state { PrayerLogScreenView(s: s, p: HomePalette(s.c), model: model) } else { Color.clear }
        }
        .ignoresSafeArea()
    }
}

private struct PlogHeaderBottomKey: PreferenceKey {
    static var defaultValue: CGFloat = .greatestFiniteMagnitude
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) { value = nextValue() }
}

struct PrayerLogScreenView: View {
    let s: PrayerLogScreenState
    let p: HomePalette
    @ObservedObject var model: PrayerLogScreenModel
    @State private var glass: Double = 0

    private func track(_ headerBottom: CGFloat) {
        let g = qiblaTasbihGlass(top: CGFloat(s.top), headerBottom: headerBottom)
        if g != glass { glass = g }
    }

    var body: some View {
        ZStack(alignment: .top) {
            p.background
            ScrollViewReader { proxy in
                ScrollView(.vertical, showsIndicators: false) {
                    VStack(spacing: 0) {
                        QiblaTasbihHeader(title: s.title, subtitle: s.subtitle, symbol: "checkmark.circle.fill",
                                          top: CGFloat(s.top), start: CGFloat(s.start), end: CGFloat(s.end), rtl: s.rtl, p: p)
                            .background(GeometryReader { g in
                                Color.clear.preference(key: PlogHeaderBottomKey.self, value: g.frame(in: .named("prayerlog")).maxY)
                            })
                            .id("plog-top")
                        content(proxy)
                            .padding(.leading, CGFloat(s.start))
                            .padding(.trailing, CGFloat(s.end))
                    }
                    .padding(.bottom, CGFloat(s.bottom))
                }
                .coordinateSpace(name: "prayerlog")
                .onPreferenceChange(PlogHeaderBottomKey.self) { track($0) }
            }
            QiblaTasbihTopBar(title: s.title, back: s.back, canBack: s.canBack, top: CGFloat(s.top), lead: CGFloat(s.lead),
                              p: p, amount: glass) { model.back() }
        }
        .environment(\.layoutDirection, s.rtl ? .rightToLeft : .leftToRight)
        .environment(\.colorScheme, s.dark ? .dark : .light)
    }

    /// يوم من الشبكة يُفتح في بطاقة اليوم أعلى الصفحة
    private func open(_ epoch: Int, _ proxy: ScrollViewProxy) {
        model.show(epoch)
        if UIAccessibility.isReduceMotionEnabled { proxy.scrollTo("plog-top", anchor: .top) }
        else { withAnimation(.easeInOut(duration: 0.4)) { proxy.scrollTo("plog-top", anchor: .top) } }
    }

    /// عمود واحد على الهاتف، وعمودان على الشاشة العريضة (اليوم، ثم التقدّم والقضاء) كما في ToolPage
    @ViewBuilder private func content(_ proxy: ScrollViewProxy) -> some View {
        if s.wide {
            HStack(alignment: .top, spacing: 20) {
                VStack(spacing: 14) {
                    PlogDayCard(s: s, p: p, model: model)
                    if let i = s.intro { PlogIntro(i: i, p: p) }
                }
                .frame(maxWidth: .infinity)
                VStack(spacing: 14) {
                    PlogProgressCard(g: s.progress, p: p, ink: PlogInk(p, onPrimary: s.onPrimary), wide: true, model: model) { open($0, proxy) }
                    PlogQadaCard(q: s.qada, p: p, model: model)
                }
                .frame(maxWidth: .infinity)
            }
        } else {
            VStack(spacing: 14) {
                PlogDayCard(s: s, p: p, model: model)
                if let i = s.intro { PlogIntro(i: i, p: p).transition(.opacity) }
                PlogProgressCard(g: s.progress, p: p, ink: PlogInk(p, onPrimary: s.onPrimary), wide: false, model: model) { open($0, proxy) }
                PlogQadaCard(q: s.qada, p: p, model: model)
            }
        }
    }
}

// MARK: الرسوم

/// محيط النجمة الثمانية المصمتة: ستة عشر رأساً (star8Path في PrayerRing.kt)
private func plogStarPath(_ c: CGPoint, _ radius: CGFloat) -> Path {
    var path = Path()
    for i in 0..<16 {
        let r = i % 2 == 0 ? radius : radius * 0.7654
        let a = (Double(i) * 22.5 - 90) * .pi / 180
        let pt = CGPoint(x: c.x + r * CGFloat(cos(a)), y: c.y + r * CGFloat(sin(a)))
        if i == 0 { path.move(to: pt) } else { path.addLine(to: pt) }
    }
    path.closeSubpath()
    return path
}

/// قوس صلاة من الخمس: من أعلى الحلقة مع عقارب الساعة، وبينها فراغ يتسع لأطرافها المستديرة
private func plogArcPath(_ c: CGPoint, _ radius: CGFloat, _ i: Int, stroke: CGFloat) -> Path {
    let gap = Double(stroke / radius) * 180 / .pi + 7
    let start = -90 + Double(i) * 72 + gap / 2
    var path = Path()
    path.addArc(center: c, radius: radius, startAngle: .degrees(start), endAngle: .degrees(start + 72 - gap), clockwise: false)
    return path
}

private struct PlogStar: Shape {
    func path(in rect: CGRect) -> Path {
        plogStarPath(CGPoint(x: rect.midX, y: rect.midY), min(rect.width, rect.height) / 2)
    }
}

private struct PlogArc: Shape {
    let index: Int
    let stroke: CGFloat
    func path(in rect: CGRect) -> Path {
        plogArcPath(CGPoint(x: rect.midX, y: rect.midY), min(rect.width, rect.height) / 2 - stroke / 2, index, stroke: stroke)
    }
}

private struct PlogTick: Shape {
    func path(in rect: CGRect) -> Path {
        let r = min(rect.width, rect.height) / 2
        var path = Path()
        path.move(to: CGPoint(x: rect.midX - r * 0.42, y: rect.midY + r * 0.04))
        path.addLine(to: CGPoint(x: rect.midX - r * 0.10, y: rect.midY + r * 0.36))
        path.addLine(to: CGPoint(x: rect.midX + r * 0.44, y: rect.midY - r * 0.30))
        return path
    }
}

/// علامة الصلاة (PrayerCheck في PrayerRing.kt): دائرة تمتلئ بارتداد لطيف وتُرسم فيها علامة صح ذهبية. الجماعة دائرة ذهبية،
/// وما بعد الوقت مفرّغة، والفائتة سهم دائري (إلى القضاء)، والمعذور شرطة. رسم فقط: اللمس والوصف على من يضعها
struct PrayerLogCheck: View {
    let mark: String
    let size: CGFloat
    let p: HomePalette
    var enabled: Bool = true

    var body: some View {
        let on = plogDone(mark)
        let gold = mark == "j", hollow = mark == "l"
        ZStack {
            Circle().strokeBorder(p.onSurfaceVariant.opacity(enabled ? 0.5 : 0.2), lineWidth: 1.5).opacity(on ? 0 : 1)
            Circle().fill(gold ? p.gold : p.hero1).scaleEffect(on ? 1 : 0.01).opacity(on && !hollow ? 1 : 0)
            Circle().strokeBorder(p.primary, lineWidth: 1.6).scaleEffect(on ? 1 : 0.01).opacity(on && hollow ? 1 : 0)
            PlogTick().trim(from: 0, to: on ? 1 : 0)
                .stroke(gold ? p.hero2 : (hollow ? p.primary : p.gold), style: StrokeStyle(lineWidth: max(1.5, size * 0.085), lineCap: .round, lineJoin: .round))
                .opacity(on ? 1 : 0)
            if mark == "m" {
                Image(systemName: "arrow.counterclockwise").font(.system(size: size * 0.44, weight: .bold)).foregroundColor(p.onSurfaceVariant)
            }
            if mark == "e" {
                Capsule().fill(p.onSurfaceVariant).frame(width: size * 0.36, height: max(1.5, size * 0.075))
            }
        }
        .frame(width: size, height: size)
        // علامة الصح والسهم لا ينعكسان في الواجهات العربية
        .environment(\.layoutDirection, .leftToRight)
        .animation(UIAccessibility.isReduceMotionEnabled ? nil : .spring(response: 0.34, dampingFraction: 0.52), value: mark)
        .accessibilityHidden(true)
    }
}

/// ألوان خلايا الأيام في الشبكتين (DayInk)
private struct PlogInk {
    let done, late, jamaah, track, faint, onDone: Color
    init(_ p: HomePalette, onPrimary: String) {
        done = p.primary; late = p.primary.opacity(0.45); jamaah = p.gold
        track = p.outlineVariant; faint = p.onSurfaceVariant.opacity(0.55); onDone = HomePalette.color(onPrimary)
    }
}

/// يوم في شبكة الشهر (drawDayCell): حلقة بما صُلّي منه، ونجمة بحافة ذهبية إن اكتمل، ودائرة منقّطة إن كان بعذر
private struct PlogDayGlyph: View {
    let shape: String
    let marks: String
    let ink: PlogInk
    var body: some View {
        Canvas { ctx, size in
            let c = CGPoint(x: size.width / 2, y: size.height / 2)
            let r = min(size.width, size.height) / 2 - 3
            switch shape {
            case "full":
                let star = plogStarPath(c, r + 0.5)
                ctx.fill(star, with: .color(ink.done))
                ctx.stroke(star, with: .color(ink.jamaah), style: StrokeStyle(lineWidth: 1.2, lineJoin: .round))
            case "excused":
                let q = r - 1
                ctx.stroke(Path(ellipseIn: CGRect(x: c.x - q, y: c.y - q, width: q * 2, height: q * 2)), with: .color(ink.faint),
                           style: StrokeStyle(lineWidth: 1.6, lineCap: .round, dash: [0.1, 4.2]))
            default:
                let w = min(2.8, r * 0.3)
                for (i, m) in plogMarks(marks).prefix(5).enumerated() {
                    let color = !plogDone(m) ? ink.track : (m == "j" ? ink.jamaah : (m == "l" ? ink.late : ink.done))
                    ctx.stroke(plogArcPath(c, r - 1, i, stroke: w), with: .color(color), style: StrokeStyle(lineWidth: w, lineCap: .round))
                }
            }
        }
        .environment(\.layoutDirection, .leftToRight)
        .accessibilityHidden(true)
    }
}

/// صلاة واحدة في جدول الأسبوع (drawMarkStar)
private struct PlogMarkGlyph: View {
    let mark: String
    let ink: PlogInk
    let radius: CGFloat
    var body: some View {
        Canvas { ctx, size in
            let c = CGPoint(x: size.width / 2, y: size.height / 2)
            switch mark {
            case "p": ctx.fill(plogStarPath(c, radius), with: .color(ink.done))
            case "j": ctx.fill(plogStarPath(c, radius), with: .color(ink.jamaah))
            case "l": ctx.stroke(plogStarPath(c, radius * 0.92), with: .color(ink.done), style: StrokeStyle(lineWidth: 1.5, lineJoin: .round))
            case "m":
                let q = radius * 0.56
                ctx.stroke(Path(ellipseIn: CGRect(x: c.x - q, y: c.y - q, width: q * 2, height: q * 2)), with: .color(ink.faint), lineWidth: 1.5)
            case "e":
                var line = Path()
                line.move(to: CGPoint(x: c.x - radius * 0.5, y: c.y)); line.addLine(to: CGPoint(x: c.x + radius * 0.5, y: c.y))
                ctx.stroke(line, with: .color(ink.faint), style: StrokeStyle(lineWidth: 1.8, lineCap: .round))
            default:
                ctx.fill(Path(ellipseIn: CGRect(x: c.x - 2.8, y: c.y - 2.8, width: 5.6, height: 5.6)), with: .color(ink.track))
            }
        }
        .accessibilityHidden(true)
    }
}

/// اليوم أو الشهر الجديد ينزلق من جهة السهم المضغوط (الجهتان تتبعان اتجاه اللغة)، أو يظهر مكانه والحركة مقلَّلة
private func plogSlide(_ forward: Bool) -> AnyTransition {
    if UIAccessibility.isReduceMotionEnabled { return .opacity }
    return .asymmetric(insertion: AnyTransition.move(edge: forward ? .trailing : .leading).combined(with: .opacity), removal: .opacity)
}

// MARK: بطاقة اليوم

private struct PlogDayCard: View {
    let s: PrayerLogScreenState
    let p: HomePalette
    @ObservedObject var model: PrayerLogScreenModel
    /// جهة انزلاق اليوم التالي أو السابق (السهم المضغوط)
    @State private var forward = true

    var body: some View {
        let d = s.day
        VStack(spacing: 0) {
            PlogHero(s: s, p: p) { delta in
                forward = delta >= 0
                if delta == 0 { model.show(Int(Int32.max)) } else { model.show(d.epoch + delta) }
            }
            VStack(alignment: .leading, spacing: 8) {
                ZStack {
                    VStack(spacing: 6) {
                        ForEach(d.rows) { r in PlogRow(d: d, r: r, options: s.optionsLabel, p: p, model: model) }
                    }
                    .id(d.epoch)
                    .transition(plogSlide(forward))
                }
                .animation(.easeOut(duration: 0.28), value: d.epoch)
                .clipped()
                if let h = d.hint {
                    Text(h).font(sys(12)).foregroundColor(p.onSurfaceVariant).fixedSize(horizontal: false, vertical: true).padding(.horizontal, 8)
                }
                if d.excused || d.canExcuse { excuse(d) }
            }
            .padding(.horizontal, 10).padding(.vertical, 12)
        }
        .background(p.surface)
        .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: 24, style: .continuous).strokeBorder(p.outlineVariant.opacity(0.8), lineWidth: 1))
    }

    /// «هذا اليوم بعذر»: زر هادئ، وحين يُعلَّم يظهر معناه ورفعه
    @ViewBuilder private func excuse(_ d: PrayerLogScreenState.Day) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            if d.excused {
                Text(s.excuseDesc).font(sys(12)).foregroundColor(p.onSurfaceVariant)
                    .fixedSize(horizontal: false, vertical: true).padding(.horizontal, 8).padding(.top, 4)
                    .transition(.opacity)
            }
            Button { model.excuse(d, !d.excused) } label: {
                HStack(spacing: 8) {
                    Image(systemName: d.excused ? "xmark" : "leaf").font(.system(size: 13, weight: .semibold)).accessibilityHidden(true)
                    Text(d.excused ? s.excuseUndo : s.excuseDay).font(sys(14, .medium)).multilineTextAlignment(.leading)
                }
                .foregroundColor(p.onSurfaceVariant)
                .padding(.horizontal, 10)
                .frame(minHeight: 44)
                .contentShape(Rectangle())
            }
            .buttonStyle(PressScale(scale: 0.97))
        }
        .animation(UIAccessibility.isReduceMotionEnabled ? nil : .easeOut(duration: 0.25), value: d.excused)
    }
}

/// أعلى البطاقة: السهمان والتاريخان، والحلقة وعدد ما صُلّي داخل نجمتها، وحال اليوم أو العودة إلى اليوم
private struct PlogHero: View {
    let s: PrayerLogScreenState
    let p: HomePalette
    /// ‏-1 و+1 لليوم السابق والتالي، و0 لليوم
    let move: (Int) -> Void

    var body: some View {
        let d = s.day
        let full = d.shape == "full", excused = d.shape == "excused"
        VStack(spacing: 0) {
            HStack(spacing: 6) {
                arrow("chevron.backward", s.prevDay, d.canPrev) { move(-1) }
                VStack(spacing: 2) {
                    Text(d.title).font(sys(16, .bold)).foregroundColor(.white).multilineTextAlignment(.center)
                    Text(d.hijri).font(sys(12)).foregroundColor(.white.opacity(0.8)).multilineTextAlignment(.center)
                }
                .frame(maxWidth: .infinity)
                .accessibilityElement(children: .combine)
                .accessibilityAddTraits(.isHeader)
                arrow("chevron.forward", s.nextDay, d.canNext) { move(1) }
            }
            ZStack {
                PlogRing(marks: plogMarks(d.marks), full: full, excused: excused, epoch: d.epoch, p: p)
                if !excused {
                    HStack(spacing: 0) {
                        Text(verbatim: String(d.done)).font(.system(size: 32, weight: .black)).modifier(NumericRoll(value: String(d.done)))
                        Text(verbatim: "/5").font(.system(size: 16, weight: .bold)).opacity(0.75)
                    }
                    .monospacedDigit()
                    .foregroundColor(full ? p.hero2 : .white)
                    .environment(\.layoutDirection, .leftToRight)
                }
            }
            .frame(width: 136, height: 136)
            .padding(.top, 12)
            .accessibilityElement(children: .ignore)
            .accessibilityLabel(d.status)
            // سطر الحال بارتفاع ثابت، فلا تتحرك الصفوف تحته
            ZStack {
                if !d.isToday {
                    Button { move(0) } label: {
                        Text(s.todayLabel).font(sys(14, .semibold)).foregroundColor(.white)
                            .padding(.horizontal, 16).padding(.vertical, 8)
                            .background(Capsule().fill(Color.white.opacity(0.16)))
                    }
                    .buttonStyle(PressScale(scale: 0.95))
                } else if full || excused {
                    Text(d.status).font(sys(15, .bold)).foregroundColor(p.gold).accessibilityHidden(true)
                } else {
                    Text(s.todayPrayers).font(sys(14, .medium)).foregroundColor(.white.opacity(0.85))
                }
            }
            .frame(minHeight: 36)
            .padding(.top, 6)
        }
        .padding(.horizontal, 12).padding(.vertical, 14)
        .frame(maxWidth: .infinity)
        .background(
            ZStack(alignment: .bottomTrailing) {
                LinearGradient(colors: [p.hero1, p.hero2], startPoint: .topLeading, endPoint: .bottomTrailing)
                StarEmblem(color: .white.opacity(0.05), radius: 120, stroke: 1).offset(x: 100, y: 110)
            }
        )
        .clipped()
    }

    private func arrow(_ symbol: String, _ label: String, _ enabled: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol).font(.system(size: 16, weight: .bold)).foregroundColor(.white)
                .frame(width: 44, height: 44).background(Circle().fill(Color.white.opacity(0.14)))
        }
        .buttonStyle(PressScale(scale: 0.88))
        .disabled(!enabled)
        .opacity(enabled ? 1 : 0.3)
        .accessibilityLabel(label)
    }
}

/// حلقة اليوم: أقواس تمتلئ ذهباً صلاةً بعد صلاة، ونجمة في وسطها تُضاء حين يكتمل اليوم وتخرج منها نجمة تتلاشى مرة واحدة
private struct PlogRing: View {
    let marks: [String]
    let full, excused: Bool
    let epoch: Int
    let p: HomePalette
    private let stroke: CGFloat = 8

    var body: some View {
        let still = UIAccessibility.isReduceMotionEnabled
        ZStack {
            ForEach(0..<5, id: \.self) { i in
                let m = i < marks.count ? marks[i] : "0"
                let on = plogDone(m)
                PlogArc(index: i, stroke: stroke).stroke(Color.white.opacity(0.16), style: StrokeStyle(lineWidth: stroke, lineCap: .round))
                PlogArc(index: i, stroke: stroke).trim(from: 0, to: on ? 1 : 0)
                    .stroke(p.gold.opacity(m == "l" ? 0.62 : 1), style: StrokeStyle(lineWidth: stroke, lineCap: .round))
                    .opacity(on ? 1 : 0)
                    .animation(still ? nil : .spring(response: 0.6, dampingFraction: 0.8), value: m)
            }
            ZStack {
                PlogStar().fill(Color.white.opacity(excused ? 0.16 : 0.07))
                PlogStar().stroke(Color.white.opacity(0.26), style: StrokeStyle(lineWidth: 1.2, lineJoin: .round))
                PlogStar().fill(p.gold).scaleEffect(full ? 1 : 0.7).opacity(full ? 1 : 0)
                    .animation(still ? nil : .spring(response: 0.5, dampingFraction: 0.5), value: full)
                // هوية جديدة لكل يوم: لا تنطلق عند فتح يوم مكتمل من قبل
                PlogHalo(full: full, color: p.gold).id(epoch)
            }
            .padding(24)
        }
        .environment(\.layoutDirection, .leftToRight)
        .accessibilityHidden(true)
    }
}

private struct PlogHalo: View {
    let full: Bool
    let color: Color
    /// 1: انتهت (لا تُرى)
    @State private var t: CGFloat = 1
    var body: some View {
        PlogStar().stroke(color, style: StrokeStyle(lineWidth: 2, lineJoin: .round))
            .scaleEffect(1 + t * 0.9)
            .opacity(Double(1 - t) * 0.7)
            .onChange(of: full) { now in
                guard now, !UIAccessibility.isReduceMotionEnabled else { return }
                t = 0
                DispatchQueue.main.async { withAnimation(.easeOut(duration: 1.1)) { t = 1 } }
            }
    }
}

/// رمز خيار الصلاة في القائمة (optionIcon في PrayerLogScreen.kt)
private func plogOptionSymbol(_ code: String) -> String {
    switch code {
    case "p": return "checkmark"
    case "j": return "person.3.fill"
    case "l": return "clock.arrow.circlepath"
    case "m": return "arrow.counterclockwise"
    case "e": return "leaf"
    default: return "xmark"
    }
}

/// صف صلاة: لمسة تسجّلها، وزر الخيارات (أو ضغطة مطولة) يختار حالها؛ والتي لم يدخل وقتها خافتة بوقتها
private struct PlogRow: View {
    let d: PrayerLogScreenState.Day
    let r: PrayerLogScreenState.Row
    let options: String
    let p: HomePalette
    @ObservedObject var model: PrayerLogScreenModel

    /// ما صُلّي، ثم العذر، ثم إزالة التسجيل؛ والحال الحالية بعلامة صح
    @ViewBuilder private var menu: some View {
        ForEach(r.options.filter { $0.code != "e" && $0.code != "0" }) { o in item(o) }
        Divider()
        ForEach(r.options.filter { $0.code == "e" || $0.code == "0" }) { o in item(o) }
    }

    private func item(_ o: PrayerLogScreenState.Option) -> some View {
        Button { model.mark(d, r, o.code) } label: {
            Label(o.label, systemImage: o.code == r.mark ? "checkmark.circle.fill" : plogOptionSymbol(o.code))
        }
    }

    var body: some View {
        let done = plogDone(r.mark)
        HStack(spacing: 0) {
            Button { model.toggle(d, r) } label: {
                HStack(spacing: 12) {
                    PrayerLogCheck(mark: r.mark, size: 30, p: p, enabled: r.entered)
                    VStack(alignment: .leading, spacing: 1) {
                        Text(r.name).font(sys(17, .bold)).foregroundColor(done ? p.onPrimaryContainer : p.onSurface)
                        if r.mark != "0" {
                            Text(r.state).font(sys(12, r.mark == "j" ? .semibold : .regular)).foregroundColor(p.onSurfaceVariant)
                                .fixedSize(horizontal: false, vertical: true)
                        }
                    }
                    Spacer(minLength: 8)
                    if let t = r.time { Text(t).font(sys(15, .semibold)).foregroundColor(p.onSurfaceVariant).lineLimit(1) }
                }
                .padding(.leading, 12).padding(.trailing, r.entered ? 0 : 12)
                .frame(maxWidth: .infinity, minHeight: 60)
                .contentShape(Rectangle())
            }
            .buttonStyle(PressScale(scale: 0.985))
            .disabled(!r.entered)
            .accessibilityLabel(r.time.map { r.name + ", " + $0 } ?? r.name)
            .accessibilityValue(r.state)
            .accessibilityAddTraits(done ? .isSelected : [])
            if r.entered {
                Menu { menu } label: {
                    Image(systemName: "ellipsis").font(.system(size: 15, weight: .semibold)).foregroundColor(p.onSurfaceVariant.opacity(0.75))
                        .frame(width: 44, height: 60).contentShape(Rectangle())
                }
                .accessibilityLabel(options + ": " + r.name)
            }
        }
        .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(done ? p.primaryContainer.opacity(0.75) : p.background.opacity(0.6)))
        .contentShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .contextMenu { if r.entered { menu } }
        .opacity(r.entered ? 1 : 0.55)
        .animation(UIAccessibility.isReduceMotionEnabled ? nil : .easeOut(duration: 0.25), value: r.mark)
    }
}

/// قبل أول تسجيل: دعوة هادئة، وأين يُحفظ السجل
private struct PlogIntro: View {
    let i: PrayerLogScreenState.Intro
    let p: HomePalette
    var body: some View {
        HStack(spacing: 14) {
            ZStack {
                PlogStar().fill(p.gold.opacity(0.22))
                PlogStar().stroke(p.gold, style: StrokeStyle(lineWidth: 1.4, lineJoin: .round))
                PlogStar().fill(p.gold).padding(13)
            }
            .frame(width: 46, height: 46)
            .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 2) {
                Text(i.title).font(sys(17, .bold)).foregroundColor(p.onPrimaryContainer)
                Text(i.body).font(sys(14)).foregroundColor(p.onPrimaryContainer.opacity(0.85)).fixedSize(horizontal: false, vertical: true)
            }
            Spacer(minLength: 0)
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: 22, style: .continuous).fill(p.primaryContainer))
        .accessibilityElement(children: .combine)
    }
}

// MARK: التقدّم

private struct PlogProgressCard: View {
    let g: PrayerLogScreenState.Progress
    let p: HomePalette
    let ink: PlogInk
    let wide: Bool
    @ObservedObject var model: PrayerLogScreenModel
    let open: (Int) -> Void
    @State private var forward = true

    var body: some View {
        QiblaTasbihCard(p: p, title: g.title) {
            Picker(g.title, selection: Binding(get: { g.view }, set: { model.view($0) })) {
                Text(g.weekLabel).tag("week")
                Text(g.monthLabel).tag("month")
            }
            .pickerStyle(.segmented)
            if g.view == "week" { week } else { month }
            legend
            if let e = g.empty {
                Text(e).font(sys(14)).foregroundColor(p.onSurfaceVariant).fixedSize(horizontal: false, vertical: true)
            } else {
                HStack(spacing: 8) {
                    ForEach(Array(g.tiles.enumerated()), id: \.offset) { _, t in
                        VStack(spacing: 2) {
                            Text(t.value).font(sys(22, .heavy)).foregroundColor(p.primary).lineLimit(1).minimumScaleFactor(0.6)
                                .modifier(NumericRoll(value: t.value))
                                .environment(\.layoutDirection, .leftToRight)
                            Text(t.label).font(sys(12)).foregroundColor(p.onSurfaceVariant).multilineTextAlignment(.center).lineLimit(3)
                                .minimumScaleFactor(0.8)
                            Spacer(minLength: 0)
                        }
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                        .padding(.vertical, 12).padding(.horizontal, 6)
                        .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(p.primaryContainer.opacity(0.6)))
                        .accessibilityElement(children: .combine)
                    }
                }
                .fixedSize(horizontal: false, vertical: true)
            }
        }
    }

    // الأيام السبعة أعمدةً والصلوات صفوفاً؛ العمود كله يُلمس فيُفتح يومه
    private var week: some View {
        HStack(alignment: .top, spacing: 0) {
            VStack(alignment: .leading, spacing: 0) {
                Color.clear.frame(height: 46)
                ForEach(Array(g.prayers.enumerated()), id: \.offset) { _, name in
                    Text(name).font(sys(13, .semibold)).foregroundColor(p.onSurface).lineLimit(1).minimumScaleFactor(0.7)
                        .frame(height: 34)
                }
            }
            .frame(width: wide ? 84 : 66, alignment: .leading)
            .accessibilityHidden(true)
            ForEach(g.days) { c in
                Button { open(c.epoch) } label: {
                    VStack(spacing: 0) {
                        VStack(spacing: 0) {
                            Text(c.weekday).font(.system(size: 10)).foregroundColor(p.onSurfaceVariant).lineLimit(1).minimumScaleFactor(0.7)
                            Text(verbatim: String(c.n)).font(.system(size: 14, weight: .bold)).monospacedDigit().foregroundColor(c.today ? p.primary : p.onSurface)
                        }
                        .frame(height: 46)
                        ForEach(Array(plogMarks(c.marks).enumerated()), id: \.offset) { _, m in
                            PlogMarkGlyph(mark: m, ink: ink, radius: 9).frame(height: 34)
                        }
                    }
                    .padding(.bottom, 4)
                    .frame(maxWidth: .infinity)
                    .background(RoundedRectangle(cornerRadius: 12, style: .continuous).fill(c.selected ? p.primaryContainer.opacity(0.8) : Color.clear))
                    .overlay(RoundedRectangle(cornerRadius: 12, style: .continuous).strokeBorder(c.today ? p.gold : Color.clear, lineWidth: 1.4))
                    .contentShape(Rectangle())
                }
                .buttonStyle(PressScale(scale: 0.94))
                .modifier(PlogCellLabel(c: c))
            }
        }
    }

    // شبكة الشهر: اسمه بين سهمين، وأيامه حلقات ونجوم
    private var month: some View {
        VStack(spacing: 8) {
            HStack {
                arrow("chevron.backward", g.prevMonth, g.canBack) { forward = false; model.month(-1) }
                Text(g.monthTitle).font(sys(17, .bold)).foregroundColor(p.onSurface).multilineTextAlignment(.center).frame(maxWidth: .infinity)
                    .accessibilityAddTraits(.isHeader)
                arrow("chevron.forward", g.nextMonth, g.canForward) { forward = true; model.month(1) }
            }
            HStack(spacing: 2) {
                ForEach(Array(g.weekdays.enumerated()), id: \.offset) { _, w in
                    Text(w).font(.system(size: 11, weight: .medium)).foregroundColor(p.onSurfaceVariant).lineLimit(1).minimumScaleFactor(0.6).frame(maxWidth: .infinity)
                }
            }
            .accessibilityHidden(true)
            ZStack(alignment: .top) {
                LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 2), count: 7), spacing: 2) {
                    ForEach(0..<g.lead, id: \.self) { i in Color.clear.aspectRatio(1, contentMode: .fit).id("blank-\(i)") }
                    ForEach(g.days) { c in cell(c) }
                }
                .id(g.monthId)
                .transition(plogSlide(forward))
            }
            .animation(.easeOut(duration: 0.28), value: g.monthId)
            .clipped()
        }
    }

    private func cell(_ c: PrayerLogScreenState.Cell) -> some View {
        Button { open(c.epoch) } label: {
            ZStack {
                RoundedRectangle(cornerRadius: 12, style: .continuous).fill(c.selected ? p.primaryContainer.opacity(0.8) : Color.clear)
                RoundedRectangle(cornerRadius: 12, style: .continuous).strokeBorder(c.today ? p.gold : Color.clear, lineWidth: 1.4)
                if !c.future { PlogDayGlyph(shape: c.shape, marks: c.marks, ink: ink) }
                Text(verbatim: String(c.n)).font(.system(size: 12, weight: c.shape == "empty" ? .medium : .bold)).monospacedDigit()
                    .foregroundColor(c.future ? p.onSurfaceVariant.opacity(0.4) : (c.shape == "full" ? ink.onDone : p.onSurface))
            }
            .aspectRatio(1, contentMode: .fit)
        }
        .buttonStyle(PressScale(scale: 0.88))
        .disabled(c.future)
        .modifier(PlogCellLabel(c: c))
    }

    private func arrow(_ symbol: String, _ label: String, _ enabled: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol).font(.system(size: 14, weight: .bold)).foregroundColor(p.primary)
                .frame(width: 40, height: 40).background(Circle().fill(p.primaryContainer))
        }
        .buttonStyle(PressScale(scale: 0.88))
        .disabled(!enabled)
        .opacity(enabled ? 1 : 0.35)
        .accessibilityLabel(label)
    }

    /// معاني الرموز في الشبكة المعروضة
    private var legend: some View {
        LazyVGrid(columns: [GridItem(.adaptive(minimum: 96), spacing: 8, alignment: .leading)], alignment: .leading, spacing: 4) {
            if g.view == "week" {
                legendItem(g.onTime) { PlogMarkGlyph(mark: "p", ink: ink, radius: 8) }
                legendItem(g.jamaah) { PlogMarkGlyph(mark: "j", ink: ink, radius: 8) }
                legendItem(g.late) { PlogMarkGlyph(mark: "l", ink: ink, radius: 8) }
            } else {
                legendItem(g.partial) { PlogDayGlyph(shape: "partial", marks: "ppp00", ink: ink) }
                legendItem(g.full) { PlogDayGlyph(shape: "full", marks: "ppppp", ink: ink) }
                legendItem(g.excused) { PlogDayGlyph(shape: "excused", marks: "eeeee", ink: ink) }
            }
        }
        .accessibilityHidden(true)
    }

    private func legendItem<G: View>(_ text: String, @ViewBuilder glyph: () -> G) -> some View {
        HStack(spacing: 5) {
            glyph().frame(width: 19, height: 19)
            Text(text).font(sys(12)).foregroundColor(p.onSurfaceVariant).lineLimit(2).minimumScaleFactor(0.8)
        }
    }
}

/// اليوم في الشبكتين لقارئ الشاشة: تاريخه، وما صُلّي منه
private struct PlogCellLabel: ViewModifier {
    let c: PrayerLogScreenState.Cell
    func body(content: Content) -> some View {
        content
            .accessibilityLabel(c.label)
            .accessibilityValue(c.future ? "" : c.state)
            .accessibilityAddTraits(c.selected ? .isSelected : [])
    }
}

// MARK: القضاء

/// القضاء: مجموع الباقي، ولكل صلاة عددها بعدّاد النظام و«قضيت واحدة»، ومتى تكتمل إن قُضيت واحدة من كل صلاة كل يوم
private struct PlogQadaCard: View {
    let q: PrayerLogScreenState.Qada
    let p: HomePalette
    @ObservedObject var model: PrayerLogScreenModel
    var body: some View {
        QiblaTasbihCard(p: p, title: q.title) {
            VStack(alignment: .leading, spacing: 2) {
                Text(verbatim: String(q.total)).font(sys(36, .heavy)).foregroundColor(p.primary).lineLimit(1).modifier(NumericRoll(value: String(q.total)))
                Text(q.left).font(sys(14)).foregroundColor(p.onSurfaceVariant)
            }
            .accessibilityElement(children: .combine)
            ForEach(q.items) { i in row(i) }
            if let plan = q.plan {
                Text(plan).font(sys(14, .medium)).foregroundColor(p.onSurface).fixedSize(horizontal: false, vertical: true)
            }
            Text(q.auto).font(sys(12)).foregroundColor(p.onSurfaceVariant).fixedSize(horizontal: false, vertical: true)
        }
    }

    private func row(_ i: PrayerLogScreenState.QadaItem) -> some View {
        HStack(spacing: 8) {
            VStack(alignment: .leading, spacing: 8) {
                HStack(spacing: 8) {
                    Image(systemName: prayerSymbol(i.key)).font(.system(size: 15)).foregroundColor(p.gold).frame(width: 20).accessibilityHidden(true)
                    Text(i.name).font(sys(16, .bold)).foregroundColor(p.onSurface)
                }
                if i.count > 0 {
                    Button { model.madeUp(i.key) } label: {
                        Label(q.done, systemImage: "checkmark").font(sys(13, .semibold)).foregroundColor(p.primary)
                            .multilineTextAlignment(.leading)
                            .padding(.horizontal, 12).padding(.vertical, 7)
                            .frame(minHeight: 36)
                            .background(Capsule().fill(p.primaryContainer))
                    }
                    .buttonStyle(PressScale(scale: 0.94))
                    .accessibilityLabel(q.done + ": " + i.name)
                    .transition(.opacity)
                }
            }
            Spacer(minLength: 4)
            Text(verbatim: String(i.count)).font(sys(20, .bold)).monospacedDigit().foregroundColor(i.count > 0 ? p.primary : p.onSurfaceVariant)
                .modifier(NumericRoll(value: String(i.count)))
                .accessibilityHidden(true)
            Stepper(i.name, value: Binding(get: { i.count }, set: { model.setQada(i.key, $0, current: i.count) }), in: 0...Swift.max(q.max, 1))
                .labelsHidden()
                .accessibilityLabel(i.name)
                .accessibilityValue(String(i.count))
        }
        .padding(.horizontal, 12).padding(.vertical, 10)
        .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(p.background.opacity(0.6)))
        .animation(UIAccessibility.isReduceMotionEnabled ? nil : .easeOut(duration: 0.25), value: i.count > 0)
    }
}
