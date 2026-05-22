package com.example.sample.localmonolith

import com.example.sample.customer.context.customerContext
import com.example.sample.order.context.orderContext
import com.example.sample.platform.runtime.runPlatform

fun main() {
    runPlatform {
        name = "local-modular-monolith"
        customerContext()
        orderContext()
    }
}
