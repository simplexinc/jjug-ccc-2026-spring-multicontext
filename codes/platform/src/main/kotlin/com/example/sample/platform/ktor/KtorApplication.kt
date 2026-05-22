package com.example.sample.platform.ktor

import com.example.sample.platform.koin.KoinContextBuilder
import com.example.sample.platform.runtime.PlatformApplication
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.engine.EmbeddedServer
import io.ktor.server.engine.embeddedServer
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.core.Koin

typealias KtorRoutes = Route.(Koin) -> Unit

data class KtorApplicationDefinition(
    val name: String,
    val port: Int,
    val routes: List<KtorRoutes>,
)

fun KoinContextBuilder.ktorApplication(name: String, block: KtorApplicationBuilder.() -> Unit) {
    val definition = KtorApplicationBuilder(name).apply(block).build()
    application { contextName, koin ->
        KtorApplication(contextName, definition, koin)
    }
}

class KtorApplicationBuilder(
    private val name: String,
) {
    var port: Int? = null
    private val routes = mutableListOf<KtorRoutes>()

    fun route(route: KtorRoutes) {
        routes.add(route)
    }

    fun routes(vararg routes: KtorRoutes) {
        this.routes.addAll(routes)
    }

    fun build(): KtorApplicationDefinition =
        KtorApplicationDefinition(
            name = name,
            port = requireNotNull(port) { "port is required: $name" },
            routes = routes.toList(),
        )
}

@Serializable
data class HealthResponse(
    val context: String,
    val application: String,
    val port: Int,
)

class KtorApplication(
    private val contextName: String,
    private val definition: KtorApplicationDefinition,
    private val koin: Koin,
) : PlatformApplication {
    override val name: String = definition.name

    private var server: EmbeddedServer<*, *>? = null
    private var applicationJob: Job? = null

    override fun launch(parentScope: CoroutineScope): Job {
        applicationJob = parentScope.launch(CoroutineName("application:$contextName:$name")) {
            server = embeddedServer(CIO, port = definition.port) {
                installKtorApplication(contextName, definition, koin)
            }.start(wait = false)
            try {
                awaitCancellation()
            } finally {
                stopServer()
            }
        }
        return applicationJob ?: error("application job was not created: $contextName/$name")
    }

    override suspend fun stop() {
        applicationJob?.cancelAndJoin()
        stopServer()
    }

    private fun stopServer() {
        server?.stop(1000, 3000)
        server = null
    }
}

private fun Application.installKtorApplication(
    contextName: String,
    definition: KtorApplicationDefinition,
    koin: Koin,
) {
    install(ContentNegotiation) {
        json()
    }
    routing {
        get("/health") {
            call.respond(
                HttpStatusCode.OK,
                HealthResponse(
                    context = contextName,
                    application = definition.name,
                    port = definition.port,
                ),
            )
        }
        definition.routes.forEach { route -> route(koin) }
    }
}
