package com.example.sample.order.port.impl

import com.example.sample.order.domain.Order
import com.example.sample.order.domain.OrderId
import com.example.sample.order.port.OrderRepository
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

class InMemoryOrderRepository : OrderRepository {
    private val sequence = AtomicInteger(2000)
    private val orders = ConcurrentHashMap<String, Order>()

    override suspend fun nextId(): OrderId = OrderId("o-${sequence.incrementAndGet()}")
    override suspend fun save(order: Order): Order = order.also { orders[it.id.value] = it }
    override suspend fun findById(id: OrderId): Order? = orders[id.value]
}
