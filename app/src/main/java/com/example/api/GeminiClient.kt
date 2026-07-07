package com.example.api

import com.example.BuildConfig
import com.squareup.moshi.Json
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

// --- Request/Response Data Classes for Gemini API ---

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "systemInstruction") val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: Content
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    @Json(name = "candidates") val candidates: List<Candidate>? = null
)

// --- Retrofit Interface ---

interface GeminiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

// --- Gemini Client ---

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val service: GeminiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiService::class.java)
    }

    /**
     * Helper to make a standard Gemini call
     */
    suspend fun generate(prompt: String, systemInstruction: String? = null): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Note: Gemini API Key is missing. Please add your GEMINI_API_KEY in the Secrets panel in AI Studio.\n\nHere is a simulated response:\nBased on your query, here are key points to know. StudyGO AI will connect with the live model once the key is provided in the secrets panel."
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = systemInstruction?.let { Content(parts = listOf(Part(text = it))) }
        )

        return try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "No response received from study assistant. Please try again."
        } catch (e: Exception) {
            "Error connecting to AI study assistant: ${e.localizedMessage}. Please ensure your API key and internet connection are valid."
        }
    }

    // --- High Level AI Features ---

    suspend fun explainTopic(topic: String): String {
        val system = "You are StudyGO AI, a supportive expert teacher. Explain the topic in extremely simple language, step-by-step, with practical real-life examples and 1 practice question at the end."
        return generate("Explain this topic: $topic", system)
    }

    suspend fun solveNumerical(question: String): String {
        val system = "You are StudyGO AI, an expert math and science tutor. Solve the numerical problem step-by-step. Break it down into: 1. Given parameters, 2. Formulas used, 3. Step-by-step calculation, 4. Final highlighted answer."
        return generate("Solve this numerical: $question", system)
    }

    suspend fun checkMistakes(question: String, userAnswer: String): String {
        val system = "You are StudyGO AI, a helpful exam evaluator. Compare the user's answer with the correct solution. Be positive, point out exactly what they did right, what mistakes they made, and give them the corrected step-by-step explanation."
        return generate("Question: $question\nUser's Answer: $userAnswer\nAnalyze and check for mistakes.", system)
    }

    suspend fun generateShortNotes(topic: String): String {
        val system = "You are StudyGO AI. Generate concise, high-yield revision notes for the given topic. Use rich formatting with bullet points, bold keywords, and a 'Pro Tip' or 'Exam Alert' box."
        return generate("Create short revision notes for: $topic", system)
    }

    suspend fun summarizeChapter(chapterText: String): String {
        val system = "You are StudyGO AI, a speed-reading expert. Summarize this chapter text into: 1. High-level Overview (3 sentences), 2. Top 5 Key Takeaways, 3. Summary of concepts."
        return generate("Summarize the following study content:\n$chapterText", system)
    }

    /**
     * Generates parseable flashcards
     * Format: Front | Back (one per line)
     */
    suspend fun generateFlashcards(topic: String): List<Pair<String, String>> {
        val system = "You are StudyGO AI. Generate exactly 5 flashcards for the given topic. You MUST write each flashcard on a new line using the format: 'Front Text | Back Text'. Do not write any other introductory or concluding text. Keep the question/answer short and clear."
        val raw = generate("Create flashcards for: $topic", system)
        if (raw.contains("API Key is missing") || raw.startsWith("Error")) {
            // Simulated flashcards
            return listOf(
                "Photosynthesis" to "The process by which green plants make food using sunlight, water, and CO2.",
                "Mitochondria" to "The powerhouse of the cell, responsible for producing ATP.",
                "Newton's 1st Law" to "An object remains at rest or in uniform motion unless acted on by an external force.",
                "DNA" to "Deoxyribonucleic acid, the molecule carrying genetic instructions.",
                "Osmosis" to "The movement of water molecules from high to low concentration through a semi-permeable membrane."
            )
        }
        val list = mutableListOf<Pair<String, String>>()
        raw.split("\n").forEach { line ->
            if (line.contains("|")) {
                val parts = line.split("|", limit = 2)
                if (parts.size == 2) {
                    val front = parts[0].replace(Regex("^\\d+\\.\\s*"), "").trim()
                    val back = parts[1].trim()
                    if (front.isNotEmpty() && back.isNotEmpty()) {
                        list.add(Pair(front, back))
                    }
                }
            }
        }
        return if (list.isEmpty()) {
            listOf("Default Front" to "Default Back")
        } else list
    }

    /**
     * Generates parseable Quiz questions
     * Format:
     * Question [Q] ... [A] ... [O] OptionA | OptionB | OptionC | OptionD
     */
    suspend fun generateQuiz(subject: String, quizType: String): List<QuizQuestion> {
        val system = when (quizType) {
            "True/False" -> "You are StudyGO AI. Generate exactly 5 True/False questions for $subject. You MUST format each question on a single line exactly like this: [Q] question text [A] True [O] True | False. Do not include introductory text."
            "Short Answer" -> "You are StudyGO AI. Generate exactly 3 short-answer question and answer key pairs for $subject. Format each on a single line exactly like this: [Q] question text [A] sample correct answer. Do not include options."
            else -> "You are StudyGO AI. Generate exactly 5 Multiple Choice Questions for $subject. Format each on a single line exactly like this: [Q] question text [A] correct option text [O] option1 | option2 | option3 | option4. Do not include introductory text. Ensure the correct option [A] is exactly one of the options listed in [O]."
        }

        val raw = generate("Generate a $quizType quiz on subject $subject", system)
        
        // Check if API error/empty
        if (raw.contains("API Key is missing") || raw.startsWith("Error") || !raw.contains("[Q]")) {
            return getSimulatedQuiz(subject, quizType)
        }

        val list = mutableListOf<QuizQuestion>()
        raw.split("\n").forEach { line ->
            if (line.contains("[Q]") && line.contains("[A]")) {
                try {
                    val qStart = line.indexOf("[Q]") + 3
                    val qEnd = line.indexOf("[A]")
                    val question = line.substring(qStart, qEnd).trim()

                    val hasOptions = line.contains("[O]")
                    val answer: String
                    val options: List<String>

                    if (hasOptions) {
                        val aStart = line.indexOf("[A]") + 3
                        val aEnd = line.indexOf("[O]")
                        answer = line.substring(aStart, aEnd).trim()

                        val oStart = line.indexOf("[O]") + 3
                        val optionsRaw = line.substring(oStart).trim()
                        options = optionsRaw.split("|").map { it.trim() }.filter { it.isNotEmpty() }
                    } else {
                        answer = line.substring(line.indexOf("[A]") + 3).trim()
                        options = emptyList()
                    }

                    if (question.isNotEmpty() && answer.isNotEmpty()) {
                        list.add(QuizQuestion(question, answer, options))
                    }
                } catch (e: Exception) {
                    // Skip malformed line
                }
            }
        }

        return if (list.isEmpty()) getSimulatedQuiz(subject, quizType) else list
    }

    private fun getSimulatedQuiz(subject: String, quizType: String): List<QuizQuestion> {
        return when (quizType) {
            "True/False" -> listOf(
                QuizQuestion("Light travels faster than sound.", "True", listOf("True", "False")),
                QuizQuestion("Water boils at 50 degrees Celsius.", "False", listOf("True", "False")),
                QuizQuestion("The sun rises in the east.", "True", listOf("True", "False")),
                QuizQuestion("Humans have 4 lungs.", "False", listOf("True", "False")),
                QuizQuestion("The Great Wall of China is visible from Space with the naked eye.", "False", listOf("True", "False"))
            )
            "Short Answer" -> listOf(
                QuizQuestion("What is the chemical formula of carbon dioxide?", "CO2", emptyList()),
                QuizQuestion("Who wrote 'Romeo and Juliet'?", "William Shakespeare", emptyList()),
                QuizQuestion("What is the primary gas in Earth's atmosphere?", "Nitrogen", emptyList())
            )
            else -> listOf(
                QuizQuestion("What is the value of Pi (to 2 decimal places)?", "3.14", listOf("3.14", "2.71", "1.61", "1.41")),
                QuizQuestion("Which force keeps objects grounded on Earth?", "Gravity", listOf("Gravity", "Friction", "Magnetism", "Centrifugal")),
                QuizQuestion("Which planet is known as the Red Planet?", "Mars", listOf("Mars", "Venus", "Jupiter", "Saturn")),
                QuizQuestion("What is the square root of 144?", "12", listOf("12", "14", "10", "16")),
                QuizQuestion("Which organ filters blood in the human body?", "Kidneys", listOf("Kidneys", "Heart", "Lungs", "Stomach"))
            )
        }
    }
}

data class QuizQuestion(
    val question: String,
    val correctAnswer: String,
    val options: List<String> = emptyList()
)
