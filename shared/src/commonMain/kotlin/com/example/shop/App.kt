package com.example.shop

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import com.example.shop.checkout.CheckoutScreen

@Composable
fun App() {
    MaterialTheme {
        Surface { CheckoutScreen() }
    }
}
