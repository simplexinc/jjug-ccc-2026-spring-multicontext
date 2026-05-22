package com.example.sample.order.domain

@JvmInline
value class OrderId(val value: String)

@JvmInline
value class OrderedCustomerId(val value: String) {
    init {
        require(value.isNotBlank()) { "customer id must not be blank" }
    }
}

@JvmInline
value class OrderItem(val value: String) {
    init {
        require(value.isNotBlank()) { "order item must not be blank" }
    }
}

@JvmInline
value class OrderQuantity(val value: Int) {
    init {
        require(value > 0) { "quantity must be positive" }
    }
}

data class Order(
    val id: OrderId,
    val customerId: OrderedCustomerId,
    val item: OrderItem,
    val quantity: OrderQuantity,
    val status: OrderStatus,
)

enum class OrderStatus {
    Accepted,
}
