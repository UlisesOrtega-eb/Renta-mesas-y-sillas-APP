package edu.itvo.rentamesasysillas.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.itvo.rentamesasysillas.domain.model.Mobiliario
import edu.itvo.rentamesasysillas.domain.model.Movimiento
import edu.itvo.rentamesasysillas.domain.repository.MobiliarioRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InventarioViewModel @Inject constructor(
    private val repository: MobiliarioRepository
) : ViewModel() {

    val catalogoState: StateFlow<List<Mobiliario>> = repository.getAllMobiliario()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val movimientosActivosState: StateFlow<List<Movimiento>> = repository.getMovimientosActivos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun agregarMobiliario(nombre: String, tipo: String, descripcion: String, total: Int) {
        viewModelScope.launch {
            val nuevo = Mobiliario(nombre = nombre, tipo = tipo, descripcion = descripcion, cantidadTotal = total)
            repository.insertMobiliario(nuevo)
        }
    }

    fun eliminarMobiliario(item: Mobiliario) {
        viewModelScope.launch { repository.deleteMobiliario(item) }
    }


    fun registrarRentaOApartado(
        mobiliario: Mobiliario,
        cliente: String,
        telefono: String,
        inicio: Long,
        fin: Long,
        cantidadSolicitada: Int,
        esApartado: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val cantidadOcupada = repository.verificarDisponibilidad(mobiliario.id, inicio, fin)

            val disponibles = mobiliario.cantidadTotal - cantidadOcupada

            if (disponibles >= cantidadSolicitada) {
                val nuevoMovimiento = Movimiento(
                    mobiliarioId = mobiliario.id,
                    clienteNombre = cliente,
                    clienteTelefono = telefono,
                    fechaInicio = inicio,
                    fechaFin = fin,
                    cantidad = cantidadSolicitada,
                    tipo = if (esApartado) "APARTADO" else "RENTA",
                    activo = true
                )
                repository.registrarMovimiento(nuevoMovimiento)
                onSuccess()
            } else {
                onError("Solo hay $disponibles unidades disponibles para esas fechas (Total: ${mobiliario.cantidadTotal}, Ocupados: $cantidadOcupada).")
            }
        }
    }

    fun finalizarMovimiento(idMovimiento: Int) {
        viewModelScope.launch {
            repository.finalizarMovimiento(idMovimiento)
        }
    }
}