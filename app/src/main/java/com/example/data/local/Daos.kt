package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface HospitalDao {
  @Query("SELECT * FROM hospitals ORDER BY sortOrder")
  fun observeAll(): Flow<List<HospitalEntity>>

  @Query("SELECT COUNT(*) FROM hospitals") suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAll(items: List<HospitalEntity>)

  @Query("DELETE FROM hospitals") suspend fun deleteAll()

  @Transaction
  suspend fun replaceAll(items: List<HospitalEntity>) {
    deleteAll()
    insertAll(items)
  }
}

@Dao
interface DoctorDao {
  @Query("SELECT * FROM doctors ORDER BY sortOrder")
  fun observeAll(): Flow<List<DoctorEntity>>

  @Query("SELECT * FROM doctors ORDER BY sortOrder") suspend fun getAll(): List<DoctorEntity>

  @Query("SELECT * FROM doctors WHERE pendingSync = 1")
  suspend fun getPending(): List<DoctorEntity>

  @Query("SELECT * FROM doctors WHERE id = :id") suspend fun get(id: String): DoctorEntity?

  @Query("SELECT COUNT(*) FROM doctors") suspend fun count(): Int

  @Query("UPDATE doctors SET isFollowed = :followed, pendingSync = :pending WHERE id = :id")
  suspend fun setFollowed(id: String, followed: Boolean, pending: Boolean)

  @Query("UPDATE doctors SET pendingSync = 0 WHERE id = :id AND isFollowed = :followed")
  suspend fun markSynced(id: String, followed: Boolean)

  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAll(items: List<DoctorEntity>)

  @Query("DELETE FROM doctors") suspend fun deleteAll()

  @Transaction
  suspend fun replaceAll(items: List<DoctorEntity>) {
    deleteAll()
    insertAll(items)
  }
}

@Dao
interface RecoveryDao {
  @Query("SELECT * FROM recovery_plan WHERE id = 1")
  fun observePlan(): Flow<RecoveryPlanEntity?>

  @Query("SELECT * FROM medications ORDER BY sortOrder")
  fun observeMedications(): Flow<List<MedicationEntity>>

  @Query("SELECT * FROM care_instructions ORDER BY sortOrder")
  fun observeInstructions(): Flow<List<CareInstructionEntity>>

  @Query("SELECT * FROM activities ORDER BY sortOrder")
  fun observeActivities(): Flow<List<ActivityEntity>>

  @Query("SELECT COUNT(*) FROM recovery_plan") suspend fun planCount(): Int

  @Query("SELECT * FROM medications") suspend fun getMedications(): List<MedicationEntity>

  @Query("SELECT * FROM activities") suspend fun getActivities(): List<ActivityEntity>

  @Query("SELECT * FROM medications WHERE pendingSync = 1")
  suspend fun getPendingMedications(): List<MedicationEntity>

  @Query("SELECT * FROM activities WHERE pendingSync = 1")
  suspend fun getPendingActivities(): List<ActivityEntity>

  @Query("UPDATE medications SET isTaken = :taken, pendingSync = :pending WHERE id = :id")
  suspend fun setMedicationTaken(id: String, taken: Boolean, pending: Boolean)

  @Query("UPDATE medications SET pendingSync = 0 WHERE id = :id AND isTaken = :taken")
  suspend fun markMedicationSynced(id: String, taken: Boolean)

  @Query("UPDATE activities SET isCompleted = :completed, pendingSync = :pending WHERE id = :id")
  suspend fun setActivityCompleted(id: String, completed: Boolean, pending: Boolean)

  @Query("UPDATE activities SET pendingSync = 0 WHERE id = :id AND isCompleted = :completed")
  suspend fun markActivitySynced(id: String, completed: Boolean)

  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertPlan(plan: RecoveryPlanEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMedications(items: List<MedicationEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertInstructions(items: List<CareInstructionEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertActivities(items: List<ActivityEntity>)

  @Query("DELETE FROM recovery_plan") suspend fun deletePlan()

  @Query("DELETE FROM medications") suspend fun deleteMedications()

  @Query("DELETE FROM care_instructions") suspend fun deleteInstructions()

  @Query("DELETE FROM activities") suspend fun deleteActivities()

  @Transaction
  suspend fun replacePlan(
    plan: RecoveryPlanEntity,
    medications: List<MedicationEntity>,
    instructions: List<CareInstructionEntity>,
    activities: List<ActivityEntity>,
  ) {
    deletePlan()
    deleteMedications()
    deleteInstructions()
    deleteActivities()
    insertPlan(plan)
    insertMedications(medications)
    insertInstructions(instructions)
    insertActivities(activities)
  }
}

@Dao
interface ProfileDao {
  @Query("SELECT * FROM user_profile WHERE id = 1")
  fun observe(): Flow<UserProfileEntity?>

  @Query("SELECT * FROM user_profile WHERE id = 1") suspend fun get(): UserProfileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(profile: UserProfileEntity)

  @Query("UPDATE user_profile SET pendingSync = 0 WHERE id = 1") suspend fun markSynced()
}

@Dao
interface TriageDao {
  @Query("SELECT * FROM triage_messages ORDER BY createdAt, id")
  fun observeMessages(): Flow<List<TriageMessageEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(message: TriageMessageEntity)

  @Query("DELETE FROM triage_messages") suspend fun clear()
}

@Dao
interface ConsultationDao {
  @Query("SELECT * FROM consultations ORDER BY createdAt DESC")
  fun observeAll(): Flow<List<ConsultationEntity>>

  @Query("SELECT * FROM consultations WHERE pendingSync = 1")
  suspend fun getPending(): List<ConsultationEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(item: ConsultationEntity)

  @Query("UPDATE consultations SET pendingSync = 0 WHERE id = :id") suspend fun markSynced(id: String)
}
