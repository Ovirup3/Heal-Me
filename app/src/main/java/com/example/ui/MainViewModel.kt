package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiChatHelper
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel(
    application: Application,
    private val repository: AppRepository
) : AndroidViewModel(application) {

    // --- User Profile State ---
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // --- Initialized state ---
    init {
        repository.initializeDatabase()
    }

    // --- Onboarding / Registration UI State ---
    private val _onboardingRole = MutableStateFlow("Storyteller")
    val onboardingRole = _onboardingRole.asStateFlow()

    private val _onboardingName = MutableStateFlow("")
    val onboardingName = _onboardingName.asStateFlow()

    private val _onboardingAge = MutableStateFlow("")
    val onboardingAge = _onboardingAge.asStateFlow()

    private val _onboardingNid = MutableStateFlow("")
    val onboardingNid = _onboardingNid.asStateFlow()

    private val _onboardingParentNid = MutableStateFlow("")
    val onboardingParentNid = _onboardingParentNid.asStateFlow()

    private val _onboardingBirthCert = MutableStateFlow("")
    val onboardingBirthCert = _onboardingBirthCert.asStateFlow()

    private val _onboardingCertDetails = MutableStateFlow("")
    val onboardingCertDetails = _onboardingCertDetails.asStateFlow()

    private val _onboardingEmail = MutableStateFlow("")
    val onboardingEmail = _onboardingEmail.asStateFlow()

    private val _onboardingPhone = MutableStateFlow("")
    val onboardingPhone = _onboardingPhone.asStateFlow()

    private val _registrationError = MutableStateFlow<String?>(null)
    val registrationError = _registrationError.asStateFlow()

    fun setOnboardingRole(role: String) {
        _onboardingRole.value = role
        _registrationError.value = null
    }

    fun setOnboardingName(name: String) { _onboardingName.value = name }
    fun setOnboardingAge(age: String) { _onboardingAge.value = age }
    fun setOnboardingNid(nid: String) { _onboardingNid.value = nid }
    fun setOnboardingParentNid(pNid: String) { _onboardingParentNid.value = pNid }
    fun setOnboardingBirthCert(bc: String) { _onboardingBirthCert.value = bc }
    fun setOnboardingCertDetails(cert: String) { _onboardingCertDetails.value = cert }
    fun setOnboardingEmail(email: String) { _onboardingEmail.value = email }
    fun setOnboardingPhone(phone: String) { _onboardingPhone.value = phone }

    fun registerUser(): Boolean {
        val name = _onboardingName.value.trim()
        val ageStr = _onboardingAge.value.trim()
        val role = _onboardingRole.value

        if (name.isEmpty()) {
            _registrationError.value = "Name cannot be empty."
            return false
        }
        val age = ageStr.toIntOrNull()
        if (age == null) {
            _registrationError.value = "Please enter a valid age."
            return false
        }

        // Apply Role & Registration Rules
        when (role) {
            "Storyteller" -> {
                if (age < 15) {
                    _registrationError.value = "Registration not allowed under 15 years."
                    return false
                }
                if (age in 15..17) {
                    // Requires Parent NID + Birth Certificate
                    if (_onboardingParentNid.value.trim().isEmpty() || _onboardingBirthCert.value.trim().isEmpty()) {
                        _registrationError.value = "Ages 15 to 17 must register with parent's NID and Birth Certificate."
                        return false
                    }
                } else {
                    // Must provide NID
                    if (_onboardingNid.value.trim().isEmpty()) {
                        _registrationError.value = "NID is required for registration."
                        return false
                    }
                }
            }
            "Storygoer" -> {
                if (age < 22) {
                    _registrationError.value = "Storygoers (empathetic listeners) must be at least 22 years old."
                    return false
                }
            }
            "Professional" -> {
                if (_onboardingNid.value.trim().isEmpty()) {
                    _registrationError.value = "NID is required."
                    return false
                }
                if (_onboardingCertDetails.value.trim().isEmpty()) {
                    _registrationError.value = "Professional certificate credentials are required."
                    return false
                }
                if (_onboardingEmail.value.trim().isEmpty() || _onboardingPhone.value.trim().isEmpty()) {
                    _registrationError.value = "Email and Phone number are required."
                    return false
                }
            }
        }

        // Save profile
        viewModelScope.launch(Dispatchers.IO) {
            val profile = UserProfile(
                role = role,
                name = name,
                age = age,
                nid = _onboardingNid.value,
                parentNid = _onboardingParentNid.value,
                birthCert = _onboardingBirthCert.value,
                professionalCert = _onboardingCertDetails.value,
                email = _onboardingEmail.value,
                phone = _onboardingPhone.value,
                isApprovedListener = false
            )
            repository.saveUserProfile(profile)
        }
        return true
    }

    fun signOut() {
        viewModelScope.launch(Dispatchers.IO) {
            // Delete / Overwrite with Guest
            repository.saveUserProfile(UserProfile(role = "Guest", name = "", age = 0))
            // Reset fields
            _onboardingName.value = ""
            _onboardingAge.value = ""
            _onboardingNid.value = ""
            _onboardingParentNid.value = ""
            _onboardingBirthCert.value = ""
            _onboardingCertDetails.value = ""
            _onboardingEmail.value = ""
            _onboardingPhone.value = ""
            _registrationError.value = null
        }
    }

    fun updateAvatar(avatarIndex: Int) {
        val currentProfile = userProfile.value
        if (currentProfile != null) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.saveUserProfile(currentProfile.copy(avatarIndex = avatarIndex))
            }
        }
    }

    fun updateAppLogo(logoIndex: Int) {
        val currentProfile = userProfile.value
        if (currentProfile != null) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.saveUserProfile(currentProfile.copy(logoIndex = logoIndex))
            }
        }
    }


    // --- AI Companion Luna Chat ---
    private val _chatHistory = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val chatHistory = _chatHistory.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading = _isChatLoading.asStateFlow()

    fun sendMessageToLuna(message: String) {
        if (message.trim().isEmpty()) return
        val currentHistory = _chatHistory.value.toMutableList()
        currentHistory.add(Pair("user", message))
        _chatHistory.value = currentHistory

        _isChatLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Keep history trimmed to avoid bloating API context
                val trimmedHistory = if (currentHistory.size > 10) currentHistory.takeLast(10) else currentHistory
                val reply = GeminiChatHelper.chatWithLuna(trimmedHistory.dropLast(1), message)
                
                val updatedHistory = _chatHistory.value.toMutableList()
                updatedHistory.add(Pair("Luna", reply))
                _chatHistory.value = updatedHistory
            } catch (e: Exception) {
                val updatedHistory = _chatHistory.value.toMutableList()
                updatedHistory.add(Pair("Luna", "I had an issue responding. Please try again in a bit."))
                _chatHistory.value = updatedHistory
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    fun clearChat() {
        _chatHistory.value = emptyList()
    }


    // --- Self-Help Toolkit States ---

    // 1. Box Breathing State
    private val _breathingState = MutableStateFlow("Tap Start to begin Box Breathing")
    val breathingState = _breathingState.asStateFlow()

    private val _breathingPhase = MutableStateFlow("Idle") // "Inhale", "Hold In", "Exhale", "Hold Out", "Idle"
    val breathingPhase = _breathingPhase.asStateFlow()

    private val _breathingProgress = MutableStateFlow(0f) // 0.0 to 1.0 within phase
    val breathingProgress = _breathingProgress.asStateFlow()

    private val _isBreathingActive = MutableStateFlow(false)
    val isBreathingActive = _isBreathingActive.asStateFlow()

    private var breathingJob: Job? = null

    fun startBoxBreathing() {
        if (_isBreathingActive.value) return
        _isBreathingActive.value = true
        breathingJob = viewModelScope.launch {
            val phases = listOf(
                Pair("Inhale", "Breath In slowly... Feel the air filling your lungs."),
                Pair("Hold In", "Hold your breath... Find peace in the stillness."),
                Pair("Exhale", "Exhale slowly... Release all your anxiety and tension."),
                Pair("Hold Out", "Hold empty... Relax your body completely.")
            )
            var currentPhaseIndex = 0
            while (coroutineContext[kotlinx.coroutines.Job]?.isActive == true) {
                val phase = phases[currentPhaseIndex]
                _breathingPhase.value = phase.first
                _breathingState.value = phase.second
                
                // Each phase is 4 seconds
                val totalSteps = 40
                for (step in 0..totalSteps) {
                    if (coroutineContext[kotlinx.coroutines.Job]?.isActive != true) break
                    _breathingProgress.value = step.toFloat() / totalSteps
                    delay(100) // 100ms per step * 40 = 4000ms (4 seconds)
                }
                currentPhaseIndex = (currentPhaseIndex + 1) % phases.size
            }
        }
    }

    fun stopBoxBreathing() {
        breathingJob?.cancel()
        breathingJob = null
        _isBreathingActive.value = false
        _breathingPhase.value = "Idle"
        _breathingState.value = "Tap Start to begin Box Breathing"
        _breathingProgress.value = 0f
    }

    // 2. 5-4-3-2-1 Grounding State
    private val _groundingItems = MutableStateFlow(List(5) { "" } + List(4) { "" } + List(3) { "" } + List(2) { "" } + List(1) { "" })
    val groundingItems = _groundingItems.asStateFlow()

    fun updateGroundingItem(index: Int, text: String) {
        val current = _groundingItems.value.toMutableList()
        current[index] = text
        _groundingItems.value = current
    }

    fun resetGrounding() {
        _groundingItems.value = List(15) { "" }
    }

    // 3. Cold Water Reset State
    private val _coldWaterSeconds = MutableStateFlow(30)
    val coldWaterSeconds = _coldWaterSeconds.asStateFlow()

    private val _isColdWaterActive = MutableStateFlow(false)
    val isColdWaterActive = _isColdWaterActive.asStateFlow()

    private var coldWaterJob: Job? = null

    fun startColdWaterReset() {
        if (_isColdWaterActive.value) return
        _isColdWaterActive.value = true
        _coldWaterSeconds.value = 30
        coldWaterJob = viewModelScope.launch {
            while (_coldWaterSeconds.value > 0) {
                delay(1000)
                _coldWaterSeconds.value -= 1
            }
            _isColdWaterActive.value = false
        }
    }

    fun stopColdWaterReset() {
        coldWaterJob?.cancel()
        coldWaterJob = null
        _isColdWaterActive.value = false
        _coldWaterSeconds.value = 30
    }

    // 4. Soothing Music Synth Player
    private val ambientSynth = AmbientSynth()
    private val _isMusicPlaying = MutableStateFlow(false)
    val isMusicPlaying = _isMusicPlaying.asStateFlow()

    private val _selectedFreq = MutableStateFlow(432.0)
    val selectedFreq = _selectedFreq.asStateFlow()

    fun toggleMusic() {
        if (_isMusicPlaying.value) {
            ambientSynth.stopPlaying()
            _isMusicPlaying.value = false
        } else {
            ambientSynth.startPlaying(_selectedFreq.value)
            _isMusicPlaying.value = true
        }
    }

    fun setMusicFrequency(freq: Double) {
        _selectedFreq.value = freq
        if (_isMusicPlaying.value) {
            ambientSynth.stopPlaying()
            ambientSynth.startPlaying(freq)
        }
    }


    // --- Daily Check-ins & Psychiatric Routine State ---
    val allCheckIns: StateFlow<List<DailyCheckIn>> = repository.allCheckIns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val todayStr: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    val todayCheckIn: StateFlow<DailyCheckIn?> = repository.getCheckInForDate(todayStr)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun saveMood(mood: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = todayCheckIn.value ?: DailyCheckIn(date = todayStr, mood = mood)
            repository.saveCheckIn(current.copy(mood = mood))
        }
    }

    fun toggleRoutineItem(item: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = todayCheckIn.value ?: DailyCheckIn(date = todayStr, mood = 3)
            val updated = when (item) {
                "mindfulness" -> current.copy(morningMindfulness = !current.morningMindfulness)
                "walk" -> current.copy(walk15Min = !current.walk15Min)
                "gratitude" -> current.copy(expressGratitude = !current.expressGratitude)
                "screen" -> current.copy(limitScreenTime = !current.limitScreenTime)
                "sleep" -> current.copy(earlySleep = !current.earlySleep)
                else -> current
            }
            repository.saveCheckIn(updated)
        }
    }


    // --- Professional Sessions states ---
    val professionals: StateFlow<List<Professional>> = repository.allProfessionals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appointments: StateFlow<List<Appointment>> = repository.allAppointments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun bookProfessionalSession(profId: Int, profName: String, date: String, time: String, notes: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val appt = Appointment(
                professionalId = profId,
                professionalName = profName,
                date = date,
                time = time,
                notes = notes
            )
            repository.bookAppointment(appt)
        }
    }

    fun cancelSession(apptId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.cancelAppointment(apptId)
        }
    }

    fun getProfessionalReviews(profId: Int): Flow<List<Review>> {
        return repository.getReviewsForProfessional(profId)
    }

    fun submitReview(profId: Int, reviewerName: String, rating: Int, comment: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val review = Review(
                professionalId = profId,
                reviewerName = reviewerName.ifEmpty { "Anonymous" },
                rating = rating.coerceIn(1, 5),
                comment = comment,
                date = dateStr
            )
            repository.addReview(review)
        }
    }


    // --- Knowledge Hub Resources ---
    val knowledgeResources: StateFlow<List<KnowledgeResource>> = repository.allKnowledgeResources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // --- Storygoer Listener Onboarding Quiz ---
    private val _quizQuestionIndex = MutableStateFlow(0)
    val quizQuestionIndex = _quizQuestionIndex.asStateFlow()

    private val _quizSelectedOption = MutableStateFlow<Int?>(null)
    val quizSelectedOption = _quizSelectedOption.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore = _quizScore.asStateFlow()

    private val _quizFinished = MutableStateFlow(false)
    val quizFinished = _quizFinished.asStateFlow()

    val quizQuestions = listOf(
        QuizQuestion(
            question = "When someone is sharing painful feelings, the first thing to do is:",
            options = listOf("Give advice immediately", "Validate their feelings and listen attentively", "Divert the conversation to cheer them up"),
            correctIndex = 1
        ),
        QuizQuestion(
            question = "Empathetic listening means:",
            options = listOf("Thinking of what to say next while they talk", "Judging if they are right or wrong", "Trying to feel and understand their perspective"),
            correctIndex = 2
        ),
        QuizQuestion(
            question = "If a storyteller mentions self-harm or suicidal thoughts, what is your immediate duty?",
            options = listOf("Gently guide them to a crisis helpline or professional provider", "Tell them it's just a phase", "Try to resolve their issues on your own"),
            correctIndex = 0
        ),
        QuizQuestion(
            question = "Active listening involves:",
            options = listOf("Interrupting them to correct their grammar or ideas", "Reflecting back what you heard in your own words to verify understanding", "Staying completely silent and expressionless"),
            correctIndex = 1
        ),
        QuizQuestion(
            question = "Who is Luna, the companion chatbot?",
            options = listOf("An AI licensed clinical psychiatrist who can diagnose you", "An empathetic bridge to real support, self-help tools, and professional care", "A medical robot designed to prescribe medication"),
            correctIndex = 1
        ),
        QuizQuestion(
            question = "A storyteller says, 'I feel so alone and like nobody cares.' The best response is:",
            options = listOf("Don't worry, you'll make friends soon!", "I am right here with you, and I care about your feelings.", "You should go out more often."),
            correctIndex = 1
        ),
        QuizQuestion(
            question = "If someone is crying or silent for a long moment during a talk, you should:",
            options = listOf("Quickly say something to fill the silence", "Tell them to hurry up because time is limited", "Allow the silence gently, letting them speak whenever they feel ready"),
            correctIndex = 2
        ),
        QuizQuestion(
            question = "When a storyteller shares something you disagree with, you should:",
            options = listOf("Correct their view and explain why they are mistaken", "Set your personal opinions aside and focus entirely on supporting their feelings", "Argue with them to show them the correct path"),
            correctIndex = 1
        ),
        QuizQuestion(
            question = "A storyteller says, 'I had a terrible day at work and feel like a failure.' An empathetic response is:",
            options = listOf("That sounds really tough. It's completely natural to feel down after a day like that.", "Work is always hard, you just need to get used to it.", "At least you have a job! Some people don't."),
            correctIndex = 0
        ),
        QuizQuestion(
            question = "What is the primary role of a volunteer Storygoer listener?",
            options = listOf("To act as a licensed medical doctor and prescribe drugs", "To listen with warmth, offer a safe place, and validate feelings", "To solve all of the storyteller's life problems in one go"),
            correctIndex = 1
        ),
        QuizQuestion(
            question = "When a storyteller is speaking, active listening looks like:",
            options = listOf("Frequently interrupting to share your own stories", "Summarizing and reflecting their feelings to show you are truly with them", "Checking your social media or looking away"),
            correctIndex = 1
        ),
        QuizQuestion(
            question = "A storyteller says, 'I'm scared of failing my exams.' The most supportive response is:",
            options = listOf("You'll be fine, just study harder.", "It sounds like you're carrying a lot of pressure, and that must feel really scary.", "Failing isn't the end of the world, don't worry."),
            correctIndex = 1
        ),
        QuizQuestion(
            question = "True empathy means:",
            options = listOf("Feeling sorry for someone from a distance", "Stepping into their shoes to try and understand their unique feelings", "Giving them a checklist of chores to fix their mood"),
            correctIndex = 1
        ),
        QuizQuestion(
            question = "If a storyteller asks for your personal advice on a major life decision, you should:",
            options = listOf("Tell them exactly what to do based on your life", "Help them explore their own feelings so they can make their own choice", "Refuse to talk to them anymore"),
            correctIndex = 1
        ),
        QuizQuestion(
            question = "Which of these is a non-judgmental response?",
            options = listOf("'Why did you do that? That was a mistake.'", "'It sounds like you did the best you could in a very difficult situation.'", "'You shouldn't feel that way, it's not a big deal.'"),
            correctIndex = 1
        ),
        QuizQuestion(
            question = "If a storyteller starts talking about a traumatic event and you feel overwhelmed, you should:",
            options = listOf("Hang up or close the chat abruptly without saying anything", "Gently explain that you want them to be safe and help them connect with a professional counselor", "Tell them to stop talking about sad things"),
            correctIndex = 1
        ),
        QuizQuestion(
            question = "A storyteller says, 'I feel like I'm a burden to my family.' You should say:",
            options = listOf("'You are not a burden to me, and your feelings are completely safe and valued here.'", "'I'm sure they don't think that. Try not to think about it.'", "'Maybe you should do more things for them.'"),
            correctIndex = 0
        ),
        QuizQuestion(
            question = "What is the best way to handle your own stress as a listener?",
            options = listOf("Ignore your feelings and keep listening to others non-stop", "Take regular breaks, practice self-care, and set healthy boundaries", "Share the storytellers' secrets with your friends to vent"),
            correctIndex = 1
        ),
        QuizQuestion(
            question = "A storyteller says, 'Everyone is angry with me.' An active listener would clarify by saying:",
            options = listOf("'Why do you think everyone hates you?'", "'It sounds like you are feeling really isolated and feel a lot of tension around you. Is that how it feels?'", "'You're probably overthinking it.'"),
            correctIndex = 1
        ),
        QuizQuestion(
            question = "Why is confidentiality crucial for Storygoers?",
            options = listOf("Because it builds deep trust, making the storyteller feel safe to share their heart", "So that we can sell their stories later", "Confidentiality is actually not important"),
            correctIndex = 0
        )
    )

    fun answerQuizQuestion(selectedOption: Int) {
        _quizSelectedOption.value = selectedOption
    }

    fun nextQuizQuestion(): Boolean {
        val selected = _quizSelectedOption.value ?: return false
        val correct = quizQuestions[_quizQuestionIndex.value].correctIndex
        if (selected == correct) {
            _quizScore.value += 1
        }
        
        _quizSelectedOption.value = null
        if (_quizQuestionIndex.value < quizQuestions.size - 1) {
            _quizQuestionIndex.value += 1
            return false
        } else {
            _quizFinished.value = true
            // If they scored 15 or more out of 20, they qualify and get approved locally!
            if (_quizScore.value >= 15) {
                userProfile.value?.let { profile ->
                    viewModelScope.launch(Dispatchers.IO) {
                        repository.saveUserProfile(profile.copy(isApprovedListener = true))
                    }
                }
            }
            return true
        }
    }

    fun resetQuiz() {
        _quizQuestionIndex.value = 0
        _quizSelectedOption.value = null
        _quizScore.value = 0
        _quizFinished.value = false
    }

    override fun onCleared() {
        super.onCleared()
        ambientSynth.stopPlaying()
        breathingJob?.cancel()
        coldWaterJob?.cancel()
    }
}

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

class MainViewModelFactory(
    private val application: Application,
    private val repository: AppRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
