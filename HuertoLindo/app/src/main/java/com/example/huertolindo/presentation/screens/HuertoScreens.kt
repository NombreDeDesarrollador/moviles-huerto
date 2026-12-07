package com.example.huertolindo.presentation.screens

import android.net.Uri
import android.content.ActivityNotFoundException
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.huertolindo.domain.security.ReglasHuerto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.huertolindo.presentation.components.HuertoImagen
import com.example.huertolindo.presentation.media.crearUriFotografia
import com.example.huertolindo.presentation.media.eliminarFotografiaTemporal
import com.example.huertolindo.domain.model.SensorSimulado
import com.example.huertolindo.domain.model.Cultivo
import com.example.huertolindo.domain.model.EstadoCultivo
import com.example.huertolindo.domain.model.Sector
import com.example.huertolindo.domain.model.Tarea
import com.example.huertolindo.domain.model.TipoAsociacionEvidencia
import com.example.huertolindo.domain.model.TipoTarea
import com.example.huertolindo.domain.model.Usuario
import com.example.huertolindo.domain.security.PermisosHuerto
import com.example.huertolindo.presentation.components.HuertoStatusChip
import com.example.huertolindo.presentation.viewmodel.HuertoViewModel
import java.io.File

@Composable
fun SectoresScreen(
    viewModel: HuertoViewModel,
    onBack: () -> Unit,
    onSectorClick: (String) -> Unit
) {
    val uiState = collectHuertoUiState(viewModel)
    val esAdministrador = viewModel.esAdministrador
    var mostrarFormulario by rememberSaveable { mutableStateOf(false) }
    var sectorEnEdicionId by rememberSaveable { mutableStateOf<String?>(null) }
    val sectorEnEdicion = uiState.sectores.firstOrNull { it.id == sectorEnEdicionId }
    var sectorAEliminar by remember { mutableStateOf<Sector?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val estadoLista = when {
        uiState.cargandoDatos && uiState.sectores.isEmpty() -> "cargando"
        uiState.sectores.isEmpty() && uiState.errorPersistencia != null -> "error"
        uiState.sectores.isEmpty() -> "vacio"
        else -> "contenido"
    }
    ScreenLayout("Sectores del huerto", onBack, scrollContent = false) {
        if (esAdministrador) {
            Button(onClick = {
                sectorEnEdicionId = null
                mostrarFormulario = true
            }) { Text("➕ Agregar sector") }
            AnimatedVisibility(visible = error != null) {
                Text(error ?: "", color = MaterialTheme.colorScheme.error)
            }
        }
        if (uiState.sectores.isNotEmpty()) {
            uiState.errorPersistencia?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }
        Crossfade(
            targetState = estadoLista,
            modifier = Modifier.weight(1f),
            label = "sectores-content"
        ) { estado ->
            when (estado) {
                "cargando" -> CircularProgressIndicator()
                "error" -> Text(
                    uiState.errorPersistencia.orEmpty(),
                    color = MaterialTheme.colorScheme.error
                )
                "vacio" -> Text("🌱 Todavía no hay sectores registrados.")
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = uiState.sectores, key = { it.id }) { sector ->
                        ElevatedCard(
                            onClick = { onSectorClick(sector.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .animateContentSize(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                        ) {
                            Column(
                                Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    HuertoEmojiBadge("🌱")
                                    Text(
                                        sector.nombre,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Text(
                                    "📍 Ubicación: ${sector.ubicacion.ifBlank { "Sin ubicación registrada" }}",
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                if (sector.descripcion.isNotBlank()) {
                                    Text(
                                        "📝 ${sector.descripcion}",
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Row(
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HuertoStatusChip(sector.estado)
                                    HuertoStatusChip(
                                        "🪴 ${uiState.cultivos.count { it.sectorId == sector.id }} cultivos"
                                    )
                                }
                                AnimatedVisibility(
                                    visible = sector.estado == "En mantenimiento",
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Text("Mantenimiento: ${sector.fechaInicioMantenimiento} al ${sector.fechaTerminoMantenimiento}")
                                }
                                if (esAdministrador) {
                                    OutlinedButton(onClick = {
                                        sectorEnEdicionId = sector.id
                                        mostrarFormulario = true
                                    }) { Text("✏️ Editar sector") }
                                    OutlinedButton(onClick = {
                                        sectorAEliminar = sector
                                    }) { Text("🗑️ Eliminar sector") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    sectorAEliminar?.let { sector ->
        DialogoConfirmacion(
            titulo = "Confirmar eliminación",
            mensaje = "¿Estás seguro de que quieres eliminar el sector \"${sector.nombre}\"?",
            onConfirmar = {
                val idAEliminar = sector.id
                sectorAEliminar = null
                error = if (viewModel.eliminarSector(idAEliminar)) null
                    else "No se puede eliminar un sector asociado a cultivos, tareas o reportes."
            },
            onDismiss = { sectorAEliminar = null }
        )
    }
    if (mostrarFormulario) {
        FormularioSector(
            sector = sectorEnEdicion,
            onDismiss = {
                mostrarFormulario = false
                sectorEnEdicionId = null
            },
            onSave = { nombre, ubicacion, descripcion, estado, inicio, termino ->
                val guardado = sectorEnEdicion?.let {
                    viewModel.editarSector(it.id, nombre, ubicacion, descripcion, estado, inicio, termino)
                } ?: viewModel.agregarSector(nombre, ubicacion, descripcion, estado, inicio, termino)
                if (guardado) {
                    error = null
                    mostrarFormulario = false
                    sectorEnEdicionId = null
                } else {
                    error = "Completa el nombre, la ubicación y la descripción del sector."
                }
                guardado
            }
        )
    }
}

@Composable
fun DetalleSectorScreen(
    viewModel: HuertoViewModel,
    sectorId: String,
    onBack: () -> Unit,
    onCultivoClick: (String) -> Unit
) {
    val uiState = collectHuertoUiState(viewModel)
    val esAdministrador = viewModel.esAdministrador
    var mostrarFormulario by rememberSaveable { mutableStateOf(false) }
    var cultivoEnEdicionId by rememberSaveable { mutableStateOf<String?>(null) }
    val cultivoEnEdicion = uiState.cultivos.firstOrNull { it.id == cultivoEnEdicionId }
    var cultivoAEliminar by remember { mutableStateOf<Cultivo?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val sector = uiState.sectores.firstOrNull { it.id == sectorId }
    val cultivos = uiState.cultivos.filter { it.sectorId == sectorId }
    val estadoCultivos = when {
        uiState.cargandoDatos && cultivos.isEmpty() -> "cargando"
        cultivos.isEmpty() && uiState.errorPersistencia != null -> "error"
        cultivos.isEmpty() -> "vacio"
        else -> "contenido"
    }
    ScreenLayout(sector?.nombre ?: "Sector no encontrado", onBack, scrollContent = false) {
        if (cultivos.isNotEmpty()) {
            uiState.errorPersistencia?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
        if (sector == null) {
            Text("El sector seleccionado ya no está disponible.")
            return@ScreenLayout
        }
        Text("Ubicación: ${sector.ubicacion.ifBlank { "Sin ubicación registrada" }}")
        Text(sector.descripcion, style = MaterialTheme.typography.bodyLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Estado:", style = MaterialTheme.typography.bodyLarge)
            HuertoStatusChip(sector.estado)
        }
        Text("Cultivos", style = MaterialTheme.typography.titleLarge)
        if (esAdministrador) {
            Button(onClick = {
                cultivoEnEdicionId = null
                mostrarFormulario = true
            }) { Text("Agregar cultivo") }
            AnimatedVisibility(visible = error != null) {
                Text(error ?: "", color = MaterialTheme.colorScheme.error)
            }
        }
        Crossfade(
            targetState = estadoCultivos,
            modifier = Modifier.weight(1f),
            label = "sector-cultivos-content"
        ) { estado ->
            when (estado) {
                "cargando" -> CircularProgressIndicator()
                "error" -> Text(
                    uiState.errorPersistencia.orEmpty(),
                    color = MaterialTheme.colorScheme.error
                )
                "vacio" -> Text("Este sector todavía no tiene cultivos.")
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = cultivos, key = { it.id }) { cultivo ->
                        ElevatedCard(
                            onClick = { onCultivoClick(cultivo.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .animateContentSize()
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(cultivo.nombreComun, style = MaterialTheme.typography.titleMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Desarrollo:")
                                    HuertoStatusChip(cultivo.estadoDesarrollo)
                                }
                                Text("Siembra: ${cultivo.fechaSiembra}")
                                Text(
                                    "Cosecha estimada: ${
                                        cultivo.fechaCosechaEstimada.ifBlank { "Sin fecha registrada" }
                                    }"
                                )
                                if (esAdministrador) {
                                    OutlinedButton(onClick = {
                                        cultivoEnEdicionId = cultivo.id
                                        mostrarFormulario = true
                                    }) { Text("Editar cultivo") }
                                    OutlinedButton(onClick = {
                                        cultivoAEliminar = cultivo
                                    }) { Text("Eliminar cultivo") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    cultivoAEliminar?.let { cultivo ->
        DialogoConfirmacion(
            titulo = "Confirmar eliminación",
            mensaje = "¿Estás seguro de que quieres eliminar el cultivo \"${cultivo.nombreComun}\"?",
            onConfirmar = {
                val idAEliminar = cultivo.id
                cultivoAEliminar = null
                viewModel.eliminarCultivo(idAEliminar)
            },
            onDismiss = { cultivoAEliminar = null }
        )
    }
    if (mostrarFormulario) {
        FormularioCultivo(
            cultivo = cultivoEnEdicion,
            sectores = uiState.sectores.filter { it.id == sectorId },
            todosLosSectores = uiState.sectores,
            cultivosExistentes = uiState.cultivos,
            sectorIdInicial = sectorId,
            onDismiss = {
                mostrarFormulario = false
                cultivoEnEdicionId = null
            },
            onSave = { nombre, _, fechaSiembra, fechaCosecha, estado, frecuencia ->
                val guardado = cultivoEnEdicion?.let {
                    viewModel.editarCultivo(
                        it.id,
                        nombre,
                        fechaSiembra,
                        fechaCosecha,
                        estado,
                        frecuencia
                    )
                } ?: viewModel.agregarCultivo(
                    nombre,
                    sectorId,
                    fechaSiembra,
                    fechaCosecha,
                    estado,
                    frecuencia
                )
                if (guardado) {
                    error = null
                    mostrarFormulario = false
                    cultivoEnEdicionId = null
                } else {
                    error = "Completa los datos e ingresa fechas válidas; la cosecha estimada debe ser igual o posterior a la siembra."
                }
                guardado
            },
            onAsignarExistente = { cultivoId ->
                val guardado = viewModel.asignarCultivoASector(cultivoId, sectorId)
                if (guardado) {
                    error = null
                    mostrarFormulario = false
                    cultivoEnEdicionId = null
                } else {
                    error = "No se pudo asignar el cultivo al sector."
                }
                guardado
            }
        )
    }
}

@Composable
fun CultivosScreen(viewModel: HuertoViewModel, onBack: () -> Unit) {
    val uiState = collectHuertoUiState(viewModel)
    var mostrarFormulario by rememberSaveable { mutableStateOf(false) }
    var cultivoAEliminar by remember { mutableStateOf<Cultivo?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val estadoLista = when {
        uiState.cargandoDatos && uiState.cultivos.isEmpty() -> "cargando"
        uiState.cultivos.isEmpty() && uiState.errorPersistencia != null -> "error"
        uiState.cultivos.isEmpty() -> "vacio"
        else -> "contenido"
    }
    ScreenLayout("Cultivos del huerto", onBack, scrollContent = false) {
        if (uiState.cultivos.isNotEmpty()) {
            uiState.errorPersistencia?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
        if (uiState.sectores.isEmpty()) {
            Text("Primero debes crear un sector para poder asociar cultivos.")
        }
        Button(
            onClick = { mostrarFormulario = true },
            enabled = uiState.sectores.isNotEmpty() && viewModel.esAdministrador
        ) {
            Text("➕ Crear cultivo")
        }
        AnimatedVisibility(visible = error != null) {
            Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
        }
        Crossfade(
            targetState = estadoLista,
            modifier = Modifier.weight(1f),
            label = "cultivos-content"
        ) { estado ->
            when (estado) {
                "cargando" -> CircularProgressIndicator()
                "error" -> Text(
                    uiState.errorPersistencia.orEmpty(),
                    color = MaterialTheme.colorScheme.error
                )
                "vacio" -> Text("🪴 Todavía no hay cultivos registrados.")
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = uiState.cultivos, key = { it.id }) { cultivo ->
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                        ) {
                            Column(
                                Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    HuertoEmojiBadge("🪴")
                                    Text(
                                        cultivo.nombreComun,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Text(
                                    "📍 Sector: ${
                                        uiState.sectores.firstOrNull { it.id == cultivo.sectorId }?.nombre
                                            ?: "No disponible"
                                    }",
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Row(
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        "🌿 Estado:",
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    HuertoStatusChip(cultivo.estadoDesarrollo)
                                }
                                Text(
                                    "🗓️ Fecha de siembra: ${cultivo.fechaSiembra}",
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                if (viewModel.esAdministrador) {
                                    OutlinedButton(
                                        onClick = {
                                            error = null
                                            cultivoAEliminar = cultivo
                                        }
                                    ) {
                                        Text("🗑️ Eliminar cultivo")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (mostrarFormulario) {
        FormularioCultivo(
            cultivo = null,
            sectores = uiState.sectores,
            todosLosSectores = uiState.sectores,
            cultivosExistentes = uiState.cultivos,
            sectorIdInicial = uiState.sectores.firstOrNull()?.id,
            onDismiss = { mostrarFormulario = false },
            onSave = { nombre, sectorId, fechaSiembra, fechaCosecha, estado, frecuencia ->
                val guardado = viewModel.agregarCultivo(
                    nombre,
                    sectorId,
                    fechaSiembra,
                    fechaCosecha,
                    estado,
                    frecuencia
                )
                if (guardado) mostrarFormulario = false
                guardado
            },
            onAsignarExistente = { cultivoId ->
                val primerSector = uiState.sectores.firstOrNull()?.id
                if (primerSector != null) {
                    val guardado = viewModel.asignarCultivoASector(cultivoId, primerSector)
                    if (guardado) mostrarFormulario = false
                    guardado
                } else false
            }
        )
    }
    cultivoAEliminar?.let { cultivo ->
        DialogoConfirmacion(
            titulo = "Eliminar cultivo",
            mensaje = "¿Estás seguro de que quieres eliminar el cultivo \"${cultivo.nombreComun}\"?",
            textoConfirmar = "Eliminar cultivo",
            onConfirmar = {
                cultivoAEliminar = null
                error = if (viewModel.eliminarCultivo(cultivo.id)) {
                    null
                } else {
                    "No se puede eliminar un cultivo asociado a tareas o reportes de problemas."
                }
            },
            onDismiss = { cultivoAEliminar = null }
        )
    }
}

@Composable
fun DetalleCultivoScreen(viewModel: HuertoViewModel, cultivoId: String, onBack: () -> Unit) {
    val uiState = collectHuertoUiState(viewModel)
    val cultivo = uiState.cultivos.firstOrNull { it.id == cultivoId }
    ScreenLayout(cultivo?.nombreComun ?: "Cultivo no encontrado", onBack) {
        if (cultivo == null) {
            Text("El cultivo seleccionado ya no está disponible.")
            return@ScreenLayout
        }
        val sector = uiState.sectores.firstOrNull { it.id == cultivo.sectorId }
        Text("Sector: ${sector?.nombre ?: "Sin sector"}")
        Text("Fecha de siembra: ${cultivo.fechaSiembra}")
        Text(
            "Cosecha estimada: ${
                cultivo.fechaCosechaEstimada.ifBlank { "Sin fecha registrada" }
            }"
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Estado de desarrollo:")
            HuertoStatusChip(cultivo.estadoDesarrollo)
        }
        Text("Frecuencia de riego: cada ${cultivo.frecuenciaRiego} días")
        viewModel.fechaProximoRiego(cultivo)?.let { fecha ->
            Text("Próximo riego programado: $fecha")
        }
        if (cultivo.fechaCambioEstado.isNotBlank()) {
            Text("Estado actualizado: ${cultivo.fechaCambioEstado}")
        }
        EvidenciaFotograficaSection(
            titulo = "Registro fotográfico del cultivo",
            evidencias = viewModel.evidenciasDeCultivo(cultivo.id),
            onAgregarFoto = { uri, onResult ->
                viewModel.agregarEvidencia(
                    TipoAsociacionEvidencia.CULTIVO,
                    cultivo.id,
                    uri,
                    onResult
                )
            },
            onEliminarFoto = { evidencia, onResult ->
                viewModel.eliminarEvidencia(evidencia.id, onResult)
            }
        )
    }
}

@Composable
fun TareasScreen(
    viewModel: HuertoViewModel,
    onBack: () -> Unit,
    onCreateCultivo: (String?) -> Unit,
    onTaskClick: (String) -> Unit
) {
    val uiState = collectHuertoUiState(viewModel)
    val esAdministrador = viewModel.esAdministrador
    var mostrarFormulario by rememberSaveable { mutableStateOf(false) }
    var tareaEnEdicionId by rememberSaveable { mutableStateOf<String?>(null) }
    val tareaEnEdicion = uiState.tareas.firstOrNull { it.id == tareaEnEdicionId }
    var estadoFiltro by rememberSaveable { mutableStateOf("") }
    var fechaFiltro by rememberSaveable { mutableStateOf("") }
    var responsableFiltro by rememberSaveable { mutableStateOf("") }
    var tareaParaRechazarId by rememberSaveable { mutableStateOf<String?>(null) }
    val tareaParaRechazar = uiState.tareas.firstOrNull { it.id == tareaParaRechazarId }
    var motivoRechazo by rememberSaveable { mutableStateOf("") }
    var errorMotivoRechazo by rememberSaveable { mutableStateOf(false) }
    var enviandoRechazo by remember { mutableStateOf(false) }
    var errorOperacionRechazo by rememberSaveable { mutableStateOf<String?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val tareas = viewModel.tareasVisibles
    val tareasFiltradas = tareas.filter { tarea ->
        (estadoFiltro.isBlank() ||
            when (estadoFiltro) {
                "Atrasadas" -> viewModel.tareasAtrasadas.any { it.id == tarea.id }
                "Realizadas" -> PermisosHuerto.esTareaCompletada(tarea.estado)
                "Pendientes" -> !PermisosHuerto.esTareaCompletada(tarea.estado)
                else -> tarea.estado == estadoFiltro
            }) &&
            (fechaFiltro.isBlank() || tarea.fechaProgramada == fechaFiltro.trim()) &&
            (responsableFiltro.isBlank() || tarea.asignadoA == responsableFiltro)
    }
    ScreenLayout("Tareas del huerto", onBack) {
        uiState.errorPersistencia?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (esAdministrador) {
            Button(onClick = {
                tareaEnEdicionId = null
                mostrarFormulario = true
            }) { Text("➕ Crear y asignar tarea") }
            uiState.errorCargaUsuarios?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            AnimatedVisibility(visible = error != null) {
                Text(error ?: "", color = MaterialTheme.colorScheme.error)
            }
        }
        AnimatedVisibility(visible = viewModel.tareasAtrasadas.isNotEmpty()) {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth().animateContentSize(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "⚠️ ${viewModel.tareasAtrasadas.size} tareas atrasadas",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.titleMedium
                    )
                    viewModel.tareasAtrasadas.forEach { tarea ->
                        Text(
                            "${tarea.titulo} · fecha límite ${tarea.fechaProgramada}",
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(
                Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "🔎 Filtrar tareas",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                CampoSeleccion(
                    etiqueta = "Estado",
                    opciones = listOf("" to "Todos los estados") +
                        listOf("Pendientes", "Realizadas", "Atrasadas", "Pendiente", "En desarrollo", "Por validar", "Rechazada", "Validada", "Completada")
                            .map { it to it },
                    seleccionado = estadoFiltro,
                    onSeleccionar = { estadoFiltro = it }
                )
                OutlinedTextField(
                    value = fechaFiltro,
                    onValueChange = { fechaFiltro = it },
                    label = { Text("📅 Fecha programada") },
                    placeholder = { Text("AAAA-MM-DD") },
                    supportingText = {
                        Text("Escribe una fecha exacta para filtrar.")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (esAdministrador) {
                    CampoSeleccion(
                        etiqueta = "👤 Responsable",
                        opciones = listOf("" to "Todos los responsables") +
                            uiState.usuariosDisponibles
                                .filter { it.perfil == "estudiante" }
                                .map { it.id to it.nombreCompleto },
                        seleccionado = responsableFiltro,
                        onSeleccionar = { responsableFiltro = it }
                    )
                }
                TextButton(onClick = {
                    estadoFiltro = ""
                    fechaFiltro = ""
                    responsableFiltro = ""
                }) { Text("🧹 Limpiar filtros") }
            }
        }
        if (tareasFiltradas.isEmpty()) {
            Text(
                if (tareas.isEmpty()) "📭 No tienes tareas asignadas."
                else "🔎 No hay tareas que coincidan con los filtros."
            )
        }
        tareasFiltradas.forEach { tarea ->
            ElevatedCard(
                onClick = { onTaskClick(tarea.id) },
                modifier = Modifier.fillMaxWidth().animateContentSize(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "🧤 ${tarea.titulo}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    HuertoStatusChip(tarea.estado)
                    Text("🧩 Tipo: ${tarea.tipo}")
                    Text("📅 Fecha programada: ${tarea.fechaProgramada.ifBlank { "Sin fecha programada" }}")
                    if (viewModel.tareasAtrasadas.any { it.id == tarea.id }) {
                        HuertoStatusChip("Atrasada")
                    }
                    if (tarea.cultivoId != null) {
                        Text("🌱 Cultivo: ${uiState.cultivos.firstOrNull { it.id == tarea.cultivoId }?.nombreComun ?: "No disponible"}")
                    }
                    if (esAdministrador && !PermisosHuerto.esTareaCompletada(tarea.estado)) {
                        OutlinedButton(onClick = {
                            tareaEnEdicionId = tarea.id
                            mostrarFormulario = true
                        }) { Text("✏️ Editar tarea") }
                    }
                    if (esAdministrador && tarea.estado == "Por validar") {
                        OutlinedButton(onClick = {
                            tareaParaRechazarId = tarea.id
                            motivoRechazo = ""
                            errorMotivoRechazo = false
                            errorOperacionRechazo = null
                        }) { Text("⛔ Rechazar tarea") }
                    }
                }
            }
        }
    }
    if (mostrarFormulario) {
        FormularioTarea(
            sectores = uiState.sectores,
            cultivos = uiState.cultivos,
            estudiantes = uiState.usuariosDisponibles.filter { it.perfil == "estudiante" },
            tarea = tareaEnEdicion,
            onCreateCultivo = { sectorId ->
                mostrarFormulario = false
                tareaEnEdicionId = null
                onCreateCultivo(sectorId)
            },
            onDismiss = {
                mostrarFormulario = false
                tareaEnEdicionId = null
            },
            onSave = { titulo, instrucciones, sectorId, cultivoId, usuarioId, fechaProgramada, tipo ->
                val guardada = tareaEnEdicion?.let { tarea ->
                    viewModel.editarTarea(
                        tarea.id, titulo, instrucciones, sectorId, usuarioId, fechaProgramada, tipo, cultivoId
                    )
                } ?: viewModel.crearTarea(
                    titulo, instrucciones, sectorId, usuarioId, fechaProgramada, tipo, cultivoId
                )
                if (guardada) {
                    error = null
                    mostrarFormulario = false
                    tareaEnEdicionId = null
                } else {
                    error = "Completa los datos, ingresa una fecha válida (AAAA-MM-DD) y selecciona un sector y estudiante."
                }
                guardada
            }
        )
    }
    tareaParaRechazar?.let { tarea ->
        AlertDialog(
            onDismissRequest = {
                if (!enviandoRechazo) tareaParaRechazarId = null
            },
            title = { Text("Rechazar tarea") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Indica al estudiante qué debe corregir.")
                    errorOperacionRechazo?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                    OutlinedTextField(
                        value = motivoRechazo,
                        onValueChange = {
                            motivoRechazo = it
                            errorMotivoRechazo = false
                        },
                        label = { Text("Motivo del rechazo") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        isError = errorMotivoRechazo || (errorOperacionRechazo != null && motivoRechazo.isBlank()),
                        supportingText = {
                            if (errorMotivoRechazo) {
                                Text("El motivo es obligatorio.")
                            }
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (motivoRechazo.isBlank()) {
                        errorMotivoRechazo = true
                    } else {
                        enviandoRechazo = true
                        errorOperacionRechazo = null
                        viewModel.rechazarTarea(tarea.id, motivoRechazo) { resultado ->
                            enviandoRechazo = false
                            if (resultado == null) {
                                tareaParaRechazarId = null
                                motivoRechazo = ""
                                error = null
                            } else {
                                errorOperacionRechazo = resultado
                            }
                        }
                    }
                }, enabled = !enviandoRechazo) {
                    Text(if (enviandoRechazo) "Guardando..." else "Confirmar rechazo")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { tareaParaRechazarId = null },
                    enabled = !enviandoRechazo
                ) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun DetalleTareaScreen(
    viewModel: HuertoViewModel,
    tareaId: String,
    onBack: () -> Unit
) {
    val uiState = collectHuertoUiState(viewModel)
    val tarea = viewModel.tareasVisibles.firstOrNull { it.id == tareaId }
    var mostrarDialogoRechazo by rememberSaveable { mutableStateOf(false) }
    var motivoRechazo by rememberSaveable { mutableStateOf("") }
    var errorRechazo by rememberSaveable { mutableStateOf<String?>(null) }
    var enviandoRechazo by remember { mutableStateOf(false) }
    var comentarioEntrega by rememberSaveable(tareaId) { mutableStateOf("") }
    var imagenEntrega by rememberSaveable(tareaId) { mutableStateOf<Uri?>(null) }
    var uriCamaraPendiente by rememberSaveable(tareaId) { mutableStateOf<Uri?>(null) }
    var errorEntrega by rememberSaveable { mutableStateOf<String?>(null) }
    var enviandoEntrega by remember { mutableStateOf(false) }
    var mostrarDialogoQuitarBorrador by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val selectorEvidencia = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            imagenEntrega?.let { eliminarFotografiaTemporal(context, it) }
            imagenEntrega = uri
            errorEntrega = null
        }
    }
    val camaraEvidencia = rememberLauncherForActivityResult(TakePicture()) { capturada ->
        val uri = uriCamaraPendiente
        if (capturada && uri != null) {
            imagenEntrega?.let { eliminarFotografiaTemporal(context, it) }
            imagenEntrega = uri
            errorEntrega = null
        } else if (uri != null) {
            eliminarFotografiaTemporal(context, uri)
        }
        uriCamaraPendiente = null
    }
    val evidencias = viewModel.evidenciasDeTarea(tareaId)
    ScreenLayout(tarea?.titulo ?: "Tarea no encontrada", onBack) {
        uiState.errorPersistencia?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (tarea == null) {
            Text("La tarea seleccionada ya no está disponible.")
            return@ScreenLayout
        }
        val sector = uiState.sectores.firstOrNull { it.id == tarea.sectorId }
        val estudiante = uiState.usuariosDisponibles.firstOrNull { it.id == tarea.asignadoA }
        Text("Instrucciones", style = MaterialTheme.typography.titleMedium)
        Text(tarea.descripcion, style = MaterialTheme.typography.bodyLarge)
        Text("Tipo de tarea: ${tarea.tipo}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Estado:", style = MaterialTheme.typography.bodyLarge)
            HuertoStatusChip(tarea.estado)
        }
        if (tarea.estado == "Rechazada") {
            Text(
                "Motivo del rechazo: ${tarea.motivoRechazo}",
                color = MaterialTheme.colorScheme.error
            )
        }
        Text(
            "Fecha programada: ${tarea.fechaProgramada.ifBlank { "Sin fecha programada" }}",
            style = MaterialTheme.typography.bodyLarge
        )
        Text("Sector: ${sector?.nombre ?: "No asignado"}")
        tarea.cultivoId?.let { cultivoId ->
            Text("Cultivo: ${uiState.cultivos.firstOrNull { it.id == cultivoId }?.nombreComun ?: "No disponible"}")
        }
        Text("Asignada a: ${estudiante?.nombreCompleto ?: tarea.asignadoA}")
        if (evidencias.any { it.descripcion.isNotBlank() }) {
            Text("Comentario de entrega", style = MaterialTheme.typography.titleMedium)
            Text(uiState.comentariosEntrega[tarea.id].orEmpty())
        }
        EvidenciaFotograficaSection(
            titulo = "Registro fotográfico de la tarea",
            evidencias = evidencias,
            editable = viewModel.esAdministrador ||
                viewModel.puedeAdjuntarEvidenciaTarea(tarea),
            puedeAgregar = viewModel.puedeAdjuntarEvidenciaTarea(tarea) &&
                tarea.estado != "En desarrollo",
            puedeEliminar = viewModel.puedeEliminarEvidenciaTarea(tarea),
            onAgregarFoto = { uri, onResult ->
                viewModel.agregarEvidencia(
                    TipoAsociacionEvidencia.TAREA,
                    tarea.id,
                    uri,
                    onResult
                )
            },
            onEliminarFoto = { evidencia, onResult ->
                viewModel.eliminarEvidencia(evidencia.id, onResult)
            }
        )
        val validaciones = uiState.validaciones.filter { it.tareaId == tarea.id }
        if (validaciones.isNotEmpty()) {
            Text("Historial de validación", style = MaterialTheme.typography.titleMedium)
            validaciones.forEach { validacion ->
                val administrador = uiState.usuariosDisponibles
                    .firstOrNull { it.id == validacion.administradorId }
                Text("${validacion.resultado} · ${validacion.fechaValidacion}")
                Text("Revisó: ${administrador?.nombreCompleto ?: validacion.administradorId}")
                if (validacion.observaciones.isNotBlank()) {
                    Text("Observaciones: ${validacion.observaciones}")
                }
            }
        }
        if (viewModel.esAdministrador && tarea.estado == "Por validar") {
            Button(onClick = { viewModel.validarTarea(tarea.id) }) {
                Text("Validar actividad")
            }
            OutlinedButton(onClick = {
                motivoRechazo = ""
                errorRechazo = null
                mostrarDialogoRechazo = true
            }) { Text("Rechazar actividad") }
        } else if (!viewModel.esAdministrador && tarea.estado in setOf("Pendiente", "Rechazada")) {
            Button(onClick = { viewModel.iniciarTarea(tarea.id) }) {
                Text(if (tarea.estado == "Rechazada") "Corregir y volver a iniciar" else "Iniciar tarea")
            }
        } else if (!viewModel.esAdministrador && tarea.estado == "En desarrollo") {
            Text("Entrega de actividad", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = comentarioEntrega,
                onValueChange = {
                    comentarioEntrega = it
                    errorEntrega = null
                },
                label = { Text("Comentario del trabajo realizado") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                isError = errorEntrega != null && comentarioEntrega.isBlank()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    selectorEvidencia.launch(
                        PickVisualMediaRequest(PickVisualMedia.ImageOnly)
                    )
                }) { Text("Elegir fotografía") }
                OutlinedButton(onClick = {
                    var uri: Uri? = null
                    try {
                        uri = crearUriFotografia(context)
                        uriCamaraPendiente = uri
                        camaraEvidencia.launch(uri)
                    } catch (exception: java.io.IOException) {
                        uri?.let { eliminarFotografiaTemporal(context, it) }
                        uriCamaraPendiente = null
                        errorEntrega = "No se pudo preparar la cámara."
                    } catch (exception: SecurityException) {
                        uri?.let { eliminarFotografiaTemporal(context, it) }
                        uriCamaraPendiente = null
                        errorEntrega = "No se pudo acceder a la cámara."
                    } catch (exception: ActivityNotFoundException) {
                        uri?.let { eliminarFotografiaTemporal(context, it) }
                        uriCamaraPendiente = null
                        errorEntrega = "No hay una aplicación de cámara disponible."
                    } catch (exception: IllegalArgumentException) {
                        uri?.let { eliminarFotografiaTemporal(context, it) }
                        uriCamaraPendiente = null
                        errorEntrega = "No se pudo preparar el archivo para la cámara."
                    }
                }) { Text("Tomar foto") }
            }
            imagenEntrega?.let { uri ->
                HuertoImagen(
                    modelo = uri,
                    contentDescription = "Vista previa de la evidencia",
                    modifier = Modifier.fillMaxWidth(),
                    altura = 220.dp
                )
                TextButton(onClick = {
                    mostrarDialogoQuitarBorrador = true
                }) { Text("Quitar fotografía") }
            }
            errorEntrega?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = {
                    enviandoEntrega = true
                    errorEntrega = null
                    viewModel.entregarTarea(
                        tareaId = tarea.id,
                        comentario = comentarioEntrega,
                        imagenUri = imagenEntrega
                    ) { resultado ->
                        enviandoEntrega = false
                        errorEntrega = resultado
                        if (resultado == null) {
                            imagenEntrega?.let { eliminarFotografiaTemporal(context, it) }
                            comentarioEntrega = ""
                            imagenEntrega = null
                        }
                    }
                },
                enabled = !enviandoEntrega
            ) {
                Text(if (enviandoEntrega) "Enviando..." else "Entregar para revisión")
            }
        }
    }
    if (mostrarDialogoQuitarBorrador) {
        DialogoConfirmacion(
            titulo = "Confirmar eliminación",
            mensaje = "¿Estás seguro de que quieres quitar esta fotografía seleccionada?",
            onConfirmar = {
                mostrarDialogoQuitarBorrador = false
                imagenEntrega?.let { eliminarFotografiaTemporal(context, it) }
                imagenEntrega = null
                errorEntrega = null
            },
            onDismiss = { mostrarDialogoQuitarBorrador = false }
        )
    }
    if (mostrarDialogoRechazo && tarea != null) {
        AlertDialog(
            onDismissRequest = {
                if (!enviandoRechazo) mostrarDialogoRechazo = false
            },
            title = { Text("Rechazar actividad") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Indica qué debe corregir el estudiante.")
                    OutlinedTextField(
                        value = motivoRechazo,
                        onValueChange = {
                            motivoRechazo = it
                            errorRechazo = null
                        },
                        label = { Text("Motivo del rechazo") },
                        isError = errorRechazo != null,
                        supportingText = {
                            errorRechazo?.let { Text(it) }
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (motivoRechazo.isBlank()) {
                        errorRechazo = "El motivo del rechazo es obligatorio."
                    } else {
                        enviandoRechazo = true
                        errorRechazo = null
                        viewModel.rechazarTarea(tarea.id, motivoRechazo) { resultado ->
                            enviandoRechazo = false
                            if (resultado == null) {
                                mostrarDialogoRechazo = false
                            } else {
                                errorRechazo = resultado
                            }
                        }
                    }
                }, enabled = !enviandoRechazo) {
                    Text(if (enviandoRechazo) "Guardando..." else "Rechazar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { mostrarDialogoRechazo = false },
                    enabled = !enviandoRechazo
                ) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun SensoresScreen(viewModel: HuertoViewModel, onBack: () -> Unit) {
    val uiState = collectHuertoUiState(viewModel)
    ScreenLayout("Sensores del huerto", onBack) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(
                    text = "💡 Aviso: Simulación académica / Dato de prueba",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "Lecturas de demostración; no corresponden a sensores físicos ni activan riego automático.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
        uiState.sectores.forEach { sector ->
            val lectura = if (sector.id == "1") {
                SensorSimulado(sector.id, 62.0, 21.5, 54.0, "Simulación académica / Dato de prueba")
            } else {
                SensorSimulado(sector.id, 48.0, 23.0, 49.0, "Simulación académica / Dato de prueba")
            }
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HuertoEmojiBadge("🌿")
                            Text(
                                sector.nombre,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "Simulación académica / Dato de prueba",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        "💧 Humedad del suelo: ${lectura.humedadSuelo}%",
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        "🌡️ Temperatura ambiental: ${lectura.temperaturaAmbiental} °C",
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        "☁️ Humedad ambiental: ${lectura.humedadAmbiental}%",
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        "ℹ️ Origen: ${lectura.origen}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (lectura.humedadSuelo < 50.0) {
                        HuertoStatusChip("Bajo · pendiente de revisión")
                    }
                }
            }
        }
    }
}

@Composable
fun ReportesScreen(viewModel: HuertoViewModel, onBack: () -> Unit) {
    val uiState = collectHuertoUiState(viewModel)
    val tareas = viewModel.tareasVisibles
    ScreenLayout("Resumen del huerto", onBack) {
        if (!viewModel.esAdministrador) {
            Text("No tienes permiso para consultar este resumen.")
        } else {
            ReporteDato("Sectores", uiState.sectores.size.toString())
            ReporteDato("Cultivos activos", uiState.cultivos.size.toString())
            ReporteDato(
                "Tareas completadas",
                tareas.count { PermisosHuerto.esTareaCompletada(it.estado) }.toString()
            )
            ReporteDato(
                "Tareas pendientes",
                tareas.count { !PermisosHuerto.esTareaCompletada(it.estado) }.toString()
            )
            Text(
                "Este resumen se actualiza al cambiar el estado de las tareas.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun HistorialActividadesScreen(viewModel: HuertoViewModel, onBack: () -> Unit) {
    val uiState = collectHuertoUiState(viewModel)
    var sectorFiltro by rememberSaveable { mutableStateOf("") }
    var cultivoFiltro by rememberSaveable { mutableStateOf("") }
    var desde by rememberSaveable { mutableStateOf("") }
    var hasta by rememberSaveable { mutableStateOf("") }
    ScreenLayout("Historial de actividades", onBack) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(
                Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CampoSeleccion(
                    etiqueta = "🌱 Sector",
                    opciones = listOf("" to "Todos los sectores") + uiState.sectores.map { it.id to it.nombre },
                    seleccionado = sectorFiltro,
                    onSeleccionar = {
                        sectorFiltro = it
                        cultivoFiltro = ""
                    }
                )
                CampoSeleccion(
                    etiqueta = "🪴 Cultivo",
                    opciones = listOf("" to "Todos los cultivos") +
                        uiState.cultivos.filter { sectorFiltro.isBlank() || it.sectorId == sectorFiltro }
                            .map { it.id to it.nombreComun },
                    seleccionado = cultivoFiltro,
                    onSeleccionar = { cultivoFiltro = it }
                )
                OutlinedTextField(
                    value = desde,
                    onValueChange = { desde = it },
                    label = { Text("📅 Desde (AAAA-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hasta,
                    onValueChange = { hasta = it },
                    label = { Text("📅 Hasta (AAAA-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        val tareas = viewModel.tareasVisibles.associateBy { it.id }
        val reportes = uiState.reportesProblemas.filter {
            viewModel.esAdministrador || it.usuarioId == uiState.usuarioActual?.id
        }
        val items = buildList {
            viewModel.historialVisible.forEach { actividad ->
                val tarea = tareas[actividad.tareaId]
                add(
                    HistorialItem(
                        actividad.tituloTarea,
                        actividad.accion,
                        actividad.estado,
                        actividad.fecha,
                        tarea?.sectorId.orEmpty(),
                        tarea?.cultivoId
                    )
                )
            }
            uiState.validaciones.forEach { validacion ->
                val tarea = tareas[validacion.tareaId] ?: return@forEach
                add(
                    HistorialItem(
                        tarea.titulo,
                        "${validacion.resultado}: ${validacion.observaciones}".trimEnd(),
                        validacion.resultado,
                        validacion.fechaValidacion,
                        tarea.sectorId,
                        tarea.cultivoId
                    )
                )
            }
            uiState.evidencias.forEach { evidencia ->
                val tarea = evidencia.tareaId?.let(tareas::get)
                val cultivo = uiState.cultivos.firstOrNull { it.id == evidencia.cultivoId }
                val reporte = reportes.firstOrNull { it.id == evidencia.reporteId }
                if (evidencia.tareaId != null && tarea == null) return@forEach
                if (evidencia.reporteId != null && reporte == null) return@forEach
                add(
                    HistorialItem(
                        "Fotografía adjunta",
                        evidencia.descripcion.ifBlank { "Evidencia fotográfica agregada" },
                        "Registrada",
                        evidencia.fechaRegistro,
                        tarea?.sectorId ?: cultivo?.sectorId ?: reporte?.sectorId.orEmpty(),
                        tarea?.cultivoId ?: cultivo?.id ?: reporte?.cultivoId,
                        evidencia.rutaArchivo
                    )
                )
            }
            reportes.forEach { reporte ->
                add(
                    HistorialItem(
                        "Problema: ${reporte.tipoProblema}",
                        "Reportado: ${reporte.descripcion}",
                        reporte.estado,
                        reporte.fechaReporte,
                        reporte.sectorId,
                        reporte.cultivoId
                    )
                )
                reporte.comentarioSeguimiento.lineSequence()
                    .filter(String::isNotBlank)
                    .forEach { nota ->
                        add(
                            HistorialItem(
                                "Seguimiento de problema",
                                nota,
                                reporte.estado,
                                nota.take(19),
                                reporte.sectorId,
                                reporte.cultivoId
                            )
                        )
                    }
                if (reporte.fechaResolucion.isNotBlank()) {
                    add(
                        HistorialItem(
                            "Resolución de problema",
                            reporte.comentarioSeguimiento,
                            reporte.estado,
                            reporte.fechaResolucion,
                            reporte.sectorId,
                            reporte.cultivoId
                        )
                    )
                }
            }
            uiState.cultivos.filter { it.fechaCambioEstado.isNotBlank() }.forEach { cultivo ->
                add(
                    HistorialItem(
                        "Cambio de estado: ${cultivo.nombreComun}",
                        "El cultivo cambió a ${cultivo.estadoDesarrollo}",
                        cultivo.estadoDesarrollo,
                        cultivo.fechaCambioEstado,
                        cultivo.sectorId,
                        cultivo.id
                    )
                )
            }
            uiState.sectores.filter { it.estado == "En mantenimiento" }.forEach { sector ->
                listOf(
                    "Inicio" to sector.fechaInicioMantenimiento,
                    "Término" to sector.fechaTerminoMantenimiento
                ).filter { it.second.isNotBlank() }.forEach { (evento, fecha) ->
                    add(
                        HistorialItem(
                            "$evento de mantenimiento: ${sector.nombre}",
                            "Sector en mantenimiento",
                            sector.estado,
                            fecha,
                            sector.id,
                            null
                        )
                    )
                }
            }
        }.filter { item ->
            (sectorFiltro.isBlank() || item.sectorId == sectorFiltro) &&
                (cultivoFiltro.isBlank() || item.cultivoId == cultivoFiltro) &&
                (desde.isBlank() || item.fecha.take(10) >= desde.trim()) &&
                (hasta.isBlank() || item.fecha.take(10) <= hasta.trim())
        }.sortedByDescending { it.fecha }

        if (items.isEmpty()) {
            Text("📭 Todavía no hay actividades registradas.")
        }
        items.forEach { item ->
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "📋 ${item.titulo}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text("📝 ${item.descripcion}", color = MaterialTheme.colorScheme.onPrimaryContainer)
                    HuertoStatusChip(item.estado)
                    Text("🕒 Fecha: ${item.fecha}", color = MaterialTheme.colorScheme.onPrimaryContainer)
                    item.foto?.let { ruta ->
                        HuertoImagen(
                            modelo = ruta,
                            contentDescription = "Fotografía del historial",
                            modifier = Modifier.fillMaxWidth(),
                            altura = 180.dp
                        )
                    }
                }
            }
        }
    }
}

private data class HistorialItem(
    val titulo: String,
    val descripcion: String,
    val estado: String,
    val fecha: String,
    val sectorId: String,
    val cultivoId: String?,
    val foto: String? = null
)

@Composable
fun CalendarioHuertoScreen(viewModel: HuertoViewModel, onBack: () -> Unit) {
    val uiState = collectHuertoUiState(viewModel)
    val hoy = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT)
        .format(java.util.Date())
    ScreenLayout("Próximos eventos del huerto", onBack) {
        Text("Cosechas estimadas", style = MaterialTheme.typography.titleLarge)
        val cosechas = uiState.cultivos.filter {
            it.estadoDesarrollo != "Cosechado" &&
                it.fechaCosechaEstimada.isNotBlank() &&
                it.fechaCosechaEstimada >= hoy
        }.sortedBy { it.fechaCosechaEstimada }
        cosechas.forEach { cultivo ->
            val sector = uiState.sectores.firstOrNull { it.id == cultivo.sectorId }
            Text("${cultivo.nombreComun} · ${cultivo.fechaCosechaEstimada} · ${sector?.nombre ?: "Sector"}")
        }
        if (cosechas.isEmpty()) Text("No hay cosechas próximas registradas.")
        Text("Mantenimientos programados", style = MaterialTheme.typography.titleLarge)
        val mantenimientos = uiState.sectores.filter {
            it.estado == "En mantenimiento" &&
                it.fechaTerminoMantenimiento >= hoy
        }.sortedBy { it.fechaInicioMantenimiento }
        mantenimientos.forEach { sector ->
            Text("${sector.nombre} · ${sector.fechaInicioMantenimiento} al ${sector.fechaTerminoMantenimiento}")
        }
        if (mantenimientos.isEmpty()) Text("No hay mantenimientos próximos registrados.")
    }
}

@Composable
fun GaleriaHuertoScreen(viewModel: HuertoViewModel, onBack: () -> Unit) {
    val uiState = collectHuertoUiState(viewModel)
    ScreenLayout("Galería del huerto", onBack) {
        Text("Puedes adjuntar fotografías de cualquier tipo.")
        val tareasVisibles = viewModel.tareasVisibles.map { it.id }.toSet()
        val evidencias = uiState.evidencias.filter { evidencia ->
            when {
                evidencia.tareaId != null -> evidencia.tareaId in tareasVisibles
                evidencia.reporteId != null -> viewModel.esAdministrador ||
                    uiState.reportesProblemas.any {
                        it.id == evidencia.reporteId && it.usuarioId == uiState.usuarioActual?.id
                    }
                else -> true
            }
        }.sortedByDescending { it.fechaRegistro }
        if (evidencias.isEmpty()) Text("Todavía no hay fotografías registradas.")
        evidencias.forEach { evidencia ->
            val titulo = when {
                evidencia.tareaId != null ->
                    uiState.tareas.firstOrNull { it.id == evidencia.tareaId }?.titulo ?: "Tarea"
                evidencia.cultivoId != null ->
                    uiState.cultivos.firstOrNull { it.id == evidencia.cultivoId }?.nombreComun ?: "Cultivo"
                evidencia.reporteId != null -> "Reporte de problema"
                else -> "Registro fotográfico"
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text("Fecha: ${evidencia.fechaRegistro}")
                HuertoImagen(
                    modelo = evidencia.rutaArchivo,
                    contentDescription = "Fotografía del huerto",
                    modifier = Modifier.fillMaxWidth(),
                    altura = 220.dp
                )
            }
        }
    }
}

@Composable
fun ReportesProblemasScreen(viewModel: HuertoViewModel, onBack: () -> Unit) {
    val uiState = collectHuertoUiState(viewModel)
    var mostrarFormulario by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var seguimiento by rememberSaveable { mutableStateOf<Map<String, String>>(emptyMap()) }
    var estadoFiltro by rememberSaveable { mutableStateOf("") }

    ScreenLayout(
        if (viewModel.esAdministrador) "Problemas del huerto" else "Mis reportes de problemas",
        onBack
    ) {
        Button(onClick = {
            error = null
            mostrarFormulario = true
        }) { Text("➕ Registrar problema") }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        uiState.errorReportesProblemas?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        if (viewModel.esAdministrador) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "🔎 Filtrar reportes",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    CampoSeleccion(
                        etiqueta = "Estado",
                        opciones = listOf("" to "Todos") +
                            listOf("Informado", "En revisión", "Atendido", "Cerrado").map { it to it },
                        seleccionado = estadoFiltro,
                        onSeleccionar = { estadoFiltro = it }
                    )
                }
            }
        }
        if (uiState.cargandoReportesProblemas) {
            androidx.compose.material3.CircularProgressIndicator()
        }

        val reportes = if (viewModel.esAdministrador) {
            uiState.reportesProblemas
        } else {
            val usuarioId = uiState.usuarioActual?.id
            uiState.reportesProblemas.filter { it.usuarioId == usuarioId }
        }
        if (reportes.isEmpty() && !uiState.cargandoReportesProblemas &&
            uiState.errorReportesProblemas == null
        ) {
            Text(
                if (viewModel.esAdministrador) "🌿 No hay problemas reportados."
                else "🌿 Todavía no has reportado problemas."
            )
        }
        reportes.filter { estadoFiltro.isBlank() || it.estado == estadoFiltro }.forEach { reporte ->
            val sector = uiState.sectores.firstOrNull { it.id == reporte.sectorId }
            val cultivo = uiState.cultivos.firstOrNull { it.id == reporte.cultivoId }
            val reportante = uiState.usuariosDisponibles
                .firstOrNull { it.id == reporte.usuarioId }
                ?: uiState.usuarioActual?.takeIf { it.id == reporte.usuarioId }
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "🐛 ${reporte.descripcion}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text("🧩 Tipo: ${reporte.tipoProblema}")
                    Text("🌱 Sector: ${sector?.nombre ?: "No disponible"}")
                    Text("🪴 Cultivo: ${cultivo?.nombreComun ?: "No especificado"}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("⚑ Prioridad:")
                        HuertoStatusChip(reporte.prioridad)
                    }
                    Text("👤 Reportado por: ${reportante?.nombreCompleto ?: "Usuario"}")
                    Text("📅 Fecha: ${reporte.fechaReporte}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("📌 Estado:")
                        HuertoStatusChip(reporte.estado)
                    }
                    EvidenciaFotograficaSection(
                        titulo = "Fotografías del reporte",
                        evidencias = viewModel.evidenciasDeReporte(reporte.id),
                        editable = viewModel.esAdministrador ||
                            reporte.usuarioId == uiState.usuarioActual?.id,
                        onAgregarFoto = { uri, onResult ->
                            viewModel.agregarEvidencia(
                                TipoAsociacionEvidencia.REPORTE,
                                reporte.id,
                                uri,
                                onResult
                            )
                        },
                        onEliminarFoto = { evidencia, onResult ->
                            viewModel.eliminarEvidencia(evidencia.id, onResult)
                        }
                    )
                    if (viewModel.esAdministrador) {
                        OutlinedTextField(
                            value = seguimiento[reporte.id].orEmpty(),
                            onValueChange = { seguimiento = seguimiento + (reporte.id to it) },
                            label = { Text("Comentario de seguimiento") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                        CampoSeleccion(
                            etiqueta = "Cambiar estado",
                            opciones = listOf(
                                "Informado" to "Informado",
                                "En revisión" to "En revisión",
                                "Atendido" to "Atendido",
                                "Cerrado" to "Cerrado"
                            ),
                            seleccionado = reporte.estado,
                            onSeleccionar = {
                                viewModel.actualizarEstadoReporte(
                                    reporte.id,
                                    it,
                                    seguimiento[reporte.id].orEmpty()
                                ) { errorEstado ->
                                    error = errorEstado
                                    if (errorEstado == null) {
                                        seguimiento = seguimiento - reporte.id
                                    }
                                }
                            }
                        )
                        if (reporte.fechaResolucion.isNotBlank()) {
                            Text("Resolución/cierre: ${reporte.fechaResolucion}")
                        }
                        if (reporte.comentarioSeguimiento.isNotBlank()) {
                            Text("Seguimiento: ${reporte.comentarioSeguimiento}")
                        }
                    }
                }
            }
        }
    }

    if (mostrarFormulario) {
        FormularioReporteProblema(
            sectores = uiState.sectores,
            cultivos = uiState.cultivos,
            onDismiss = { mostrarFormulario = false },
            onSave = { descripcion, sectorId, cultivoId, prioridad, tipoProblema, fotografia, onResult ->
                viewModel.crearReporteProblema(
                    descripcion,
                    sectorId,
                    cultivoId,
                    prioridad,
                    tipoProblema,
                    fotografia
                ) { resultado ->
                    error = resultado
                    if (resultado == null) mostrarFormulario = false
                    onResult(resultado)
                }
            }
        )
    }
}

@Composable
private fun FormularioReporteProblema(
    sectores: List<Sector>,
    cultivos: List<Cultivo>,
    onDismiss: () -> Unit,
    onSave: (String, String, String?, String, String, Uri?, (String?) -> Unit) -> Unit
) {
    var descripcion by rememberSaveable { mutableStateOf("") }
    var sectorId by rememberSaveable { mutableStateOf("") }
    var cultivoId by rememberSaveable { mutableStateOf("") }
    var prioridad by rememberSaveable { mutableStateOf("Media") }
    var tipoProblema by rememberSaveable { mutableStateOf("Otro") }
    var fotografia by rememberSaveable { mutableStateOf<Uri?>(null) }
    var mostrarError by rememberSaveable { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }
    val selectorFotografia = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) fotografia = uri
    }
    val cultivosDelSector = cultivos.filter { it.sectorId == sectorId }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar problema") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = {
                        descripcion = it
                        mostrarError = false
                    },
                    label = { Text("Descripción del problema") },
                    isError = mostrarError && descripcion.isBlank(),
                    supportingText = {
                        if (mostrarError && descripcion.isBlank()) Text("La descripción es obligatoria.")
                    }
                )
                CampoSeleccion(
                    etiqueta = "Sector",
                    opciones = sectores.map { it.id to it.nombre },
                    seleccionado = sectorId,
                    onSeleccionar = {
                        sectorId = it
                        cultivoId = ""
                    }
                )
                CampoSeleccion(
                    etiqueta = "Cultivo (opcional)",
                    opciones = listOf("" to "Sin cultivo específico") +
                        cultivosDelSector.map { it.id to it.nombreComun },
                    seleccionado = cultivoId,
                    onSeleccionar = { cultivoId = it }
                )
                CampoSeleccion(
                    etiqueta = "Tipo de problema",
                    opciones = HuertoViewModel.TIPOS_PROBLEMA.map { it to it },
                    seleccionado = tipoProblema,
                    onSeleccionar = { tipoProblema = it }
                )
                CampoSeleccion(
                    etiqueta = "Prioridad",
                    opciones = listOf("Baja", "Media", "Alta").map { it to it },
                    seleccionado = prioridad,
                    onSeleccionar = { prioridad = it }
                )
                androidx.compose.material3.OutlinedButton(
                    onClick = {
                        selectorFotografia.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                    }
                ) { Text(if (fotografia == null) "Adjuntar fotografía" else "Cambiar fotografía") }
                if (mostrarError && fotografia == null) {
                    Text(
                        "Adjunta una fotografía referencial para enviar el reporte.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
                fotografia?.let { uri ->
                    HuertoImagen(
                        modelo = uri,
                        contentDescription = "Vista previa de fotografía del problema",
                        modifier = Modifier.fillMaxWidth(),
                        altura = 160.dp
                    )
                }
                Text("Se aceptan fotografías de cualquier tipo.")
                if (sectores.isEmpty()) {
                    Text("Primero debe existir al menos un sector.")
                }
                if (mostrarError && sectorId.isBlank()) {
                    Text("Selecciona el sector afectado.", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                mostrarError = descripcion.isBlank() || sectorId.isBlank() || fotografia == null
                if (!mostrarError && !guardando) {
                    guardando = true
                    onSave(
                        descripcion,
                        sectorId,
                        cultivoId.ifBlank { null },
                        prioridad,
                        tipoProblema,
                        fotografia
                    ) {
                        guardando = false
                        if (it != null) mostrarError = true
                    }
                }
            }, enabled = !guardando) {
                Text(if (guardando) "Enviando..." else "Enviar reporte")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !guardando) { Text("Cancelar") }
        }
    )
}

@Composable
private fun ReporteDato(etiqueta: String, valor: String) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(etiqueta)
            Text(valor, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun FormularioSector(
    sector: Sector? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Boolean
) {
    var nombre by rememberSaveable(sector?.id) { mutableStateOf(sector?.nombre.orEmpty()) }
    var ubicacion by rememberSaveable(sector?.id) { mutableStateOf(sector?.ubicacion.orEmpty()) }
    var descripcion by rememberSaveable(sector?.id) { mutableStateOf(sector?.descripcion.orEmpty()) }
    var estado by rememberSaveable(sector?.id) { mutableStateOf(sector?.estado ?: "Disponible") }
    var inicioMantenimiento by rememberSaveable(sector?.id) {
        mutableStateOf(sector?.fechaInicioMantenimiento.orEmpty())
    }
    var terminoMantenimiento by rememberSaveable(sector?.id) {
        mutableStateOf(sector?.fechaTerminoMantenimiento.orEmpty())
    }
    var mostrarError by rememberSaveable { mutableStateOf(false) }
    val interaccionGuardar = remember { MutableInteractionSource() }
    val guardarPresionado by interaccionGuardar.collectIsPressedAsState()
    val escalaGuardar by animateFloatAsState(
        targetValue = if (guardarPresionado) 0.96f else 1f,
        animationSpec = tween(120),
        label = "sector-save-scale"
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (sector == null) "Agregar sector" else "Editar sector") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    isError = mostrarError && nombre.isBlank()
                )
                OutlinedTextField(
                    value = ubicacion,
                    onValueChange = { ubicacion = it },
                    label = { Text("Ubicación") },
                    singleLine = true,
                    isError = mostrarError && ubicacion.isBlank()
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    isError = mostrarError && descripcion.isBlank()
                )
                CampoSeleccion(
                    etiqueta = "Estado",
                    opciones = listOf("Disponible", "En uso", "Inactivo", "En mantenimiento").map { it to it },
                    seleccionado = estado,
                    onSeleccionar = {
                        estado = it
                        if (it != "En mantenimiento") {
                            inicioMantenimiento = ""
                            terminoMantenimiento = ""
                        }
                    }
                )
                if (estado == "En mantenimiento") {
                    OutlinedTextField(
                        value = inicioMantenimiento,
                        onValueChange = { inicioMantenimiento = it },
                        label = { Text("Inicio del mantenimiento (AAAA-MM-DD)") },
                        singleLine = true,
                        isError = mostrarError
                    )
                    OutlinedTextField(
                        value = terminoMantenimiento,
                        onValueChange = { terminoMantenimiento = it },
                        label = { Text("Término del mantenimiento (AAAA-MM-DD)") },
                        singleLine = true,
                        isError = mostrarError
                    )
                }
                if (mostrarError) {
                    Text(
                        "Completa el nombre, la ubicación y la descripción.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    mostrarError = !onSave(
                        nombre,
                        ubicacion,
                        descripcion,
                        estado,
                        inicioMantenimiento,
                        terminoMantenimiento
                    )
                },
                modifier = Modifier.graphicsLayer {
                    scaleX = escalaGuardar
                    scaleY = escalaGuardar
                },
                interactionSource = interaccionGuardar
            ) {
                Text(if (sector == null) "Guardar" else "Guardar cambios")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun FormularioCultivo(
    cultivo: Cultivo?,
    sectores: List<Sector>,
    sectorIdInicial: String?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Boolean,
    todosLosSectores: List<Sector> = sectores,
    cultivosExistentes: List<Cultivo> = emptyList(),
    onAsignarExistente: ((String) -> Boolean)? = null
) {
    val hoy = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())
    }
    val esEdicion = cultivo != null
    var pestanaSeleccionada by rememberSaveable(cultivo?.id) {
        mutableStateOf(if (!esEdicion && cultivosExistentes.isNotEmpty()) 0 else 1)
    }

    var cultivoElegidoId by rememberSaveable(cultivo?.id) {
        mutableStateOf(
            cultivosExistentes.firstOrNull { it.sectorId != sectorIdInicial }?.id
                ?: cultivosExistentes.firstOrNull()?.id.orEmpty()
        )
    }
    val cultivoElegido = remember(cultivoElegidoId, cultivosExistentes) {
        cultivosExistentes.firstOrNull { it.id == cultivoElegidoId }
    }

    var nombre by rememberSaveable(cultivo?.id) { mutableStateOf(cultivo?.nombreComun.orEmpty()) }
    var sectorId by rememberSaveable(cultivo?.id) {
        mutableStateOf(cultivo?.sectorId ?: sectorIdInicial.orEmpty())
    }
    var fechaSiembra by rememberSaveable(cultivo?.id) {
        mutableStateOf(cultivo?.fechaSiembra.orEmpty().ifBlank { if (!esEdicion) hoy else "" })
    }
    var fechaCosechaEstimada by rememberSaveable(cultivo?.id) {
        mutableStateOf(cultivo?.fechaCosechaEstimada.orEmpty())
    }
    var estado by rememberSaveable(cultivo?.id) {
        mutableStateOf(cultivo?.estadoDesarrollo ?: "Sembrado")
    }
    var frecuencia by rememberSaveable(cultivo?.id) { mutableStateOf(cultivo?.frecuenciaRiego.orEmpty()) }
    var mostrarError by rememberSaveable { mutableStateOf(false) }
    val interaccionGuardar = remember { MutableInteractionSource() }
    val guardarPresionado by interaccionGuardar.collectIsPressedAsState()
    val escalaGuardar by animateFloatAsState(
        targetValue = if (guardarPresionado) 0.96f else 1f,
        animationSpec = tween(120),
        label = "cultivo-save-scale"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when {
                    esEdicion -> "Editar cultivo"
                    pestanaSeleccionada == 0 -> "Agregar cultivo al sector"
                    else -> "Crear nuevo cultivo"
                }
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!esEdicion && cultivosExistentes.isNotEmpty()) {
                    PrimaryTabRow(selectedTabIndex = pestanaSeleccionada) {
                        Tab(
                            selected = pestanaSeleccionada == 0,
                            onClick = { pestanaSeleccionada = 0 },
                            text = { Text("Existente en BD") }
                        )
                        Tab(
                            selected = pestanaSeleccionada == 1,
                            onClick = { pestanaSeleccionada = 1 },
                            text = { Text("Crear nuevo") }
                        )
                    }
                }

                if (!esEdicion && pestanaSeleccionada == 0 && cultivosExistentes.isNotEmpty()) {
                    Text(
                        "Selecciona un cultivo registrado en la base de datos:",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    val opcionesCultivos = cultivosExistentes.map { c ->
                        val nombreSector = todosLosSectores.firstOrNull { it.id == c.sectorId }?.nombre ?: "Sin sector"
                        val sufijo = if (c.sectorId == sectorIdInicial) " (Ya en este sector)" else " (En: $nombreSector)"
                        c.id to "${c.nombreComun}$sufijo"
                    }

                    CampoSeleccion(
                        etiqueta = "Cultivo disponible",
                        opciones = opcionesCultivos,
                        seleccionado = cultivoElegidoId,
                        onSeleccionar = { id ->
                            cultivoElegidoId = id
                            cultivosExistentes.firstOrNull { it.id == id }?.let { sel ->
                                nombre = sel.nombreComun
                                frecuencia = sel.frecuenciaRiego
                                if (sel.fechaCosechaEstimada.isNotBlank()) {
                                    fechaCosechaEstimada = sel.fechaCosechaEstimada
                                }
                            }
                        }
                    )

                    cultivoElegido?.let { elegido ->
                        val sectorActual = todosLosSectores.firstOrNull { it.id == elegido.sectorId }?.nombre ?: "Desconocido"
                        val yaEnSectorActual = elegido.sectorId == sectorIdInicial

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "Variedad: ${elegido.nombreComun}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text("Sector actual: $sectorActual", style = MaterialTheme.typography.bodySmall)
                                Text("Estado: ${elegido.estadoDesarrollo}", style = MaterialTheme.typography.bodySmall)
                                Text("Frecuencia de riego: cada ${elegido.frecuenciaRiego} días", style = MaterialTheme.typography.bodySmall)
                                if (elegido.fechaSiembra.isNotBlank()) {
                                    Text("Siembra original: ${elegido.fechaSiembra}", style = MaterialTheme.typography.bodySmall)
                                }
                                if (yaEnSectorActual) {
                                    Text(
                                        "Este cultivo ya pertenece a este sector.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                nombre = elegido.nombreComun
                                frecuencia = elegido.frecuenciaRiego
                                fechaSiembra = hoy
                                fechaCosechaEstimada = elegido.fechaCosechaEstimada
                                estado = "Sembrado"
                                pestanaSeleccionada = 1
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Usar como plantilla para personalizar")
                        }
                    }
                } else {
                    if (!esEdicion && cultivosExistentes.isNotEmpty()) {
                        val nombresUnicos = cultivosExistentes.map { it.nombreComun }.distinct()
                        Text("Sugerencias de la BD:", style = MaterialTheme.typography.labelSmall)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            nombresUnicos.take(4).forEach { sugerencia ->
                                SuggestionChip(
                                    onClick = {
                                        nombre = sugerencia
                                        val match = cultivosExistentes.firstOrNull { it.nombreComun == sugerencia }
                                        if (match != null && frecuencia.isBlank()) {
                                            frecuencia = match.frecuenciaRiego
                                        }
                                    },
                                    label = { Text(sugerencia, fontSize = 12.sp) }
                                )
                            }
                        }
                    }

                    if (sectores.size > 1) {
                        CampoSeleccion(
                            etiqueta = "Sector",
                            opciones = sectores.map { it.id to it.nombre },
                            seleccionado = sectorId,
                            onSeleccionar = { sectorId = it }
                        )
                    } else {
                        Text("Sector: ${sectores.firstOrNull()?.nombre ?: "Sin sector"}")
                    }

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre del cultivo") },
                        singleLine = true,
                        isError = mostrarError && nombre.isBlank(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = fechaSiembra,
                        onValueChange = { fechaSiembra = it },
                        label = { Text("Fecha de siembra (AAAA-MM-DD)") },
                        singleLine = true,
                        isError = mostrarError && !ReglasHuerto.esFechaIsoValida(fechaSiembra),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = fechaCosechaEstimada,
                        onValueChange = { fechaCosechaEstimada = it },
                        label = { Text("Cosecha estimada (AAAA-MM-DD)") },
                        singleLine = true,
                        isError = mostrarError && (fechaCosechaEstimada.isNotBlank() && !ReglasHuerto.fechaCosechaValida(fechaSiembra, fechaCosechaEstimada)),
                        modifier = Modifier.fillMaxWidth()
                    )

                    CampoSeleccion(
                        etiqueta = "Estado de desarrollo",
                        opciones = if (cultivo == null) {
                            listOf("Sembrado").map { it to it }
                        } else {
                            EstadoCultivo.opciones.filter {
                                it in setOf(
                                    "Sembrado",
                                    "En crecimiento",
                                    "Desarrollo",
                                    "Listo para cosechar",
                                    "Cosechado",
                                    "Con problemas"
                                )
                            }.map { it to it }
                        },
                        seleccionado = estado,
                        onSeleccionar = { estado = it }
                    )

                    OutlinedTextField(
                        value = frecuencia,
                        onValueChange = { frecuencia = it },
                        label = { Text("Frecuencia de riego (días)") },
                        singleLine = true,
                        isError = mostrarError && frecuencia.isBlank(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (mostrarError) {
                        Text(
                            "Completa todos los campos, elige un sector y usa fechas válidas; la cosecha debe ser igual o posterior a la siembra.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (!esEdicion && pestanaSeleccionada == 0 && cultivosExistentes.isNotEmpty()) {
                val elegido = cultivoElegido
                val yaEnSectorActual = elegido?.sectorId == sectorIdInicial

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (onAsignarExistente != null && elegido != null && !yaEnSectorActual) {
                        Button(onClick = {
                            val ok = onAsignarExistente(elegido.id)
                            if (!ok) mostrarError = true
                        }, modifier = Modifier.graphicsLayer {
                            scaleX = escalaGuardar
                            scaleY = escalaGuardar
                        }, interactionSource = interaccionGuardar) {
                            Text("Asignar a este sector")
                        }
                    } else if (elegido != null) {
                        Button(onClick = {
                            val siembra = if (fechaSiembra.isNotBlank()) fechaSiembra else hoy
                            val cosecha = if (elegido.fechaCosechaEstimada.isNotBlank() && elegido.fechaCosechaEstimada >= siembra) {
                                elegido.fechaCosechaEstimada
                            } else {
                                siembra
                            }
                            val ok = onSave(
                                elegido.nombreComun,
                                sectorIdInicial ?: sectorId,
                                siembra,
                                cosecha,
                                "Sembrado",
                                elegido.frecuenciaRiego
                            )
                            mostrarError = !ok
                        }, modifier = Modifier.graphicsLayer {
                            scaleX = escalaGuardar
                            scaleY = escalaGuardar
                        }, interactionSource = interaccionGuardar) {
                            Text("Plantar en este sector")
                        }
                    }
                }
            } else {
                TextButton(
                    onClick = {
                        mostrarError = !onSave(
                            nombre,
                            sectorId,
                            fechaSiembra,
                            fechaCosechaEstimada,
                            estado,
                            frecuencia
                        )
                    },
                    modifier = Modifier.graphicsLayer {
                        scaleX = escalaGuardar
                        scaleY = escalaGuardar
                    },
                    interactionSource = interaccionGuardar
                ) {
                    Text(if (cultivo == null) "Guardar" else "Guardar cambios")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun FormularioTarea(
    sectores: List<Sector>,
    cultivos: List<Cultivo>,
    estudiantes: List<Usuario>,
    tarea: Tarea? = null,
    onCreateCultivo: (String?) -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String?, String, String, String) -> Boolean
) {
    var titulo by rememberSaveable(tarea?.id) { mutableStateOf(tarea?.titulo.orEmpty()) }
    var instrucciones by rememberSaveable(tarea?.id) { mutableStateOf(tarea?.descripcion.orEmpty()) }
    var sectorId by rememberSaveable(tarea?.id) { mutableStateOf(tarea?.sectorId.orEmpty()) }
    var cultivoId by rememberSaveable(tarea?.id) { mutableStateOf(tarea?.cultivoId) }
    var usuarioId by rememberSaveable(tarea?.id) { mutableStateOf(tarea?.asignadoA.orEmpty()) }
    var fechaProgramada by rememberSaveable(tarea?.id) {
        mutableStateOf(tarea?.fechaProgramada.orEmpty())
    }
    var tipo by rememberSaveable(tarea?.id) {
        mutableStateOf(tarea?.tipo ?: TipoTarea.MANTENIMIENTO)
    }
    var mostrarError by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (tarea == null) "Crear y asignar tarea" else "Editar tarea") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(titulo, { titulo = it }, label = { Text("Título") }, singleLine = true)
                OutlinedTextField(instrucciones, { instrucciones = it }, label = { Text("Instrucciones") })
                OutlinedTextField(
                    fechaProgramada,
                    { fechaProgramada = it },
                    label = { Text("Fecha programada (AAAA-MM-DD)") },
                    singleLine = true
                )
                CampoSeleccion(
                    etiqueta = "Tipo de tarea",
                    opciones = TipoTarea.opciones.map { it to it },
                    seleccionado = tipo,
                    onSeleccionar = { tipo = it }
                )
                CampoSeleccion(
                    etiqueta = "Sector",
                    opciones = sectores.map { it.id to it.nombre },
                    seleccionado = sectorId,
                    onSeleccionar = {
                        sectorId = it
                        if (cultivos.none { cultivo -> cultivo.id == cultivoId && cultivo.sectorId == it }) {
                            cultivoId = null
                        }
                    }
                )
                val cultivosDelSector = cultivos.filter { it.sectorId == sectorId }
                CampoSeleccion(
                    etiqueta = "Cultivo",
                    opciones = cultivosDelSector.map { it.id to it.nombreComun },
                    seleccionado = cultivoId.orEmpty(),
                    onSeleccionar = { cultivoId = it }
                )
                if (sectorId.isNotBlank() && cultivosDelSector.isEmpty()) {
                    Text("Este sector todavía no tiene cultivos.")
                    TextButton(onClick = { onCreateCultivo(sectorId) }) {
                        Text("Crear cultivo en este sector")
                    }
                } else if (sectorId.isBlank() && cultivos.isEmpty()) {
                    Text("Primero selecciona un sector para poder crear un cultivo.")
                    TextButton(onClick = { onCreateCultivo(null) }) {
                        Text("Ir a Sectores")
                    }
                }
                CampoSeleccion(
                    etiqueta = "Estudiante o grupo",
                    opciones = estudiantes.map { it.id to it.nombreCompleto } +
                        if (tarea == null) estudiantes.map { it.tallerAsignado }
                            .filter(String::isNotBlank).distinct().map {
                            HuertoViewModel.GROUP_ASSIGNMENT_PREFIX + it to "Grupo: $it"
                        } else emptyList(),
                    seleccionado = usuarioId,
                    onSeleccionar = { usuarioId = it }
                )
                if (sectores.isEmpty() || estudiantes.isEmpty() || cultivos.none { it.sectorId == sectorId }) {
                    Text("Se necesita un sector, un cultivo asociado y un estudiante registrados en el backend.")
                }
                if (mostrarError) {
                    Text(
                        "Completa los campos, selecciona un cultivo y estudiante, e ingresa una fecha válida (AAAA-MM-DD).",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                mostrarError = !onSave(
                    titulo,
                    instrucciones,
                    sectorId,
                    cultivoId,
                    usuarioId,
                    fechaProgramada,
                    tipo
                )
            }) { Text(if (tarea == null) "Crear" else "Guardar cambios") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun CampoSeleccion(
    etiqueta: String,
    opciones: List<Pair<String, String>>,
    seleccionado: String,
    onSeleccionar: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    val nombre = opciones.firstOrNull { it.first == seleccionado }?.second ?: "Seleccionar $etiqueta"
    Column {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium)
        TextButton(onClick = { expandido = true }, enabled = opciones.isNotEmpty()) {
            Text(nombre)
        }
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            opciones.forEach { (id, valor) ->
                DropdownMenuItem(
                    text = { Text(valor) },
                    onClick = {
                        onSeleccionar(id)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ScreenLayout(
    title: String,
    onBack: () -> Unit,
    scrollContent: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .then(if (scrollContent) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("Volver") }
        Row(
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = when {
                    title.contains("sector", ignoreCase = true) -> "🌱"
                    title.contains("cultivo", ignoreCase = true) -> "🪴"
                    title.contains("tarea", ignoreCase = true) -> "🧤"
                    title.contains("sensor", ignoreCase = true) -> "🌡️"
                    title.contains("historial", ignoreCase = true) -> "📋"
                    title.contains("resumen", ignoreCase = true) ||
                        title.contains("reporte", ignoreCase = true) -> "📊"
                    title.contains("galería", ignoreCase = true) -> "🖼️"
                    title.contains("evento", ignoreCase = true) -> "📅"
                    else -> "🌿"
                },
                fontSize = 26.sp
            )
            Text(
                title,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(4.dp))
        content()
    }
}

@Composable
private fun HuertoEmojiBadge(emoji: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Text(
            text = emoji,
            modifier = Modifier.padding(8.dp),
            fontSize = 20.sp
        )
    }
}
