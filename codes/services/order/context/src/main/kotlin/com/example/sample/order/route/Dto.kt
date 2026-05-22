package com.example.sample.order.route

import com.example.sample.order.domain.Order
import com.example.sample.order.domain.OrderItem
import com.example.sample.order.domain.OrderQuantity
import com.example.sample.order.domain.OrderedCustomerId
import kotlinx.serialization.Serializable

@Serializable
data class PlaceOrderRequest(
    val customerId: String,
    val item: String,
    val quantity: Int,
) {
    internal fun toRoute(): PlaceOrderRoute =
        PlaceOrderRoute(
            customerId = OrderedCustomerId(customerId),
            item = OrderItem(item),
            quantity = OrderQuantity(quantity),
        )
}

internal data class PlaceOrderRoute(
    val customerId: OrderedCustomerId,
    val item: OrderItem,
    val quantity: OrderQuantity,
)

@Serializable
data class OrderResponse(
    val id: String,
    val customerId: String,
    val item: String,
    val quantity: Int,
    val status: String,
) {
    companion object {
        internal fun fromRoute(order: Order): OrderResponse =
            OrderResponse(
                id = order.id.value,
                customerId = order.customerId.value,
                item = order.item.value,
                quantity = order.quantity.value,
                status = order.status.name,
            )
    }
}
