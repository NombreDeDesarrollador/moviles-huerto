package com.example.huertolindo.data.remote

class BackendResponseException(
    val endpoint: String,
    val statusCode: Int
) : RuntimeException("El backend rechazó $endpoint (HTTP $statusCode).") {
    fun mensajeParaUsuario(operacion: String = endpoint): String = when {
        statusCode >= 500 ->
            "El backend no pudo $operacion (HTTP $statusCode). " +
                "Verifica que el servidor esté conectado a MySQL/XAMPP."
        statusCode == 401 || statusCode == 403 ->
            "El backend rechazó la solicitud para $operacion. " +
                "Inicia sesión nuevamente y verifica tus permisos."
        else ->
            "El backend rechazó la solicitud para $operacion (HTTP $statusCode). " +
                "Revisa los datos e inténtalo nuevamente."
    }
}
