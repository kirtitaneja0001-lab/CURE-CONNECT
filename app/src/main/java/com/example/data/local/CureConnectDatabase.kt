package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Local source of truth. The UI only ever reads from here; the API just refreshes it.
 *
 * Bump [version] and add a Migration whenever a table changes. There is deliberately no
 * destructive-migration fallback, since this holds the patient's medication history.
 */
@Database(
  entities =
    [
      HospitalEntity::class,
      DoctorEntity::class,
      RecoveryPlanEntity::class,
      MedicationEntity::class,
      CareInstructionEntity::class,
      ActivityEntity::class,
      UserProfileEntity::class,
      TriageMessageEntity::class,
      ConsultationEntity::class,
    ],
  version = 1,
  exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class CureConnectDatabase : RoomDatabase() {
  abstract fun hospitalDao(): HospitalDao

  abstract fun doctorDao(): DoctorDao

  abstract fun recoveryDao(): RecoveryDao

  abstract fun profileDao(): ProfileDao

  abstract fun triageDao(): TriageDao

  abstract fun consultationDao(): ConsultationDao

  companion object {
    private const val DB_NAME = "cure_connect.db"

    fun build(context: Context): CureConnectDatabase =
      Room.databaseBuilder(context.applicationContext, CureConnectDatabase::class.java, DB_NAME)
        .build()
  }
}
