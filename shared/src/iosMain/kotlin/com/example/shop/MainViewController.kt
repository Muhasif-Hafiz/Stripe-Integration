package com.example.shop

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.window.ComposeUIViewController
import com.example.shop.payment.IosPaymentPresenter
import com.example.shop.payment.LocalIosPaymentPresenter
import platform.UIKit.UIViewController

fun MainViewController(presenter: IosPaymentPresenter): UIViewController =
    ComposeUIViewController {
        CompositionLocalProvider(LocalIosPaymentPresenter provides presenter) { App() }
    }
