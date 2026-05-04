package com.mediremind.app.di

import android.content.Context
import androidx.room.Room
import com.mediremind.app.data.local.MediRemindDatabase
import com.mediremind.app.data.local.dao.DoseLogDao
import com.mediremind.app.data.local.dao.MedicineDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MediRemindDatabase =
        Room.databaseBuilder(
            context,
            MediRemindDatabase::class.java,
            "mediremind.db"
        ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideMedicineDao(db: MediRemindDatabase): MedicineDao = db.medicineDao()

    @Provides
    fun provideDoseLogDao(db: MediRemindDatabase): DoseLogDao = db.doseLogDao()
}
