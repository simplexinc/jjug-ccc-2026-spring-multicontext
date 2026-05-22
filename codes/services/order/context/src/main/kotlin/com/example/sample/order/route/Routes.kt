package com.example.sample.order.route

import com.example.sample.order.domain.OrderId
import com.example.sample.order.usecase.FindOrderUseCase
import com.example.sample.order.usecase.PlaceOrderUseCase
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import org.koin.core.Koin

internal fun Route.routes(koin: Koin) {
    route("/orders") {
        post {
            val place = koin.get<PlaceOrderUseCase>()
            runCatching {
                val request = call.receive<PlaceOrderRequest>().toRoute()
                place.execute(request.customerId, request.item, request.quantity)
            }.onSuccess { order ->
                call.respond(HttpStatusCode.Created, OrderResponse.fromRoute(order))
            }.onFailure { error ->
                call.respond(HttpStatusCode.BadRequest, mapOf("message" to error.message.orEmpty()))
            }
        }
        get("/{orderId}") {
            val find = koin.get<FindOrderUseCase>()
            val orderId = OrderId(call.parameters["orderId"].orEmpty())
            val order = find.execute(orderId)
            if (order == null) {
                call.respond(HttpStatusCode.NotFound)
            } else {
                call.respond(OrderResponse.fromRoute(order))
            }
        }
    }
}
