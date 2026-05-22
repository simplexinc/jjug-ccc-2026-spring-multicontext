package com.example.sample.order.port.impl

import com.example.sample.order.port.CustomerDirectory
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import org.koin.core.module.Module
import org.koin.dsl.module

fun customerHttpClientModule(baseUrl: String): Module = module {
    single {
        HttpClient(CIO) {
            install(ContentNegotiation) {
                json()
            }
        }
    }
    single<CustomerDirectory> { HttpCustomerDirectory(get(), baseUrl.trimEnd('/')) }
}

private class HttpCustomerDirectory(
    private val client: HttpClient,
    private val baseUrl: String,
) : CustomerDirectory {
    override suspend fun exists(customerId: String): Boolean {
        val response = client.get("$baseUrl/customers/$customerId")
        return response.status == HttpStatusCode.OK
    }
}
