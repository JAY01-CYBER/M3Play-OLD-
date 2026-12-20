import SwiftUI

struct HomeView: View {
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                header
                heroCard
                quickActions
            }
            .padding(.horizontal, 20)
            .padding(.top, 12)
            .padding(.bottom, 32)
        }
        .background(Stage.background.ignoresSafeArea())
        .navigationBarHidden(true)
    }

    private var header: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text("M3 PLAY")
                .font(.system(size: 12, weight: .semibold))
                .tracking(2.6)
                .foregroundColor(Stage.accent)
            Text("Your music, beautifully staged")
                .font(.system(size: 30, weight: .bold, design: .rounded))
                .foregroundColor(.primary)
                .fixedSize(horizontal: false, vertical: true)
        }
    }

    private var heroCard: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text("TONIGHT'S SOUND")
                .font(.system(size: 11, weight: .semibold))
                .tracking(2.2)
                .foregroundColor(Stage.accent)

            Text("Find synced lyrics for any track")
                .font(.system(size: 24, weight: .bold, design: .rounded))
                .fixedSize(horizontal: false, vertical: true)

            Text("Search LRCLIB first, then KuGou, and follow along line by line.")
                .font(.subheadline)
                .foregroundColor(.secondary)
                .fixedSize(horizontal: false, vertical: true)

            NavigationLink(destination: LyricsSearchView()) {
                HStack(spacing: 8) {
                    Image(systemName: "magnifyingglass")
                    Text("Search lyrics")
                        .font(.headline)
                }
                .frame(maxWidth: .infinity, minHeight: 50)
                .foregroundColor(Stage.onAccent)
                .background(Stage.accent)
                .clipShape(Capsule())
            }
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Stage.cardBackground)
        .clipShape(RoundedRectangle(cornerRadius: Stage.radius, style: .continuous))
    }

    private var quickActions: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("QUICK ACTIONS")
                .font(.system(size: 11, weight: .semibold))
                .tracking(2.2)
                .foregroundColor(.secondary)

            NavigationLink(destination: LyricsSearchView()) {
                quickRow(icon: "music.note.list", title: "Lyrics search", subtitle: "Timed lines with translations")
            }
            NavigationLink(destination: LyricsSearchView()) {
                quickRow(icon: "heart.fill", title: "Save a favourite", subtitle: "Find a song and keep its lyrics handy")
            }
        }
    }

    private func quickRow(icon: String, title: String, subtitle: String) -> some View {
        HStack(spacing: 14) {
            Image(systemName: icon)
                .font(.system(size: 18, weight: .semibold))
                .foregroundColor(Stage.accent)
                .frame(width: 44, height: 44)
                .background(Stage.accent.opacity(0.14))
                .clipShape(RoundedRectangle(cornerRadius: Stage.radiusSmall, style: .continuous))

            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.body.weight(.semibold))
                    .foregroundColor(.primary)
                Text(subtitle)
                    .font(.footnote)
                    .foregroundColor(.secondary)
            }
            Spacer()
            Image(systemName: "chevron.right")
                .font(.system(size: 13, weight: .semibold))
                .foregroundColor(.secondary)
        }
        .padding(14)
        .background(Stage.cardBackground)
        .clipShape(RoundedRectangle(cornerRadius: Stage.radius, style: .continuous))
    }
}
