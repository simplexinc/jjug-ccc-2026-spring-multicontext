package com.example.sample.order.context

import com.example.sample.order.port.OrderRepository
import com.example.sample.order.port.impl.InMemoryOrderRepository
import com.example.sample.order.port.impl.customerHttpClientModule
import com.example.sample.order.route.routes
import com.example.sample.order.usecase.findOrderUseCaseModule
import com.example.sample.order.usecase.placeOrderUseCaseModule
import com.example.sample.platform.koin.koinContext
import com.example.sample.platform.ktor.ktorApplication
import com.example.sample.platform.runtime.PlatformBuilder
import org.koin.core.module.Module
import org.koin.dsl.module

private const val defaultCustomerPort = 8081
private const val defaultPort = 8082

fun PlatformBuilder.orderContext() {
    koinContext("order") {
        module(module())
        module(placeOrderUseCaseModule)
        module(findOrderUseCaseModule)
        module(
            customerHttpClientModule(
                System.getenv("CUSTOMER_BASE_URL")
                    ?: "http://localhost:${System.getenv("CUSTOMER_PORT")?.toIntOrNull() ?: defaultCustomerPort}",
            ),
        )
        ktorApplication("order-rest") {
            port = System.getenv("ORDER_PORT")?.toIntOrNull() ?: defaultPort
            route { koin -> routes(koin) }
        }
    }
}

private fun module(): Module = module {
    single<OrderRepository> { InMemoryOrderRepository() }
}
