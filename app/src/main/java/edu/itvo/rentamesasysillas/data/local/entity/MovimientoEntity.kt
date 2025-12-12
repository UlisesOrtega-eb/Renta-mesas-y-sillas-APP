package edu.itvo.rentamesasysillas.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "movimientos_tabla",
    foreignKeys = [ForeignKey(
        entity = MobiliarioEntity::class,
        parentColumns = ["id"],
        childColumns = ["mobiliarioId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("mobiliarioId")]
)
data class MovimientoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mobiliarioId: Int,
    val clienteNombre: String,
    val clienteTelefono: String,
    val fechaInicio: Long,
    val fechaFin: Long,
    val cantidad: Int,
    val tipo: String,
    val activo: Boolean = true
)