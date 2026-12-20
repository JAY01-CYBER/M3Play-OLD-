import SwiftUI

enum Stage {
    static let accent = Color(uiColor: UIColor { traits in
        traits.userInterfaceStyle == .dark
            ? UIColor(red: 1.0, green: 0.77, blue: 0.24, alpha: 1)
            : UIColor(red: 0.73, green: 0.45, blue: 0.02, alpha: 1)
    })
    static let accentDeep = Color(uiColor: UIColor { traits in
        traits.userInterfaceStyle == .dark
            ? UIColor(red: 0.91, green: 0.55, blue: 0.08, alpha: 1)
            : UIColor(red: 0.58, green: 0.34, blue: 0.0, alpha: 1)
    })
    static let onAccent = Color.black
    static let background = Color(uiColor: UIColor { traits in
        traits.userInterfaceStyle == .dark
            ? UIColor(red: 0.05, green: 0.05, blue: 0.07, alpha: 1)
            : UIColor(red: 0.98, green: 0.97, blue: 0.95, alpha: 1)
    })
    static let backgroundElevated = Color(uiColor: UIColor { traits in
        traits.userInterfaceStyle == .dark
            ? UIColor(red: 0.10, green: 0.10, blue: 0.13, alpha: 1)
            : UIColor(red: 1.0, green: 1.0, blue: 1.0, alpha: 1)
    })
    static let cardBackground = Color(uiColor: UIColor { traits in
        traits.userInterfaceStyle == .dark
            ? UIColor(red: 0.12, green: 0.12, blue: 0.16, alpha: 1)
            : UIColor(red: 1.0, green: 1.0, blue: 1.0, alpha: 1)
    })
    static let fieldBackground = Color(uiColor: UIColor { traits in
        traits.userInterfaceStyle == .dark
            ? UIColor(red: 0.16, green: 0.16, blue: 0.21, alpha: 1)
            : UIColor(red: 0.93, green: 0.92, blue: 0.90, alpha: 1)
    })
    static let screenBackground = background
    static let hairline = Color(uiColor: .separator)
    static let radius: CGFloat = 24
    static let radiusSmall: CGFloat = 14
    static let radiusPill: CGFloat = 999
}
