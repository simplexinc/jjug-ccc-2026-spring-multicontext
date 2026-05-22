package com.example.sample.order.app

import com.example.sample.order.context.orderContext
import com.example.sample.platform.runtime.runPlatform

fun main() {
    runPlatform {
        name = "order-platform"
        orderContext()
    }
}
