package com.example.prueba.model

data class Lugar(
    val nombre: String,
    val tipo: String,
    val latitud: Double,
    val longitud: Double,
    /** Id del nodo en OpenStreetMap (0 si no se conoce). */
    val id: Long = 0
) {
    val emoji: String
        get() = when (tipo) {
            "toilets" -> "🚻"
            "restaurant" -> "🍽️"
            "cafe" -> "☕"
            else -> "🏪"
        }
}
