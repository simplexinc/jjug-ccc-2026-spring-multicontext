package com.example.sample.customer.usecase

import com.example.sample.customer.domain.Customer
import com.example.sample.customer.domain.CustomerId
import com.example.sample.customer.port.CustomerRepository
import org.koin.core.module.Module
import org.koin.dsl.module

val findCustomerUseCaseModule: Module = module {
    single { FindCustomerUseCase(get()) }
}

class FindCustomerUseCase(
    private val repository: CustomerRepository,
) {
    suspend fun execute(customerId: CustomerId): Customer? =
        repository.findById(customerId)
}
