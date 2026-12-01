package com.owntt.app.ui.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Pantalla principal de OwnTT.
 *
 * Flujo: login con username de TikTok → feed de videos de la cuenta en
 * **vertical a pantalla completa**, deslizando hacia arriba para pasar
 * al siguiente video. Solo videos de la cuenta conectada: no hay
 * discover, no hay trending, no hay sugerencias.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(viewModel: FeedViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showInterestsScreen by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val currentIndex by remember {
        derivedStateOf { listState.firstVisibleItemIndex }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black.copy(alpha = 0.35f),
                    titleContentColor = Color.White,
                ),
                title = {
                    Text(
                        if (state.account != null) "OwnTT · @${state.account}" else "OwnTT",
                    )
                },
                actions = {
                    if (state.status == FeedStatus.SUCCESS) {
                        IconButton(onClick = { showInterestsScreen = true }) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Categorías del feed",
                                tint = Color.White,
                            )
                        }
                        IconButton(onClick = { viewModel.disconnect() }) {
                            Icon(
                                imageVector = Icons.Filled.SwapHoriz,
                                contentDescription = "Cambiar cuenta",
                                tint = Color.White,
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        when (state.status) {
            FeedStatus.LOADING -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color.White)
                        Text(
                            text = if (state.account != null) "Recargando tu feed…" else "Conectando con TikTok…",
                            color = Color.White,
                            modifier = Modifier.padding(top = 16.dp),
                        )
                    }
                }
            }

            FeedStatus.ERROR -> {
                ErrorState(
                    message = state.errorMessage ?: "No se pudo cargar el feed.",
                    canRetry = state.lastUsername != null,
                    onRetry = { state.lastUsername?.let { viewModel.connectAccount(it) } },
                    onUseDemo = viewModel::useDemoVideos,
                    modifier = Modifier.padding(padding),
                )
            }

            FeedStatus.IDLE, FeedStatus.SUCCESS -> {
                if (state.account == null) {
                    LoginScreen(
                        isLoading = state.isLoading,
                        onConnect = viewModel::connectAccount,
                        onUseDemo = viewModel::useDemoVideos,
                    )
                } else if (state.videos.isEmpty()) {
                    // Feed conectado pero sin videos (todos filtrados por categorías).
                    EmptyFilterState(
                        onClearCategories = viewModel::clearInterests,
                        modifier = Modifier.padding(padding),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            itemsIndexed(
                                items = state.videos,
                                key = { _, video -> video.id },
                            ) { index, video ->
                                VideoFeedItem(
                                    video = video,
                                    isCurrentPage = index == currentIndex,
                                    onLike = viewModel::toggleLike,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showInterestsScreen && state.status == FeedStatus.SUCCESS) {
            InterestsScreen(
                selectedInterests = state.interests,
                onToggle = viewModel::toggleInterest,
                onBack = { showInterestsScreen = false },
                modifier = Modifier.padding(padding),
            )
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    canRetry: Boolean,
    onRetry: () -> Unit,
    onUseDemo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 16.dp),
        )
        Text(
            text = "No se pudo cargar el feed",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
        )
        Text(
            text = message,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp),
        )
        if (canRetry) {
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.padding(bottom = 8.dp),
            ) {
                Text("Reintentar")
            }
        }
        TextButton(onClick = onUseDemo) {
            Text("Probar con videos de muestra")
        }
    }
}

@Composable
private fun EmptyFilterState(
    onClearCategories: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "No hay videos con esas categorías",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
        )
        Text(
            text = "Las categorías filtran el feed de tu cuenta. Limpia la selección para ver todos los videos.",
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp),
        )
        Button(onClick = onClearCategories, shape = RoundedCornerShape(20.dp)) {
            Text("Ver todos los videos")
        }
    }
}
