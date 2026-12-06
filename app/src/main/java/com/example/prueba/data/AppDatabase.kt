package com.example.prueba.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** Base de datos local SQLite (Room): metro_cdmx.db */
@Database(entities = [LugarEntity::class, ReporteEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun lugarDao(): LugarDao
    abstract fun reporteDao(): ReporteDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null

        fun obtener(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "metro_cdmx.db"
                ).build().also { instancia = it }
            }
    }
}
