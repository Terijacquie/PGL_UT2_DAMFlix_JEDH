package com.example.pgl_ut2_damflix_fase2_jedh.Model.Local

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestorePeliculaRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val coleccionPeliculas = db.collection("peliculas")

    // 1. READ
    fun observarPeliculas(): Flow<List<PeliculaCloud>> = callbackFlow {
        val listener = coleccionPeliculas.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val lista = snapshot?.toObjects(PeliculaCloud::class.java).orEmpty()
            trySend(lista)
        }
        // Libera el listener automaticamente al cancelar la corrutina
        awaitClose { listener.remove() }
    }

    // 2. READ (Consulta por id)
    suspend fun obtenerPorId(id: String): PeliculaCloud? {
        if(id.isEmpty()) return null
        val snapshot = coleccionPeliculas.document(id).get().await()
        return snapshot.toObject(PeliculaCloud::class.java)
    }

    // 3. CREATE (Inserción de nuevo documento en la nube)
    suspend fun guardarPelicula(pelicula: PeliculaCloud) {
        coleccionPeliculas.add(pelicula).await()
    }

    // 4a. Update parcial: modifica solo el campo "esFavorita"
    suspend fun conmutarFavorito(pelicula: PeliculaCloud) {
        if(pelicula.id.isNotEmpty()) {
            coleccionPeliculas.document(pelicula.id)
                .update("esFavorita", !pelicula.esFavorita)
                .await()
        }
    }

    // 4b. Update completo: sobreescribe los datos editados de una pelicula existente
    suspend fun actualizarPelicula(pelicula: PeliculaCloud) {
        if (pelicula.id.isNotEmpty()) {
            coleccionPeliculas.document(pelicula.id)
                .set(pelicula)
                .await()
        }
    }

    // 5. Delete
    suspend fun eliminarPelicula(peliculaId: String) {
        if(peliculaId.isNotEmpty()) {
            coleccionPeliculas.document(peliculaId)
                .delete()
                .await()
        }
    }
}