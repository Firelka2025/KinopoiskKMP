import SwiftUI
import CinemaKit

struct RootView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController { RootKt.rootController() }
    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}

@main struct FilmDeck: App {
    var body: some Scene {
        WindowGroup { RootView().ignoresSafeArea() }
    }
}
