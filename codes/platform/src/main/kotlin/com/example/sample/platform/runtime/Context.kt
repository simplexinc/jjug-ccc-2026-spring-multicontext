package com.example.sample.platform.runtime

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job

interface PlatformContext {
    val name: String
    fun launch(parentScope: CoroutineScope): Job
    suspend fun stop()
}

