package com.example.huertolindo.presentation

import android.database.sqlite.SQLiteException
import com.example.huertolindo.data.remote.BackendResponseException
import java.io.IOException
import java.util.Locale

object MensajesError {
    fun paraUsuario(error: Throwable, operacion: String): String {
        val causas = generateSequence(error) { it.cause }.toList()
        val respuestaBackend = causas.filterIsInstance<BackendResponseException>().firstOrNull()
        if (respuestaBackend != null) {
            return respuestaBackend.mensajeParaUsuario(operacion)
        }
        if (causas.any { it is SQLiteException }) {
            return "No se puede acceder a la base de datos local para $operacion. " +
                "Revisa el almacenamiento de la aplicación e inténtalo nuevamente."
        }
        val errorLectura = causas.filterIsInstance<IOException>().firstOrNull()
        if (errorLectura != null) {
            val detalle = errorLectura.message.orEmpty().lowercase(Locale.ROOT)
            if (listOf(
                    "fotografía seleccionada",
                    "directorio de evidencias",
                    "procesar la fotografía",
                    "fotografía que se debe enviar",
                    "archivo de evidencia"
                ).any(detalle::contains)
            ) {
                return "No se pudo leer o guardar la fotografía en este dispositivo. " +
                    "Verifica el archivo seleccionado y el almacenamiento disponible."
            }
            return "No se puede conectar al backend para $operacion. " +
                "Verifica que el servidor esté activo y accesible desde este dispositivo."
        }
        causas.filterIsInstance<IllegalStateException>()
            .firstOrNull()
            ?.message
            ?.takeIf(String::isNotBlank)
            ?.let { return it }
        return "No se pudo $operacion. Inténtalo nuevamente."
    }
}
