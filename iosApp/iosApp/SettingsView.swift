import SwiftUI

struct SettingsView: View {
    @AppStorage("appearanceMode") private var appearanceMode = "system"

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                header
                appearanceCard
                aboutCard
            }
            .padding(.horizontal, 20)
            .padding(.top, 12)
            .padding(.bottom, 32)
        }
        .background(Stage.background.ignoresSafeArea())
        .navigationBarHidden(true)
        .preferredColorScheme(preferredScheme)
    }

    private var preferredScheme: ColorScheme? {
        switch appearanceMode {
        case "light": return .light
        case "dark": return .dark
        default: return nil
        }
    }

    private var header: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text("SETTINGS")
                .font(.system(size: 12, weight: .semibold))
                .tracking(2.6)
                .foregroundColor(Stage.accent)
            Text("Make it yours")
                .font(.system(size: 30, weight: .bold, design: .rounded))
                .fixedSize(horizontal: false, vertical: true)
        }
    }

    private var appearanceCard: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text("Appearance")
                .font(.headline)
            HStack(spacing: 8) {
                modeButton(title: "System", value: "system", icon: "circle.lefthalf.filled")
                modeButton(title: "Light", value: "light", icon: "sun.max.fill")
                modeButton(title: "Dark", value: "dark", icon: "moon.fill")
            }
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Stage.cardBackground)
        .clipShape(RoundedRectangle(cornerRadius: Stage.radius, style: .continuous))
    }

    private func modeButton(title: String, value: String, icon: String) -> some View {
        let isSelected = appearanceMode == value
        return Button {
            withAnimation(.easeInOut(duration: 0.2)) {
                appearanceMode = value
            }
        } label: {
            VStack(spacing: 6) {
                Image(systemName: icon)
                    .font(.system(size: 17, weight: .semibold))
                Text(title)
                    .font(.caption.weight(.semibold))
            }
            .frame(maxWidth: .infinity, minHeight: 60)
            .foregroundColor(isSelected ? Stage.onAccent : .primary)
            .background(isSelected ? Stage.accent : Stage.fieldBackground)
            .clipShape(RoundedRectangle(cornerRadius: Stage.radiusSmall, style: .continuous))
        }
        .buttonStyle(.plain)
        .accessibilityLabel("\(title) appearance")
        .accessibilityAddTraits(isSelected ? .isSelected : [])
    }

    private var aboutCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("About")
                .font(.headline)
            row(label: "App", value: "M3 Play")
            row(label: "Version", value: "\(appVersion) (\(buildNumber))")
            row(label: "Lyrics core", value: "Shared Kotlin (LRCLIB + KuGou)")
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Stage.cardBackground)
        .clipShape(RoundedRectangle(cornerRadius: Stage.radius, style: .continuous))
    }

    private func row(label: String, value: String) -> some View {
        HStack {
            Text(label)
                .font(.subheadline)
                .foregroundColor(.secondary)
            Spacer()
            Text(value)
                .font(.subheadline.weight(.medium))
        }
    }

    private var appVersion: String {
        Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "1.0"
    }

    private var buildNumber: String {
        Bundle.main.infoDictionary?["CFBundleVersion"] as? String ?? "1"
    }
}
