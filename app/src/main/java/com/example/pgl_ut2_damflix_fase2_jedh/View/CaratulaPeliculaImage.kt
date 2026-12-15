package com.example.pgl_ut2_damflix_fase2_jedh.View

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.pgl_ut2_damflix_fase2_jedh.R

@Composable
fun CaratulaPeliculaImage(
    posterUrl: String,
    tituloPelicula: String,
    modifier: Modifier = Modifier,
    ancho: Dp = 64.dp,
    alto: Dp = 92.dp
) {
    val context = LocalContext.current

    // P: Si no hay URL o URI todavía, mostramos directamente un icono vectorial elegante
    if (posterUrl.isBlank()) {
        PlaceholderCaratula(
            tituloPelicula = tituloPelicula,
            modifier = modifier.size(width = ancho, height = alto)
        )
    } else {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(posterUrl)
                .crossfade(true) // Transición suave al terminar la descarga
                .build(),
            contentDescription = stringResource(R.string.desc_caratula, tituloPelicula),
            contentScale = ContentScale.Crop,
            loading = {
                PlaceholderCaratula(tituloPelicula = tituloPelicula)
            },
            error = {
                PlaceholderCaratula(tituloPelicula = tituloPelicula)
            },
            modifier = modifier
                .size(width = ancho, height = alto)
                .clip(RoundedCornerShape(8.dp))
        )
    }
}
@Composable
private fun PlaceholderCaratula(
    tituloPelicula: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Movie,
            contentDescription = stringResource(R.string.desc_caratula, tituloPelicula),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
