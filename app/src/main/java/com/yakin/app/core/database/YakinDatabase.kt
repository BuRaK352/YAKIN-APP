package com.yakin.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.yakin.app.core.constants.DatabaseConstants
import com.yakin.app.core.database.converters.EnumConverters
import com.yakin.app.core.database.converters.ListConverters
import com.yakin.app.core.database.converters.TimestampConverters
import com.yakin.app.data.local.dao.*
import com.yakin.app.data.local.entity.*

@Database(
    entities = [
        UserEntity::class,
        SosEventEntity::class,
        MedicationEntity::class,
        MedicationLogEntity::class,
        ContactEntity::class,
        CallLogEntity::class,
        ConsentLogEntity::class,
        ActivityEntity::class,
        PendingSyncJobEntity::class,
        DeviceStatusEntity::class,
        AppointmentEntity::class,
    ],
    version = DatabaseConstants.DATABASE_VERSION,
    exportSchema = true,
)
@TypeConverters(
    ListConverters::class,
    TimestampConverters::class,
    EnumConverters::class,
)
abstract class YakinDatabase : RoomDatabase() {

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE device_status ADD COLUMN lastKnownLat REAL")
                db.execSQL("ALTER TABLE device_status ADD COLUMN lastKnownLng REAL")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS appointments (" +
                        "id TEXT NOT NULL PRIMARY KEY, " +
                        "userId TEXT NOT NULL, " +
                        "doctorName TEXT NOT NULL, " +
                        "clinicName TEXT NOT NULL DEFAULT '', " +
                        "appointmentDate INTEGER NOT NULL, " +
                        "notes TEXT NOT NULL DEFAULT '', " +
                        "reminderEnabled INTEGER NOT NULL DEFAULT 1, " +
                        "isSynced INTEGER NOT NULL DEFAULT 0, " +
                        "updatedAt INTEGER NOT NULL, " +
                        "deviceId TEXT NOT NULL DEFAULT '')"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_appointments_userId ON appointments(userId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_appointments_appointmentDate ON appointments(appointmentDate)")
            }
        }
    }

    abstract fun userDao(): UserDao
    abstract fun sosEventDao(): SosEventDao
    abstract fun medicationDao(): MedicationDao
    abstract fun medicationLogDao(): MedicationLogDao
    abstract fun contactDao(): ContactDao
    abstract fun callLogDao(): CallLogDao
    abstract fun consentLogDao(): ConsentLogDao
    abstract fun activityDao(): ActivityDao
    abstract fun pendingSyncJobDao(): PendingSyncJobDao
    abstract fun deviceStatusDao(): DeviceStatusDao
    abstract fun appointmentDao(): AppointmentDao
}
