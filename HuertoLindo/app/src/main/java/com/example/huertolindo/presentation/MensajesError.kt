package com.example.huertolindo.presentation

import android.database.sqlite.SQLiteException
import com.example.huertolindo.data.remote.BackendResponseException
import java.io.IOException

object MensajesError {
    fun paraUsuario(error: Throwable, operacion: String): String {
        val causas = generateSequence(error) { it.cause }.toList()
        val respuestaBackend = causas.filterIsInstance<BackendResponseException>().firstOrNull()
        if (respuestaBackend != null) {
            return when {
                respuestaBackend.statusCode >= 500 ->
                    "El backend no pudo $operacion (HTTP ${respuestaBackend.statusCode}). " +
                        "Verifica que el servidor esté conectado a MySQL/XAMPP."
                respuestaBackend.statusCode == 401 || respuestaBackend.statusCode == 403 ->
                    "El backend rechazó la solicitud para $operacion. Inicia sesión nuevamente y verifica tus permisos."
                else ->
                    "El backend rechazó la solicitud para $operacion (HTTP ${respuestaBackend.statusCode}). " +
                        "Revisa los datos e inténtalo nuevamente."
            }
        }
        if (causas.any { it is SQLiteException }) {
            return "No se puede acceder a la base de datos local para $operacion. " +
                "Revisa el almacenamiento de la aplicación e inténtalo nuevamente."
        }
        if (causas.any { it is IOException }) {
            return "No se puede conectar al backend para $operacion. " +
                "Verifica que el servidor esté activo y accesible desde este dispositivo."
        }
        return "No se pudo $operacion. Inténtalo nuevamente."
    }
}
