package com.example.sample.order.port

import com.example.sample.order.domain.Order
import com.example.sample.order.domain.OrderId

interface OrderRepository {
    suspend fun nextId(): OrderId
    suspend fun save(order: Order): Order
    suspend fun findById(id: OrderId): Order?
}

interface CustomerDirectory {
    suspend fun exists(customerId: String): Boolean
}
