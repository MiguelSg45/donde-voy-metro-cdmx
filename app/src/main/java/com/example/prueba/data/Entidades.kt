package com.example.prueba.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tabla lugar_cache: copia local de los lugares consultados a Overpass (fuente única de verdad de la UI). */
@Entity(tableName = "lugar_cache")
data class LugarEntity(
    @PrimaryKey val id: Long,
    val nombre: String,
    val tipo: String,
    val latitud: Double,
    val longitud: Double,
    @ColumnInfo(name = "consultado_en") val consultadoEn: Long
)

/**
 * Tabla reporte_pendiente: cola local de reportes de afluencia.
 * El id (UUID) también es el id del documento en Firestore, así que reintentar es idempotente.
 */
@Entity(tableName = "reporte_pendiente")
data class ReporteEntity(
    @PrimaryKey val id: String,
    val estacion: String,
    val nivel: String,
    val timestamp: Long,
    val sincronizado: Boolean
)
