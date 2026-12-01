package com.owntt.app.ui.feed

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle()

/**
 * Pantalla principal de OwnTT: un feed vertical de videos a pantalla
 * completa. Es el único contenido de la app: no hay pestañas, no hay
 * discover, no hay trending, no hay sugerencias. Solo el feed de
 * recomendaciones del usuario.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(viewModel: FeedViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showInterestsSheet by remember { mutableStateOf(false) }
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
                title = { Text("OwnTT") },
                actions = {
                    IconButton(onClick = { showInterestsSheet = true }) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Intereses del feed",
                            tint = Color.White,
                        )
                    }
                },
            )
        },
    ) { padding ->
        if (state.videos.isEmpty() && !state.isLoading) {
            EmptyFeedState(
                onChooseInterests = { showInterestsSheet = true },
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

        if (showInterestsSheet) {
            InterestSheet(
                currentInterests = state.interests,
                onDismiss = { showInterestsSheet = false },
                onApply = { interests ->
                    viewModel.setInterests(interests)
                    showInterestsSheet = false
                },
            )
        }
    }
}

@Composable
private fun EmptyFeedState(
    onChooseInterests: () -> Unit,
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
            text = "Tu feed espera tus intereses",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
        )
        Text(
            text = "OwnTT solo muestra videos recomendados para ti. " +
                "Elige tus intereses y el feed se adapta. Sin trending, sin sugerencias.",
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp),
        )
        Button(
            onClick = onChooseInterests,
            shape = RoundedCornerShape(20.dp),
        ) {
            Text("Elegir intereses")
        }
    }
}
