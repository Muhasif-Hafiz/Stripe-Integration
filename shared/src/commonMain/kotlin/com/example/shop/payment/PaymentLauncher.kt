package com.example.shop.payment

import androidx.compose.runtime.Composable

fun interface PaymentLauncher {
    fun launch(session: PaymentSession)
}

@Composable
expect fun rememberPaymentLauncher(onResult: (PaymentOutcome) -> Unit): PaymentLauncher
