package kayel.app.kats.di

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO

actual fun createHttpClientEngineFactory(): HttpClientEngineFactory = object : HttpClientEngineFactory {
    override fun create(): HttpClientEngine = CIO.create()
}
