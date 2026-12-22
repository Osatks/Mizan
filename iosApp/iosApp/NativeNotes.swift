import SwiftUI
import UIKit
import Shared

/// «تدبّر»: ما يكتبه القارئ من تأمّله في الآيات. هنا ورقة الكتابة على الآية (نوعها "ayahNote" في QuranSheets)، وشاشة
/// «تدبّراتي» ببحثها وتصفيتها وترتيبها، وبطاقة التدبّر المشتركة بينها وبين البحث في تبويب القرآن.
/// الحفظ كله في Kotlin (AyahNotes.kt)؛ و Swift يرسم الحال ويعيد ما يُكتب ويُلمس.
enum NativeReflectionsScreen {
    /// يُستدعى مع تبويب القرآن (NativeQuranScreen.install)
    static func install() {
        NativeReflections.shared.attach { session in ReflectionsHostController(session: session) }
    }
}

// MARK: - ورقة الكتابة

struct AyahNoteState: SheetStyled {
    struct Tag: Decodable, Identifiable {
        let key, label, hex: String
        let on: Bool
        var id: String { key }
    }
    let rtl, dark: Bool
    let c: HomeState.Colors
    let onPrimary, secondary: String
    let paper, paperEdge, ink, muted, paperGold, marker: String
    let title, close, num, ref, verse, end: String
    /// النص المحفوظ حين فُتحت الورقة؛ وبعدها الحقل نفسه هو الأصل
    let text: String
    let placeholder: String
    let limit, counterFrom: Int
    /// empty أو pending أو saved أو full (DraftStatus)
    let status: String
    let stored: Bool
    let saving, saved, full: String
    let colorLabel: String
    let colors: [Tag]
    let share, delete, deleteQ, deleteBody, cancel: String
}

struct AyahNoteView: View {
    @ObservedObject var model: SheetModel<AyahNoteState>
    var body: some View {
        Group {
            if let s = model.state { AyahNoteBody(s: s, p: HomePalette(s.c), model: model) } else { Color.clear }
        }
    }
}

/// رأس الآية وحال الحفظ والمشاركة والحذف، ثم الآية بخط المصحف على ورق القارئ، ثم حقل الكتابة يملأ ما بقي فوق لوحة
/// المفاتيح، ثم الألوان
struct AyahNoteBody: View {
    let s: AyahNoteState
    let p: HomePalette
    let model: SheetModel<AyahNoteState>
    @State private var text: String
    @State private var typing = false
    @State private var open = false
    @State private var confirm = false
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    init(s: AyahNoteState, p: HomePalette, model: SheetModel<AyahNoteState>) {
        self.s = s
        self.p = p
        self.model = model
        _text = State(initialValue: s.text)
    }

    private var paper: Color { HomePalette.color(s.paper) }
    private var ink: Color { HomePalette.color(s.ink) }
    private var gold: Color { HomePalette.color(s.paperGold) }
    private var blank: Bool { text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty }

    var body: some View {
        NavigationView {
            // الارتفاع الباقي فوق لوحة المفاتيح: كلما ضاق قصرت الآية ثم غابت، فالمكان للكتابة
            GeometryReader { g in
                let lines = s.status == "full" && g.size.height < 420 ? 0 : verseLines(g.size.height)
                VStack(spacing: 12) {
                    header
                    if lines > 0 { verse(lines, room: g.size.height) }
                    field
                    if s.status == "full" { fullNote }
                    tags
                }
                .padding(.horizontal, 20)
                .padding(.top, 6)
                .padding(.bottom, 8)
                .frame(width: g.size.width, height: g.size.height, alignment: .top)
            }
            .background(paper.ignoresSafeArea())
            .navigationTitle(s.title)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    SheetCloseButton(label: s.close, p: p) { model.send("close") }
                }
            }
        }
        .navigationViewStyle(.stack)
        .environment(\.layoutDirection, s.rtl ? .rightToLeft : .leftToRight)
        .environment(\.colorScheme, s.dark ? .dark : .light)
        .alert(s.deleteQ, isPresented: $confirm) {
            Button(s.delete, role: .destructive) { model.send("delete") }
            Button(s.cancel, role: .cancel) {}
        } message: {
            Text(s.deleteBody)
        }
        // مغادرة التطبيق: يُحفظ ما لم يُحفظ بعد
        .onReceive(NotificationCenter.default.publisher(for: UIApplication.willResignActiveNotification)) { _ in
            model.send("flush")
        }
    }

    private var header: some View {
        HStack(spacing: 10) {
            QuranSheetAyahMarker(num: s.num, p: p, size: 40, numberSize: 14)
            VStack(alignment: .leading, spacing: 2) {
                Text(s.ref).font(sys(16, .semibold)).foregroundColor(p.onSurface).lineLimit(1).minimumScaleFactor(0.8)
                status
            }
            Spacer(minLength: 4)
            // المشاركة والحذف لما كُتب فقط
            if !blank {
                icon("square.and.arrow.up", s.share) { model.send("share") }
            }
            if s.stored {
                icon("trash", s.delete) { confirm = true }
            }
        }
        .frame(minHeight: 44)
    }

    private func icon(_ symbol: String, _ label: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol).font(sys(18, .medium)).foregroundColor(p.onSurfaceVariant)
                .frame(width: 44, height: 44)
                .contentShape(Rectangle())
        }
        .buttonStyle(PressScale(scale: 0.88))
        .accessibilityLabel(label)
    }

    /// حال الحفظ: «جارٍ الحفظ…» ثم علامة صح و«حُفظ»
    private var status: some View {
        HStack(spacing: 4) {
            switch s.status {
            case "pending":
                Text(s.saving).font(sys(12)).foregroundColor(p.onSurfaceVariant)
            case "saved":
                Image(systemName: "checkmark").font(sys(11, .bold)).foregroundColor(p.primary).accessibilityHidden(true)
                Text(s.saved).font(sys(12, .semibold)).foregroundColor(p.primary)
            default:
                // المكان محجوز فلا يتحرك الرأس حين تظهر الحال
                Text(verbatim: " ").font(sys(12)).accessibilityHidden(true)
            }
        }
        .lineLimit(1)
        .animation(reduceMotion ? nil : .easeOut(duration: 0.2), value: s.status)
    }

    // MARK: الآية

    private var long: Bool { s.verse.count > 100 }

    private func verseLines(_ height: CGFloat) -> Int {
        switch height {
        case ..<270: return 0
        case ..<340: return 1
        case ..<440: return 2
        default: return 3
        }
    }

    private var verseText: some View {
        (Text(verbatim: s.verse) + Text(verbatim: "\u{00A0}" + s.end).foregroundColor(HomePalette.color(s.marker)))
            .font(quranFont(21))
            .foregroundColor(ink)
            .lineSpacing(8)
            .multilineTextAlignment(.leading)
            .frame(maxWidth: .infinity, alignment: .leading)
            .environment(\.layoutDirection, .rightToLeft)
    }

    /// الآية على ورق القارئ بحافة ذهبية: ثلاثة أسطر على الأكثر، ولمسها يعرضها كلها إن طالت
    private func verse(_ lines: Int, room: CGFloat) -> some View {
        VStack(spacing: 2) {
            if open && long {
                ScrollView(.vertical) { verseText.fixedSize(horizontal: false, vertical: true) }
                    .frame(maxHeight: room * 0.36)
            } else {
                verseText.lineLimit(lines).fixedSize(horizontal: false, vertical: true)
            }
            if long {
                Image(systemName: open ? "chevron.compact.up" : "chevron.compact.down")
                    .font(.system(size: 18, weight: .semibold)).foregroundColor(gold).accessibilityHidden(true)
            }
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 8)
        .background(
            RoundedRectangle(cornerRadius: 20, style: .continuous)
                .fill(LinearGradient(colors: [paper, HomePalette.color(s.paperEdge)], startPoint: .top, endPoint: .bottom))
        )
        .overlay(RoundedRectangle(cornerRadius: 20, style: .continuous).strokeBorder(gold.opacity(0.55), lineWidth: 1))
        .contentShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
        .onTapGesture {
            guard long else { return }
            if reduceMotion { open.toggle() } else { withAnimation(.easeInOut(duration: 0.28)) { open.toggle() } }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(Text(verbatim: s.verse))
    }

    // MARK: الكتابة

    private var field: some View {
        ZStack(alignment: .topLeading) {
            if text.isEmpty {
                Text(s.placeholder).font(sys(17)).foregroundColor(HomePalette.color(s.muted).opacity(0.85))
                    .padding(.horizontal, 14).padding(.vertical, 12)
                    .allowsHitTesting(false)
                    .accessibilityHidden(true)
            }
            NoteTextView(
                text: $text, typing: $typing, limit: s.limit, autofocus: s.text.isEmpty, rtl: s.rtl,
                ink: s.ink, tint: s.c.primary, label: s.placeholder
            )
        }
        .frame(maxWidth: .infinity, minHeight: 64, maxHeight: .infinity)
        .background(RoundedRectangle(cornerRadius: 20, style: .continuous).fill(p.surface.opacity(s.dark ? 0.35 : 0.6)))
        .overlay(
            RoundedRectangle(cornerRadius: 20, style: .continuous)
                .strokeBorder(typing ? p.primary.opacity(0.5) : gold.opacity(0.35), lineWidth: 1)
        )
        .onChange(of: text) { model.send("text", $0) }
    }

    private var fullNote: some View {
        HStack(alignment: .top, spacing: 8) {
            Image(systemName: "exclamationmark.circle.fill").font(sys(16)).foregroundColor(HomePalette.color(s.secondary))
                .accessibilityHidden(true)
            Text(s.full).font(sys(13)).foregroundColor(p.onSurface).fixedSize(horizontal: false, vertical: true)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
        .padding(12)
        .background(RoundedRectangle(cornerRadius: 14, style: .continuous).fill(HomePalette.color(s.secondary).opacity(0.14)))
        .onAppear { UIAccessibility.post(notification: .announcement, argument: s.full) }
    }

    /// الألوان، والعدّاد حين يقترب النص من حدّه فقط
    private var tags: some View {
        let used = text.utf16.count
        return HStack(spacing: 0) {
            HStack(spacing: 0) {
                ForEach(s.colors) { t in swatch(t) }
            }
            .accessibilityElement(children: .contain)
            .accessibilityLabel(s.colorLabel)
            Spacer(minLength: 8)
            if used >= s.counterFrom {
                Text(verbatim: "\(used) / \(s.limit)").font(sys(12, .medium).monospacedDigit())
                    .foregroundColor(used >= s.limit ? HomePalette.color(s.secondary) : p.onSurfaceVariant)
                    .environment(\.layoutDirection, .leftToRight)
            }
        }
        .padding(.leading, -8)
    }

    private func swatch(_ t: AyahNoteState.Tag) -> some View {
        Button {
            UISelectionFeedbackGenerator().selectionChanged()
            model.send("color", t.key)
        } label: {
            ZStack {
                Circle().fill(HomePalette.color(t.hex)).frame(width: t.on ? 28 : 24, height: t.on ? 28 : 24)
                if t.on {
                    Circle().strokeBorder(p.onSurface.opacity(0.75), lineWidth: 2).frame(width: 34, height: 34)
                    Image(systemName: "checkmark").font(.system(size: 12, weight: .bold)).foregroundColor(paper)
                }
            }
            .frame(width: 44, height: 44)
            .contentShape(Rectangle())
        }
        .buttonStyle(PressScale(scale: 0.88))
        .animation(reduceMotion ? nil : .spring(response: 0.3, dampingFraction: 0.7), value: t.on)
        .accessibilityLabel(t.label)
        .accessibilityAddTraits(t.on ? .isSelected : [])
    }
}

/// حقل الكتابة من النظام (UITextView): يمرّر المؤشر إلى الظهور بنفسه، ويتبع اتجاه ما يُكتب (أول حرف له اتجاه)، ولا يتجاوز
/// الحد [limit] ولو أُلصق نص طويل
struct NoteTextView: UIViewRepresentable {
    @Binding var text: String
    @Binding var typing: Bool
    let limit: Int
    /// تدبّر جديد: لوحة المفاتيح تظهر بعد أن تكتمل حركة الورقة؛ والمكتوب من قبل يُقرأ أولاً
    let autofocus: Bool
    let rtl: Bool
    /// "#AARRGGBB"
    let ink, tint: String
    let label: String

    func makeCoordinator() -> Coordinator { Coordinator(self) }

    func makeUIView(context: Context) -> UITextView {
        let v = UITextView()
        v.backgroundColor = .clear
        v.textContainerInset = UIEdgeInsets(top: 12, left: 14, bottom: 12, right: 14)
        v.textContainer.lineFragmentPadding = 0
        v.keyboardDismissMode = .interactive
        v.accessibilityLabel = label
        v.text = text
        v.delegate = context.coordinator
        v.setContentCompressionResistancePriority(.defaultLow, for: .vertical)
        v.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        context.coordinator.style(v, force: true)
        if autofocus {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.55) { [weak v] in
                guard let v = v, v.window != nil else { return }
                v.becomeFirstResponder()
            }
        }
        return v
    }

    func updateUIView(_ v: UITextView, context: Context) {
        context.coordinator.parent = self
        context.coordinator.style(v, force: false)
    }

    final class Coordinator: NSObject, UITextViewDelegate {
        var parent: NoteTextView
        private var shown: (right: Bool, ink: String, size: CGFloat)?

        init(_ parent: NoteTextView) { self.parent = parent }

        func textViewDidBeginEditing(_ v: UITextView) { parent.typing = true }
        func textViewDidEndEditing(_ v: UITextView) { parent.typing = false }

        func textViewDidChange(_ v: UITextView) {
            // أثناء تركيب حرف (لوحات مفاتيح ذات اقتراح) لا يُمس النص
            if v.markedTextRange == nil, v.text.utf16.count > parent.limit {
                v.text = Self.cut(v.text, parent.limit)
                style(v, force: true)
            } else {
                style(v, force: false)
            }
            parent.text = Self.cut(v.text, parent.limit)
        }

        /// الخط والتباعد واللون والمحاذاة؛ لا تُعاد إلا حين يتغير شيء منها
        func style(_ v: UITextView, force: Bool) {
            let right = Self.isRight(v.text) ?? parent.rtl
            let font = UIFontMetrics(forTextStyle: .body).scaledFont(for: .systemFont(ofSize: 17), maximumPointSize: 30)
            if !force, let s = shown, s.right == right, s.ink == parent.ink, s.size == font.pointSize { return }
            guard v.markedTextRange == nil else { return }
            shown = (right, parent.ink, font.pointSize)
            let para = NSMutableParagraphStyle()
            para.lineSpacing = 7
            para.alignment = right ? .right : .left
            para.baseWritingDirection = right ? .rightToLeft : .leftToRight
            let attrs: [NSAttributedString.Key: Any] = [.font: font, .foregroundColor: MushafColors.color(parent.ink), .paragraphStyle: para]
            v.textStorage.setAttributes(attrs, range: NSRange(location: 0, length: v.textStorage.length))
            v.typingAttributes = attrs
            v.tintColor = MushafColors.color(parent.tint)
        }

        /// أول [max] وحدة UTF-16 (كما يعدّها Kotlin) دون أن يُقطع رمز مركّب في وسطه
        static func cut(_ s: String, _ max: Int) -> String {
            guard s.utf16.count > max else { return s }
            let i = String.Index(utf16Offset: max, in: s)
            return String(s[..<s.rangeOfComposedCharacterSequence(at: i).lowerBound])
        }

        /// اتجاه أول حرف له اتجاه: عربي وعبري من اليمين، وسائر الحروف من اليسار؛ nil إن لم يُكتب حرف بعد
        static func isRight(_ s: String) -> Bool? {
            for u in s.unicodeScalars {
                switch u.value {
                case 0x0590...0x08FF, 0xFB1D...0xFDFF, 0xFE70...0xFEFF:
                    if u.properties.isAlphabetic { return true }
                default:
                    if u.properties.isAlphabetic { return false }
                }
            }
            return nil
        }
    }
}

// MARK: - البطاقة

/// تدبّر كما ترسله reflectionItem في NativeReflections.ios.kt
struct ReflectionItem: Decodable, Identifiable {
    let key, ref, num, text, color, route, edit: String
    let date, ayah: String?
    var id: String { key }
}

/// بطاقة تدبّر: حافتها بلونه، وموضع الآية وتاريخه، وأول الآية بخط المصحف، ومقتطف مما كُتب؛ لمسها يفتح الآية،
/// والقلم يفتح ورقة الكتابة عليها
struct ReflectionCard: View {
    let n: ReflectionItem
    let p: HomePalette
    let editLabel: String
    let open: (String) -> Void

    var body: some View {
        let shape = RoundedRectangle(cornerRadius: 18, style: .continuous)
        Button { open(n.route) } label: {
            HStack(spacing: 0) {
                Rectangle().fill(HomePalette.color(n.color)).frame(width: 5)
                VStack(alignment: .leading, spacing: 5) {
                    HStack(spacing: 8) {
                        QuranSheetAyahMarker(num: n.num, p: p, size: 28, numberSize: 10)
                        VStack(alignment: .leading, spacing: 1) {
                            Text(n.ref).font(sys(14, .bold)).foregroundColor(p.primary).lineLimit(1)
                            if let d = n.date { Text(d).font(sys(11)).foregroundColor(p.onSurfaceVariant).lineLimit(1) }
                        }
                        .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    .frame(minHeight: 34)
                    // مكان زر التعديل فوق البطاقة
                    .padding(.trailing, 38)
                    if let a = n.ayah {
                        Text(verbatim: a).font(quranFont(18)).foregroundColor(p.onSurface.opacity(0.82))
                            .lineLimit(1)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .environment(\.layoutDirection, .rightToLeft)
                    }
                    Text(verbatim: n.text).font(sys(16)).foregroundColor(p.onSurface)
                        .lineLimit(4).lineSpacing(4)
                        .multilineTextAlignment(.leading)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .environment(\.layoutDirection, right ? .rightToLeft : .leftToRight)
                }
                .padding(.leading, 12).padding(.trailing, 14).padding(.vertical, 12)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
            .background(p.surface)
            .clipShape(shape)
            .overlay(shape.strokeBorder(p.outlineVariant, lineWidth: 1))
            .contentShape(shape)
        }
        .buttonStyle(PressScale(scale: 0.98))
        .accessibilityElement(children: .combine)
        .accessibilityAddTraits(.isButton)
        .overlay(alignment: .topTrailing) {
            Button { open(n.edit) } label: {
                Image(systemName: "pencil").font(sys(16, .semibold)).foregroundColor(p.onSurfaceVariant)
                    .frame(width: 44, height: 44)
                    .contentShape(Rectangle())
            }
            .buttonStyle(PressScale(scale: 0.88))
            .padding(6)
            .accessibilityLabel(Text(verbatim: "\(editLabel), \(n.ref)"))
        }
    }

    private var right: Bool { NoteTextView.Coordinator.isRight(n.text) ?? true }
}

// MARK: - «تدبّراتي»

struct ReflectionsState: Decodable {
    struct Empty: Decodable { let title, hint, button, route: String }
    struct Sort: Decodable, Identifiable { let key, label: String; let on: Bool; var id: String { key } }
    struct Filter: Decodable, Identifiable { let key, label: String; let dot: String?; let on: Bool; var id: String { key } }

    let rtl, dark, wide, canBack: Bool
    let top, bottom, start, end, lead: Double
    let back, title, subtitle, hint, clear, query, edit: String
    let count: Int
    let items: [ReflectionItem]
    let empty: Empty?
    let none: String?
    let sorts: [Sort]
    let colorsLabel: String
    let colors: [Filter]
    let onPrimary, surfaceVariant: String
    let c: HomeState.Colors

    static func decode(_ json: String) -> ReflectionsState? {
        guard !json.isEmpty, let data = json.data(using: .utf8) else { return nil }
        return try? JSONDecoder().decode(ReflectionsState.self, from: data)
    }
}

final class ReflectionsHostController: UIHostingController<ReflectionsRoot> {
    init(session: NativeReflectionsSession) {
        let model = ReflectionsModel(session: session)
        super.init(rootView: ReflectionsRoot(model: model))
        view.backgroundColor = .clear
        model.onStyle = { [weak self] dark, rtl in self?.applyAppStyle(dark: dark, rtl: rtl) }
        if let s = model.state { applyAppStyle(dark: s.dark, rtl: s.rtl) }
        if #available(iOS 16.4, *) { safeAreaRegions = [] }
    }

    @MainActor required dynamic init?(coder aDecoder: NSCoder) { fatalError() }
}

final class ReflectionsModel: ObservableObject {
    let session: NativeReflectionsSession
    @Published private(set) var state: ReflectionsState? { didSet { if let s = state { onStyle?(s.dark, s.rtl) } } }
    var onStyle: ((Bool, Bool) -> Void)?
    private var token: NSObjectProtocol?

    init(session: NativeReflectionsSession) {
        self.session = session
        state = ReflectionsState.decode(session.state)
        token = NotificationCenter.default.addObserver(forName: Notification.Name("MizanReflectionsState"), object: session, queue: .main) { [weak self] _ in
            guard let self = self, let s = ReflectionsState.decode(self.session.state) else { return }
            self.state = s
        }
    }

    deinit { if let t = token { NotificationCenter.default.removeObserver(t) } }

    func open(_ route: String) { session.open(route: route) }
    func back() { session.back() }
    func query(_ text: String) { session.query(text: text) }
    func sort(_ key: String) { session.sort(key: key) }
    func color(_ key: String) { session.color(key: key) }
}

struct ReflectionsRoot: View {
    @ObservedObject var model: ReflectionsModel
    var body: some View {
        Group {
            if let s = model.state { ReflectionsView(s: s, p: HomePalette(s.c), model: model) } else { Color.clear }
        }
        .ignoresSafeArea()
    }
}

private struct ReflectionsHeaderBottomKey: PreferenceKey {
    static var defaultValue: CGFloat = .greatestFiniteMagnitude
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) { value = nextValue() }
}

struct ReflectionsView: View {
    let s: ReflectionsState
    let p: HomePalette
    let model: ReflectionsModel
    @State private var glass: Double = 0
    @State private var text: String
    @StateObject private var keyboard = QuranTabKeyboard()

    init(s: ReflectionsState, p: HomePalette, model: ReflectionsModel) {
        self.s = s
        self.p = p
        self.model = model
        _text = State(initialValue: s.query)
    }

    private func track(_ headerBottom: CGFloat) {
        let g = qiblaTasbihGlass(top: CGFloat(s.top), headerBottom: headerBottom)
        if g != glass { glass = g }
    }

    var body: some View {
        ZStack(alignment: .top) {
            p.background
            ScrollView(.vertical, showsIndicators: false) {
                VStack(spacing: 0) {
                    QiblaTasbihHeader(title: s.title, subtitle: s.subtitle, symbol: "square.and.pencil",
                                      top: CGFloat(s.top), start: CGFloat(s.start), end: CGFloat(s.end), rtl: s.rtl, p: p)
                        .background(GeometryReader { g in
                            Color.clear.preference(key: ReflectionsHeaderBottomKey.self, value: g.frame(in: .named("reflections")).maxY)
                        })
                    if let e = s.empty {
                        empty(e)
                    } else {
                        VStack(spacing: 10) {
                            QuranTabSearchField(text: $text, hint: s.hint, clear: s.clear, p: p)
                            if !s.colors.isEmpty { filters }
                            if s.count > 1 { sorts }
                        }
                        .padding(.leading, CGFloat(s.start))
                        .padding(.trailing, CGFloat(s.end))
                        LazyVStack(spacing: 10) { list }
                            .padding(.top, 10)
                            .padding(.leading, CGFloat(s.start))
                            .padding(.trailing, CGFloat(s.end))
                    }
                }
                .padding(.bottom, max(CGFloat(s.bottom), keyboard.height + 16))
            }
            .coordinateSpace(name: "reflections")
            .onPreferenceChange(ReflectionsHeaderBottomKey.self) { track($0) }
            QiblaTasbihTopBar(title: s.title, back: s.back, canBack: s.canBack, top: CGFloat(s.top), lead: CGFloat(s.lead),
                              p: p, amount: glass) { model.back() }
        }
        .environment(\.layoutDirection, s.rtl ? .rightToLeft : .leftToRight)
        .environment(\.colorScheme, s.dark ? .dark : .light)
        .onChange(of: text) { model.query($0) }
    }

    /// بطاقة في كل صف على الهاتف، وعمودان على الشاشة العريضة
    @ViewBuilder private var list: some View {
        if let none = s.none {
            HStack(alignment: .top, spacing: 10) {
                Image(systemName: "info.circle.fill").font(.system(size: 18)).foregroundColor(p.primary).accessibilityHidden(true)
                Text(none).font(sys(14)).foregroundColor(p.onPrimaryContainer).frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(14)
            .background(RoundedRectangle(cornerRadius: 14, style: .continuous).fill(p.primaryContainer))
        } else if s.wide {
            ForEach(Array(stride(from: 0, to: s.items.count, by: 2)), id: \.self) { i in
                HStack(alignment: .top, spacing: 10) {
                    card(s.items[i]).frame(maxWidth: .infinity, maxHeight: .infinity)
                    if i + 1 < s.items.count {
                        card(s.items[i + 1]).frame(maxWidth: .infinity, maxHeight: .infinity)
                    } else {
                        Color.clear.frame(maxWidth: .infinity)
                    }
                }
                .fixedSize(horizontal: false, vertical: true)
            }
        } else {
            ForEach(s.items) { n in card(n).fixedSize(horizontal: false, vertical: true) }
        }
    }

    private func card(_ n: ReflectionItem) -> some View {
        ReflectionCard(n: n, p: p, editLabel: s.edit) { model.open($0) }
    }

    /// لا تدبّرات بعد: قلم في نجمة، وكيف يُكتب أول تدبّر، وزر يفتح المصحف حيث وقف القارئ
    private func empty(_ e: ReflectionsState.Empty) -> some View {
        VStack(spacing: 12) {
            ZStack {
                StarEmblem(color: p.gold.opacity(0.55), radius: 60, stroke: 1)
                Image(systemName: "square.and.pencil").font(.system(size: 36, weight: .medium)).foregroundColor(p.primary)
            }
            .frame(width: 132, height: 132)
            .accessibilityHidden(true)
            Text(e.title).font(sys(20, .bold)).foregroundColor(p.onSurface).multilineTextAlignment(.center)
            Text(e.hint).font(sys(16)).foregroundColor(p.onSurfaceVariant).multilineTextAlignment(.center)
                .fixedSize(horizontal: false, vertical: true)
            Button { model.open(e.route) } label: {
                HStack(spacing: 8) {
                    Image(systemName: "book.fill").font(sys(15, .semibold)).accessibilityHidden(true)
                    Text(e.button).font(sys(16, .semibold)).lineLimit(1)
                }
                .foregroundColor(p.onPrimaryContainer)
                .padding(.horizontal, 22).padding(.vertical, 12)
                .background(Capsule().fill(p.primaryContainer))
            }
            .buttonStyle(PressScale())
            .padding(.top, 6)
        }
        .padding(.horizontal, 32)
        .padding(.top, 28)
        .frame(maxWidth: .infinity)
    }

    /// التصفية بالألوان المستعملة: «الكل»، ثم كبسولة لكل لون بنقطته واسمه
    private var filters: some View {
        let onPrimary = HomePalette.color(s.onPrimary)
        return ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(s.colors) { f in
                    Button {
                        UISelectionFeedbackGenerator().selectionChanged()
                        model.color(f.on ? "" : f.key)
                    } label: {
                        HStack(spacing: 8) {
                            if let d = f.dot {
                                Circle().fill(HomePalette.color(d)).frame(width: 12, height: 12)
                                    .overlay(Circle().strokeBorder(f.on ? onPrimary.opacity(0.7) : Color.clear, lineWidth: 1))
                            }
                            Text(f.label).font(sys(14, .bold)).lineLimit(1).foregroundColor(f.on ? onPrimary : p.onSurfaceVariant)
                        }
                        .padding(.horizontal, 14).padding(.vertical, 9)
                        .background(Capsule().fill(f.on ? p.primary : p.surface))
                        .overlay(Capsule().strokeBorder(f.on ? Color.clear : p.outlineVariant, lineWidth: 1))
                    }
                    .buttonStyle(PressScale(scale: 0.94))
                    .accessibilityAddTraits(f.on ? .isSelected : [])
                }
            }
            .padding(.vertical, 1)
        }
        .accessibilityElement(children: .contain)
        .accessibilityLabel(s.colorsLabel)
    }

    private var sorts: some View {
        HStack(spacing: 0) {
            ForEach(s.sorts) { o in
                Button {
                    if !o.on { UISelectionFeedbackGenerator().selectionChanged() }
                    model.sort(o.key)
                } label: {
                    Text(o.label).font(sys(14, .bold)).foregroundColor(o.on ? p.primary : p.onSurfaceVariant)
                        .lineLimit(1).minimumScaleFactor(0.8)
                        .padding(.vertical, 10).padding(.horizontal, 6)
                        .frame(maxWidth: .infinity)
                        .background(
                            RoundedRectangle(cornerRadius: 12, style: .continuous).fill(o.on ? p.surface : Color.clear)
                                .overlay(RoundedRectangle(cornerRadius: 12, style: .continuous)
                                    .strokeBorder(o.on ? p.outlineVariant : Color.clear, lineWidth: 1))
                        )
                        .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityAddTraits(o.on ? .isSelected : [])
            }
        }
        .padding(4)
        .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(HomePalette.color(s.surfaceVariant)))
        .animation(UIAccessibility.isReduceMotionEnabled ? nil : .easeOut(duration: 0.2), value: s.sorts.first?.on ?? true)
    }
}

// MARK: - المدخل في «المحفوظة»

struct ReflectionsEntry: Decodable {
    let title, sub, route, edit: String
    let count: Int
}

/// مدخل «تدبّراتي» في قسم «المحفوظة» من تبويب القرآن: عددها وآخر ما كُتب، أو ما هي إن لم يُكتب شيء بعد
struct ReflectionsEntryCard: View {
    let e: ReflectionsEntry
    let p: HomePalette
    let action: () -> Void

    var body: some View {
        let shape = RoundedRectangle(cornerRadius: 20, style: .continuous)
        Button(action: action) {
            HStack(spacing: 12) {
                Image(systemName: "square.and.pencil").font(.system(size: 20, weight: .semibold)).foregroundColor(p.primary)
                    .frame(width: 46, height: 46)
                    .background(RoundedRectangle(cornerRadius: 14, style: .continuous).fill(p.surface))
                    .accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 2) {
                    HStack(spacing: 8) {
                        Text(e.title).font(sys(17, .bold)).foregroundColor(p.onSurface).lineLimit(1)
                        if e.count > 0 {
                            Text(verbatim: "\(e.count)").font(sys(12, .bold)).foregroundColor(p.onSurface)
                                .padding(.horizontal, 9).padding(.vertical, 2)
                                .background(Capsule().fill(p.gold.opacity(0.24)))
                        }
                    }
                    Text(verbatim: e.sub).font(sys(14)).foregroundColor(p.onSurfaceVariant).lineLimit(2)
                        .multilineTextAlignment(.leading)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                Image(systemName: "chevron.forward").font(.system(size: 14, weight: .semibold)).foregroundColor(p.primary)
                    .accessibilityHidden(true)
            }
            .padding(14)
            .background(p.primaryContainer.opacity(0.55))
            .clipShape(shape)
            .overlay(shape.strokeBorder(p.gold.opacity(0.45), lineWidth: 1))
            .contentShape(shape)
        }
        .buttonStyle(PressScale(scale: 0.98))
        .accessibilityElement(children: .combine)
        .accessibilityAddTraits(.isButton)
    }
}
