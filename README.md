# Stripe PaymentSheet for Compose Multiplatform

Android (AGP 9 layout: `:shared` + `:androidApp`) and iOS, with a fake backend.
NOT compiled or run yet: treat the first Gradle sync as the first real check.

## Add to your project
Start from your existing (or a wizard-generated) project and copy:
- `shared/src/**` and the dependencies in `shared/build.gradle.kts`
- the `stripe` lines of `gradle/libs.versions.toml`
- `MainActivity.kt` and the `meta-data` entry in the manifest
Replace `com.example.shop` with your package. The Gradle wrapper jar/scripts are not included.
Need: JDK 17+, an Android Studio that supports AGP 9.5, SDK 37.

## Get test values (no backend)
Install the Stripe CLI, then:

    stripe sandbox create --email you@example.com     # prints a pk_test_ publishable key
    stripe payment_intents create --amount=1099 --currency=usd \
      -d "automatic_payment_methods[enabled]=true"    # copy client_secret

An anonymous sandbox expires in 7 days unless you run `stripe sandbox claim`.
Paste both values into `StripeTestConfig.kt`.

After one successful payment, create a new PaymentIntent and paste its secret.

### Saved cards (optional)
    stripe customers create                            # cus_...
    stripe post /v1/customer_sessions -d customer=cus_XXX \
      -d "components[mobile_payment_element][enabled]=true" \
      -d "components[mobile_payment_element][features][payment_method_save]=enabled" \
      -d "components[mobile_payment_element][features][payment_method_redisplay]=enabled" \
      -d "components[mobile_payment_element][features][payment_method_remove]=enabled"
Create the PaymentIntent with `--customer=cus_XXX`, then fill both customer fields.

## Test cards (any future expiry, any CVC)
    4242 4242 4242 4242   succeeds
    4000 0025 0000 3155   asks for 3D Secure
    4000 0000 0000 9995   declined, insufficient funds

## iOS
1. Xcode > File > Add Package Dependencies: https://github.com/stripe/stripe-ios-spm
   (27.0.0), add **StripePaymentSheet** to the app target.
2. Add URL scheme `myshop` (target > Info > URL Types).
3. Use the two Swift files (replace your wizard's `iOSApp.swift`).

## When the backend is ready
Implement `PaymentBackend` with an HTTP call and use it instead of `FakePaymentBackend`.
Suggested `POST /payment-sheet` body `{ "orderId": "..." }`, response:

    { "publishableKey": "pk_...", "paymentIntent": "pi_..._secret_...",
      "customer": "cus_...", "customerSessionClientSecret": "..." }

Server must: price the order itself, create the PaymentIntent with the secret key,
and fulfil only on the `payment_intent.succeeded` webhook (not the app's callback).

## Before going live (India)
- Stripe India is invite-only and does not offer UPI to Indian businesses.
  If your buyers are in India, look at a gateway with UPI before building further.
- Indian cards are charged in INR; change currency, country code and the price label.
- Foreign-card payments need customer name, billing address and a description,
  plus a shipping address and an IEC for physical goods.
- Google Pay is not available for domestic payments on Stripe India accounts.
