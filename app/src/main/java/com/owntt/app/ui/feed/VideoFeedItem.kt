package com.owntt.app.ui.feed

import android.content.Context
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorStop
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.ExoPlayerView
import androidx.media3.ui.PlayerView
import coil.compose.rememberAsyncImagePainter
import com.owntt.app.data.model.VideoItem
import com.owntt.app.ui.theme.PinkAccent
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Un item del feed: video a pantalla completa con el reproductor,
 * la barra de acciones (like, comentarios, compartir, música) y los
 * gestos de TikTok: tap para play/pause, doble tap para like.
 */
@Composable
fun VideoFeedItem(
    video: VideoItem,
    isCurrentPage: Boolean,
    onLike: (String) -> Unit,
) {
    val context = LocalContext.current

    // --- Reproductor ---
    val player = remember(context, video.id) {
        ExoPlayer.Builder(context).build()
    }
    LaunchedEffect(video.id) {
        player.setMediaItem(MediaItem.fromUri(Uri.parse(video.videoUrl)))
        player.prepare()
    }
    // Solo el video visible en pantalla reproduce; los demás quedan en pausa.
    LaunchedEffect(isCurrentPage) {
        player.playWhenReady = isCurrentPage
    }
    DisposableEffect(video.id) {
        onDispose { player.release() }
    }

    // --- Estado visual del reproductor ---
    var isPlaying by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var isMuted by remember { mutableStateOf(false) }
    LaunchedEffect(isMuted) {
        player.setVolume(if (isMuted) 0f else 1f)
    }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPositionChanged(positionMs: Long) {
                progress = if (player.duration > 0) {
                    positionMs.toFloat() / player.duration.toFloat()
                } else {
                    0f
                }
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    // --- Corazón de doble tap ---
    var heartBurst by remember { mutableStateOf<androidx.compose.ui.geometry.Offset?>(null) }
    val heartAlpha = remember(heartBurst != null) {
        Animatable(if (heartBurst != null) 0f else 1f)
    }
    LaunchedEffect(heartBurst != null) {
        if (heartBurst != null) {
            heartAlpha.snapTo(1f)
            heartAlpha.animateTo(0f, tween(700))
            delay(800)
            heartBurst = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(video.id) {
                detectTapGestures(
                    onTap = {
                        player.playWhenReady = !player.playWhenReady
                    },
                    onDoubleTap = { offset ->
                        onLike(video.id)
                        heartBurst = offset
                    },
                )
            },
    ) {
        // Video
        AndroidView(
            factory = { ctx: Context ->
                ExoPlayerView(ctx).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    player = this@VideoFeedItem.player
                    useController = false
                    resizeMode = PlayerView.RESIZE_MODE_ZOOM
                    setBackgroundColor(Color.Black.hashCode())
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        // Gradiente superior e inferior para legibilidad del texto
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colorStops = listOf(
                            ColorStop(0f, Color.Black.copy(alpha = 0.75f)),
                            ColorStop(0.25f, Color.Transparent),
                            ColorStop(0.7f, Color.Transparent),
                            ColorStop(1f, Color.Black.copy(alpha = 0.85f)),
                        ),
                    ),
                ),
        )

        // Barra de progreso
        Slider(
            value = progress,
            onValueChange = { value ->
                if (player.duration > 0) {
                    player.seekTo((value * player.duration).toLong())
                    player.playWhenReady = true
                }
            },
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = PinkAccent,
                inactiveTrackColor = Color.White.copy(alpha = 0.3f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
        )

        // Información del video (parte inferior izquierda)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, end = 80.dp, bottom = 24.dp),
        ) {
            Text(
                text = "@${video.author}",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = video.description,
                color = Color.White.copy(alpha = 0.95f),
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = video.music,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 4.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Botón de play/pause centrado cuando está pausado
        if (!isPlaying && isCurrentPage) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "Reproducir",
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(72.dp),
            )
        }

        // Corazón de doble tap
        if (heartBurst != null) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = PinkAccent,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(heartBurst.x, heartBurst.y)
                    .size(110.dp)
                    .alpha(heartAlpha.value.coerceIn(0f, 1f)),
            )
        }

        // Barra de acciones derecha (estilo TikTok)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 40.dp),
        ) {
            // Avatar + autor
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = rememberAsyncImagePainter(video.avatarUrl),
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White, CircleShape),
                    contentScale = ContentScale.Crop,
                )
            }
            ActionButton(
                icon = {
                    Icon(
                        imageVector = if (video.liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (video.liked) PinkAccent else Color.White,
                        modifier = Modifier.size(32.dp),
                    )
                },
                label = video.likes.formatCount(),
                onClick = { onLike(video.id) },
            )
            ActionButton(
                icon = {
                    Icon(
                        imageVector = Icons.Filled.ChatBubble,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp),
                    )
                },
                label = video.comments.formatCount(),
                onClick = {},
            )
            ActionButton(
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp),
                    )
                },
                label = video.shares.formatCount(),
                onClick = {},
            )

            // Disco de música girando
            val spin = rememberInfiniteTransition(label = "music-disc") {
                animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(tween(4000), RepeatMode.Restart),
                )
            }
            Image(
                painter = rememberAsyncImagePainter(video.coverUrl),
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .rotate(spin.value)
                    .background(Color.Black, CircleShape),
                contentScale = ContentScale.Crop,
            )
        }

        // Botón de silencio (arriba a la izquierda)
        IconButton(
            onClick = { isMuted = !isMuted },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 56.dp, start = 8.dp),
        ) {
            Icon(
                imageVector = if (isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                contentDescription = if (isMuted) "Activar sonido" else "Silenciar",
                tint = Color.White,
            )
        }
    }
}

@Composable
private fun ActionButton(
    icon: @Composable () -> Unit,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .size(48.dp)
            .pointerInput { detectTapGestures(onTap = { onClick() }) },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .background(Color.Black.copy(alpha = 0.3f), CircleShape),
        ) {
            icon()
        }
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** Formato compacto para conteos: 184K, 12K, 3.2M. */
private fun Long.formatCount(): String {
    val millions = this / 1_000_000f
    if (millions >= 1f) return formatOneDecimal(millions, "M")
    val thousands = this / 1_000f
    if (thousands >= 1f) return formatOneDecimal(thousands, "K")
    return this.toString()
}

private fun formatOneDecimal(value: Float, suffix: String): String {
    val rounded = (value * 10).roundToInt() / 10f
    return if (rounded % 1f == 0f) "${rounded.toInt()}$suffix" else "${rounded}$suffix"
}
