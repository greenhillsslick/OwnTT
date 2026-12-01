package com.owntt.app.data

import com.owntt.app.data.model.VideoItem

/**
 * Repositorio de feed de OwnTT.
 *
 * Diseño de la app: MUESTRA SOLO videos recomendados para el usuario,
 * según sus intereses. No hay pestaña de descubrir, no hay trending,
 * no hay sugerencias: la única fuente de contenido es este motor de
 * recomendaciones.
 *
 * TikTok no ofrece una API oficial para el feed personal ("Para ti"),
 * por eso este repositorio trae un catálogo local que simula ese
 * feed: filtra por intereses, excluye TOTALMENTE el contenido
 * trending y ordena por afinidad. El proyecto está estructurado de
 * forma que este repositorio se pueda reemplazar por uno que consuma
 * un servicio real sin tocar la UI (ver README).
 */
class FeedRepository {

    /** Todos los intereses disponibles para el usuario. */
    fun allInterests(): List<String> = INTERESTS

    /**
     * Videos recomendados para [interests].
     *
     * Reglas:
     *  - Solo videos cuyos tags coincidan con algún interés del usuario.
     *  - Se excluyen todos los videos con [VideoItem.isTrending] == true.
     *  - Se ordenan por afinidad (número de tags que coinciden), así
     *    lo más relevante para el usuario sube arriba.
     *
     * Sin intereses seleccionados no hay nada que recomendar:
     * se devuelve lista vacía y la UI pide elegir intereses.
     */
    fun recommendedVideos(interests: Set<String>): List<VideoItem> {
        if (interests.isEmpty()) return emptyList()
        return CATALOG
            .asSequence()
            .filter { !it.isTrending }
            .filter { video -> video.tags.any { it in interests } }
            .sortedByDescending { video -> video.tags.count { it in interests } }
            .toList()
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
        )

        private const val SAMPLE_VIDEO_BASE =
            "https://storage.googleapis.com/gtv-videos-bucket/sample/"

        private fun cover(seed: String) =
            "https://picsum.photos/seed/owntt-$seed/720/1280"

        private fun avatar(seed: String) =
            "https://picsum.photos/seed/owntt-av-$seed/150"

        /**
         * Catálogo local de videos de demostración.
         * URLs de videos públicas de muestra y imágenes de muestra.
         *
         * Los últimos 2 se marcan como trending: NUNCA aparecen en el
         * feed, aunque el usuario tenga su interés seleccionado.
         */
        private val CATALOG = listOf(
            VideoItem(
                id = "v-code-1",
                author = "androiddev.es",
                avatarUrl = avatar("code1"),
                description = "Configura Kotlin Coroutines en 10 minutos 🚀 #programacion #kotlin #android",
                music = "Lo-fi beats to code to",
                videoUrl = SAMPLE_VIDEO_BASE + "ForBiggerBlazes.mp4",
                coverUrl = cover("code1"),
                tags = listOf("Programación", "Tecnología"),
                likes = 184_200,
                comments = 2_103,
                shares = 9_870,
            ),
            VideoItem(
                id = "v-code-2",
                author = "devtips.daily",
                avatarUrl = avatar("code2"),
                description = "Este truco de Compose te ahorrará horas ⚡ #programacion #android",
                music = "Focus Mode",
                videoUrl = SAMPLE_VIDEO_BASE + "ForBiggerEscapes.mp4",
                coverUrl = cover("code2"),
                tags = listOf("Programación", "Tecnología"),
                likes = 97_500,
                comments = 1_204,
                shares = 5_410,
            ),
            VideoItem(
                id = "v-game-1",
                author = "gameplay.room",
                avatarUrl = avatar("game1"),
                description = "Partida épica en 4K · actuación en tiempo real 🎮 #gaming",
                music = "Epic Battle Theme",
                videoUrl = SAMPLE_VIDEO_BASE + "ForBiggerFun.mp4",
                coverUrl = cover("game1"),
                tags = listOf("Gaming"),
                likes = 312_800,
                comments = 5_640,
                shares = 22_130,
            ),
            VideoItem(
                id = "v-game-2",
                author = "speedrun.es",
                avatarUrl = avatar("game2"),
                description = "Récord en 6:42 · el final que nadie esperaba 😮 #gaming #programacion",
                music = "Final Boss Music",
                videoUrl = SAMPLE_VIDEO_BASE + "ForBiggerJoyrides.mp4",
                coverUrl = cover("game2"),
                tags = listOf("Gaming", "Programación"),
                likes = 145_900,
                comments = 3_318,
                shares = 8_020,
            ),
            VideoItem(
                id = "v-cook-1",
                author = "cocinarapida",
                avatarUrl = avatar("cook1"),
                description = "Paella en 20 minutos, la receta definitiva 🥘 #cocina",
                music = "Happy Kitchen",
                videoUrl = SAMPLE_VIDEO_BASE + "ForBiggerMeltdowns.mp4",
                coverUrl = cover("cook1"),
                tags = listOf("Cocina"),
                likes = 256_400,
                comments = 4_021,
                shares = 19_550,
            ),
            VideoItem(
                id = "v-cook-2",
                author = "postres.house",
                avatarUrl = avatar("cook2"),
                description = "Tres postres fáciles para el fin de semana 🍰 #cocina #humor",
                music = "Sweet Vibes",
                videoUrl = SAMPLE_VIDEO_BASE + "BigBuckBunny.mp4",
                coverUrl = cover("cook2"),
                tags = listOf("Cocina", "Humor"),
                likes = 88_300,
                comments = 1_875,
                shares = 6_240,
            ),
            VideoItem(
                id = "v-nature-1",
                author = "naturaleza.lens",
                avatarUrl = avatar("nature1"),
                description = "Auroras boreales grabadas en Noruega 🌌 #naturaleza #viajes",
                music = "Calm Horizons",
                videoUrl = SAMPLE_VIDEO_BASE + "ElephantsDream.mp4",
                coverUrl = cover("nature1"),
                tags = listOf("Naturaleza", "Viajes"),
                likes = 421_600,
                comments = 6_902,
                shares = 33_710,
            ),
            VideoItem(
                id = "v-travel-1",
                author = "maleta.abierta",
                avatarUrl = avatar("travel1"),
                description = "48 horas en Lisboa con cero euros de turismo masivo 🏙️ #viajes",
                music = "Wanderlust",
                videoUrl = SAMPLE_VIDEO_BASE + "SubaruOutbackOnStreetAndDirt.mp4",
                coverUrl = cover("travel1"),
                tags = listOf("Viajes"),
                likes = 133_200,
                comments = 2_740,
                shares = 10_980,
            ),
            VideoItem(
                id = "v-music-1",
                author = "studio.sessions",
                avatarUrl = avatar("music1"),
                description = "Improvisación de piano en una noche de lluvia 🎹 #musica",
                music = "Rainy Night Piano",
                videoUrl = SAMPLE_VIDEO_BASE + "Sintel.mp4",
                coverUrl = cover("music1"),
                tags = listOf("Música"),
                likes = 178_900,
                comments = 2_405,
                shares = 7_315,
            ),
            VideoItem(
                id = "v-fit-1",
                author = "routine.fit",
                avatarUrl = avatar("fit1"),
                description = "Rutina de 15 min sin salir de casa 💪 #fitness",
                music = "Pump It Up",
                videoUrl = SAMPLE_VIDEO_BASE + "TearsOfSteel.mp4",
                coverUrl = cover("fit1"),
                tags = listOf("Fitness"),
                likes = 112_700,
                comments = 1_562,
                shares = 5_880,
            ),
            VideoItem(
                id = "v-animals-1",
                author = "mascotas.life",
                avatarUrl = avatar("animal1"),
                description = "El gato que descubrió la nieve por primera vez 🐱 #animales #humor",
                music = "Playful Paws",
                videoUrl = SAMPLE_VIDEO_BASE + "VolkswagenGTIReview.mp4",
                coverUrl = cover("animal1"),
                tags = listOf("Animales", "Humor"),
                likes = 512_300,
                comments = 9_180,
                shares = 41_200,
            ),
            VideoItem(
                id = "v-funny-1",
                author = "humor.sencillo",
                avatarUrl = avatar("funny1"),
                description = "Cuando el wifi falla justo en el momento clave 😂 #humor",
                music = "Funny Sting",
                videoUrl = SAMPLE_VIDEO_BASE + "WeAreGoingOnBullrun.mp4",
                coverUrl = cover("funny1"),
                tags = listOf("Humor"),
                likes = 298_100,
                comments = 7_520,
                shares = 27_640,
            ),
            // ── Contenido trending: NUNCA se muestra en el feed ─────────────
            VideoItem(
                id = "v-trending-1",
                author = "viral.challenge",
                avatarUrl = avatar("trend1"),
                description = "El reto viral que está en todas partes (no aparece en OwnTT)",
                music = "Viral Hit",
                videoUrl = SAMPLE_VIDEO_BASE + "WhatCarCanYouGetForAGrand.mp4",
                coverUrl = cover("trend1"),
                tags = listOf("Humor", "Gaming"),
                likes = 9_800_000,
                comments = 120_400,
                shares = 300_000,
                isTrending = true,
            ),
            VideoItem(
                id = "v-trending-2",
                author = "news.wave",
                avatarUrl = avatar("trend2"),
                description = "Lo que está pasando ahora mismo (no aparece en OwnTT)",
                music = "Breaking News",
                videoUrl = SAMPLE_VIDEO_BASE + "ForBiggerJoyrides.mp4",
                coverUrl = cover("trend2"),
                tags = listOf("Tecnología", "Música"),
                likes = 5_400_000,
                comments = 88_200,
                shares = 210_000,
                isTrending = true,
            ),
        )
    }
}
