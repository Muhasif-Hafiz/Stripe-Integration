import UIKit
import Shared
import StripePaymentSheet

final class StripePresenter: IosPaymentPresenter {
    private var paymentSheet: PaymentSheet?

    func present(session: PaymentSession, handler: IosPaymentResultHandler) {
        // Compose calls this on the main thread.
        MainActor.assumeIsolated {
            STPAPIClient.shared.publishableKey = session.publishableKey

            var configuration = PaymentSheet.Configuration()
            configuration.merchantDisplayName = "My Shop"
            configuration.returnURL = "myshop://stripe-redirect"
            if let customer = session.customer {
                configuration.customer = .init(
                    id: customer.customerId,
                    customerSessionClientSecret: customer.sessionClientSecret
                )
            }

            guard let presenter = Self.topViewController() else {
                handler.onFailed(message: "No screen to present from")
                return
            }

            let sheet = PaymentSheet(
                paymentIntentClientSecret: session.clientSecret,
                configuration: configuration
            )
            paymentSheet = sheet
            sheet.present(from: presenter) { result in
                switch result {
                case .completed: handler.onCompleted()
                case .canceled: handler.onCanceled()
                case .failed(let error): handler.onFailed(message: error.localizedDescription)
                }
            }
        }
    }

    @MainActor
    private static func topViewController() -> UIViewController? {
        let window = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .flatMap { $0.windows }
            .first { $0.isKeyWindow }
        var top = window?.rootViewController
        while let next = top?.presentedViewController { top = next }
        return top
    }
}
