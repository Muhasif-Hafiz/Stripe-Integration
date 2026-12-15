package com.example.shop.payment

const val MERCHANT_NAME = "My Shop"

data class StripeCustomer(
    val customerId: String,
    val sessionClientSecret: String,
)

data class PaymentSession(
    val publishableKey: String,
    val clientSecret: String,
    val customer: StripeCustomer? = null,
)

sealed interface PaymentOutcome {
    data object Completed : PaymentOutcome
    data object Canceled : PaymentOutcome
    data class Failed(val message: String) : PaymentOutcome
}
