package com.example.huertolindo

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.huertolindo.domain.security.PermisosHuerto
import com.example.huertolindo.presentation.screens.*
import com.example.huertolindo.presentation.theme.HuertoLindoTheme
import com.example.huertolindo.presentation.viewmodel.HuertoViewModel

class MainActivity : ComponentActivity() {

    // Inicializamos el ViewModel con la fábrica personalizada
    private val huertoViewModel: HuertoViewModel by viewModels {
        HuertoViewModelFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HuertoLindoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val huertoState by huertoViewModel.uiState.collectAsState()
                    val mensajeErrorGlobal = huertoState.errorPersistencia
                        ?: huertoState.errorReportesProblemas
                        ?: huertoState.errorCargaUsuarios
                    var pantallaActual by rememberSaveable { mutableStateOf("login") }
                    var direccionNavegacion by remember { mutableStateOf(1) }
                    var historialPantallas by rememberSaveable {
                        mutableStateOf(listOf("login"))
                    }
                    var mensajeRegistro by rememberSaveable { mutableStateOf<String?>(null) }
                    var sectorSeleccionado by rememberSaveable { mutableStateOf("") }
                    var cultivoSeleccionado by rememberSaveable { mutableStateOf("") }
                    var tareaSeleccionada by rememberSaveable { mutableStateOf("") }

                    fun navegarA(pantalla: String) {
                        if (pantalla == pantallaActual) return
                        direccionNavegacion = 1
                        historialPantallas = historialPantallas + pantalla
                        pantallaActual = pantalla
                    }

                    fun reemplazarPantalla(pantalla: String) {
                        direccionNavegacion = if (pantalla == "login") -1 else 1
                        historialPantallas = listOf(pantalla)
                        pantallaActual = pantalla
                    }

                    fun volverPantalla() {
                        if (historialPantallas.size <= 1) return
                        direccionNavegacion = -1
                        historialPantallas = historialPantallas.dropLast(1)
                        pantallaActual = historialPantallas.last()
                    }

                    BackHandler {
                        volverPantalla()
                    }

                    // Si hay una sesión activa persistida y estamos en login, dirigir automáticamente al menú
                    LaunchedEffect(huertoState.usuarioActual) {
                        if (huertoState.usuarioActual != null && pantallaActual == "login") {
                            reemplazarPantalla("menu")
                        }
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        mensajeErrorGlobal?.let { mensaje ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("⚠️")
                                    Text(
                                        text = mensaje,
                                        modifier = Modifier.weight(1f),
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    TextButton(onClick = huertoViewModel::limpiarError) {
                                        Text("Cerrar")
                                    }
                                }
                            }
                        }
                        AnimatedContent(
                            targetState = pantallaActual,
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            transitionSpec = {
                                val direccion = if (direccionNavegacion > 0) {
                                    AnimatedContentTransitionScope.SlideDirection.Left
                                } else {
                                    AnimatedContentTransitionScope.SlideDirection.Right
                                }
                                (fadeIn(animationSpec = tween(300)) +
                                    slideIntoContainer(direccion, animationSpec = tween(300))) togetherWith
                                    (fadeOut(animationSpec = tween(300)) +
                                        slideOutOfContainer(direccion, animationSpec = tween(300)))
                            },
                            label = "screen-navigation"
                        ) { pantalla ->
                        when {
                            pantalla !in setOf("login", "registro") &&
                                huertoState.usuarioActual == null &&
                                !huertoState.cargandoDatos -> {
                                TextButton(onClick = { reemplazarPantalla("login") }) {
                                    Text("Sesión no iniciada · Volver al inicio")
                                }
                            }
                            pantalla == "administradores" &&
                                !PermisosHuerto.esAdministrador(huertoState.usuarioActual?.perfil) -> {
                                TextButton(onClick = { volverPantalla() }) {
                                    Text("Acceso no autorizado · Volver")
                                }
                            }
                            pantalla == "reportes" &&
                                !PermisosHuerto.esAdministrador(huertoState.usuarioActual?.perfil) -> {
                                TextButton(onClick = { volverPantalla() }) {
                                    Text("Acceso no autorizado · Volver")
                                }
                            }
                            pantalla == "cultivos" &&
                                !PermisosHuerto.esAdministrador(huertoState.usuarioActual?.perfil) -> {
                                TextButton(onClick = { volverPantalla() }) {
                                    Text("Acceso no autorizado · Volver")
                                }
                            }
                            else -> when (pantalla) {
                                "login" -> {
                                    LoginScreen(
                                        viewModel = huertoViewModel,
                                        mensajeInformativo = mensajeRegistro,
                                        onRegisterClick = {
                                            mensajeRegistro = null
                                            navegarA("registro")
                                        },
                                        onLoginSuccess = {
                                            huertoViewModel.cargarReportesProblema()
                                            huertoViewModel.cargarUsuariosDisponibles()
                                            reemplazarPantalla("menu")
                                        }
                                    )
                                }
                                "registro" -> {
                                    RegistroScreen(
                                        viewModel = huertoViewModel,
                                        onBackToLogin = { volverPantalla() },
                                        onRegistrationSuccess = {
                                            mensajeRegistro = "Cuenta creada exitosamente. Ahora puedes iniciar sesión."
                                            reemplazarPantalla("login")
                                        }
                                    )
                                }
                                "menu" -> {
                                    if (PermisosHuerto.esAdministrador(huertoState.usuarioActual?.perfil)) {
                                        AdminDashboardScreen(
                                            viewModel = huertoViewModel,
                                            onProfileClick = { navegarA("perfil") },
                                            onSectorsClick = { navegarA("sectores") },
                                            onCultivosClick = { navegarA("cultivos") },
                                            onTasksClick = { navegarA("tareas") },
                                            onSensorsClick = { navegarA("sensores") },
                                            onReportsClick = { navegarA("reportes") },
                                            onProblemsClick = { navegarA("problemas") },
                                            onHistoryClick = { navegarA("historial") },
                                            onAdministratorsClick = { navegarA("administradores") },
                                            onGalleryClick = { navegarA("galeria") }
                                        )
                                    } else {
                                        EstudianteDashboardScreen(
                                            viewModel = huertoViewModel,
                                            onProfileClick = { navegarA("perfil") },
                                            onSectorsClick = { navegarA("sectores") },
                                            onTasksClick = { navegarA("tareas") },
                                            onSensorsClick = { navegarA("sensores") },
                                            onProblemsClick = { navegarA("problemas") },
                                            onHistoryClick = { navegarA("historial") },
                                            onGalleryClick = { navegarA("galeria") }
                                        )
                                    }
                                }
                                "perfil" -> {
                                    PerfilUsuarioScreen(
                                        viewModel = huertoViewModel,
                                        onVolver = { volverPantalla() },
                                        onCerrarSesion = {
                                            huertoViewModel.cerrarSesion()
                                            mensajeRegistro = null
                                            reemplazarPantalla("login")
                                        }
                                    )
                                }
                                "administradores" -> RegistroAdministradorScreen(
                                    viewModel = huertoViewModel,
                                    onBack = { volverPantalla() },
                                    onRegistrationSuccess = { volverPantalla() }
                                )
                                "sectores" -> SectoresScreen(
                                    viewModel = huertoViewModel,
                                    onBack = { volverPantalla() },
                                    onSectorClick = {
                                        sectorSeleccionado = it
                                        navegarA("detalleSector")
                                    }
                                )
                                "cultivos" -> CultivosScreen(
                                    viewModel = huertoViewModel,
                                    onBack = { volverPantalla() }
                                )
                                "detalleSector" -> DetalleSectorScreen(
                                    viewModel = huertoViewModel,
                                    sectorId = sectorSeleccionado,
                                    onBack = { volverPantalla() },
                                    onCultivoClick = {
                                        cultivoSeleccionado = it
                                        navegarA("detalleCultivo")
                                    }
                                )
                                "detalleCultivo" -> DetalleCultivoScreen(
                                    viewModel = huertoViewModel,
                                    cultivoId = cultivoSeleccionado,
                                    onBack = { volverPantalla() }
                                )
                                "tareas" -> TareasScreen(
                                    viewModel = huertoViewModel,
                                    onBack = { volverPantalla() },
                                    onCreateCultivo = { sectorId ->
                                        if (sectorId.isNullOrBlank()) {
                                            navegarA("sectores")
                                        } else {
                                            sectorSeleccionado = sectorId
                                            navegarA("detalleSector")
                                        }
                                    },
                                    onTaskClick = {
                                        tareaSeleccionada = it
                                        navegarA("detalleTarea")
                                    }
                                )
                                "detalleTarea" -> DetalleTareaScreen(
                                    viewModel = huertoViewModel,
                                    tareaId = tareaSeleccionada,
                                    onBack = { volverPantalla() }
                                )
                                "sensores" -> SensoresScreen(
                                    viewModel = huertoViewModel,
                                    onBack = { volverPantalla() }
                                )
                                "problemas" -> ReportesProblemasScreen(
                                    viewModel = huertoViewModel,
                                    onBack = { volverPantalla() }
                                )
                                "historial" -> HistorialActividadesScreen(
                                    viewModel = huertoViewModel,
                                    onBack = { volverPantalla() }
                                )
                                "calendario" -> CalendarioHuertoScreen(
                                    viewModel = huertoViewModel,
                                    onBack = { volverPantalla() }
                                )
                                "galeria" -> GaleriaHuertoScreen(
                                    viewModel = huertoViewModel,
                                    onBack = { volverPantalla() }
                                )
                                "reportes" -> ReportesScreen(
                                    viewModel = huertoViewModel,
                                    onBack = { volverPantalla() }
                                )
                            }
                        }
                    }
                    }
                }
            }
        }
    }
}
