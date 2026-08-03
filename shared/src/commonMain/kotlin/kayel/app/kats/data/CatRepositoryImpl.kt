package kayel.app.kats.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kayel.app.kats.domain.model.CatGifRequest
import kayel.app.kats.domain.repository.CatRepository
import me.tatarka.inject.annotations.Inject

class CatRepositoryImpl @Inject constructor(
    private val api: CatApi,
) : CatRepository {
    override suspend fun listTags(): List<String> = api.listTags()

    override fun buildGifUrl(request: CatGifRequest): String = api.buildGifUrl(request)
}

interface CatApi {
    suspend fun listTags(): List<String>
    fun buildGifUrl(request: CatGifRequest): String
}

class CatApiImpl @Inject constructor(
    private val httpClient: HttpClient,
) : CatApi {
    override suspend fun listTags(): List<String> {
        val tags: List<String> = httpClient.get("$BASE_URL/api/tags").body()
        return tags
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .sorted()
    }

    override fun buildGifUrl(request: CatGifRequest): String {
        val tag = request.tag.trim()
        val caption = request.caption.trim()

        val path = if (caption.isNotEmpty()) {
            "/cat/gif/says/${encodePathSegment(caption)}"
        } else {
            "/cat/gif"
        }

        val url = StringBuilder(BASE_URL).append(path)
        val params = mutableListOf<String>()
        if (tag.isNotEmpty()) {
            params += "tag=${encodeQuery(tag)}"
        }
        params += "timestamp=${kotlin.random.Random.nextLong()}"
        if (params.isNotEmpty()) {
            url.append('?').append(params.joinToString("&"))
        }
        return url.toString()
    }

    private fun encodePathSegment(value: String): String =
        value.encodeToByteArray().joinToString("") { byte ->
            val c = byte.toInt() and 0xFF
            when {
                c in 'a'.code..'z'.code ||
                    c in 'A'.code..'Z'.code ||
                    c in '0'.code..'9'.code ||
                    c in "-_.~".map { it.code } -> c.toChar().toString()
                c == ' '.code -> "%20"
                else -> "%${c.toString(16).uppercase().padStart(2, '0')}"
            }
        }

    private fun encodeQuery(value: String): String = encodePathSegment(value)

    companion object {
        private const val BASE_URL = "https://cataas.com"
    }
}
