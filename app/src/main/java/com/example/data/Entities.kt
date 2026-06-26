package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single profile for local user
    val role: String, // "Storyteller", "Storygoer", "Professional", "Guest"
    val name: String,
    val age: Int,
    val nid: String = "",
    val parentNid: String = "",
    val birthCert: String = "",
    val professionalCert: String = "",
    val email: String = "",
    val phone: String = "",
    val isApprovedListener: Boolean = false,
    val avatarIndex: Int = 0,
    val logoIndex: Int = 0
)

@Entity(tableName = "professionals")
data class Professional(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val specialty: String,
    val credentials: String,
    val email: String,
    val phone: String,
    val rating: Float = 5.0f,
    val ratingCount: Int = 1,
    val bio: String = ""
)

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val professionalId: Int,
    val professionalName: String,
    val date: String,
    val time: String,
    val notes: String,
    val status: String = "Scheduled" // "Scheduled", "Completed", "Cancelled"
)

@Entity(tableName = "reviews")
data class Review(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val professionalId: Int,
    val reviewerName: String,
    val rating: Int, // 1 to 5
    val comment: String,
    val date: String
)

@Entity(tableName = "daily_checkins")
data class DailyCheckIn(
    @PrimaryKey val date: String, // "YYYY-MM-DD"
    val mood: Int, // 1 to 5
    val morningMindfulness: Boolean = false,
    val walk15Min: Boolean = false,
    val expressGratitude: Boolean = false,
    val limitScreenTime: Boolean = false,
    val earlySleep: Boolean = false
)

@Entity(tableName = "knowledge_resources")
data class KnowledgeResource(
    @PrimaryKey val id: Int,
    val title: String,
    val author: String,
    val type: String, // "Book Summary", "Professional Video Guide"
    val category: String, // "Anxiety", "Empathetic Connection", "Stress Control", "Routine"
    val content: String // Complete scrollable text content/summary
)
