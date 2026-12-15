// xcode: set sdk=iOS

import SwiftUI
import Shared
import StripePaymentSheet

struct ComposeView: UIViewControllerRepresentable {
    let presenter: StripePresenter

    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController(presenter: presenter)
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

@main
struct iOSApp: App {
    private let presenter = StripePresenter()

    var body: some Scene {
        WindowGroup {
            ComposeView(presenter: presenter)
                .ignoresSafeArea()
                .onOpenURL { url in _ = StripeAPI.handleURLCallback(with: url) }
        }
    }
}
