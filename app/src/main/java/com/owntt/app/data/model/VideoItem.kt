package com.owntt.app.data.model

/**
 * Un video del feed.
 *
 * [source]: "tiktok" si viene de una cuenta de TikTok, "demo" si es de
 * muestra local. [hashtags] se usa para el filtro opcional por intereses.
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
    val hashtags: List<String> = emptyList(),
    val source: String = "demo",
)
