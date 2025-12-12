package edu.itvo.rentamesasysillas.domain.repository

import edu.itvo.rentamesasysillas.domain.model.Mobiliario
import edu.itvo.rentamesasysillas.domain.model.Movimiento
import kotlinx.coroutines.flow.Flow

interface MobiliarioRepository {
    fun getAllMobiliario(): Flow<List<Mobiliario>>
    suspend fun insertMobiliario(mobiliario: Mobiliario)
    suspend fun deleteMobiliario(mobiliario: Mobiliario)

    suspend fun registrarMovimiento(movimiento: Movimiento)
    fun getMovimientosActivos(): Flow<List<Movimiento>>
    suspend fun finalizarMovimiento(id: Int)

    suspend fun verificarDisponibilidad(id: Int, inicio: Long, fin: Long): Int
}