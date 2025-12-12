package edu.itvo.rentamesasysillas.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import edu.itvo.rentamesasysillas.data.local.dao.MobiliarioDao
import edu.itvo.rentamesasysillas.data.local.entity.MobiliarioEntity
import edu.itvo.rentamesasysillas.data.local.entity.MovimientoEntity

@Database(
    entities = [MobiliarioEntity::class, MovimientoEntity::class], //
    version = 2, //
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract val mobiliarioDao: MobiliarioDao
}