import SwiftUI
import UIKit
import M3PlayShared

struct LyricsSearchView: View {
    @State private var title = ""
    @State private var artist = ""
    @State private var durationText = ""
    @State private var isLoading = false
    @State private var lyrics: SharedLyrics?
    @State private var timedLines: [SharedLyricLine] = []
    @State private var errorMessage: String?

    private let core = M3PlayCore()

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                header
                searchCard
                resultSection
            }
            .padding(.horizontal, 20)
            .padding(.top, 8)
            .padding(.bottom, 32)
        }
        .background(Stage.screenBackground.ignoresSafeArea())
        .navigationTitle("Lyrics")
        .navigationBarTitleDisplayMode(.inline)
    }

    private var header: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("LYRICS")
                .font(.caption.weight(.semibold))
                .tracking(2.4)
                .foregroundColor(Stage.accent)
            Text("Find synced lyrics for any track")
                .font(.system(size: 32, weight: .bold, design: .rounded))
                .fixedSize(horizontal: false, vertical: true)
            Text("Searches LRCLIB, KuGou, NetEase, QQ Music, Lyrics.ovh and ChartLyrics for synced and word-by-word lyrics.")
                .font(.subheadline)
                .foregroundColor(.secondary)
                .fixedSize(horizontal: false, vertical: true)
        }
    }

    private var searchCard: some View {
        VStack(alignment: .leading, spacing: 14) {
            field(label: "Song title", placeholder: "e.g. Tum Hi Ho", text: $title, autocapitalize: .words)
            field(label: "Artist", placeholder: "e.g. Arijit Singh", text: $artist, autocapitalize: .words)
            field(label: "Duration in seconds (optional)", placeholder: "e.g. 262", text: $durationText, keyboard: .numberPad)

            Button(action: search) {
                HStack(spacing: 8) {
                    if isLoading {
                        ProgressView()
                            .progressViewStyle(.circular)
                            .tint(.black)
                    } else {
                        Image(systemName: "magnifyingglass")
                    }
                    Text(isLoading ? "Searching…" : "Search lyrics")
                        .font(.headline)
                }
                .frame(maxWidth: .infinity, minHeight: 50)
                .foregroundColor(.black)
                .background(Stage.accent)
                .clipShape(RoundedRectangle(cornerRadius: Stage.radiusSmall, style: .continuous))
            }
            .disabled(isLoading)
            .opacity(isLoading ? 0.7 : 1.0)
            .accessibilityLabel("Search lyrics")
        }
        .padding(16)
        .background(Stage.cardBackground)
        .clipShape(RoundedRectangle(cornerRadius: Stage.radius, style: .continuous))
    }

    private func field(
        label: String,
        placeholder: String,
        text: Binding<String>,
        keyboard: UIKeyboardType = .default,
        autocapitalize: TextInputAutocapitalization = .never
    ) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(label)
                .font(.caption.weight(.medium))
                .foregroundColor(.secondary)
            TextField(placeholder, text: text)
                .textFieldStyle(.plain)
                .keyboardType(keyboard)
                .textInputAutocapitalization(autocapitalize)
                .autocorrectionDisabled()
                .submitLabel(.search)
                .padding(.horizontal, 12)
                .frame(minHeight: 44)
                .background(Stage.fieldBackground)
                .clipShape(RoundedRectangle(cornerRadius: Stage.radiusSmall, style: .continuous))
                .accessibilityLabel(label)
        }
    }

    @ViewBuilder
    private var resultSection: some View {
        if isLoading {
            VStack(alignment: .leading, spacing: 10) {
                RoundedRectangle(cornerRadius: 8, style: .continuous)
                    .fill(Stage.fieldBackground)
                    .frame(height: 18)
                    .frame(maxWidth: 180, alignment: .leading)
                ForEach(0..<5, id: \.self) { _ in
                    RoundedRectangle(cornerRadius: 8, style: .continuous)
                        .fill(Stage.fieldBackground)
                        .frame(height: 14)
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
            }
            .padding(16)
            .background(Stage.cardBackground)
            .clipShape(RoundedRectangle(cornerRadius: Stage.radius, style: .continuous))
            .accessibilityLabel("Loading lyrics")
        } else if let errorMessage = errorMessage {
            VStack(alignment: .leading, spacing: 12) {
                Label("Could not load lyrics", systemImage: "exclamationmark.triangle")
                    .font(.headline)
                Text(errorMessage)
                    .font(.subheadline)
                    .foregroundColor(.secondary)
                    .fixedSize(horizontal: false, vertical: true)
                Button("Try again", action: search)
                    .font(.subheadline.weight(.semibold))
                    .frame(minHeight: 44)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(16)
            .background(Stage.cardBackground)
            .clipShape(RoundedRectangle(cornerRadius: Stage.radius, style: .continuous))
        } else if let lyrics = lyrics {
            lyricsCard(lyrics)
        } else {
            VStack(alignment: .leading, spacing: 8) {
                Text("No lyrics loaded yet")
                    .font(.headline)
                Text("Enter a song and artist above to fetch synced lyrics from the shared Kotlin core.")
                    .font(.subheadline)
                    .foregroundColor(.secondary)
                    .fixedSize(horizontal: false, vertical: true)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(16)
            .background(Stage.cardBackground)
            .clipShape(RoundedRectangle(cornerRadius: Stage.radius, style: .continuous))
        }
    }

    private func lyricsCard(_ lyrics: SharedLyrics) -> some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack {
                Text("Lyrics")
                    .font(.title3.weight(.bold))
                Spacer()
                Text(lyrics.source)
                    .font(.caption.weight(.semibold))
                    .padding(.horizontal, 10)
                    .padding(.vertical, 4)
                    .foregroundColor(Stage.accent)
                    .background(Stage.accent.opacity(0.14))
                    .clipShape(Capsule())
            }

            if timedLines.isEmpty {
                Text(lyrics.text)
                    .font(.body)
                    .lineSpacing(5)
                    .fixedSize(horizontal: false, vertical: true)
                    .textSelection(.enabled)
            } else {
                VStack(alignment: .leading, spacing: 14) {
                    ForEach(Array(timedLines.enumerated()), id: \.offset) { _, line in
                        HStack(alignment: .top, spacing: 12) {
                            Text(timestamp(line.startMs))
                                .font(.system(.caption, design: .monospaced))
                                .foregroundColor(Stage.accent)
                                .frame(width: 44, alignment: .leading)
                            VStack(alignment: .leading, spacing: 3) {
                                Text(line.text)
                                    .font(.body.weight(.medium))
                                    .fixedSize(horizontal: false, vertical: true)
                                if !line.words.isEmpty {
                                    LazyVGrid(
                                        columns: [GridItem(.adaptive(minimum: 44), spacing: 4)],
                                        alignment: .leading,
                                        spacing: 4
                                    ) {
                                        ForEach(Array(line.words.enumerated()), id: \.offset) { _, word in
                                            Text(word.text)
                                                .font(.caption)
                                                .foregroundColor(Stage.onAccent)
                                                .padding(.horizontal, 6)
                                                .padding(.vertical, 2)
                                                .background(
                                                    Stage.accent.opacity(wordOpacity(word))
                                                )
                                                .clipShape(Capsule())
                                        }
                                    }
                                    .padding(.top, 2)
                                }
                                if let translation = line.translation, !translation.isEmpty {
                                    Text(translation)
                                        .font(.footnote)
                                        .foregroundColor(.secondary)
                                        .fixedSize(horizontal: false, vertical: true)
                                }
                            }
                        }
                    }
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(16)
        .background(Stage.cardBackground)
        .clipShape(RoundedRectangle(cornerRadius: Stage.radius, style: .continuous))
    }

    private func timestamp(_ milliseconds: Int32) -> String {
        let totalSeconds = Int(milliseconds) / 1000
        return String(format: "%d:%02d", totalSeconds / 60, totalSeconds % 60)
    }

    private func wordOpacity(_ word: SharedLyricWord) -> Double {
        let start = Int(word.startMs)
        let end = Int(word.endMs)
        return end > start ? 0.85 : 0.6
    }

    private func search() {
        let cleanTitle = title.trimmingCharacters(in: .whitespacesAndNewlines)
        let cleanArtist = artist.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !cleanTitle.isEmpty else {
            lyrics = nil
            timedLines = []
            errorMessage = "Add a song title to search."
            return
        }
        let duration = Int32(durationText.trimmingCharacters(in: .whitespacesAndNewlines)) ?? 0
        isLoading = true
        errorMessage = nil
        lyrics = nil
        timedLines = []

        core.fetchLyrics(
            title: cleanTitle,
            artist: cleanArtist,
            durationSeconds: duration,
            album: nil
        ) { result, message in
            DispatchQueue.main.async {
                isLoading = false
                if let result = result {
                    lyrics = result
                    timedLines = core.parseLyrics(content: result.text)
                } else {
                    errorMessage = message ?? "No lyrics found for this track."
                }
            }
        }
    }
}
