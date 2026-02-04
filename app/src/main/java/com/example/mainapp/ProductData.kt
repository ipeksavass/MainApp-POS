package com.example.mainapp

// 1. Product Model
data class Product(
    val id: Int,
    val label: String,
    val price: Double,
    val vatRate: Int
)

// 2. Basket Element Model (ViewModel works with this)
data class BasketItem(
    val productId: Int,
    val label: String,
    val quantity: Int,
    val price: Double,
    val vatRate: Int
)

// 3. The product list in the Appendix section of the document
object ProductData {
    val productList = listOf(
        // KDV %0
        Product(1, "PLU 001", 10.25, 0),
        Product(2, "PLU 002", 8.43, 0),
        Product(3, "PLU 003", 74.55, 0),
        Product(4, "PLU 004", 3.75, 0),
        Product(5, "PLU 005", 10.00, 0),
        Product(6, "PLU 006", 1458.65, 0),
        Product(7, "PLU 007", 0.05, 0),
        Product(8, "PLU 008", 9.99, 0),

        // KDV %1
        Product(101, "PLU 101", 6.40, 1),
        Product(102, "PLU 102", 90.08, 1),
        Product(103, "PLU 103", 14.57, 1),

        // KDV %10
        Product(201, "PLU 201", 15.40, 10),
        Product(202, "PLU 202", 27.60, 10),

        // KDV %20
        Product(301, "PLU 301", 100.01, 20),
        Product(302, "PLU 302", 88.75, 20),
        Product(303, "PLU 303", 7.80, 20),
        Product(304, "PLU 304", 80.90, 20),
        Product(305, "PLU 305", 16.35, 20),
        Product(306, "PLU 306", 4020.36, 20),
        Product(307, "PLU 307", 23.45, 20),
        Product(308, "PLU 308", 1.89, 20),
        Product(309, "PLU 309", 3650.78, 20),
        Product(310, "PLU 310", 2.91, 20),
        Product(311, "PLU 311", 0.05, 20)
    )
}