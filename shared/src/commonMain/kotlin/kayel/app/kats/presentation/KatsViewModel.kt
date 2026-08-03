package kayel.app.kats.presentation

import kayel.app.kats.domain.model.CatGif
import kayel.app.kats.domain.model.CatGifRequest
import kayel.app.kats.domain.usecase.BuildCatGifUseCase
import kayel.app.kats.domain.usecase.DefaultRandomProvider
import kayel.app.kats.domain.usecase.LoadCatTagsUseCase
import kayel.app.kats.domain.usecase.RandomProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Inject

class KatsViewModel @Inject constructor(
    private val loadCatTagsUseCase: LoadCatTagsUseCase,
    private val buildCatGifUseCase: BuildCatGifUseCase,
    private val randomProvider: RandomProvider,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _uiState = MutableStateFlow(KatsUiState())
    val uiState: StateFlow<KatsUiState> = _uiState.asStateFlow()

    init {
        loadTags()
        refreshCat()
    }

    fun onTagChanged(tag: String) {
        _uiState.update { it.copy(selectedTag = tag) }
    }

    fun onCaptionChanged(caption: String) {
        _uiState.update { it.copy(caption = caption.take(30)) }
    }

    fun refreshCat() {
        val request = CatGifRequest(
            tag = _uiState.value.selectedTag,
            caption = _uiState.value.caption,
        )
        loadCat(request)
    }

    fun surpriseMe() {
        val surprise = buildCatGifUseCase.surprise(_uiState.value.availableTags, randomProvider)
        _uiState.update {
            it.copy(
                selectedTag = surprise.tag,
                caption = surprise.caption,
            )
        }
        loadCat(surprise)
    }

    fun reset() {
        _uiState.update {
            it.copy(
                selectedTag = "",
                caption = "",
                statusMessage = null,
                errorMessage = null,
            )
        }
        refreshCat()
    }

    fun retry() {
        refreshCat()
    }

    fun onImageLoadError() {
        _uiState.update {
            it.copy(
                isLoading = false,
                errorMessage = "Could not load the cat GIF. Check your connection and try again.",
            )
        }
    }

    fun onCleared() {
        scope.cancel()
    }

    private fun loadTags() {
        scope.launch {
            _uiState.update { it.copy(tagsLoading = true) }
            runCatching { loadCatTagsUseCase() }
                .onSuccess { tags ->
                    _uiState.update {
                        it.copy(
                            availableTags = tags,
                            tagsLoading = false,
                            tagsError = null,
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            tagsLoading = false,
                            tagsError = "Tag suggestions are snoozing. You can still fetch random cats!",
                        )
                    }
                }
        }
    }

    private fun loadCat(request: CatGifRequest) {
        scope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    statusMessage = null,
                )
            }
            val gif = buildCatGifUseCase(request, randomProvider)
            _uiState.update {
                it.copy(
                    currentGif = gif,
                    isLoading = false,
                    statusMessage = buildStatusMessage(request),
                    errorMessage = null,
                )
            }
        }
    }

    private fun buildStatusMessage(request: CatGifRequest): String {
        val pieces = buildList {
            if (request.tag.isNotBlank()) add("#${request.tag}")
            if (request.caption.isNotBlank()) add("\"${request.caption}\"")
        }
        return if (pieces.isEmpty()) {
            "Serving a fresh random cat GIF!"
        } else {
            "Serving a cat GIF with ${pieces.joinToString(" and ")}!"
        }
    }
}

data class KatsUiState(
    val availableTags: List<String> = emptyList(),
    val selectedTag: String = "",
    val caption: String = "",
    val currentGif: CatGif? = null,
    val isLoading: Boolean = false,
    val tagsLoading: Boolean = false,
    val tagsError: String? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
)
