package com.example.pgl_ut2_damflix_fase2_jedh.View

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pgl_ut2_damflix_fase2_jedh.R
import com.example.pgl_ut2_damflix_fase2_jedh.ViewModel.ExplorarViewModel
import com.example.pgl_ut2_damflix_fase2_jedh.ViewModel.FirestorePeliculaViewModel
import kotlinx.coroutines.launch

sealed class RutaNavegacion(
    val path: String, val labelResId: Int, val icon: ImageVector
) {
    object Inicio : RutaNavegacion(
        "inicio",
        R.string.menu_inicio,
        Icons.Default.Home
    )
    object Catalogo : RutaNavegacion(
        "catalogo",
        R.string.menu_catalogo,
        Icons.Default.List
    )
    object Formulario : RutaNavegacion(
        "alta",
        R.string.menu_alta,
        Icons.Default.Add
    )
    object Explorar : RutaNavegacion(
        "explorar",
        R.string.menu_explorar,
        Icons.Default.Public
    )

    // Profesor: Ruta Dinámica con parámetro String (ID de documento en Firestore)
    object Detalle : RutaNavegacion("detalle/{peliculaId}", R.string.menu_catalogo, Icons.Default.Info) {
        fun crearRuta(peliculaId: String) = "detalle/$peliculaId"
    }
    object Editar : RutaNavegacion("editar/{peliculaId}", R.string.titulo_editar_pelicula, Icons.Default.Edit) {
        fun crearRuta(peliculaId: String) = "editar/$peliculaId"
    }
}


// Reutilizamos el fragmento de la clase Navegación: AppDAMFlixMainScreen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDAMFlixMainScreen(
    firestoreViewModel: FirestorePeliculaViewModel,
    explorarViewModel: ExplorarViewModel
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route

    // Opciones que aparecen en el menú lateral y en la barra inferior
    val opcionesMenu = listOf(RutaNavegacion.Inicio, RutaNavegacion.Catalogo, RutaNavegacion.Formulario, RutaNavegacion.Explorar)

    // Misma lógica para el Drawer y la barra inferior: solo navega si no estamos ya ahí
    fun navegarA(ruta: String) {
        if (rutaActual != ruta) {
            navController.navigate(ruta)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                // Cabecera del Menú Lateral
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)) {
                    Text(
                        text = "Navegación",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                opcionesMenu.forEach { opcion ->
                    // El texto viene de strings.xml
                    val etiqueta = stringResource(opcion.labelResId)
                    NavigationDrawerItem(
                        icon = { Icon(opcion.icon, contentDescription = etiqueta) },
                        label = { Text(etiqueta) },
                        selected = rutaActual == opcion.path,
                        onClick = {
                            // Cierre asíncrono del panel
                            coroutineScope.launch { drawerState.close() }
                            navegarA(opcion.path)
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Catálogo de Películas") },
                    navigationIcon = {
                        // Botón de hamburguesa para abrir el Drawer
                        IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Abrir Menú")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                )
            },
            bottomBar = {
                NavigationBar {
                    opcionesMenu.forEach { opcion ->
                        val etiqueta = stringResource(opcion.labelResId)
                        NavigationBarItem(
                            selected = rutaActual == opcion.path,
                            onClick = { navegarA(opcion.path) },
                            icon = { Icon(opcion.icon, contentDescription = etiqueta) },
                            label = { Text(etiqueta) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = RutaNavegacion.Catalogo.path,
                modifier = Modifier.padding(innerPadding)
            ) {
                //Le puse esta pantalla porque la verdad nunca habia hecho la de inicio sin darme cuenta
                composable(RutaNavegacion.Inicio.path) { CriticosAutores() }

                composable(RutaNavegacion.Catalogo.path) {
                    ListaPeliculasCloudScreen(
                        viewModel = firestoreViewModel,
                        onPeliculaClick = { id -> navController.navigate(RutaNavegacion.Detalle.crearRuta(id)) },
                        onEditarClick = { id -> navController.navigate(RutaNavegacion.Editar.crearRuta(id)) }
                    )
                }

                // Alta (Modo Creación)
                composable(RutaNavegacion.Formulario.path) {
                    FormularioPeliculaCloudScreen(
                        viewModel = firestoreViewModel,
                        onOperacionCompletada = {
                            navController.navigate(RutaNavegacion.Catalogo.path) {
                                /*PROFESOR:
                                    Cuando terminamos de dar de alta una película, la aplicación vuelve al catálogo
                                    y elimina el formulario anterior de la pila de navegación.
                                    Así, cuando volvamos a seleccionar la opción de añadir una película,
                                    podremos acceder nuevamente al formulario.
                                */
                                popUpTo(RutaNavegacion.Formulario.path) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                // Edición (Modo Update completo pasando peliculaId)
                composable(
                    route = RutaNavegacion.Editar.path,
                    arguments = listOf(navArgument("peliculaId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getString("peliculaId") ?: ""
                    FormularioPeliculaCloudScreen(
                        peliculaId = id,
                        viewModel = firestoreViewModel,
                        onOperacionCompletada = { navController.popBackStack() }
                    )
                }

                // Detalle (Consulta por ID en Firestore)
                composable(
                    route = RutaNavegacion.Detalle.path,
                    arguments = listOf(navArgument("peliculaId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getString("peliculaId") ?: ""
                    DetallePeliculaCloudScreen(
                        peliculaId = id,
                        viewModel = firestoreViewModel,
                        onVolver = { navController.popBackStack() }
                    )
                }

                // Explorar API REST (Retrofit + TVMaze)
                composable(RutaNavegacion.Explorar.path) {
                    PantallaExplorarScreen(
                        viewModel = explorarViewModel,
                        onPeliculaImportada = { navController.navigate(RutaNavegacion.Catalogo.path) }
                    )
                }
            }
        }
    }
}