package com.example.pgl_ut2_damflix_fase2_jedh

import com.example.pgl_ut2_damflix_fase2_jedh.View.Other.PGL_UT2_DAMFlix_Fase2_JEDHTheme
import com.example.pgl_ut2_damflix_fase2_jedh.ViewModel.PeliculaViewModel
import com.example.pgl_ut2_damflix_fase2_jedh.ViewModel.PeliculaViewModelFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pgl_ut2_damflix_fase2_jedh.View.AppDAMFlixMainScreen

// Las siguientes anotaciones Son respecto al paso 4 de la fase 6
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // 1. Obtenemos el contenedor global de la app
        val app = application as DAMflixApplication
        // 2. Creamos la fábrica pasándole el repositorio Singleton almacenado en Application
        val factory = PeliculaViewModelFactory(app.repository)
        setContent {
            PGL_UT2_DAMFlix_Fase2_JEDHTheme {
               //3. Compose obtiene y mantiene el Viewmodel retenido ante rotaciones mediante la fábrica
                val viewModel: PeliculaViewModel = viewModel(factory = factory)
               //4. Invocamos la pantalla principal pasando el ViewModel
                AppDAMFlixMainScreen(viewModel = viewModel)
            }
        }
    }
}

