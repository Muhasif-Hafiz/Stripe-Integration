package com.example.shop.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shop.payment.PaymentBackend
import com.example.shop.payment.PaymentOutcome
import com.example.shop.payment.PaymentSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

sealed interface CheckoutState {
    data object Idle : CheckoutState
    data object Loading : CheckoutState
    data class ReadyToPay(val session: PaymentSession) : CheckoutState
    data object Paying : CheckoutState
    data class Finished(val outcome: PaymentOutcome) : CheckoutState
}

class CheckoutViewModel(private val backend: PaymentBackend) : ViewModel() {
    private val _state = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val state: StateFlow<CheckoutState> = _state.asStateFlow()

    fun checkout(orderId: String) {
        val current = _state.value
        if (current != CheckoutState.Idle && current !is CheckoutState.Finished) return // no double taps

        _state.value = CheckoutState.Loading
        viewModelScope.launch {
            backend.createPaymentSession(orderId)
                .onSuccess { _state.value = CheckoutState.ReadyToPay(it) }
                .onFailure {
                    val message = it.message ?: "Could not start the payment"
                    _state.value = CheckoutState.Finished(PaymentOutcome.Failed(message))
                }
        }
    }

    fun onSheetLaunched() {
        _state.value = CheckoutState.Paying
    }

    fun onPaymentResult(outcome: PaymentOutcome) {
        _state.value = CheckoutState.Finished(outcome)
    }
}
