package com.owntt.app.data

import com.owntt.app.data.model.VideoItem

/**
 * Repositorio del feed de OwnTT.
 *
 * Dos fuentes de videos:
 *  - **TikTok**: los videos públicos de la cuenta que el usuario introduce
 *    (ver [TikTokService]). Esa es la fuente principal: el feed muestra
 *    videos reales de TikTok, verticales y a pantalla completa.
 *  - **Muestra**: videos verticales locales (assets) para probar la app sin
 *    conectar una cuenta.
 *
 * Por diseño el feed solo muestra videos de la cuenta del usuario: no hay
 * discover, no hay trending, no hay sugerencias.
 */
class FeedRepository {

    /** Todas las categorías disponibles para el filtro opcional. */
    fun allInterests(): List<String> = INTERESTS

    /** Videos de muestra verticales locales (asset://), para probar sin cuenta. */
    fun demoVideos(): List<VideoItem> = DEMO_VIDEOS

    /**
     * Filtra [videos] por [interests] usando los hashtags del video.
     * Sin categorías seleccionadas se muestran todos los videos.
     */
    fun filterByInterests(videos: List<VideoItem>, interests: Set<String>): List<VideoItem> {
        if (interests.isEmpty()) return videos
        return videos.filter { video ->
            video.hashtags.any { hashtag ->
                interests.any { interest ->
                    hashtag.lowercase() == interest.lowercase()
                }
            }
        }
    }

    private companion object {
        val INTERESTS = listOf(
            "Programación",
            "Gaming",
            "Cocina",
            "Naturaleza",
            "Viajes",
            "Música",
            "Fitness",
            "Tecnología",
            "Animales",
            "Humor",
            "Danza",
            "Arte",
        )

        /**
         * Videos de muestra verticales (9:16) incluidos como assets locales
         * en app/src/main/assets/videos. Las portadas y avatares son imágenes
         * de muestra remotas.
         */
        private val DEMO_VIDEOS = listOf(
            demoVideo(1, "demo.app", "Muestra vertical 1 · explora el feed deslizando hacia arriba ⬆️", "demo-1", listOf("humor", "naturaleza")),
            demoVideo(2, "demo.app", "Muestra vertical 2 · cada video ocupa toda la pantalla", "demo-2", listOf("gaming", "tecnología")),
            demoVideo(3, "demo.app", "Muestra vertical 3 · toca para pausar, doble toque para like", "demo-3", listOf("cocina", "viajes")),
            demoVideo(4, "demo.app", "Muestra vertical 4 · conecta tu cuenta de TikTok para ver videos reales", "demo-4", listOf("música", "danza")),
            demoVideo(5, "demo.app", "Muestra vertical 5 · solo videos de tu cuenta, sin trending ni sugerencias", "demo-5", listOf("fitness", "arte")),
            demoVideo(6, "demo.app", "Muestra vertical 6 · ésta es la experiencia de feed completo", "demo-6", listOf("animales", "humor")),
        )

        private fun demoVideo(
            index: Int,
            author: String,
            description: String,
            seed: String,
            hashtags: List<String>,
        ) = VideoItem(
            id = "demo-$index",
            author = author,
            avatarUrl = "https://picsum.photos/seed/owntt-av-$seed/150",
            description = description,
            music = "Audio de muestra",
            videoUrl = "asset:///videos/demo_$index.mp4",
            coverUrl = "https://picsum.photos/seed/owntt-$seed/720/1280",
            tags = hashtags,
            likes = 1_000L + index * 700,
            comments = 40L + index * 12,
            shares = 90L + index * 5,
            hashtags = hashtags,
            source = "demo",
        )
    }
}
