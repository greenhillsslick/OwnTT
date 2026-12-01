package com.owntt.app.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owntt.app.data.FeedRepository
import com.owntt.app.data.model.VideoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedUiState(
    val videos: List<VideoItem> = emptyList(),
    val interests: Set<String> = emptySet(),
    val isLoading: Boolean = false,
)

/**
 * Estado del feed. Solo contiene videos recomendados para el usuario:
 * no hay trending ni sugerencias, ni tabs de discover.
 */
class FeedViewModel(
    private val repository: FeedRepository = FeedRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    /** Recarga el feed aplicando el motor de recomendaciones. */
    fun refresh() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    videos = repository.recommendedVideos(it.interests),
                    isLoading = false,
                )
            }
        }
    }

    /** Actualiza los intereses y recalcula las recomendaciones. */
    fun setInterests(interests: Set<String>) {
        _uiState.update { it.copy(interests = interests) }
        refresh()
    }

    /**
     * Alterna un interés y recalcula las recomendaciones en vivo:
     * cada toque en una categoría actualiza el feed inmediatamente.
     */
    fun toggleInterest(interest: String) {
        _uiState.update { state ->
            val next = state.interests.toMutableSet()
            if (interest in next) next.remove(interest)
            else next.add(interest)
            state.copy(interests = next)
        }
        refresh()
    }

    /** Duplica el like y actualiza el estado del video. */
    fun toggleLike(videoId: String) {
        _uiState.update { state ->
            state.copy(
                videos = state.videos.map { video ->
                    if (video.id != videoId) video
                    else video.copy(
                        liked = !video.liked,
                        likes = video.likes + if (video.liked) -1 else 1,
                    )
                }
            )
        }
    }
}
