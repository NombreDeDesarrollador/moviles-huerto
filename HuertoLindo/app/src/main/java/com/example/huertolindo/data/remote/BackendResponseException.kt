package com.example.huertolindo.data.remote

class BackendResponseException(
    val endpoint: String,
    val statusCode: Int
) : RuntimeException("El backend rechazó $endpoint (HTTP $statusCode).")
