package com.example.sample.customer.context

import com.example.sample.customer.port.customerPortModule
import com.example.sample.customer.route.routes
import com.example.sample.customer.usecase.findCustomerUseCaseModule
import com.example.sample.customer.usecase.registerCustomerUseCaseModule
import com.example.sample.platform.koin.koinContext
import com.example.sample.platform.ktor.ktorApplication
import com.example.sample.platform.runtime.PlatformBuilder

private const val defaultPort = 8081

fun PlatformBuilder.customerContext() {
    koinContext("customer") {
        module(customerPortModule)
        module(registerCustomerUseCaseModule)
        module(findCustomerUseCaseModule)
        ktorApplication("customer-rest") {
            port = System.getenv("CUSTOMER_PORT")?.toIntOrNull() ?: defaultPort
            route { koin -> routes(koin) }
        }
    }
}
