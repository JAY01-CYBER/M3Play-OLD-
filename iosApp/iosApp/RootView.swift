import SwiftUI

enum AppTab: String, CaseIterable, Identifiable {
    case home
    case explore
    case library
    case settings

    var id: String { rawValue }

    var title: String {
        switch self {
        case .home: return "Home"
        case .explore: return "Explore"
        case .library: return "Library"
        case .settings: return "Settings"
        }
    }

    var icon: String {
        switch self {
        case .home: return "house.fill"
        case .explore: return "sparkles"
        case .library: return "music.note.list"
        case .settings: return "gearshape.fill"
        }
    }
}

struct RootView: View {
    @State private var selectedTab: AppTab = .home

    var body: some View {
        ZStack(alignment: .bottom) {
            Stage.background.ignoresSafeArea()

            Group {
                switch selectedTab {
                case .home:
                    NavigationView { HomeView() }
                        .navigationViewStyle(.stack)
                case .explore:
                    NavigationView { ExploreView() }
                        .navigationViewStyle(.stack)
                case .library:
                    NavigationView { LibraryView() }
                        .navigationViewStyle(.stack)
                case .settings:
                    NavigationView { SettingsView() }
                        .navigationViewStyle(.stack)
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .padding(.bottom, 76)

            FloatingNavBar(selected: $selectedTab)
                .padding(.horizontal, 16)
                .padding(.bottom, 8)
        }
        .tint(Stage.accent)
    }
}

struct FloatingNavBar: View {
    @Binding var selected: AppTab

    var body: some View {
        HStack(spacing: 4) {
            ForEach(AppTab.allCases) { tab in
                let isSelected = selected == tab
                Button {
                    withAnimation(.spring(response: 0.35, dampingFraction: 0.78)) {
                        selected = tab
                    }
                } label: {
                    VStack(spacing: 3) {
                        Image(systemName: tab.icon)
                            .font(.system(size: 19, weight: isSelected ? .semibold : .regular))
                        Text(tab.title)
                            .font(.system(size: 10, weight: isSelected ? .semibold : .regular))
                    }
                    .frame(maxWidth: .infinity, minHeight: 52)
                    .foregroundColor(isSelected ? Stage.onAccent : .secondary)
                    .background(
                        Group {
                            if isSelected {
                                Capsule().fill(Stage.accent)
                            } else {
                                Color.clear
                            }
                        }
                    )
                    .contentShape(Capsule())
                }
                .buttonStyle(.plain)
                .accessibilityLabel(tab.title)
                .accessibilityAddTraits(isSelected ? .isSelected : [])
            }
        }
        .padding(6)
        .background(
            Stage.backgroundElevated
                .opacity(0.96)
                .shadow(color: Color.black.opacity(0.28), radius: 18, x: 0, y: 8)
        )
        .clipShape(Capsule())
        .overlay(
            Capsule().stroke(Stage.hairline.opacity(0.35), lineWidth: 1)
        )
    }
}
