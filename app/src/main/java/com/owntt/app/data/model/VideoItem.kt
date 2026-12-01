package com.owntt.app.data.model

/**
 * Un video del feed.
 *
 * [isTrending] existe para marcar contenido trending. El motor de
 * recomendaciones NUNCA lo devuelve al feed: se excluye explícitamente,
 * para que la app solo muestre lo recomendado para el usuario.
 */
data class VideoItem(
    val id: String,
    val author: String,
    val avatarUrl: String,
    val description: String,
    val music: String,
    val videoUrl: String,
    val coverUrl: String,
    val tags: List<String>,
    val likes: Long,
    val comments: Long,
    val shares: Long,
    val liked: Boolean = false,
    val isTrending: Boolean = false,
)
