package com.owntt.app.data

import com.owntt.app.data.model.VideoItem
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Integración con TikTok para cargar los videos públicos de una cuenta.
 *
 * TikTok no ofrece una API oficial para leer el feed personal ("Para ti")
 * ni las recomendaciones. La forma funcional de mostrar "videos de
 * TikTok de mi cuenta" con **cualquier cuenta** y **sin datos personales**
 * es:
 *
 *  - Pedir la página pública `https://www.tiktok.com/@<usuario>`
 *  - Extraer el JSON que TikTok incluye en el HTML
 *    (`__UNIVERSAL_DATA_FOR_REHYDRATION__`)
 *  - Leer el módulo `ItemModule`: la lista de videos públicos de la cuenta
 *    (URL de reproducción, portada, autor, métricas).
 *
 * Solo se necesita el **username**: no hay contraseña, no hay token, no se
 * almacena nada personal ni se sube nada al repositorio. La selección de
 * cuenta la hace el usuario en la app y los datos quedan en el dispositivo.
 *
 * Nota: es acceso a endpoints públicos de TikTok (sin soporte oficial),
 * por lo que puede variar si TikTok cambia su página. La app maneja los
 * errores y ofrece videos de muestra como respaldo.
 */
class TikTokService {

    /**
     * Devuelve los videos públicos de [username] (incluye el @ opcional).
     * Lanza [IOException] con un mensaje claro si falla.
     */
    fun fetchUserVideos(username: String): List<VideoItem> {
        val clean = username.trim().removePrefix("@").trim()
        if (clean.isEmpty()) throw IOException("Introduce un nombre de usuario de TikTok.")

        val html = httpGet("https://www.tiktok.com/@$clean")
        val json = extractRehydrationJson(html)
            ?: throw IOException("No se pudo leer la página de TikTok. Revisa el nombre de usuario o vuelve a intentarlo.")

        val userNode = findUserNode(json, clean)
            ?: throw IOException("La cuenta '@$clean' no existe, es privada o no tiene videos públicos.")

        val itemModule = json.optJSONArray("ItemModule") ?: JSONArray()
        val videos = ArrayList<VideoItem>()
        for (i in 0 until itemModule.length()) {
            val item = itemModule.optJSONObject(i) ?: continue
            val video = buildVideo(item) ?: continue
            videos.add(video)
            if (videos.size >= MAX_VIDEOS) break
        }
        if (videos.isEmpty()) {
            throw IOException("Esa cuenta no tiene videos públicos disponibles.")
        }
        return videos
    }

    private fun buildVideo(item: JSONObject): VideoItem? {
        val videoId = item.optString("id").ifEmpty { return null }
        val desc = item.optString("desc").ifEmpty { "Video de @${authorName(item)}" }

        val video = item.optJSONObject("video") ?: return null
        val playUrl = extractPlayUrl(video) ?: return null
        val coverUrl = extractCoverUrl(video)

        val author = item.optJSONObject("author")
        val authorName = author?.optString("uniqueId")?.ifEmpty { null }
            ?: author?.optString("nickname")?.ifEmpty { null }
            ?: "tiktok"
        val avatarUrl = extractAvatar(author)

        val stats = item.optJSONObject("stats")
        val likes = stats?.optLong("diggCount") ?: 0L
        val comments = stats?.optLong("commentCount") ?: 0L
        val shares = stats?.optLong("shareCount") ?: 0L

        return VideoItem(
            id = "tt-$videoId",
            author = authorName,
            avatarUrl = avatarUrl,
            description = desc,
            music = "Audio de TikTok",
            videoUrl = playUrl,
            coverUrl = coverUrl,
            tags = listOf(authorName),
            likes = likes,
            comments = comments,
            shares = shares,
            hashtags = extractHashtags(desc),
            source = "tiktok",
        )
    }

    private fun extractPlayUrl(video: JSONObject): String? {
        val playAddr = video.opt("playAddr")
        return when (playAddr) {
            is JSONArray -> {
                for (i in 0 until playAddr.length()) {
                    val entry = playAddr.optJSONObject(i)
                    val url = entry?.optString("url").orEmpty()
                    if (url.startsWith("http")) return url
                }
                null
            }
            is String -> if (playAddr.startsWith("http")) playAddr else null
            is JSONObject -> playAddr.optString("url").ifEmpty { null }
            else -> null
        }
    }

    private fun extractCoverUrl(video: JSONObject): String {
        val cover = video.opt("cover")
        return when (cover) {
            is String -> if (cover.startsWith("http")) cover else ""
            is JSONObject -> cover.optString("imageUrl").ifEmpty { "" }
            else -> ""
        }
    }

    private fun extractAvatar(author: JSONObject?): String {
        val avatar = author?.opt("avatarThumb")?.let {
            if (it is JSONObject) it.optString("imageUrl") else ""
        } ?: ""
        if (avatar.startsWith("http")) return avatar
        val larger = author?.opt("avatarLarger")?.let {
            if (it is JSONObject) it.optString("imageUrl") else ""
        } ?: ""
        return larger.ifEmpty { "" }
    }

    private fun authorName(item: JSONObject): String {
        val author = item.optJSONObject("author") ?: return "tiktok"
        return author.optString("uniqueId").ifEmpty { author.optString("nickname") }.ifEmpty { "tiktok" }
    }

    private fun extractHashtags(desc: String): List<String> {
        val tags = mutableListOf<String>()
        var cursor = 0
        while (cursor < desc.length) {
            val idx = desc.indexOf('#', cursor)
            if (idx < 0) break
            var end = idx + 1
            while (end < desc.length && (desc[end].isLetterOrDigit() || desc[end] == '_' || desc[end].isWhitespace())) {
                end++
            }
            val tag = desc.substring(idx + 1, end).trim().removePrefix("#")
            if (tag.isNotEmpty() && tag.length <= 40 && tag.lowercase() !in tags.map { it.lowercase() }) {
                tags.add(tag)
            }
            cursor = end
        }
        return tags
    }

    private fun findUserNode(json: JSONObject, username: String): JSONObject? {
        val users = json.optJSONObject("UserModule")?.optJSONObject("users") ?: return null
        val exact = users.optJSONObject(username)
        if (exact != null) return exact
        val lower = username.lowercase()
        val keys = users.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            if (key.lowercase() == lower) return users.optJSONObject(key)
        }
        return null
    }

    private fun extractRehydrationJson(html: String): JSONObject? {
        val marker = "__UNIVERSAL_DATA_FOR_REHYDRATION__"
        val start = html.indexOf(marker)
        if (start < 0) return null
        val gt = html.indexOf('>', start)
        if (gt < 0) return null
        val end = html.indexOf("</script>", gt)
        if (end < 0) return null
        val jsonText = html.substring(gt + 1, end).trim()
        return try {
            JSONObject(jsonText)
        } catch (e: Exception) {
            null
        }
    }

    private fun httpGet(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            setRequestProperty("Accept-Language", "es-ES,es;q=0.9,en;q=0.8")
        }
        connection.connect()
        val code = connection.responseCode
        if (code !in 200..299) {
            connection.disconnect()
            throw IOException("TikTok respondió con código $code. Puede que el acceso esté restringido: inténtalo más tarde o usa los videos de muestra.")
        }
        return connection.inputStream.bufferedReader().use { it.readText() }.also { connection.disconnect() }
    }

    private companion object {
        const val MAX_VIDEOS = 30
        const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
    }
}
