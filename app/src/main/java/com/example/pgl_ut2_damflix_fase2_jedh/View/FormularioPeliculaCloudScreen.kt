package com.example.pgl_ut2_damflix_fase2_jedh.View

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pgl_ut2_damflix_fase2_jedh.R
import com.example.pgl_ut2_damflix_fase2_jedh.ViewModel.FirestorePeliculaViewModel

@Composable
fun FormularioPeliculaCloudScreen(
    peliculaId: String = "",
    viewModel: FirestorePeliculaViewModel,
    onOperacionCompletada: () -> Unit,
    modifier: Modifier = Modifier
) {
    val peliculaExistente by viewModel.peliculaSeleccionada.collectAsStateWithLifecycle()
    val esModoEdicion = peliculaId.isNotBlank()
    // Nuevos estados fase 9
    var postelUrl by remember { mutableStateOf("") }
    var trailerUrl by remember { mutableStateOf("") }
    var mostrarCamara by remember { mutableStateOf(false) }

    //Cargamos la peli si estamos en modo edicion
    LaunchedEffect(peliculaId) {
        if (esModoEdicion) {
            viewModel.cargarPeliculaPorId(peliculaId)
        } else {
            viewModel.limpiarSeleccion()
        }
    }

    var titulo by remember { mutableStateOf("") }
    var director by remember { mutableStateOf("") }
    var anioTexto by remember { mutableStateOf("") }
    var esVista by remember { mutableStateOf(false) }

    // Rellenamos los campos cuando Firestore devuelve el documento a editar (pelicula)
    // Añadimos los nuevos campos de fase 9
    LaunchedEffect(peliculaExistente) {
        peliculaExistente?.let { p ->
            if (esModoEdicion) {
                titulo = p.titulo
                director = p.director
                anioTexto = p.anio.toString()
                esVista = p.esVista
                postelUrl = p.posterUrl
                trailerUrl = p.trailerUrl
            }
        }
    }

    // P: Bloque visual de carátula + botón de cámara dentro de la Column del formulario
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        CaratulaPeliculaImage(
            posterUrl = postelUrl,
            tituloPelicula = titulo.ifBlank { "Nueva" },
            ancho = 72.dp,
            alto = 104.dp
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { mostrarCamara = !mostrarCamara },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.btn_abrir_camara))
            }
        }
    }

    if (mostrarCamara) {
        VisorCamaraCapture(
            onFotoCapturada = { nuevaUri ->
                postelUrl = nuevaUri
                mostrarCamara = false
            },
            onCancelar = { mostrarCamara = false }
        )
    }

    OutlinedTextField(
        value = trailerUrl,
        onValueChange = { trailerUrl = it },
        label = { Text(stringResource(R.string.label_trailer_url)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    /*Notas del profe:  Al pulsar Guardar / Actualizar, pasamos también posterUrl y trailerUrl:
    * En edición: peliculaExistente!!.copy(..., posterUrl = posterUrl, trailerUrl = trailerUrl)
    * En creación: viewModel.crearPelicula(titulo, director, anio, esVista, posterUrl, trailerUrl) */


    val esFormularioValido =
        titulo.isNotBlank() && director.isNotBlank() && anioTexto.toIntOrNull() != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(
                id = if (esModoEdicion) R.string.titulo_editar_pelicula else R.string.titulo_nueva_pelicula
            ),
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text(stringResource(R.string.label_titulo)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = director,
            onValueChange = { director = it },
            label = { Text(stringResource(R.string.label_director)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = anioTexto,
            onValueChange = { anioTexto = it },
            label = { Text(stringResource(R.string.label_anio)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = esVista,
                onCheckedChange = { esVista = it }
            )
            Text(text = stringResource(R.string.label_ya_vista))
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val anio = anioTexto.toIntOrNull() ?: 0
                if (esModoEdicion && peliculaExistente != null) {
                    viewModel.editarPelicula(
                        peliculaExistente!!.copy(
                            titulo = titulo,
                            director = director,
                            anio = anio,
                            esVista = esVista
                        )
                    )
                } else {
                    viewModel.crearPelicula(
                        titulo = titulo,
                        director = director,
                        anio = anio,
                        esVista = esVista
                    )
                }
                onOperacionCompletada()
            },
            enabled = esFormularioValido,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(
                    id = if (esModoEdicion) R.string.btn_actualizar else R.string.btn_guardar
                )
            )
        }
    }
}