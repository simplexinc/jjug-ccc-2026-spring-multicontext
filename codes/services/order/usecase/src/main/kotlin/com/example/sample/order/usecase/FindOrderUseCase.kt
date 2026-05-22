package com.example.sample.order.usecase

import com.example.sample.order.domain.Order
import com.example.sample.order.domain.OrderId
import com.example.sample.order.port.OrderRepository
import org.koin.core.module.Module
import org.koin.dsl.module

val findOrderUseCaseModule: Module = module {
    single { FindOrderUseCase(get()) }
}

class FindOrderUseCase(
    private val repository: OrderRepository,
) {
    suspend fun execute(orderId: OrderId): Order? = repository.findById(orderId)
}
