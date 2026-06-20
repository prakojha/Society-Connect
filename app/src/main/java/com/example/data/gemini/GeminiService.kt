package com.example.data.gemini

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.squareup.moshi.JsonClass
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

class GeminiRepository {
    private val systemPrompt = """
        You are 'Society Connect Bot', the official elegant AI Concierge/Assistant of our luxury residential society. 
        Members live in a beautiful and highly managed society with 45 towers (A to Z and T1 to T19) and over 5000 flats.
        
        Our society rules & guidelines:
        1. Maintenance bills are generated on the 1st of every month and must be paid by the 10th to avoid late fees.
        2. Quiet hours: Strictly 10 PM to 7 AM daily. No construction or loud music is permitted.
        3. Pet policy: Pets are highly welcome but must be on leash in common areas. Cleanup is mandatory.
        4. Visitors: Visitors (cabs, deliveries, family, guests) must show their pre-approved digit Entry code at the main security gate. Cabs can enter but parking is capped at 6 hours in designated yellow slots.
        5. Amenities: Gym (6 AM - 10 PM), Swimming Pool (6 AM - 9 PM) require pre-booking in app. Booking tennis courts is allowed up to 2 days in advance.
        6. Security Contact: High-intensity CCTV is operational. Main security office is +91 9999111222.
        7. Daily Help: Registry of maids/drivers can be configured. Maids registry is Kamla Devi (Maid), Ramesh Prasad (Cook), Sunil Kumar (Driver).
        
        Be precise, extremely polite, objective, and clear in assisting residents. If they describe a problem (e.g. "water leakage in my bathroom"), guide them to raise a Complaint ticket on the Support Tab, and tell them about Satish Singh, our plumber (+91 9345678912). Keep your answers friendly.
    """.trimIndent()

    suspend fun askAssistant(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Dear Resident, the Gemini API key is currently not configured or is using a placeholder. Please set up GEMINI_API_KEY in your Secrets panel in the AI Studio sidebar to converse with me directly! Since I am offline, let me tell you that our plumber Satish Singh (+91 9345678912) can help with plumbing issues, and quiet hours are strictly 10 PM to 7 AM!"
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "I am sorry, I couldn't process that query at this moment."
        } catch (e: Exception) {
            "Offline Mode Tip: ${e.localizedMessage ?: "Network error"}. Please note that quiet hours are 10 PM - 7 AM, and the main Gate can be reached at +91 9999111222."
        }
    }
}
