package edu.itvo.rentamesasysillas.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import edu.itvo.rentamesasysillas.domain.model.Mobiliario

@Entity(tableName = "inventario_tabla")
data class MobiliarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val tipo: String,
    val descripcion: String,
    val cantidadTotal: Int
)

fun MobiliarioEntity.toDomain() = Mobiliario(
    id = id,
    nombre = nombre,
    tipo = tipo,
    descripcion = descripcion,
    cantidadTotal = cantidadTotal
)

fun Mobiliario.toEntity() = MobiliarioEntity(
    id = id,
    nombre = nombre,
    tipo = tipo,
    descripcion = descripcion,
    cantidadTotal = cantidadTotal
)