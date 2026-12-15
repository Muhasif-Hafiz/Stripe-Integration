package com.example.shop.payment

import kotlinx.coroutines.delay

/** The only thing that changes when your real backend is ready. */
interface PaymentBackend {
    /** Send an order or cart id, never an amount: the server decides the price. */
    suspend fun createPaymentSession(orderId: String): Result<PaymentSession>
}

class FakePaymentBackend : PaymentBackend {
    override suspend fun createPaymentSession(orderId: String): Result<PaymentSession> {
        delay(600) // behave like a network call

        val key = StripeTestConfig.PUBLISHABLE_KEY
        val secret = StripeTestConfig.PAYMENT_INTENT_CLIENT_SECRET
        if (!key.startsWith("pk_test_") || key.endsWith("REPLACE_ME") || "_secret_" !in secret) {
            return Result.failure(
                IllegalStateException("Add your test values in StripeTestConfig.kt"),
            )
        }

        val customerId = StripeTestConfig.CUSTOMER_ID
        val customerSecret = StripeTestConfig.CUSTOMER_SESSION_CLIENT_SECRET
        val customer = if (customerId.isNotBlank() && customerSecret.isNotBlank()) {
            StripeCustomer(customerId, customerSecret)
        } else {
            null
        }
        return Result.success(PaymentSession(key, secret, customer))
    }
}
