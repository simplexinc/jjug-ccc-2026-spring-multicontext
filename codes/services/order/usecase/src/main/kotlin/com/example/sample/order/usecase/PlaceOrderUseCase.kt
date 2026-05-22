package com.example.sample.order.usecase

import com.example.sample.order.domain.Order
import com.example.sample.order.domain.OrderItem
import com.example.sample.order.domain.OrderQuantity
import com.example.sample.order.domain.OrderStatus
import com.example.sample.order.domain.OrderedCustomerId
import com.example.sample.order.port.CustomerDirectory
import com.example.sample.order.port.OrderRepository
import org.koin.core.module.Module
import org.koin.dsl.module

val placeOrderUseCaseModule: Module = module {
    single { PlaceOrderUseCase(get(), get()) }
}

class PlaceOrderUseCase(
    private val repository: OrderRepository,
    private val customerDirectory: CustomerDirectory,
) {
    suspend fun execute(customerId: OrderedCustomerId, item: OrderItem, quantity: OrderQuantity): Order {
        require(customerDirectory.exists(customerId.value)) { "customer does not exist: ${customerId.value}" }
        return repository.save(
            Order(
                id = repository.nextId(),
                customerId = customerId,
                item = item,
                quantity = quantity,
                status = OrderStatus.Accepted,
            ),
        )
    }
}
