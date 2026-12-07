package com.example.huertolindo

import com.example.huertolindo.data.remote.BackendResponseException
import com.example.huertolindo.presentation.MensajesError
import java.io.IOException
import org.junit.Assert.assertTrue
import org.junit.Test

class MensajesErrorTest {
    @Test
    fun `error de backend 5xx indica que se revise MySQL`() {
        val mensaje = MensajesError.paraUsuario(
            BackendResponseException("registrar administrador", 500),
            "registrar el administrador"
        )

        assertTrue(mensaje.contains("backend"))
        assertTrue(mensaje.contains("MySQL/XAMPP"))
    }

    @Test
    fun `error de comunicacion indica que no se conecta al backend`() {
        val mensaje = MensajesError.paraUsuario(
            IOException("connection refused"),
            "cargar los cultivos"
        )

        assertTrue(mensaje.contains("No se puede conectar al backend"))
        assertTrue(mensaje.contains("cargar los cultivos"))
    }

    @Test
    fun `error al leer foto no se confunde con error de conexion`() {
        val mensaje = MensajesError.paraUsuario(
            IOException("No se pudo analizar la fotografía seleccionada."),
            "guardar evidencia"
        )

        assertTrue(mensaje.contains("fotografía en este dispositivo"))
    }
}
