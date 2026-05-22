package com.example.sample.customer.domain

@JvmInline
value class CustomerId(val value: String)

@JvmInline
value class CustomerName(val value: String) {
    init {
        require(value.isNotBlank()) { "customer name must not be blank" }
    }
}

@JvmInline
value class EmailAddress(val value: String) {
    init {
        require(value.isNotBlank()) { "email address must not be blank" }
    }
}

data class Customer(
    val id: CustomerId,
    val name: CustomerName,
    val email: EmailAddress,
)
