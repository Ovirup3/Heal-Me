package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // User Profile
    @Query("SELECT * FROM user_profiles WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    // Professionals
    @Query("SELECT * FROM professionals ORDER BY rating DESC")
    fun getAllProfessionals(): Flow<List<Professional>>

    @Query("SELECT * FROM professionals WHERE id = :id")
    suspend fun getProfessionalById(id: Int): Professional?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfessional(professional: Professional)

    // Appointments
    @Query("SELECT * FROM appointments ORDER BY date ASC, time ASC")
    fun getAllAppointments(): Flow<List<Appointment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: Appointment)

    @Query("DELETE FROM appointments WHERE id = :id")
    suspend fun cancelAppointment(id: Int)

    // Reviews
    @Query("SELECT * FROM reviews WHERE professionalId = :professionalId ORDER BY id DESC")
    fun getReviewsForProfessional(professionalId: Int): Flow<List<Review>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: Review)

    // Daily Check-ins
    @Query("SELECT * FROM daily_checkins WHERE date = :date")
    fun getCheckInForDate(date: String): Flow<DailyCheckIn?>

    @Query("SELECT * FROM daily_checkins ORDER BY date DESC")
    fun getAllCheckIns(): Flow<List<DailyCheckIn>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(checkIn: DailyCheckIn)

    // Knowledge Resources
    @Query("SELECT * FROM knowledge_resources ORDER BY title ASC")
    fun getAllKnowledgeResources(): Flow<List<KnowledgeResource>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKnowledgeResource(resource: KnowledgeResource)
}
