package com.example.shop.payment

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf

/** Implemented in Swift, because Stripe's PaymentSheet is a Swift-only API. */
interface IosPaymentPresenter {
    fun present(session: PaymentSession, handler: IosPaymentResultHandler)
}

interface IosPaymentResultHandler {
    fun onCompleted()
    fun onCanceled()
    fun onFailed(message: String)
}

val LocalIosPaymentPresenter = staticCompositionLocalOf<IosPaymentPresenter> {
    error("IosPaymentPresenter was not provided")
}

@Composable
actual fun rememberPaymentLauncher(onResult: (PaymentOutcome) -> Unit): PaymentLauncher {
    val presenter = LocalIosPaymentPresenter.current
    val currentOnResult by rememberUpdatedState(onResult)

    return remember(presenter) {
        PaymentLauncher { session ->
            presenter.present(
                session,
                object : IosPaymentResultHandler {
                    override fun onCompleted() = currentOnResult(PaymentOutcome.Completed)
                    override fun onCanceled() = currentOnResult(PaymentOutcome.Canceled)
                    override fun onFailed(message: String) =
                        currentOnResult(PaymentOutcome.Failed(message))
                },
            )
        }
    }
}
