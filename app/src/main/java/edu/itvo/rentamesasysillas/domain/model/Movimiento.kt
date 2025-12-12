package edu.itvo.rentamesasysillas.domain.model

data class Movimiento(
    val id: Int = 0,
    val mobiliarioId: Int,
    val mobiliarioNombre: String = "",
    val clienteNombre: String,
    val clienteTelefono: String,
    val fechaInicio: Long,
    val fechaFin: Long,
    val cantidad: Int,
    val tipo: String,
    val activo: Boolean
)