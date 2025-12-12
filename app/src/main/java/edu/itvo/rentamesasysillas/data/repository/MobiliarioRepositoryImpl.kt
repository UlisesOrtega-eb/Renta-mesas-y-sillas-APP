package edu.itvo.rentamesasysillas.data.repository

import edu.itvo.rentamesasysillas.data.local.dao.MobiliarioDao
import edu.itvo.rentamesasysillas.data.local.entity.MovimientoEntity
import edu.itvo.rentamesasysillas.data.local.entity.toDomain
import edu.itvo.rentamesasysillas.data.local.entity.toEntity
import edu.itvo.rentamesasysillas.domain.model.Mobiliario
import edu.itvo.rentamesasysillas.domain.model.Movimiento
import edu.itvo.rentamesasysillas.domain.repository.MobiliarioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MobiliarioRepositoryImpl @Inject constructor(
    private val dao: MobiliarioDao
) : MobiliarioRepository {

    override fun getAllMobiliario(): Flow<List<Mobiliario>> {
        return dao.getAllMobiliario().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun insertMobiliario(mobiliario: Mobiliario) {
        dao.insertMobiliario(mobiliario.toEntity())
    }

    override suspend fun deleteMobiliario(mobiliario: Mobiliario) {
        dao.deleteMobiliario(mobiliario.toEntity())
    }

    override suspend fun registrarMovimiento(movimiento: Movimiento) {
        val entity = MovimientoEntity(
            mobiliarioId = movimiento.mobiliarioId,
            clienteNombre = movimiento.clienteNombre,
            clienteTelefono = movimiento.clienteTelefono,
            fechaInicio = movimiento.fechaInicio,
            fechaFin = movimiento.fechaFin,
            cantidad = movimiento.cantidad,
            tipo = movimiento.tipo,
            activo = true
        )
        dao.insertMovimiento(entity)
    }

    override fun getMovimientosActivos(): Flow<List<Movimiento>> {
        return dao.getMovimientosActivos().map { list ->
            list.map {
                Movimiento(
                    id = it.id,
                    mobiliarioId = it.mobiliarioId,
                    clienteNombre = it.clienteNombre,
                    clienteTelefono = it.clienteTelefono,
                    fechaInicio = it.fechaInicio,
                    fechaFin = it.fechaFin,
                    cantidad = it.cantidad,
                    tipo = it.tipo,
                    activo = it.activo
                )
            }
        }
    }

    override suspend fun finalizarMovimiento(id: Int) {
        dao.finalizarMovimiento(id)
    }

    override suspend fun verificarDisponibilidad(id: Int, inicio: Long, fin: Long): Int {
        val ocupados = dao.getCantidadOcupadaEnRango(id, inicio, fin) ?: 0
        return ocupados
    }
}