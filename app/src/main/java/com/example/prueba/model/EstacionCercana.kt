package com.example.prueba.model

data class EstacionCercana(
    val nombre: String,
    val metros: Double
) {
    val textoDistancia: String
        get() = if (metros < 1000) {
            "${metros.toInt()} m"
        } else {
            "${"%.1f".format(metros / 1000)} km"
        }
}
