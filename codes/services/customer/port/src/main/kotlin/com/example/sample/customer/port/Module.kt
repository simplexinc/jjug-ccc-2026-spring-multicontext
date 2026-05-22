package com.example.sample.customer.port

import com.example.sample.customer.port.impl.InMemoryCustomerRepository
import org.koin.core.module.Module
import org.koin.dsl.module

val customerPortModule: Module = module {
    single<CustomerRepository> { InMemoryCustomerRepository() }
}
