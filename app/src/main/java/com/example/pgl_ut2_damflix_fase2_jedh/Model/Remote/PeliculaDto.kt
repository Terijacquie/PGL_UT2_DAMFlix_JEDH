package com.example.pgl_ut2_damflix_fase2_jedh.Model.Remote

import com.example.pgl_ut2_damflix_fase2_jedh.Model.Local.PeliculaCloud
import com.google.gson.annotations.SerializedName

data class PeliculaDto(
    @SerializedName("id") val remoteId: Int,
    @SerializedName("name") val name: String,
    @SerializedName("premiered") val premiered: String?, // Formato americano
    @SerializedName("network") val network: NetworkDto?,
    @SerializedName("image") val image: ImageDto?
)

data class NetworkDto(
    @SerializedName("name") val name: String?
)

data class ImageDto(
    @SerializedName("medium") val medium: String?,
    @SerializedName("original") val original: String?
)

// Profesor: Wrapper para el endpoint de búsqueda (/search/shows?q=...)
data class SearchResultDto(
    @SerializedName("score") val score: Double,
    @SerializedName("show") val show: PeliculaDto
)

// Funcion Mapper: transforma el JSON anidado de TVMaze en nuestro modelo limpio de dominio
fun PeliculaDto.toDomain(): PeliculaCloud {
    val anioEstreno = this.premiered?.take(4)?.toIntOrNull() ?: 2026
    val cadenaOProductora = this.network?.name ?: "Producción Streaming"

    return PeliculaCloud(
        titulo = this.name.trim(),
        director = cadenaOProductora,
        anio = anioEstreno,
        esVista = false,
        esFavorita = false,
        posterUrl = this.image?.medium.orEmpty()
    )
}

