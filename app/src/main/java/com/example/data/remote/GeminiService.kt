package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val responseMimeType: String? = null,
    val responseSchema: Map<String, Any>? = null,
    val temperature: Float? = null,
    val topP: Float? = null,
    val topK: Int? = null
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
    @POST("v1beta/models/gemini-2.5-flash:generateContent")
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

class GeminiRecommendationService {
    private val tag = "GeminiRecommendation"

    suspend fun getMovieRecommendations(
        historyTitles: List<String>,
        favoriteTitles: List<String>,
        allAvailableMovies: List<String>
    ): List<String> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(tag, "Gemini API key is not configured or is a placeholder.")
            return emptyList()
        }

        val historyStr = if (historyTitles.isEmpty()) "None" else historyTitles.joinToString(", ")
        val favoritesStr = if (favoriteTitles.isEmpty()) "None" else favoriteTitles.joinToString(", ")
        val catalogStr = allAvailableMovies.joinToString(", ")

        val prompt = """
            You are KACINEMA AI, an expert movie recommendation system.
            Based on the user's Watch History: [$historyStr] and Favorites: [$favoritesStr],
            recommend exactly 3 movie titles from this catalog: [$catalogStr].
            
            Return ONLY a valid JSON string array of the selected movie titles from the catalog.
            Example: ["The Sentinel Frontier", "Cyber Hearts"]
        """.trimIndent()

        val schema = mapOf(
            "type" to "ARRAY",
            "items" to mapOf(
                "type" to "STRING"
            )
        )

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                responseSchema = schema,
                temperature = 0.3f
            ),
            systemInstruction = Content(
                parts = listOf(Part(text = "You are a professional movie recommendation system. Only recommend titles present in the catalog."))
            )
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                Log.d(tag, "Gemini Raw Response: $jsonText")
                // Parse simple JSON list ["title1", "title2"] manually/safely or via Moshi
                val moshiInstance = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
                val listAdapter = moshiInstance.adapter<List<String>>(
                    com.squareup.moshi.Types.newParameterizedType(List::class.java, String::class.java)
                )
                listAdapter.fromJson(jsonText) ?: emptyList()
            } else {
                Log.e(tag, "Gemini responded with empty content.")
                emptyList()
            }
        } catch (e: Exception) {
            Log.e(tag, "Gemini recommendation failed: ${e.message}", e)
            emptyList()
        }
    }

    suspend fun getTrendingPrediction(): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Based on global viewer metrics, Sci-Fi Thrillers and African Neo-Noirs are trending up 45% this week!"
        }

        val prompt = "Predict what movie genres or themes will trend in the next 48 hours across global streaming services. Keep it short (2 sentences max), modern, exciting, and specific."
        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(temperature = 0.7f)
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "Sci-Fi Action and African neo-noirs are seeing a massive surge of over 45% in active engagement!"
        } catch (e: Exception) {
            "Trending high: High-octane sci-fi thrillers and local Nigerian action films are leading views this week!"
        }
    }
}
