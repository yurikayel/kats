package kayel.app.kats.domain.repository

import kayel.app.kats.domain.model.CatGifRequest

interface CatRepository {
    suspend fun listTags(): List<String>
    fun buildGifUrl(request: CatGifRequest): String
}
