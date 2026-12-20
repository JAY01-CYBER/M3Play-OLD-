import SwiftUI

struct ExploreView: View {
    private let moods: [(String, String, String)] = [
        ("Focus", "Low-key beats for deep work", "book.fill"),
        ("Energy", "Loud, fast and unstoppable", "bolt.fill"),
        ("Chill", "Slow evenings, warm sound", "moon.stars.fill"),
        ("Party", "Turn the room up", "sparkles")
    ]

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                header
                LazyVGrid(
                    columns: [GridItem(.flexible(), spacing: 14), GridItem(.flexible(), spacing: 14)],
                    spacing: 14
                ) {
                    ForEach(moods, id: \.0) { mood in
                        NavigationLink(destination: LyricsSearchView()) {
                            moodCard(title: mood.0, subtitle: mood.1, icon: mood.2)
                        }
                        .buttonStyle(.plain)
                    }
                }
                noteCard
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
            Text("EXPLORE")
                .font(.system(size: 12, weight: .semibold))
                .tracking(2.6)
                .foregroundColor(Stage.accent)
            Text("Pick a mood for tonight")
                .font(.system(size: 30, weight: .bold, design: .rounded))
                .fixedSize(horizontal: false, vertical: true)
            Text("Browse starts from these moods. On iOS, browsing opens lyrics search for now.")
                .font(.subheadline)
                .foregroundColor(.secondary)
                .fixedSize(horizontal: false, vertical: true)
        }
    }

    private func moodCard(title: String, subtitle: String, icon: String) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            Image(systemName: icon)
                .font(.system(size: 20, weight: .semibold))
                .foregroundColor(Stage.accent)
            Spacer(minLength: 12)
            Text(title)
                .font(.system(size: 18, weight: .bold, design: .rounded))
                .foregroundColor(.primary)
            Text(subtitle)
                .font(.caption)
                .foregroundColor(.secondary)
                .fixedSize(horizontal: false, vertical: true)
        }
        .padding(16)
        .frame(maxWidth: .infinity, minHeight: 148, alignment: .leading)
        .background(Stage.cardBackground)
        .clipShape(RoundedRectangle(cornerRadius: Stage.radius, style: .continuous))
    }

    private var noteCard: some View {
        HStack(spacing: 12) {
            Image(systemName: "info.circle.fill")
                .foregroundColor(Stage.accent)
            Text("Full mood browsing and the player arrive with the native iOS audio engine.")
                .font(.footnote)
                .foregroundColor(.secondary)
                .fixedSize(horizontal: false, vertical: true)
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Stage.backgroundElevated)
        .clipShape(RoundedRectangle(cornerRadius: Stage.radius, style: .continuous))
    }
}
