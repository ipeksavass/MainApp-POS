package com.example.mainapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel : ViewModel() {
    var basketItems by mutableStateOf(listOf<BasketItem>())
        private set

    var currentScreen by mutableStateOf("IDLE") // IDLE or SALE
    var messageLine1 by mutableStateOf("WELCOME")
    var messageLine2 by mutableStateOf("")
    var currentTime by mutableStateOf("")

    init {
        startClock()
    }
    fun addToBasket(product: Product, quantity: Int, finalPrice: Double) {
        val newItem = BasketItem(
            productId = product.id,
            label = product.label,
            quantity = quantity,
            price = finalPrice,
            vatRate = product.vatRate
        )

        basketItems = basketItems + newItem

        currentScreen = "SALE"

        updateScreenInfo(newItem)
    }
    private fun updateScreenInfo(lastItem: BasketItem) {
        val total = getBasketTotal()

        // Line 1: Quantity x Product Name   Subtotal (e.g., 2 x PLU 001   20.50)
        val lineTotal = lastItem.quantity * lastItem.price
        messageLine1 = "${lastItem.quantity} x ${lastItem.label}   ${String.format(Locale.US, "%.2f", lineTotal)}"

        // Line 2: Grand Total
        messageLine2 = "Total: ${String.format(Locale.US, "%.2f", total)}"
    }
    fun handleTransactionResult(isSuccess: Boolean) {
        if (isSuccess) {
            messageLine1 = "OPERATIONS SUCCESSFUL"
        } else {
            messageLine1 = "OPERATIONS FAILED"
        }
        messageLine2 = ""

        viewModelScope.launch {
            delay(5000)

            currentScreen = "IDLE"
            basketItems = emptyList()
            messageLine1 = "WELCOME"
            messageLine2 = ""
        }
    }
    private fun startClock() {
        viewModelScope.launch {
            while (true) {
                val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault())
                formatter.timeZone = TimeZone.getTimeZone("GMT+3")
                currentTime = formatter.format(Date())
                delay(1000)
            }
        }
    }
    fun getBasketTotal(): Double {
        return basketItems.sumOf { it.price * it.quantity }
    }
}