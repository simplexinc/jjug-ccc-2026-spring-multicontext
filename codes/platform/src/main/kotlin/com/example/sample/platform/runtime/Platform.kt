package com.example.sample.platform.runtime

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking

internal data class PlatformDefinition(
    val name: String,
    val contexts: List<PlatformContext>,
)

internal class Platform(
    private val definition: PlatformDefinition,
) {
    private val platformJob = SupervisorJob()
    private val exceptionHandler = CoroutineExceptionHandler { context, error ->
        val coroutineName = context[CoroutineName]?.name ?: "unknown"
        System.err.println("Coroutine failed. [platform=${definition.name}, coroutine=$coroutineName, error=${error.message}]")
    }
    private val platformScope = CoroutineScope(
        Dispatchers.Default + platformJob + CoroutineName("platform:${definition.name}") + exceptionHandler,
    )
    private var contextJobs: List<Job> = emptyList()

    suspend fun start(wait: Boolean = true) {
        contextJobs = definition.contexts.map { it.launch(platformScope) }
        Runtime.getRuntime().addShutdownHook(
            Thread {
                runBlocking {
                    stop()
                }
            },
        )
        if (wait) platformScope.coroutineContext.job.join()
    }

    suspend fun stop() {
        definition.contexts.asReversed().forEach { it.stop() }
        contextJobs.asReversed().forEach { it.cancelAndJoin() }
        platformJob.cancelAndJoin()
    }
}

class PlatformBuilder {
    lateinit var name: String
    private val contexts = mutableListOf<PlatformContext>()

    fun context(context: PlatformContext) {
        contexts.add(context)
    }

    fun contexts(vararg contexts: PlatformContext) {
        this.contexts.addAll(contexts)
    }

    internal fun build(): PlatformDefinition =
        PlatformDefinition(
            name = name,
            contexts = contexts.toList(),
        )
}

fun runPlatform(wait: Boolean = true, block: PlatformBuilder.() -> Unit) {
    val definition = PlatformBuilder().apply(block).build()
    runBlocking {
        Platform(definition).start(wait)
    }
}
