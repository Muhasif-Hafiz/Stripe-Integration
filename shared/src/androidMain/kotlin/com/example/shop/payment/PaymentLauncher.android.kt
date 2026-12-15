package com.example.shop.payment

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult

@Composable
actual fun rememberPaymentLauncher(onResult: (PaymentOutcome) -> Unit): PaymentLauncher {
    val context = LocalContext.current.applicationContext
    val currentOnResult by rememberUpdatedState(onResult)

    val paymentSheet = remember {
        PaymentSheet.Builder { result -> currentOnResult(result.toOutcome()) }
    }.build()

    return remember(paymentSheet, context) {
        PaymentLauncher { session ->
            PaymentConfiguration.init(context, session.publishableKey)

            val configuration = PaymentSheet.Configuration.Builder(MERCHANT_NAME)
                .googlePay(
                    PaymentSheet.GooglePayConfiguration(
                        // Switch to Production only with a live key.
                        environment = PaymentSheet.GooglePayConfiguration.Environment.Test,
                        countryCode = "US", // your Stripe account's country
                        currencyCode = "USD",
                    ),
                )

            session.customer?.let {
                configuration.customer(
                    PaymentSheet.CustomerConfiguration.createWithCustomerSession(
                        id = it.customerId,
                        clientSecret = it.sessionClientSecret,
                    ),
                )
            }

            paymentSheet.presentWithPaymentIntent(session.clientSecret, configuration.build())
        }
    }
}

private fun PaymentSheetResult.toOutcome(): PaymentOutcome = when (this) {
    is PaymentSheetResult.Completed -> PaymentOutcome.Completed
    is PaymentSheetResult.Canceled -> PaymentOutcome.Canceled
    is PaymentSheetResult.Failed ->
        PaymentOutcome.Failed(error.localizedMessage ?: "Payment failed")
}
