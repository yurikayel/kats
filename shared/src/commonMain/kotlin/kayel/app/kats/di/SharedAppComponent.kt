package kayel.app.kats.di

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kayel.app.kats.data.CatApi
import kayel.app.kats.data.CatApiImpl
import kayel.app.kats.data.CatRepositoryImpl
import kayel.app.kats.domain.repository.CatRepository
import kayel.app.kats.domain.usecase.DefaultRandomProvider
import kayel.app.kats.domain.usecase.RandomProvider
import kayel.app.kats.presentation.KatsViewModel
import kotlinx.serialization.json.Json
import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides

@Component
@AppScope
abstract class SharedAppComponent {
    abstract val katsViewModel: KatsViewModel

    @Provides
    @AppScope
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Provides
    @AppScope
    fun provideHttpClientEngineFactory(): HttpClientEngineFactory = createHttpClientEngineFactory()

    @Provides
    @AppScope
    fun provideRandomProvider(): RandomProvider = DefaultRandomProvider()

    @Provides
    @AppScope
    fun provideHttpClient(engine: HttpClientEngineFactory, json: Json): HttpClient = HttpClient(engine.create()) {
        install(ContentNegotiation) {
            json(json)
        }
        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    println(message)
                }
            }
            level = LogLevel.INFO
        }
    }

    @Provides
    @AppScope
    fun provideCatApi(client: HttpClient): CatApi = CatApiImpl(client)

    @Provides
    @AppScope
    fun provideCatRepository(api: CatApi): CatRepository = CatRepositoryImpl(api)

    companion object
}
