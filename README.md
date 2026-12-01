# OwnTT — Tu feed de TikTok, vertical y a pantalla completa

OwnTT es una app Android que muestra **un feed de videos de TikTok vertical
a pantalla completa**, que vas pasando **deslizando hacia arriba** (estilo
TikTok). Por diseño:

- ❌ **No hay trending** ni pestaña de discover.
- ❌ **No hay sugerencias**: el feed solo muestra videos de **la cuenta de
  TikTok que tú conectas**.
- ✅ **Conecta cualquier cuenta** introduciendo solo el **nombre de usuario**:
  no se pide ni guarda **contraseña ni ningún dato personal**. Lo que se
  muestra son los **videos públicos reales de esa cuenta**.
- ✅ También incluye **videos verticales de muestra** locales para probar la
  app sin conectar ninguna cuenta.

## Características

- **Feed vertical 9:16 a pantalla completa**, desliza hacia arriba para
  pasar al siguiente video (un video por pantalla, como TikTok).
- **Login con cuenta de TikTok por username** (cualquier cuenta pública):
  - Se accede a la página pública `tiktok.com/@usuario` y se extraen sus
    videos públicos.
    - Solo se necesita el username: **no hay contraseña, no hay token, no se
      sube nada personal al repositorio**. La selección queda en el
      dispositivo.
  - Si la cuenta es privada, no existe o TikTok bloquea el acceso, la app
    muestra un error claro y ofrece los videos de muestra.
- Reproductor con: tap para pausar/reproducir, **doble tap para like**,
  barra de progreso, silenciar, y solo se reproduce el video que se ve.
- Barra de acciones estilo TikTok (like, comentarios, compartir, disco de
  música) y barra superior con el usuario conectado y cambio de cuenta.
- **Filtro por categorías opcional** (chips): filtra el feed de la cuenta
  por hashtags, en vivo. Sin categorías se muestran todos los videos.

## Cómo abrir y compilar

Requiere **Android Studio** (Hedgehog o superior) con JDK 17.

```bash
./gradlew assembleDebug
```

El Gradle wrapper ya está incluido. El APK queda en
`app/build/outputs/apk/debug/app-debug.apk`.

## Estructura del proyecto

```
app/src/main/
├── assets/videos/demo_*.mp4   # videos verticales de muestra (9:16, locales)
├── java/com/owntt/app/
│   ├── MainActivity.kt
│   ├── data/
│   │   ├── model/VideoItem.kt  # modelo de video
│   │   ├── TikTokService.kt    # fetch de videos públicos de una cuenta de TikTok
│   │   └── FeedRepository.kt   # catálogo de muestra + filtro por categorías
│   └── ui/
│       ├── theme/              # theme oscuro Material3
│       └── feed/
│           ├── FeedScreen.kt    # login / carga / error / feed vertical
│           ├── FeedViewModel.kt # estado y lógica (conexión, filtro, likes)
│           ├── LoginScreen.kt   # pantalla de login con username de TikTok
│           ├── InterestsScreen.kt  # selección de categorías (filtro)
│           └── VideoFeedItem.kt    # video a pantalla completa con gestos y acciones
└── AndroidManifest.xml
```

## Cómo funciona la integración con TikTok

`TikTokService.fetchUserVideos(username)`:

1. Hace una petición HTTP a `https://www.tiktok.com/@<usuario>` (sin
   credenciales, solo con un User-Agent de navegador).
2. Extrae el JSON que TikTok incluye en el HTML
   (`__UNIVERSAL_DATA_FOR_REHYDRATION__`).
3. Lee `ItemModule`: la lista de **videos públicos** de la cuenta, con URL
   de reproducción, portada, autor y métricas (likes, comentarios,
   compartidos).
4. Los mapea a `VideoItem` y el feed los reproduce a pantalla completa.

**Limitaciones (honestidad técnica):**

- TikTok **no tiene API oficial** para el feed personal ("Para ti") ni las
  recomendaciones. El feed de *recomendaciones* no es públicamente
  accesible ni siquiera para tu propia cuenta. Lo que esta app muestra es
  el **feed de videos públicos de la cuenta** que conectas: la
  alternativa funcional real, con cualquier cuenta y sin datos personales.
- Es acceso a endpoints públicos de TikTok **sin soporte oficial**: puede
  variar si TikTok cambia su página o bloquea el acceso desde ciertas
  IPs. La app maneja los errores y ofrece videos de muestra como respaldo.
- Si necesitas acceso 100% estable a producción, la vía oficial sería la
  API de TikTok para partners (Business/Research API), que no incluye el
  feed personal.

## Notas

- Los videos de muestra son assets locales generados en 9:16; las
  portadas y avatares de muestra son imágenes remotas (`picsum.photos`).
- Los videos de TikTok se reproducen directamente desde las URLs públicas
  de la cuenta: necesita conexión de datos.
- minSdk 24, targetSdk 34. Kotlin, Jetpack Compose, Material3, Media3
  ExoPlayer, Coil para imágenes.
