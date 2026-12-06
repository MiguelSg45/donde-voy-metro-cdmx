package com.example.prueba

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.prueba.data.AppDatabase
import com.example.prueba.data.LugarEntity
import com.example.prueba.data.ReporteEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Prueba instrumentada de la base SQLite (Room) en un dispositivo o emulador. */
@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {

    private lateinit var db: AppDatabase

    @Before
    fun crearBase() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), AppDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun cerrarBase() = db.close()

    @Test
    fun guardaYLeeLugaresPorZona() = runBlocking {
        db.lugarDao().insertar(
            listOf(
                LugarEntity(1, "Café", "cafe", 19.43, -99.13, 100),
                LugarEntity(2, "Lejano", "shop", 19.90, -99.90, 100)
            )
        )
        val enZona = db.lugarDao().enZona(19.42, 19.44, -99.14, -99.12)
        assertEquals(listOf("Café"), enZona.map { it.nombre })
    }

    @Test
    fun borraLugaresCaducados() = runBlocking {
        db.lugarDao().insertar(listOf(LugarEntity(1, "Viejo", "cafe", 19.43, -99.13, 10)))
        db.lugarDao().borrarAnteriores(50)
        assertTrue(db.lugarDao().enZona(0.0, 90.0, -180.0, 0.0).isEmpty())
    }

    @Test
    fun colaDeReportesPendientes() = runBlocking {
        val dao = db.reporteDao()
        dao.insertar(ReporteEntity("a", "Zócalo", "Alta", 1, false))
        dao.insertar(ReporteEntity("b", "Pino Suárez", "Baja", 2, false))
        assertEquals(2, dao.pendientes().size)

        dao.marcarSincronizado("a")
        assertEquals(listOf("b"), dao.pendientes().map { it.id })
    }
}
