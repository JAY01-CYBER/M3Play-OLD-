import SwiftUI

struct LibraryView: View {
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                header
                emptyState
                lyricsCard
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
            Text("LIBRARY")
                .font(.system(size: 12, weight: .semibold))
                .tracking(2.6)
                .foregroundColor(Stage.accent)
            Text("Playlists, albums and favourites")
                .font(.system(size: 30, weight: .bold, design: .rounded))
                .fixedSize(horizontal: false, vertical: true)
        }
    }

    private var emptyState: some View {
        VStack(alignment: .leading, spacing: 10) {
            Image(systemName: "square.stack.fill")
                .font(.system(size: 28, weight: .semibold))
                .foregroundColor(Stage.accent)
            Text("Nothing saved yet")
                .font(.system(size: 18, weight: .bold, design: .rounded))
            Text("Playlists and albums will appear here once the iOS library sync is connected.")
                .font(.subheadline)
                .foregroundColor(.secondary)
                .fixedSize(horizontal: false, vertical: true)
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Stage.cardBackground)
        .clipShape(RoundedRectangle(cornerRadius: Stage.radius, style: .continuous))
    }

    private var lyricsCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("AVAILABLE NOW")
                .font(.system(size: 11, weight: .semibold))
                .tracking(2.2)
                .foregroundColor(.secondary)
            NavigationLink(destination: LyricsSearchView()) {
                HStack(spacing: 14) {
                    Image(systemName: "text.quote")
                        .font(.system(size: 18, weight: .semibold))
                        .foregroundColor(Stage.accent)
                        .frame(width: 44, height: 44)
                        .background(Stage.accent.opacity(0.14))
                        .clipShape(RoundedRectangle(cornerRadius: Stage.radiusSmall, style: .continuous))
                    VStack(alignment: .leading, spacing: 2) {
                        Text("Lyrics")
                            .font(.body.weight(.semibold))
                            .foregroundColor(.primary)
                        Text("Search synced lyrics for any song")
                            .font(.footnote)
                            .foregroundColor(.secondary)
                    }
                    Spacer()
                    Image(systemName: "chevron.right")
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundColor(.secondary)
                }
                .padding(14)
                .background(Stage.backgroundElevated)
                .clipShape(RoundedRectangle(cornerRadius: Stage.radius, style: .continuous))
            }
            .buttonStyle(.plain)
        }
    }
}
