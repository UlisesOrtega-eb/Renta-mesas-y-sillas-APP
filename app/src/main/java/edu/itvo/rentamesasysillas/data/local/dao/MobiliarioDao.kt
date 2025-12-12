package edu.itvo.rentamesasysillas.data.local.dao

import androidx.room.*
import edu.itvo.rentamesasysillas.data.local.entity.MobiliarioEntity
import edu.itvo.rentamesasysillas.data.local.entity.MovimientoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MobiliarioDao {

    @Query("SELECT * FROM inventario_tabla")
    fun getAllMobiliario(): Flow<List<MobiliarioEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMobiliario(mobiliario: MobiliarioEntity)

    @Delete
    suspend fun deleteMobiliario(mobiliario: MobiliarioEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovimiento(movimiento: MovimientoEntity)

    @Query("SELECT * FROM movimientos_tabla WHERE activo = 1 ORDER BY fechaInicio ASC")
    fun getMovimientosActivos(): Flow<List<MovimientoEntity>>

    @Query("SELECT * FROM movimientos_tabla ORDER BY fechaInicio DESC")
    fun getHistorialCompleto(): Flow<List<MovimientoEntity>>

    @Query("UPDATE movimientos_tabla SET activo = 0 WHERE id = :movimientoId")
    suspend fun finalizarMovimiento(movimientoId: Int)


    @Query("""
        SELECT SUM(cantidad) 
        FROM movimientos_tabla 
        WHERE mobiliarioId = :mobId 
        AND activo = 1 
        AND (fechaInicio < :finSolicitado AND fechaFin > :inicioSolicitado)
    """)
    suspend fun getCantidadOcupadaEnRango(mobId: Int, inicioSolicitado: Long, finSolicitado: Long): Int?
}