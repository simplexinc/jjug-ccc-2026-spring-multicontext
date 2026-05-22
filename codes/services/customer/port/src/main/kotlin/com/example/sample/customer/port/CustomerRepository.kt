package com.example.sample.customer.port

import com.example.sample.customer.domain.Customer
import com.example.sample.customer.domain.CustomerId

interface CustomerRepository {
    suspend fun nextId(): CustomerId
    suspend fun save(customer: Customer): Customer
    suspend fun findById(id: CustomerId): Customer?
}
