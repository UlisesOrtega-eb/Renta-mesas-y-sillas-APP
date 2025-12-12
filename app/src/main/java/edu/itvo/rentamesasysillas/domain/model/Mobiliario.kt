package edu.itvo.rentamesasysillas.domain.model

data class Mobiliario(
    val id: Int = 0,
    val nombre: String,
    val tipo: String,
    val descripcion: String,
    val cantidadTotal: Int
)