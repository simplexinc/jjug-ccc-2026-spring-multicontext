package com.example.sample.customer.app

import com.example.sample.customer.context.customerContext
import com.example.sample.platform.runtime.runPlatform

fun main() {
    runPlatform {
        name = "customer-platform"
        customerContext()
    }
}
