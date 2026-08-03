package kayel.app.kats.domain.usecase

import kayel.app.kats.domain.model.CatGifRequest
import kayel.app.kats.domain.repository.CatRepository
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertTrue

class BuildCatGifUseCaseTest {
    private val repository = object : CatRepository {
        override suspend fun listTags(): List<String> = emptyList()
        override fun buildGifUrl(request: CatGifRequest): String {
            val tag = request.tag.trim()
            val caption = request.caption.trim()
            return buildString {
                append("https://cataas.com/cat/gif")
                if (caption.isNotEmpty()) append("/says/$caption")
                if (tag.isNotEmpty()) append("?tag=$tag")
            }
        }
    }

    private val useCase = BuildCatGifUseCase(repository)
    private val random = object : RandomProvider {
        override fun nextDouble(): Double = 0.5
        override fun nextInt(bound: Int): Int = 0
    }

    @Test
    fun buildsAltTextWithTagAndCaption() {
        val gif = useCase(CatGifRequest(tag = "cute", caption = "Hi"), random)
        assertContains(gif.altText, "cute")
        assertContains(gif.altText, "Hi")
    }

    @Test
    fun surpriseUsesAvailableTags() {
        val request = useCase.surprise(listOf("fluff"), random)
        assertTrue(request.tag.isNotEmpty() || request.caption.isNotEmpty())
    }
}
