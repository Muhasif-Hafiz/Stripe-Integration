package com.example.shop.payment

/**
 * TEMPORARY stand-in for your server's response. Test values only.
 * NEVER put a secret key (sk_... or rk...) anywhere in the app.
 * Delete this file once the backend exists.
 */
internal object StripeTestConfig {
    const val PUBLISHABLE_KEY = ""

    // Looks like pi_123_secret_456. One successful payment uses it up.
    const val PAYMENT_INTENT_CLIENT_SECRET = ""

    // Optional, for saved cards. Leave both blank for guest checkout.
    const val CUSTOMER_ID = ""
    const val CUSTOMER_SESSION_CLIENT_SECRET = ""
}
