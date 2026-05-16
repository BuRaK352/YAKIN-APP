package com.yakin.app.core.database.converters

import androidx.room.TypeConverter
import com.yakin.app.data.local.entity.UserRole
import com.yakin.app.data.local.entity.SosStatus
import com.yakin.app.data.local.entity.MedicationLogStatus
import com.yakin.app.data.local.entity.CallDirection
import com.yakin.app.data.local.entity.ActivityType
import com.yakin.app.data.local.entity.SyncOperation
import com.yakin.app.data.local.entity.ConsentType

class EnumConverters {
    @TypeConverter fun fromUserRole(v: UserRole): String = v.name
    @TypeConverter fun toUserRole(v: String): UserRole = UserRole.valueOf(v)

    @TypeConverter fun fromSosStatus(v: SosStatus): String = v.name
    @TypeConverter fun toSosStatus(v: String): SosStatus = SosStatus.valueOf(v)

    @TypeConverter fun fromMedicationLogStatus(v: MedicationLogStatus): String = v.name
    @TypeConverter fun toMedicationLogStatus(v: String): MedicationLogStatus = MedicationLogStatus.valueOf(v)

    @TypeConverter fun fromCallDirection(v: CallDirection): String = v.name
    @TypeConverter fun toCallDirection(v: String): CallDirection = CallDirection.valueOf(v)

    @TypeConverter fun fromActivityType(v: ActivityType): String = v.name
    @TypeConverter fun toActivityType(v: String): ActivityType = ActivityType.valueOf(v)

    @TypeConverter fun fromSyncOperation(v: SyncOperation): String = v.name
    @TypeConverter fun toSyncOperation(v: String): SyncOperation = SyncOperation.valueOf(v)

    @TypeConverter fun fromConsentType(v: ConsentType): String = v.name
    @TypeConverter fun toConsentType(v: String): ConsentType = ConsentType.valueOf(v)
}
