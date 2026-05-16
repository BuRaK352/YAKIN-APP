package com.yakin.app.core.di

import android.content.Context
import androidx.room.Room
import com.yakin.app.core.constants.DatabaseConstants
import com.yakin.app.core.database.YakinDatabase
import com.yakin.app.data.local.dao.*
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
    fun provideYakinDatabase(@ApplicationContext context: Context): YakinDatabase =
        Room.databaseBuilder(
            context,
            YakinDatabase::class.java,
            DatabaseConstants.DATABASE_NAME,
        )
            .addMigrations(YakinDatabase.MIGRATION_1_2, YakinDatabase.MIGRATION_2_3)
            .fallbackToDestructiveMigrationOnDowngrade()
            .build()

    @Provides fun provideUserDao(db: YakinDatabase): UserDao = db.userDao()
    @Provides fun provideSosEventDao(db: YakinDatabase): SosEventDao = db.sosEventDao()
    @Provides fun provideMedicationDao(db: YakinDatabase): MedicationDao = db.medicationDao()
    @Provides fun provideMedicationLogDao(db: YakinDatabase): MedicationLogDao = db.medicationLogDao()
    @Provides fun provideContactDao(db: YakinDatabase): ContactDao = db.contactDao()
    @Provides fun provideCallLogDao(db: YakinDatabase): CallLogDao = db.callLogDao()
    @Provides fun provideConsentLogDao(db: YakinDatabase): ConsentLogDao = db.consentLogDao()
    @Provides fun provideActivityDao(db: YakinDatabase): ActivityDao = db.activityDao()
    @Provides fun providePendingSyncJobDao(db: YakinDatabase): PendingSyncJobDao = db.pendingSyncJobDao()
    @Provides fun provideDeviceStatusDao(db: YakinDatabase): DeviceStatusDao = db.deviceStatusDao()
    @Provides fun provideAppointmentDao(db: YakinDatabase): AppointmentDao = db.appointmentDao()
}
