package kayel.app.kats.domain.usecase

import kayel.app.kats.domain.SurpriseCaptions
import kayel.app.kats.domain.model.CatGif
import kayel.app.kats.domain.model.CatGifRequest
import kayel.app.kats.domain.repository.CatRepository
import me.tatarka.inject.annotations.Inject

class LoadCatTagsUseCase @Inject constructor(
    private val repository: CatRepository,
) {
    suspend operator fun invoke(): List<String> = repository.listTags()
}

class BuildCatGifUseCase @Inject constructor(
    private val repository: CatRepository,
) {
    operator fun invoke(request: CatGifRequest, random: RandomProvider): CatGif {
        val url = repository.buildGifUrl(request)
        val altText = buildAltText(request)
        return CatGif(url = url, altText = altText)
    }

    fun surprise(availableTags: List<String>, random: RandomProvider): CatGifRequest {
        val tag = availableTags.randomOrNull(random).orEmpty()
        val caption = SurpriseCaptions.randomOrNull(random).orEmpty()
        return CatGifRequest(tag = tag, caption = caption)
    }

    private fun buildAltText(request: CatGifRequest): String {
        val details = listOfNotNull(
            request.tag.takeIf { it.isNotBlank() },
            request.caption.takeIf { it.isNotBlank() },
        ).joinToString(" · ")
        return if (details.isEmpty()) {
            "Animated cat"
        } else {
            "Animated cat ($details)"
        }
    }

    private fun List<String>.randomOrNull(random: RandomProvider): String? {
        if (isEmpty()) return null
        return get(random.nextInt(size))
    }
}

interface RandomProvider {
    fun nextDouble(): Double
    fun nextInt(bound: Int): Int
}

class DefaultRandomProvider @Inject constructor() : RandomProvider {
    override fun nextDouble(): Double = kotlin.random.Random.nextDouble()
    override fun nextInt(bound: Int): Int = kotlin.random.Random.nextInt(bound)
}
