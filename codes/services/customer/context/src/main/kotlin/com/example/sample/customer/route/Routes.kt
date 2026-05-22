package com.example.sample.customer.route

import com.example.sample.customer.domain.CustomerId
import com.example.sample.customer.usecase.FindCustomerUseCase
import com.example.sample.customer.usecase.RegisterCustomerUseCase
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import org.koin.core.Koin

internal fun Route.routes(koin: Koin) {
    route("/customers") {
        post {
            val register = koin.get<RegisterCustomerUseCase>()
            val request = call.receive<RegisterCustomerRequest>().toRoute()
            val customer = register.execute(request.name, request.email)
            call.respond(HttpStatusCode.Created, CustomerResponse.fromRoute(customer))
        }
        get("/{customerId}") {
            val find = koin.get<FindCustomerUseCase>()
            val customerId = CustomerId(call.parameters["customerId"].orEmpty())
            val customer = find.execute(customerId)
            if (customer == null) {
                call.respond(HttpStatusCode.NotFound)
            } else {
                call.respond(CustomerResponse.fromRoute(customer))
            }
        }
    }
}
