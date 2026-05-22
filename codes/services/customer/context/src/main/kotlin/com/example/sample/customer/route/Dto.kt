package com.example.sample.customer.route

import com.example.sample.customer.domain.Customer
import com.example.sample.customer.domain.CustomerName
import com.example.sample.customer.domain.EmailAddress
import kotlinx.serialization.Serializable

@Serializable
data class RegisterCustomerRequest(
    val name: String,
    val email: String,
) {
    internal fun toRoute(): RegisterCustomerRoute =
        RegisterCustomerRoute(
            name = CustomerName(name),
            email = EmailAddress(email),
        )
}

internal data class RegisterCustomerRoute(
    val name: CustomerName,
    val email: EmailAddress,
)

@Serializable
data class CustomerResponse(
    val id: String,
    val name: String,
    val email: String,
) {
    companion object {
        internal fun fromRoute(customer: Customer): CustomerResponse =
            CustomerResponse(
                id = customer.id.value,
                name = customer.name.value,
                email = customer.email.value,
            )
    }
}
