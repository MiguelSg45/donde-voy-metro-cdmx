package com.example.prueba.mvp

import com.example.prueba.model.Coordenada
import com.example.prueba.model.Estacion
import com.example.prueba.model.LineaMetro
import com.example.prueba.model.Lugar

/** Contrato que la Activity ofrece al Presenter. */
interface MetroView {
    fun mostrarLineas(lineas: List<LineaMetro>, afluencia: String)
    fun dibujarRuta(estaciones: List<Estacion>)
    fun mostrarLugares(lugares: List<Lugar>)
    fun centrarEn(ubicacion: Coordenada)
    fun mostrarSelectorRuta(estaciones: List<String>)
    fun mostrarSelectorReporte(estaciones: List<String>, niveles: List<String>)
    fun mostrarInformacion(titulo: String, mensaje: String)
    fun mostrarMensaje(texto: String, largo: Boolean = false)
    fun notificar(titulo: String, mensaje: String)
}
