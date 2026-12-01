package com.owntt.app.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.owntt.app.data.FeedRepository
import com.owntt.app.data.TikTokService
import com.owntt.app.data.model.VideoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Estado general del feed. */
enum class FeedStatus { IDLE, LOADING, SUCCESS, ERROR }

data class FeedUiState(
    val videos: List<VideoItem> = emptyList(),
    val allVideos: List<VideoItem> = emptyList(),
    val interests: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val status: FeedStatus = FeedStatus.IDLE,
    val errorMessage: String? = null,
    val account: String? = null,
    val lastUsername: String? = null,
)

/**
 * Estado y lógica del feed: conexión con una cuenta de TikTok (por
 * username), videos de muestra, filtro por categorías y likes.
 */
class FeedViewModel(
    private val repository: FeedRepository = FeedRepository(),
    private val tikTokService: TikTokService = TikTokService(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    /** Conecta con la cuenta de TikTok indicada y carga sus videos públicos. */
    fun connectAccount(username: String) {
        val clean = username.trim().removePrefix("@").trim()
        if (clean.isEmpty()) {
            _uiState.update {
                it.copy(status = FeedStatus.ERROR, errorMessage = "Introduce un nombre de usuario de TikTok.")
            }
            return
        }
        _uiState.update {
            it.copy(
                isLoading = true,
                status = FeedStatus.LOADING,
                errorMessage = null,
                lastUsername = clean,
            )
        }
        viewModelScope.launch {
            try {
                val videos = withContext(Dispatchers.IO) { tikTokService.fetchUserVideos(clean) }
                applyVideos(videos, account = clean)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        status = FeedStatus.ERROR,
                        errorMessage = e.message ?: "No se pudo cargar los videos de TikTok.",
                    )
                }
            }
        }
    }

    /** Carga los videos verticales de muestra (sin conectar cuenta). */
    fun useDemoVideos() {
        _uiState.update {
            it.copy(isLoading = true, status = FeedStatus.LOADING, errorMessage = null)
        }
        viewModelScope.launch {
            val videos = withContext(Dispatchers.IO) { repository.demoVideos() }
            applyVideos(videos, account = null)
        }
    }

    /** Vuelve al estado inicial (desconecta la cuenta). */
    fun disconnect() {
        _uiState.update {
            it.copy(
                videos = emptyList(),
                allVideos = emptyList(),
                account = null,
                interests = emptySet(),
                status = FeedStatus.IDLE,
                errorMessage = null,
                isLoading = false,
            )
        }
    }

    /** Recalcula el feed aplicando el filtro de categorías. */
    fun refresh() {
        _uiState.update { state ->
            state.copy(videos = repository.filterByInterests(state.allVideos, state.interests))
        }
    }

    /** Alterna una categoría: el feed se filtra en vivo. */
    fun toggleInterest(interest: String) {
        _uiState.update { state ->
            val next = state.interests.toMutableSet()
            if (interest in next) next.remove(interest)
            else next.add(interest)
            state.copy(interests = next).let { it.copy(videos = repository.filterByInterests(it.allVideos, it.interests)) }
        }
    }

    /** Borra la selección de categorías y muestra todos los videos. */
    fun clearInterests() {
        _uiState.update { state ->
            state.copy(interests = emptySet()).let {
                it.copy(videos = repository.filterByInterests(it.allVideos, it.interests))
            }
        }
    }

    /** Duplica el like y actualiza el estado del video. */
    fun toggleLike(videoId: String) {
        _uiState.update { state ->
            state.copy(
                allVideos = state.allVideos.map { video ->
                    if (video.id != videoId) video
                    else video.copy(
                        liked = !video.liked,
                        likes = video.likes + if (video.liked) -1 else 1,
                    )
                ),
                videos = state.videos.map { video ->
                    if (video.id != videoId) video
                    else video.copy(
                        liked = !video.liked,
                        likes = video.likes + if (video.liked) -1 else 1,
                    )
                ),
            )
        }
    }

    private fun applyVideos(videos: List<VideoItem>, account: String?) {
        _uiState.update { state ->
            val interests = state.interests
            state.copy(
                allVideos = videos,
                videos = repository.filterByInterests(videos, interests),
                account = account,
                isLoading = false,
                status = FeedStatus.SUCCESS,
                errorMessage = null,
            )
        }
    }
}
