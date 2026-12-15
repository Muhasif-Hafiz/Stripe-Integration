package com.example.shop.checkout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shop.payment.FakePaymentBackend
import com.example.shop.payment.PaymentOutcome
import com.example.shop.payment.rememberPaymentLauncher

@Composable
fun CheckoutScreen(
    viewModel: CheckoutViewModel = viewModel { CheckoutViewModel(FakePaymentBackend()) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val launcher = rememberPaymentLauncher(viewModel::onPaymentResult)

    val ready = state as? CheckoutState.ReadyToPay
    LaunchedEffect(ready) {
        if (ready != null) {
            viewModel.onSheetLaunched()
           launcher.launch(ready.session)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Order total", style = MaterialTheme.typography.titleMedium)
        // Display only. Keep it equal to the amount of your test PaymentIntent.
        Text("$10.99", style = MaterialTheme.typography.displaySmall)

        val busy = state is CheckoutState.Loading ||
            state is CheckoutState.ReadyToPay ||
            state is CheckoutState.Paying
        val paid = (state as? CheckoutState.Finished)?.outcome == PaymentOutcome.Completed

        Button(
            onClick = { viewModel.checkout(orderId = "demo-order-1") },
            enabled = !busy && !paid,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (busy) CircularProgressIndicator() else Text(if (paid) "Paid" else "Pay now")
        }

        when (val outcome = (state as? CheckoutState.Finished)?.outcome) {
            PaymentOutcome.Completed -> Text("Payment submitted. Thank you!")
            PaymentOutcome.Canceled -> Text("Payment canceled.")
            is PaymentOutcome.Failed ->
                Text(outcome.message, color = MaterialTheme.colorScheme.error)
            null -> Unit
        }
    }
}
