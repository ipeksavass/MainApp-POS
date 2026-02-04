package com.example.mainapp

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.*
import androidx.activity.compose.BackHandler
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == "com.example.transactions.ACTION_CONFIRM_OPERATION") {

            val message = intent.getStringExtra("message") ?: "Are you sure?"

            setContent {
                MaterialTheme {
                    DeleteConfirmationScreen(
                        message = message,
                        onConfirm = {
                            setResult(0)
                            finish()
                        },
                        onCancel = {
                            setResult(-1)
                            finish()
                        }
                    )
                }
            }
        } else {//ıdle screen
            setContent {
                MaterialTheme {
                    MainAppScreen()
                }
            }
        }
    }

}

@Composable
fun MainAppScreen(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current

    // This captures every change on the screen
    val basketItems = viewModel.basketItems
    val currentScreen = viewModel.currentScreen
    val messageLine1 = viewModel.messageLine1
    val messageLine2 = viewModel.messageLine2
    val currentTime = viewModel.currentTime

    var showDialog by remember { mutableStateOf(false) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }

    // TransactionsApp works when you make a transaction and return
    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == 0) {
            viewModel.handleTransactionResult(true) // Successful
        } else {
            viewModel.handleTransactionResult(false) // Error
        }
    }

    fun sendTransaction(paymentType: String) {
        if (basketItems.isEmpty()) return

        val intent = Intent()
        intent.component = ComponentName("com.example.transactionsapp", "com.example.transactionsapp.MainActivity")
        intent.action = "com.example.transactions.ACTION_NEW_TRANSACTION"

        val ids = ArrayList(basketItems.map { it.productId })
        val labels = ArrayList(basketItems.map { it.label })
        val quantities = ArrayList(basketItems.map { it.quantity })

        val prices = basketItems.map { it.price }.toDoubleArray()

        val vatRates = ArrayList(basketItems.map { it.vatRate })
        val totalAmount = viewModel.getBasketTotal()

        intent.putIntegerArrayListExtra("ids", ids)
        intent.putStringArrayListExtra("labels", labels)
        intent.putIntegerArrayListExtra("quantities", quantities)

        // In array format
        intent.putExtra("prices", prices)

        intent.putIntegerArrayListExtra("vatRates", vatRates)
        intent.putExtra("totalAmount", totalAmount)
        intent.putExtra("paymentType", paymentType)

        try {
            launcher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "TransactionsApp is not installed!", Toast.LENGTH_SHORT).show()
        }
    }

    fun openTransactionsList() {
        val intent = Intent()
        intent.component = ComponentName("com.example.transactionsapp", "com.example.transactionsapp.MainActivity")
        intent.action = "com.example.transactions.ACTION_TRANSACT_OPERATIONS"
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try { context.startActivity(intent) } catch (e: Exception) {
            Toast.makeText(context, "TransactionsApp is not installed!", Toast.LENGTH_SHORT).show()
        }
    }

    val onProductClick: (Product) -> Unit = { product ->
        selectedProduct = product
        showDialog = true
    }

    // --- SCREEN DESIGN ---
    Column(modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFFE3F2FD))
        .padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {

        // 1. Product List
        Column(modifier = Modifier.weight(1f)) {
            ProductSection("Products (KDV %0)", ProductData.productList.filter { it.vatRate == 0 }, Color(0xFFBBDEFB), onProductClick)
            Spacer(modifier = Modifier.height(4.dp))
            ProductSection("Products (KDV %1)", ProductData.productList.filter { it.vatRate == 1 }, Color(0xFFC8E6C9), onProductClick)
            Spacer(modifier = Modifier.height(4.dp))
            ProductSection("Products (KDV %10)", ProductData.productList.filter { it.vatRate == 10 }, Color(0xFFFFF9C4), onProductClick)
            Spacer(modifier = Modifier.height(4.dp))
            ProductSection("Products (KDV %20)", ProductData.productList.filter { it.vatRate == 20 }, Color(0xFFFFCCBC), onProductClick)
        }

        // 2. Information Screen (Messages & Time)
        Card(modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(4.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(messageLine1, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    if (currentScreen == "IDLE") {
                        Text(currentTime, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Text(messageLine2, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (currentScreen == "IDLE") Text("TIME: $currentTime", fontSize = 14.sp, color = Color.Gray)
            }
        }

        // 3. Sub-Buttons (Transactions or Payment Types)
        if (currentScreen == "IDLE") {
            Button(onClick = { openTransactionsList() }, modifier = Modifier
                .fillMaxWidth()
                .height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))) {
                Text("TRANSACTIONS", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Button(onClick = { sendTransaction("Credit") }, modifier = Modifier
                    .weight(1f)
                    .height(50.dp)) { Text("CREDIT") }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { sendTransaction("Cash") }, modifier = Modifier
                    .weight(1f)
                    .height(50.dp)) { Text("CASH") }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { sendTransaction("Coupon") }, modifier = Modifier
                    .weight(1f)
                    .height(50.dp)) { Text("COUPON") }
            }
        }
    }

    // Quantity/Price Input Dialog
    if (showDialog && selectedProduct != null) {
        QuantityPriceDialog(selectedProduct!!, { showDialog = false }) { quantity, finalPrice ->
            viewModel.addToBasket(selectedProduct!!, quantity, finalPrice)
            showDialog = false
        }
    }
}

@Composable
fun ProductSection(title: String, products: List<Product>, color: Color, onClick: (Product) -> Unit) {
    if (products.isNotEmpty()) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Efficiently renders a horizontal list by only composing visible items.
            items(products) { product ->
                Card(modifier = Modifier
                    .width(100.dp)
                    .height(65.dp)
                    .clickable { onClick(product) }, colors = CardDefaults.cardColors(containerColor = color), border = BorderStroke(1.dp, Color.Gray), shape = RoundedCornerShape(8.dp)) {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = product.label, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(text = String.format(java.util.Locale.US, "%.2f", product.price), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteConfirmationScreen(message: String, onConfirm: () -> Unit, onCancel: () -> Unit) {
    BackHandler {
        onCancel()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x80000000)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "DELETE CONFIRMATION",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.Red
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text(text = message, fontSize = 16.sp)

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = onCancel,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                    ) { Text("NO") }

                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) { Text("YES") }
                }
            }
        }
    }
}

@Composable
fun QuantityPriceDialog(product: Product, onDismiss: () -> Unit, onConfirm: (Int, Double) -> Unit) {
    val context = LocalContext.current

    var quantityStr by remember { mutableStateOf("1") }
    var priceStr by remember { mutableStateOf(product.price.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = { Text("Enter Quantity & Price") },
        text = { Column {
            Text("Product: ${product.label}")
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = quantityStr, onValueChange = { quantityStr = it }, label = { Text("Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("Price") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        } },

        confirmButton = { Button(onClick = {
            val q = quantityStr.toIntOrNull() ?: 1
            val p = priceStr.toDoubleOrNull() ?: product.price
            if (q in 1..99 && (p >= 0.01 && p <= 999.99)) {
                onConfirm(q, p)
            } else {
                Toast.makeText(
                    context,
                    "Invalid Input! Quantity must be 1-99, Price must be 0.01-999.99",
                    Toast.LENGTH_LONG
                ).show()
            }
        }) { Text("ADD") } },

        dismissButton = { Button(onClick = onDismiss) { Text("CANCEL") } }
    )
}