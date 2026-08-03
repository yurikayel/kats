package kayel.app.kats.domain.model

data class CatGifRequest(
    val tag: String = "",
    val caption: String = "",
)

data class CatGif(
    val url: String,
    val altText: String,
)
