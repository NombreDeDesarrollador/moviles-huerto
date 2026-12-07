package com.example.huertolindo.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.huertolindo.presentation.viewmodel.HuertoViewModel

@Composable
fun LoginScreen(
    viewModel: HuertoViewModel,
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    mensajeInformativo: String? = null
) {
    val uiState = collectHuertoUiState(viewModel)
    var correo by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var mensajeError by rememberSaveable { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }
    val botonLoginInteraction = remember { MutableInteractionSource() }
    val botonLoginPresionado by botonLoginInteraction.collectIsPressedAsState()
    val escalaBotonLogin by animateFloatAsState(
        targetValue = if (botonLoginPresionado) 0.96f else 1f,
        animationSpec = tween(120),
        label = "login-button-scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Huerto Escolar",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        AnimatedVisibility(uiState.cargandoDatos) {
            Row(
                modifier = Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Text("Preparando los datos locales...")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        mensajeInformativo?.let { mensaje ->
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = correo,
            onValueChange = {
                correo = it
                mensajeError = null
            },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = mensajeError != null
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                mensajeError = null
            },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = mensajeError != null
        )

        AnimatedVisibility(
            visible = mensajeError != null,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            mensajeError?.let { error ->
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (correo.isBlank() || password.isBlank()) {
                    mensajeError = "Ingresa tu correo y contraseña."
                } else {
                    cargando = true
                    mensajeError = null
                    viewModel.iniciarSesion(correo, password) { resultado ->
                        cargando = false
                        when (resultado) {
                            is HuertoViewModel.ResultadoInicioSesion.Exito ->
                                onLoginSuccess()
                            HuertoViewModel.ResultadoInicioSesion.CredencialesInvalidas ->
                                mensajeError = "El correo o la contraseña no son correctos."
                            HuertoViewModel.ResultadoInicioSesion.ErrorDeBaseDeDatos ->
                                mensajeError = "No se pudo acceder a la base de datos local."
                            HuertoViewModel.ResultadoInicioSesion.ErrorDeConexion ->
                                mensajeError = "No se pudo comunicar con el backend. Revisa la conexión y vuelve a intentar."
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = escalaBotonLogin
                    scaleY = escalaBotonLogin
                },
            interactionSource = botonLoginInteraction,
            enabled = !cargando && !uiState.cargandoDatos
        ) {
            if (cargando || uiState.cargandoDatos) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Iniciar sesión")
            }
        }

        TextButton(
            onClick = onRegisterClick,
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando && !uiState.cargandoDatos
        ) {
            Text("Registrarse")
        }
    }
}