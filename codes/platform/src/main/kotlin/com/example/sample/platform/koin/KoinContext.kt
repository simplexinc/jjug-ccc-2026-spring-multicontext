package com.example.sample.platform.koin

import com.example.sample.platform.runtime.PlatformApplication
import com.example.sample.platform.runtime.PlatformContext
import com.example.sample.platform.runtime.PlatformBuilder
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import org.koin.core.Koin
import org.koin.core.KoinApplication
import org.koin.core.module.Module
import org.koin.dsl.koinApplication

typealias KoinApplicationFactory = (contextName: String, koin: Koin) -> PlatformApplication

data class KoinContextDefinition(
    val name: String,
    val modules: List<Module>,
    val applications: List<KoinApplicationFactory>,
)

fun PlatformBuilder.koinContext(name: String, block: KoinContextBuilder.() -> Unit) {
    context(KoinContextBuilder(name).apply(block).build().toPlatformContext())
}

class KoinContextBuilder(
    private val name: String,
) {
    private val modules = mutableListOf<Module>()
    private val applications = mutableListOf<KoinApplicationFactory>()

    fun module(module: Module) {
        modules.add(module)
    }

    fun modules(vararg modules: Module) {
        this.modules.addAll(modules)
    }

    fun application(factory: KoinApplicationFactory) {
        applications.add(factory)
    }

    fun build(): KoinContextDefinition =
        KoinContextDefinition(
            name = name,
            modules = modules.toList(),
            applications = applications.toList(),
        )
}

private fun KoinContextDefinition.toPlatformContext(): PlatformContext =
    KoinContext(this)

class KoinContext(
    private val definition: KoinContextDefinition,
) : PlatformContext {
    override val name: String = definition.name

    private val koinApplication: KoinApplication = koinApplication {
        modules(definition.modules)
    }

    private val applications: List<PlatformApplication> =
        definition.applications.map { it(name, koinApplication.koin) }

    private var contextJob: Job? = null
    private var closed = false

    override fun launch(parentScope: CoroutineScope): Job {
        contextJob = parentScope.launch(CoroutineName("context:$name")) {
            supervisorScope {
                applications.forEach { it.launch(this) }
                try {
                    awaitCancellation()
                } finally {
                    close()
                }
            }
        }
        return contextJob ?: error("context job was not created: $name")
    }

    override suspend fun stop() {
        contextJob?.cancelAndJoin()
        close()
    }

    private suspend fun close() {
        if (closed) return
        closed = true
        applications.asReversed().forEach { it.stop() }
        koinApplication.close()
    }
}
