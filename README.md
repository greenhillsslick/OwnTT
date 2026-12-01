# OwnTT — Tu feed de TikTok, solo lo que te interesa

OwnTT es una app Android que muestra **un feed de videos vertical estilo TikTok**
con **únicamente videos recomendados para ti**. Por diseño:

- ❌ **No hay trending**: el motor de recomendaciones excluye explícitamente
  cualquier contenido trending.
- ❌ **No hay sugerencias**: no existe pestaña de discover, ni "recomendados
  para ti" genéricos; el único contenido son videos de tus intereses.
- ✅ **Solo tu feed**: tú eliges tus intereses y la app muestra videos de esos
  temas, ordenados por afinidad (los que más coinciden con tus intereses
  primero).

## Características

- Feed vertical a pantalla completa con scroll por páginas (estilo TikTok).
- Reproductor de video (ExoPlayer / Media3) con:
  - Tap para pausar / reproducir, **doble tap para dar like** (con corazón animado).
  - Barra de progreso arrastrable.
  - Botón de silenciar/activar sonido.
  - Solo se reproduce el video que se ve; los demás quedan en pausa.
- Barra de acciones estilo TikTok (like, comentarios, compartir, disco de música girando).
- Selector de intereses en hoja inferior (botalón): lo cambias y el feed se recalcula.
- Estado vacío claro: si no tienes intereses elegidos, la app te pide elegirlos.
- Diseño oscuro, sin anuncios ni pistas de navegación sobrantes.

## Cómo abrir y compilar

Requiere **Android Studio (Hedgehog o superior)** con JDK 17.

```bash
# O bien: Abre Android Studio → "Open" → selecciona este directorio
./gradlew assembleDebug
```

El Gradle wrapper (`./gradlew`) ya está incluido, por lo que no necesitas
gradle instalado en tu máquina. El APK generado queda en:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Estructura del proyecto

```
app/src/main/java/com/owntt/app/
├── MainActivity.kt              # Activity única, Compose
├── data/
│   ├── model/VideoItem.kt       # Modelo de video (incluye flag isTrending)
│   └── FeedRepository.kt        # Motor de recomendaciones (el corazón de la app)
└── ui/
    ├── theme/                   # Theme oscuro Material3
    └── feed/
        ├── FeedScreen.kt        # Feed vertical a pantalla completa
        ├── FeedViewModel.kt     # Estado del feed (lista + intereses + likes)
        ├── VideoFeedItem.kt     # Video a pantalla completa con gestos y acciones
        └── InterestsScreen.kt   # Pantalla completa de selección de categorías
```

## Cómo funciona el motor de recomendaciones

Todo pasa por `FeedRepository.recommendedVideos(interests)`:

1. Toma el catálogo de videos.
2. **Descarta todos los videos con `isTrending = true`** (en el catálogo de
   demostración hay 2 videos trending que nunca entran al feed, aunque
   coincidan con tus intereses).
3. Filtra por los intereses seleccionados (solo entran videos cuyos tags
   coincidan con algún interés).
4. Ordena por afinidad: más tags coincidentes = más arriba.

Ese filtro es la única fuente de contenido de la app: **no existe ningún
endpoint ni código que muestre trending ni sugerencias**.

## Cuéntalo con datos reales

TikTok **no ofrece una API oficial** para leer el feed personal ("Para ti")
de un usuario, por lo que esta app incluye un repositorio local que simula
ese feed con videos públicos de muestra y imágenes de muestra. La arquitectura
está pensada para conectar datos reales sin tocar la UI:

1. Crea un nuevo repositorio (por ejemplo `RemoteFeedRepository`) que devuelva
   `List<VideoItem>` con el formato del modelo.
2. Pásalo a `FeedViewModel(repository = ...)`.
3. Si tu servicio devuelve videos, **aplica el mismo principio**: la app solo
   consume la lista de recomendaciones del usuario; nunca incorpores
   trending ni sugerencias.

## Notas

- Los videos de demostración son archivos públicos de muestra
  (`storage.googleapis.com/gtv-videos-bucket/...`); las portadas y avatares
  son imágenes de muestra (`picsum.photos`). Todas las URLs se cargan desde
  internet, así que necesita conexión de datos para mostrar contenido.
- minSdk 24, targetSdk 34. Kotlin, Jetpack Compose, Material3, Media3 ExoPlayer,
  Coil para imágenes.
