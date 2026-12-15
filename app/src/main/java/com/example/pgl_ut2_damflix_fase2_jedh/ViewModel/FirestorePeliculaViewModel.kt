package com.example.pgl_ut2_damflix_fase2_jedh.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pgl_ut2_damflix_fase2_jedh.Model.Local.FirestorePeliculaRepository
import com.example.pgl_ut2_damflix_fase2_jedh.Model.Local.PeliculaCloud
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FirestorePeliculaViewModel(
    private val repository: FirestorePeliculaRepository
) : ViewModel() {

    // Flujo reactivo en tiempo real conectado a Firestore
    val listaPeliculas: StateFlow<List<PeliculaCloud>> = repository.observarPeliculas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    //Estado para la película seleccionada de Detalle o Edición
    private val _peliculaSeleccionada = MutableStateFlow<PeliculaCloud?>(null)
    val peliculaSeleccionada: StateFlow<PeliculaCloud?> = _peliculaSeleccionada
        .asStateFlow()

    fun cargarPeliculaPorId(id: String) {
        viewModelScope.launch {
            _peliculaSeleccionada.value = if (id.isBlank()) null else repository.obtenerPorId(id)
        }
    }

    fun limpiarSeleccion() {
        _peliculaSeleccionada.value = null
    }

    fun crearPelicula(titulo: String, director: String, anio: Int, esVista: Boolean, posterUrl: String = "", trailerUrl: String = "") {
        viewModelScope.launch {
            val pelicula = PeliculaCloud(
                titulo = titulo,
                director = director,
                anio = anio,
                esVista = esVista,
                posterUrl = posterUrl,
                trailerUrl = trailerUrl
            )
            repository.guardarPelicula(pelicula)
        }
    }

    fun editarPelicula(peliculaEntrada: PeliculaCloud) {
        viewModelScope.launch {
            repository.actualizarPelicula(peliculaEntrada)
        }
    }

    fun conmutarFavorito(pelicula: PeliculaCloud) {
        viewModelScope.launch {
            repository.conmutarFavorito(pelicula)
        }
    }

    fun borrarPelicula(peliculaId: String) {
        viewModelScope.launch {
            repository.eliminarPelicula(peliculaId)
        }
    }
}

class FirestorePeliculaViewModelFactory(
    private val repository: FirestorePeliculaRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T: ViewModel> create(modelClass: Class<T>): T {
        if(modelClass.isAssignableFrom(FirestorePeliculaViewModel::class.java)) {
            return FirestorePeliculaViewModel(repository) as T
        }
        throw IllegalArgumentException("Clase ViewModel no reconocida: ${modelClass.name}")
    }
}