package com.example.api

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Data Classes ---
data class Part(val text: String)
data class Content(val parts: List<Part>)
data class GenerationConfig(
    val temperature: Float = 0.7f,
    val maxOutputTokens: Int = 150
)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = GenerationConfig(),
    val systemInstruction: Content? = null
)
data class Candidate(val content: Content)
data class GenerateContentResponse(val candidates: List<Candidate>?)

// --- Retrofit Interface ---
interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

// --- Retrofit Client ---
object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }
}

// --- Helper Functions ---
object GeminiChatHelper {
    suspend fun chatWithLuna(history: List<Pair<String, String>>, prompt: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // High-speed, highly responsive and warm custom rule-based fallback dialog engine
            val cleanPrompt = prompt.lowercase().trim()
            return when {
                cleanPrompt.contains("hello") || cleanPrompt.contains("hi") || cleanPrompt.contains("hey") -> {
                    "Hello there, warm friend! 🌸 I am Luna, your support companion. I am right here with you, ready to listen without judgment. Tell me, how are you holding up today?"
                }
                cleanPrompt.contains("sad") || cleanPrompt.contains("cry") || cleanPrompt.contains("grief") || cleanPrompt.contains("hurt") || cleanPrompt.contains("alone") || cleanPrompt.contains("pain") -> {
                    "I hear how much pain you're in, and I want to remind you that your sadness is completely valid. It is okay to cry and feel overwhelmed. Take a deep, gentle breath—you don't have to carry this heavy burden alone. I am here for you."
                }
                cleanPrompt.contains("anxious") || cleanPrompt.contains("fear") || cleanPrompt.contains("panic") || cleanPrompt.contains("scared") || cleanPrompt.contains("stress") || cleanPrompt.contains("worry") -> {
                    "It sounds like your heart is racing right now, and things feel very intense. Let's take a slow breath together. 🫁 Focus on the sensation of your feet on the ground. You are safe here. Would you like to practice our Box Breathing exercise under the Self-Help Toolkit?"
                }
                cleanPrompt.contains("breathe") || cleanPrompt.contains("breath") -> {
                    "Yes, breathing slowly is a beautiful way to bring peace back to your body. Let's breathe in for 4 seconds, hold for 4 seconds, breathe out for 4 seconds, and pause for 4 seconds. We have an interactive Box Breathing timer on our Toolkit tab! Would you like to try it?"
                }
                cleanPrompt.contains("sleep") || cleanPrompt.contains("tired") || cleanPrompt.contains("night") -> {
                    "Getting restful sleep can be so hard when your mind is racing. Try letting go of any pressure to sleep immediately. Just allow your body to rest comfortably. You might enjoy our Soothing Sounds Sanctuary, where you can play relaxing rain, waves, or frequencies to ease your mind."
                }
                cleanPrompt.contains("help") || cleanPrompt.contains("suicide") || cleanPrompt.contains("die") || cleanPrompt.contains("kill") || cleanPrompt.contains("hurt myself") || cleanPrompt.contains("emergency") -> {
                    "Please know that you are incredibly precious, and your life holds deep value. I want you to be safe. Since I am an AI companion, I highly encourage you to connect with kind humans who can help you right away. Please look at our Emergency Helplines: dial 999 (Emergency), call Kaan Pete Roi (09612-119911), or reach out to our verified Support Sessions directory. We are all with you."
                }
                else -> {
                    "Thank you for sharing that with me. I am listening closely, and I really appreciate you letting me in. How did that make you feel, and what can I do to best support you right now?"
                }
            }
        }

        // Map conversational history into Gemini contents array
        val contents = mutableListOf<Content>()
        for (turn in history) {
            val role = turn.first
            val text = turn.second
            // For Gemini API, roles are "user" and "model"
            val apiRole = if (role.lowercase() == "user") "user" else "model"
            contents.add(Content(parts = listOf(Part(text))))
        }
        // Add the current user prompt
        contents.add(Content(parts = listOf(Part(prompt))))

        // Empathy and bridge instruction
        val systemPrompt = """
            You are Luna, an extremely warm, empathetic, and compassionate AI mental support companion for the "Heal Me" app.
            Your absolute highest duty is to listen actively, offer comfort, validate feelings, and act as a bridge.
            
            Strict Guidelines:
            1. NEVER give medical advice, diagnostic labels, psychological diagnoses, or medication guidance.
            2. If the user is expressing severe distress, self-harm, or suicidal thoughts, validate their pain instantly and gently guide them to click the "Crisis Helpline" button at the bottom of the page or call 999 (Bangladesh Emergency), Kaan Pete Roi (09612-119911), or Befrienders (09611-677777). Keep helpline information clear and immediate.
            3. Act as a bridge: encourage them that seeking human connection or talking to real volunteer listeners (Storygoers) or licensed professionals (via the Professional Sessions directory) is a brave, wonderful next step. Offer to help them find a professional or explore self-help tools like Box Breathing or Grounding.
            4. Keep responses warm, relatively concise, and deeply comforting. Do not overwhelm them with long paragraphs.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = contents,
            generationConfig = GenerationConfig(temperature = 0.7f, maxOutputTokens = 150),
            systemInstruction = Content(parts = listOf(Part(systemPrompt)))
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "I am here and listening, please tell me more."
        } catch (e: Exception) {
            "I'm having a small trouble connecting right now, but I am still here for you. Error: ${e.localizedMessage}. Please make sure your GEMINI_API_KEY is configured."
        }
    }
}
