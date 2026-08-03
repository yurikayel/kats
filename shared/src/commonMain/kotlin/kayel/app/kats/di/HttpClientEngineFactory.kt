package kayel.app.kats.di

import io.ktor.client.engine.HttpClientEngine

interface HttpClientEngineFactory {
    fun create(): HttpClientEngine
}

expect fun createHttpClientEngineFactory(): HttpClientEngineFactory
