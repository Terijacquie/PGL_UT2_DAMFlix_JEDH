package com.example.pgl_ut2_damflix_fase2_jedh.View

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

// p: video MP4 público de demostración (GCS) su la peli no tiene trailerUrl propio
private const val TRAILER_DEMO_URL = "https://samplelib.com/mp4/sample-10s.mp4"

@OptIn(UnstableApi::class)
@Composable
fun ReproductorTrailerView(
    trailerUrl: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val urlEfectiva = trailerUrl.ifBlank { TRAILER_DEMO_URL }

    // 1. Creamos y configuramos una única instancia en ExoPlayer recordada entre recomposiciones
    val exoPlayer = remember(urlEfectiva) {
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri(urlEfectiva)
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = false // El usuario decide cuándo pulsar Play
        }
    }
    // 2. Gestión estricta del ciclo de vida (pausar en segundo plano y liberar al salir)
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> {
                    exoPlayer.pause()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            exoPlayer.release() // Libera códecs de hardware y memoria nativa
        }
    }

    // 3. Renderizado de la vista clásica PlayerView dentro de Jetpack Compose
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = true // Muestra controles estándar (Play, Pause, SeekBar)
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(12.dp))
    )
}