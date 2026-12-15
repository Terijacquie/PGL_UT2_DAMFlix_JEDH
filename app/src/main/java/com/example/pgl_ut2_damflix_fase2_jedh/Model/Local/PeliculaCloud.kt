package com.example.pgl_ut2_damflix_fase2_jedh.Model.Local

import com.google.firebase.firestore.DocumentId

data class PeliculaCloud(
    @DocumentId val id: String = "", // Aqui es donde FireStore genera el ID
    val titulo: String = "",
    val director: String = "",
    val anio: Int = 0,
    val esVista: Boolean = false,
    val esFavorita: Boolean = false,
    val posterUrl: String = "",   // Puede contener URL HTTPS (TVMaze) o URI local (CameraX)
    val trailerUrl: String = ""   // URL de vídeo MP4 en streaming para Media3 ExoPlayer
)
