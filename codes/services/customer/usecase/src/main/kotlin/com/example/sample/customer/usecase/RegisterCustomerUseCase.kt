package com.example.sample.customer.usecase

import com.example.sample.customer.domain.Customer
import com.example.sample.customer.domain.CustomerName
import com.example.sample.customer.domain.EmailAddress
import com.example.sample.customer.port.CustomerRepository
import org.koin.core.module.Module
import org.koin.dsl.module

val registerCustomerUseCaseModule: Module = module {
    single { RegisterCustomerUseCase(get()) }
}

class RegisterCustomerUseCase(
    private val repository: CustomerRepository,
) {
    suspend fun execute(name: CustomerName, email: EmailAddress): Customer =
        repository.save(
            Customer(
                id = repository.nextId(),
                name = name,
                email = email,
            ),
        )
}
