package com.example.prueba.model

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Cliente de la API REST Overpass (OpenStreetMap). Lanza excepción si no hay red. */
interface OverpassClient {
    suspend fun buscar(ubicacion: Coordenada, radioMetros: Int): List<Lugar>
}

class OverpassHttpClient : OverpassClient {

    override suspend fun buscar(ubicacion: Coordenada, radioMetros: Int): List<Lugar> =
        withContext(Dispatchers.IO) {
            val lat = ubicacion.latitud
            val lng = ubicacion.longitud
            val consulta = """
                [out:json];
                (
                  node["amenity"="toilets"](around:$radioMetros,$lat,$lng);
                  node["shop"](around:$radioMetros,$lat,$lng);
                  node["amenity"="restaurant"](around:$radioMetros,$lat,$lng);
                  node["amenity"="cafe"](around:$radioMetros,$lat,$lng);
                );
                out body;
            """.trimIndent()

            val conexion = URL("https://overpass-api.de/api/interpreter").openConnection() as HttpURLConnection
            try {
                conexion.requestMethod = "POST"
                conexion.doOutput = true
                conexion.connectTimeout = 8000
                conexion.readTimeout = 12000
                conexion.outputStream.use {
                    it.write(("data=" + URLEncoder.encode(consulta, "UTF-8")).toByteArray())
                }
                val respuesta = conexion.inputStream.bufferedReader().use { it.readText() }
                parsear(respuesta)
            } finally {
                conexion.disconnect()
            }
        }

    private fun parsear(respuesta: String): List<Lugar> {
        val elementos = JSONObject(respuesta).getJSONArray("elements")
        val lugares = mutableListOf<Lugar>()
        for (i in 0 until elementos.length()) {
            val elemento = elementos.getJSONObject(i)
            val etiquetas = elemento.optJSONObject("tags")
            val nombre = etiquetas?.optString("name")?.takeIf { it.isNotBlank() } ?: "Sin nombre"
            val tipo = etiquetas?.optString("amenity")?.takeIf { it.isNotBlank() }
                ?: etiquetas?.optString("shop")?.takeIf { it.isNotBlank() }
                ?: "lugar"
            lugares.add(
                Lugar(
                    nombre = nombre,
                    tipo = tipo,
                    latitud = elemento.getDouble("lat"),
                    longitud = elemento.getDouble("lon"),
                    id = elemento.optLong("id", 0)
                )
            )
        }
        return lugares
    }
}
