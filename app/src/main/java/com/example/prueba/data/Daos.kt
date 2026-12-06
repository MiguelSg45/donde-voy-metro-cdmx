package com.example.prueba.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LugarDao {

    @Query(
        "SELECT * FROM lugar_cache WHERE latitud BETWEEN :minLat AND :maxLat " +
            "AND longitud BETWEEN :minLng AND :maxLng"
    )
    suspend fun enZona(minLat: Double, maxLat: Double, minLng: Double, maxLng: Double): List<LugarEntity>

    @Query(
        "DELETE FROM lugar_cache WHERE latitud BETWEEN :minLat AND :maxLat " +
            "AND longitud BETWEEN :minLng AND :maxLng"
    )
    suspend fun borrarEnZona(minLat: Double, maxLat: Double, minLng: Double, maxLng: Double)

    @Query("DELETE FROM lugar_cache WHERE consultado_en < :limite")
    suspend fun borrarAnteriores(limite: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(lugares: List<LugarEntity>)
}

@Dao
interface ReporteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(reporte: ReporteEntity)

    @Query("SELECT * FROM reporte_pendiente WHERE sincronizado = 0 ORDER BY timestamp")
    suspend fun pendientes(): List<ReporteEntity>

    @Query("UPDATE reporte_pendiente SET sincronizado = 1 WHERE id = :id")
    suspend fun marcarSincronizado(id: String)
}
