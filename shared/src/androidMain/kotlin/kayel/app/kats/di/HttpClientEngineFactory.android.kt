package kayel.app.kats.di

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp

actual fun createHttpClientEngineFactory(): HttpClientEngineFactory = object : HttpClientEngineFactory {
    override fun create(): HttpClientEngine = OkHttp.create()
}
