package com.example.data

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class AppRepository(private val appDao: AppDao) {

    val userProfile: Flow<UserProfile?> = appDao.getUserProfile()
    val allProfessionals: Flow<List<Professional>> = appDao.getAllProfessionals()
    val allAppointments: Flow<List<Appointment>> = appDao.getAllAppointments()
    val allCheckIns: Flow<List<DailyCheckIn>> = appDao.getAllCheckIns()
    val allKnowledgeResources: Flow<List<KnowledgeResource>> = appDao.getAllKnowledgeResources()

    suspend fun saveUserProfile(profile: UserProfile) {
        appDao.insertUserProfile(profile)
    }

    suspend fun getProfessionalById(id: Int): Professional? {
        return appDao.getProfessionalById(id)
    }

    suspend fun bookAppointment(appointment: Appointment) {
        appDao.insertAppointment(appointment)
    }

    suspend fun cancelAppointment(id: Int) {
        appDao.cancelAppointment(id)
    }

    fun getReviewsForProfessional(professionalId: Int): Flow<List<Review>> {
        return appDao.getReviewsForProfessional(professionalId)
    }

    suspend fun addReview(review: Review) {
        appDao.insertReview(review)
        // Optionally update professional's average rating locally
        val reviews = appDao.getReviewsForProfessional(review.professionalId).firstOrNull() ?: emptyList()
        val totalRating = reviews.sumOf { it.rating } + review.rating
        val count = reviews.size + 1
        val avgRating = totalRating.toFloat() / count
        appDao.getProfessionalById(review.professionalId)?.let { prof ->
            appDao.insertProfessional(prof.copy(rating = avgRating, ratingCount = count))
        }
    }

    fun getCheckInForDate(date: String): Flow<DailyCheckIn?> {
        return appDao.getCheckInForDate(date)
    }

    suspend fun saveCheckIn(checkIn: DailyCheckIn) {
        appDao.insertCheckIn(checkIn)
    }

    // Initialize Database with curated contents if empty
    fun initializeDatabase() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Populate Professionals
                val currentProfs = appDao.getAllProfessionals().firstOrNull()
                if (currentProfs.isNullOrEmpty()) {
                    val initialProfs = listOf(
                        Professional(
                            id = 1,
                            name = "Dr. Sarah Kabir",
                            specialty = "Mind & Mood Doctor (Psychiatrist)",
                            credentials = "Medical Degree (Psychiatry); 10+ years helping people",
                            email = "sarah.kabir@healme.org",
                            phone = "+8801712345678",
                            rating = 4.9f,
                            ratingCount = 42,
                            bio = "Specializes in helping with intense worry, sadness, and building helpful thinking habits."
                        ),
                        Professional(
                            id = 2,
                            name = "Prof. Md. Rafiqul Islam",
                            specialty = "Youth & Child Mental Health Doctor",
                            credentials = "Specialist Degree (Psychiatry); 15+ years helping people",
                            email = "rafiqul.islam@healme.org",
                            phone = "+8801812345679",
                            rating = 4.8f,
                            ratingCount = 56,
                            bio = "Expert in helping young people heal from scary experiences, talking through worries, and bringing families closer together."
                        ),
                        Professional(
                            id = 3,
                            name = "Tasnim Rahman",
                            specialty = "Empathetic Relationship Guide (Counselor)",
                            credentials = "Masters in Counseling Psychology",
                            email = "tasnim.rahman@healme.org",
                            phone = "+8801912345680",
                            rating = 4.7f,
                            ratingCount = 28,
                            bio = "Focused on helping couples, comforting those who lost loved ones, and building self-confidence."
                        )
                    )
                    for (prof in initialProfs) {
                        appDao.insertProfessional(prof)
                    }

                    // Add some initial reviews
                    appDao.insertReview(Review(id = 1, professionalId = 1, reviewerName = "Rahim Ahmed", rating = 5, comment = "Extremely empathetic, listened with utmost patience and guided me without judgment.", date = "2026-06-20"))
                    appDao.insertReview(Review(id = 2, professionalId = 1, reviewerName = "Sultana Begum", rating = 4, comment = "Very knowledgeable. Felt secure and heard.", date = "2026-06-22"))
                    appDao.insertReview(Review(id = 3, professionalId = 2, reviewerName = "Fahim Shahriar", rating = 5, comment = "Great approach with teens. Helped my son open up.", date = "2026-06-18"))
                }

                // Populate Knowledge Resources
                val currentResources = appDao.getAllKnowledgeResources().firstOrNull()
                if (currentResources.isNullOrEmpty()) {
                    val initialResources = listOf(
                        KnowledgeResource(
                            id = 1,
                            title = "Feeling Good: The New Mood Therapy",
                            author = "Dr. David D. Burns",
                            type = "Book Summary",
                            category = "Anxiety & Depression",
                            content = "This classic self-help book introduces Cognitive Behavioral Therapy (CBT) techniques. Key principles:\n\n1. All your moods are created by your thoughts or 'cognitions'.\n2. When you are depressed, your thoughts are dominated by a pervasive negativity.\n3. Negative thoughts contain cognitive distortions (like All-or-Nothing thinking, Overgeneralization, or Catastrophizing).\n4. Identifying and challenging these distortions can dramatically improve your mood.\n\nPractice the Triple-Column Technique:\n- Write down the negative automatic thought.\n- Identify the cognitive distortion.\n- Write down a rational, realistic reframe."
                        ),
                        KnowledgeResource(
                            id = 2,
                            title = "The Body Keeps the Score",
                            author = "Dr. Bessel van der Kolk",
                            type = "Book Summary",
                            category = "Trauma Recovery",
                            content = "A deep dive into how trauma reshapes both body and brain, and paths to recovery:\n\n1. Trauma is not just in the mind; it changes the nervous system's response to stress.\n2. Standard talk therapy often misses the physical aspects of trauma.\n3. True healing requires bottom-up approaches that integrate the body.\n\nEffective techniques for recovery:\n- Yoga and mindfulness to re-establish connection with physical sensations.\n- Neurofeedback and EMDR.\n- Theatre and collective movement to rebuild safety in relationships."
                        ),
                        KnowledgeResource(
                            id = 3,
                            title = "Grounding and Calming: 5-4-3-2-1 Technique",
                            author = "Heal Me Editorial Board",
                            type = "Professional Guide",
                            category = "Stress Control",
                            content = "When anxiety takes over, the 5-4-3-2-1 technique helps bring you back to the present moment:\n\n1. Look at 5 things around you. Notice their colors, textures, and details.\n2. Feel 4 things on your body. The weight of your clothes, the floor under your feet, the breeze.\n3. Hear 3 sounds around you. Traffic, birds singing, clock ticking, humming of appliances.\n4. Smell 2 things. Soap, coffee, grass, or the pages of a book.\n5. Taste 1 thing. The lingering taste of tea, mint, or fresh water.\n\nThis sensory checklist blocks cascading worry loops and calms the amygdala."
                        )
                    )
                    for (res in initialResources) {
                        appDao.insertKnowledgeResource(res)
                    }
                }
            } catch (e: Exception) {
                Log.e("AppRepository", "Error initializing database: ${e.message}", e)
            }
        }
    }
}
