package edu.itvo.rentamesasysillas.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import edu.itvo.rentamesasysillas.data.local.database.AppDatabase
import edu.itvo.rentamesasysillas.data.repository.MobiliarioRepositoryImpl
import edu.itvo.rentamesasysillas.domain.repository.MobiliarioRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "mobiliario_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideMobiliarioDao(db: AppDatabase) = db.mobiliarioDao

    @Provides
    @Singleton
    fun provideMobiliarioRepository(impl: MobiliarioRepositoryImpl): MobiliarioRepository {
        return impl
    }
}