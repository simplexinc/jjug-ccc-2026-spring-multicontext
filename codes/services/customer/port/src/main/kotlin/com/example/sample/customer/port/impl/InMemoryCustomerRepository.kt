package com.example.sample.customer.port.impl

import com.example.sample.customer.domain.Customer
import com.example.sample.customer.domain.CustomerId
import com.example.sample.customer.domain.CustomerName
import com.example.sample.customer.domain.EmailAddress
import com.example.sample.customer.port.CustomerRepository
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

class InMemoryCustomerRepository : CustomerRepository {
    private val sequence = AtomicInteger(1000)
    private val customers = ConcurrentHashMap<String, Customer>()

    init {
        val seed = Customer(
            id = CustomerId("c-1000"),
            name = CustomerName("Local Demo Customer"),
            email = EmailAddress("demo@example.com"),
        )
        customers[seed.id.value] = seed
    }

    override suspend fun nextId(): CustomerId = CustomerId("c-${sequence.incrementAndGet()}")
    override suspend fun save(customer: Customer): Customer = customer.also { customers[it.id.value] = it }
    override suspend fun findById(id: CustomerId): Customer? = customers[id.value]
}
