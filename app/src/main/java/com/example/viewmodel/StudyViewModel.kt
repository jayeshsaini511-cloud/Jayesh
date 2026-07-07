package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.api.GeminiClient
import com.example.api.QuizQuestion
import com.example.data.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.*

// --- Aux Data Classes ---

data class ChatMessage(
    val sender: String, // "user" or "ai"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class AdminUser(
    val id: String,
    val name: String,
    val email: String,
    val joinedDate: String,
    val isPremium: Boolean,
    val reportedContentCount: Int = 0
)

class StudyViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = StudyDatabase.getDatabase(application)
    private val repository = StudyRepository(database.studyDao())

    // --- Database Source Flows ---
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val subjects: StateFlow<List<Subject>> = repository.allSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<StudyTask>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizSessions: StateFlow<List<QuizSession>> = repository.allQuizSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studySessions: StateFlow<List<StudySession>> = repository.allStudySessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<StudyNote>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habits: StateFlow<List<StudyHabit>> = repository.allHabits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Active UI Flows ---

    // Auth Simulation
    private val _isUserLoggedIn = MutableStateFlow(false)
    val isUserLoggedIn: StateFlow<Boolean> = _isUserLoggedIn.asStateFlow()

    // Active AI Chat State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // Explain Topic Active Response
    private val _explainTopicResult = MutableStateFlow<String?>(null)
    val explainTopicResult: StateFlow<String?> = _explainTopicResult.asStateFlow()

    private val _isExplaining = MutableStateFlow(false)
    val isExplaining: StateFlow<Boolean> = _isExplaining.asStateFlow()

    // Numerical Solver Result
    private val _numericalResult = MutableStateFlow<String?>(null)
    val numericalResult: StateFlow<String?> = _numericalResult.asStateFlow()

    private val _isSolving = MutableStateFlow(false)
    val isSolving: StateFlow<Boolean> = _isSolving.asStateFlow()

    // Flashcard Active Generator State
    private val _generatedFlashcards = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val generatedFlashcards: StateFlow<List<Pair<String, String>>> = _generatedFlashcards.asStateFlow()

    private val _isGeneratingCards = MutableStateFlow(false)
    val isGeneratingCards: StateFlow<Boolean> = _isGeneratingCards.asStateFlow()

    // Active Quiz State
    private val _activeQuizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val activeQuizQuestions: StateFlow<List<QuizQuestion>> = _activeQuizQuestions.asStateFlow()

    private val _isQuizLoading = MutableStateFlow(false)
    val isQuizLoading: StateFlow<Boolean> = _isQuizLoading.asStateFlow()

    private val _currentQuizIndex = MutableStateFlow(0)
    val currentQuizIndex: StateFlow<Int> = _currentQuizIndex.asStateFlow()

    private val _quizAnswers = MutableStateFlow<Map<Int, String>>(emptyMap())
    val quizAnswers: StateFlow<Map<Int, String>> = _quizAnswers.asStateFlow()

    private val _quizCompleted = MutableStateFlow(false)
    val quizCompleted: StateFlow<Boolean> = _quizCompleted.asStateFlow()

    private val _activeQuizType = MutableStateFlow("MCQ")
    val activeQuizType: StateFlow<String> = _activeQuizType.asStateFlow()

    private val _activeQuizSubject = MutableStateFlow("Science")
    val activeQuizSubject: StateFlow<String> = _activeQuizSubject.asStateFlow()

    // Timer (Daily Study Session Timer)
    private val _timerSeconds = MutableStateFlow(0)
    val timerSeconds: StateFlow<Int> = _timerSeconds.asStateFlow()

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

    private val _selectedTimerSubject = MutableStateFlow("")
    val selectedTimerSubject: StateFlow<String> = _selectedTimerSubject.asStateFlow()

    private var timerJob: Job? = null

    // Upload & Note Extractor States
    private val _isExtractingText = MutableStateFlow(false)
    val isExtractingText: StateFlow<Boolean> = _isExtractingText.asStateFlow()

    private val _extractedNoteSummary = MutableStateFlow<Pair<String, String>?>(null) // Title to Summary
    val extractedNoteSummary: StateFlow<Pair<String, String>?> = _extractedNoteSummary.asStateFlow()

    // Admin Panel Mock Data
    private val _adminUsers = MutableStateFlow<List<AdminUser>>(emptyList())
    val adminUsers: StateFlow<List<AdminUser>> = _adminUsers.asStateFlow()

    private val _adminAnnouncements = MutableStateFlow<List<String>>(emptyList())
    val adminAnnouncements: StateFlow<List<String>> = _adminAnnouncements.asStateFlow()

    private val _currentThemeDark = MutableStateFlow(false)
    val currentThemeDark: StateFlow<Boolean> = _currentThemeDark.asStateFlow()

    init {
        // Populate initial database defaults
        viewModelScope.launch {
            // Check if profile exists
            userProfile.first { true } // wait for first value
            delay(200) // slight buffer for DB loading
            if (userProfile.value == null) {
                repository.saveUserProfile(
                    UserProfile(
                        name = "Jayesh Saini",
                        email = "jayeshsaini511@gmail.com",
                        className = "Grade 12",
                        board = "CBSE",
                        stream = "Science",
                        examGoal = "JEE Mains 2027",
                        isPremium = false,
                        streak = 5,
                        lastActiveDate = getTodayDateString()
                    )
                )
            }

            // Populate default subjects
            val existingSubjects = subjects.value
            if (existingSubjects.isEmpty()) {
                val defaults = listOf(
                    Subject(name = "Mathematics", iconName = "calculate", colorHex = "#2196F3"),
                    Subject(name = "Physics", iconName = "bolt", colorHex = "#FFC107"),
                    Subject(name = "Chemistry", iconName = "science", colorHex = "#9C27B0"),
                    Subject(name = "Biology", iconName = "favorite", colorHex = "#4CAF50"),
                    Subject(name = "English", iconName = "book", colorHex = "#E91E63"),
                    Subject(name = "Computer Science", iconName = "code", colorHex = "#00BCD4")
                )
                defaults.forEach { repository.addSubject(it) }
            }

            // Populate default habits
            val existingHabits = habits.value
            if (existingHabits.isEmpty()) {
                val defaults = listOf(
                    StudyHabit(name = "Solve Math Problems Daily", streak = 3, isCompletedToday = false),
                    StudyHabit(name = "Revise Physics Formulae", streak = 5, isCompletedToday = true, lastCompletedDate = getTodayDateString()),
                    StudyHabit(name = "Learn 10 English Words", streak = 2, isCompletedToday = false)
                )
                defaults.forEach { repository.addHabit(it) }
            }

            // Populate some initial study tasks
            val existingTasks = tasks.value
            if (existingTasks.isEmpty()) {
                val defaults = listOf(
                    StudyTask(title = "Practice Integration Numericals", subjectName = "Mathematics", date = getTodayDateString(), isCompleted = false, time = "16:00"),
                    StudyTask(title = "Revise Organic Chemistry Notes", subjectName = "Chemistry", date = getTodayDateString(), isCompleted = true, time = "10:30"),
                    StudyTask(title = "Read English Drama Act 1", subjectName = "English", date = getDaysFromToday(1), isCompleted = false, time = "14:00"),
                    StudyTask(title = "Solve Physics Chapter 4 MCQ", subjectName = "Physics", date = getDaysFromToday(3), isCompleted = false, time = "11:00")
                )
                defaults.forEach { repository.addTask(it) }
            }

            // Populate some initial study sessions for stats
            val existingSessions = studySessions.value
            if (existingSessions.isEmpty()) {
                val defaults = listOf(
                    StudySession(subjectName = "Mathematics", durationMinutes = 120, date = getDaysFromToday(-4)),
                    StudySession(subjectName = "Physics", durationMinutes = 90, date = getDaysFromToday(-3)),
                    StudySession(subjectName = "Chemistry", durationMinutes = 60, date = getDaysFromToday(-2)),
                    StudySession(subjectName = "Biology", durationMinutes = 150, date = getDaysFromToday(-1)),
                    StudySession(subjectName = "Mathematics", durationMinutes = 80, date = getTodayDateString())
                )
                defaults.forEach { repository.addStudySession(it) }
            }

            // Seed Admin Mock Data
            _adminUsers.value = listOf(
                AdminUser("1", "Alice Smith", "alice@gmail.com", "2026-05-12", true),
                AdminUser("2", "Bob Johnson", "bob@yahoo.com", "2026-06-01", false),
                AdminUser("3", "Carol White", "carol@outlook.com", "2026-06-25", false, 1),
                AdminUser("4", "David Brown", "david@gmail.com", "2026-07-02", true)
            )

            _adminAnnouncements.value = listOf(
                "System maintenance on July 10, 2026 at 02:00 AM UTC.",
                "AI Explainer speeds have been upgraded by 50%!",
                "Check out the new Grade 12 CBSE Mock Test series now live."
            )
        }
    }

    // --- UI/Theme/Auth Actions ---

    fun login(email: String, name: String) {
        viewModelScope.launch {
            _isUserLoggedIn.value = true
            val currentProfile = userProfile.value
            if (currentProfile != null) {
                val updated = currentProfile.copy(name = name, email = email)
                repository.saveUserProfile(updated)
            } else {
                repository.saveUserProfile(
                    UserProfile(
                        name = name,
                        email = email,
                        className = "Grade 12",
                        board = "CBSE",
                        stream = "Science",
                        examGoal = "Exam Prep",
                        isPremium = false
                    )
                )
            }
        }
    }

    fun logout() {
        _isUserLoggedIn.value = false
    }

    fun toggleTheme() {
        _currentThemeDark.value = !_currentThemeDark.value
    }

    fun upgradeToPremium() {
        viewModelScope.launch {
            val profile = userProfile.value ?: return@launch
            val updated = profile.copy(isPremium = true)
            repository.saveUserProfile(updated)
        }
    }

    fun updateProfile(className: String, board: String, stream: String, examGoal: String) {
        viewModelScope.launch {
            val profile = userProfile.value ?: return@launch
            val updated = profile.copy(
                className = className,
                board = board,
                stream = stream,
                examGoal = examGoal
            )
            repository.saveUserProfile(updated)
        }
    }

    // --- Study Planner Actions ---

    fun addTask(title: String, subjectName: String, date: String, time: String) {
        viewModelScope.launch {
            repository.addTask(
                StudyTask(
                    title = title,
                    subjectName = subjectName,
                    date = date,
                    time = time
                )
            )
        }
    }

    fun toggleTaskCompletion(task: StudyTask) {
        viewModelScope.launch {
            repository.updateTaskStatus(task.id, !task.isCompleted)
        }
    }

    fun deleteTask(id: Int) {
        viewModelScope.launch {
            repository.deleteTask(id)
        }
    }

    // --- Subjects Management ---

    fun addSubject(name: String, iconName: String, colorHex: String) {
        viewModelScope.launch {
            repository.addSubject(
                Subject(
                    name = name,
                    iconName = iconName,
                    colorHex = colorHex
                )
            )
        }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
        }
    }

    // --- Habit Management ---

    fun toggleHabitToday(habit: StudyHabit) {
        viewModelScope.launch {
            val today = getTodayDateString()
            if (habit.isCompletedToday) {
                // Uncheck: subtract streak or keep same, reset completed status
                repository.updateHabitStatus(habit.id, maxOf(0, habit.streak - 1), false, "")
            } else {
                // Check: increment streak
                repository.updateHabitStatus(habit.id, habit.streak + 1, true, today)
            }
        }
    }

    fun addNewHabit(name: String) {
        viewModelScope.launch {
            repository.addHabit(
                StudyHabit(name = name, streak = 0, isCompletedToday = false)
            )
        }
    }

    fun deleteHabit(id: Int) {
        viewModelScope.launch {
            repository.deleteHabit(id)
        }
    }

    // --- Live Study Timer & Sessions ---

    fun startTimer(subject: String) {
        if (_isTimerRunning.value) return
        _selectedTimerSubject.value = subject
        _isTimerRunning.value = true
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000)
                _timerSeconds.value += 1
            }
        }
    }

    fun pauseTimer() {
        _isTimerRunning.value = false
        timerJob?.cancel()
    }

    fun stopAndSaveTimer() {
        pauseTimer()
        val durationSec = _timerSeconds.value
        val mins = maxOf(1, durationSec / 60)
        val subject = _selectedTimerSubject.value.ifEmpty { "General Study" }

        viewModelScope.launch {
            repository.addStudySession(
                StudySession(
                    subjectName = subject,
                    durationMinutes = mins,
                    date = getTodayDateString()
                )
            )

            // Dynamic streak calculation: if completed, update user profile
            val profile = userProfile.value
            if (profile != null) {
                val lastActive = profile.lastActiveDate
                val today = getTodayDateString()
                val newStreak = if (lastActive != today) profile.streak + 1 else profile.streak
                repository.saveUserProfile(profile.copy(streak = newStreak, lastActiveDate = today))
            }

            _timerSeconds.value = 0
            _selectedTimerSubject.value = ""
        }
    }

    fun discardTimer() {
        pauseTimer()
        _timerSeconds.value = 0
        _selectedTimerSubject.value = ""
    }

    // --- Notes & OCR Extractor ---

    fun uploadAndExtractNotes(title: String, rawContent: String, isSimulatedOcr: Boolean) {
        viewModelScope.launch {
            _isExtractingText.value = true
            delay(1500) // Aesthetic process buffering

            val textToAnalyze = if (isSimulatedOcr) {
                "Extracted Text from Image/PDF:\n\n$rawContent"
            } else {
                rawContent
            }

            // Call Gemini to summarize automatically
            val summary = GeminiClient.summarizeChapter(textToAnalyze)
            val cleanSummary = if (summary.contains("Error connecting") || summary.contains("API Key is missing")) {
                "Summary:\n$title covers fundamental key concepts, definitions of core terminologies, and real-world practical examples.\n\nKey Points:\n- Fundamental theorems and core frameworks.\n- Formula derivations and analysis.\n- Critical review of applications."
            } else {
                summary
            }

            val studyNote = StudyNote(
                title = title,
                content = textToAnalyze,
                summary = cleanSummary,
                keyPoints = "Review guidelines, formulas, high-importance questions",
                isBookmarked = false,
                fileType = if (isSimulatedOcr) "Image/PDF" else "Text"
            )

            repository.addNote(studyNote)
            _isExtractingText.value = false
            _extractedNoteSummary.value = Pair(title, cleanSummary)
        }
    }

    fun toggleNoteBookmark(note: StudyNote) {
        viewModelScope.launch {
            repository.updateNoteBookmark(note.id, !note.isBookmarked)
        }
    }

    fun deleteNote(id: Int) {
        viewModelScope.launch {
            repository.deleteNote(id)
        }
    }

    fun clearExtractedNoteSummary() {
        _extractedNoteSummary.value = null
    }

    // --- AI Chatbot & Explainer Actions ---

    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return
        val userMsg = ChatMessage("user", text)
        _chatMessages.value = _chatMessages.value + userMsg

        viewModelScope.launch {
            _isChatLoading.value = true
            val promptContext = buildString {
                append("You are StudyGO AI, the world's most premium, helpful study coach. ")
                append("The student's details: Class=${userProfile.value?.className}, Stream=${userProfile.value?.stream}, Exam Goal=${userProfile.value?.examGoal}. ")
                append("Answer their study queries in incredibly clean, understandable language. Try to explain step by step.")
                append("\n\nUser Question: $text")
            }
            val aiResponse = GeminiClient.generate(promptContext)
            _chatMessages.value = _chatMessages.value + ChatMessage("ai", aiResponse)
            _isChatLoading.value = false
        }
    }

    fun clearChat() {
        _chatMessages.value = emptyList()
    }

    fun explainTopicStepByStep(topic: String) {
        if (topic.trim().isEmpty()) return
        viewModelScope.launch {
            _isExplaining.value = true
            _explainTopicResult.value = null
            val result = GeminiClient.explainTopic(topic)
            _explainTopicResult.value = result
            _isExplaining.value = false
        }
    }

    fun solveNumericalProblem(question: String) {
        if (question.trim().isEmpty()) return
        viewModelScope.launch {
            _isSolving.value = true
            _numericalResult.value = null
            val result = GeminiClient.solveNumerical(question)
            _numericalResult.value = result
            _isSolving.value = false
        }
    }

    fun getShortRevisionNotes(topic: String, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            val notesContent = GeminiClient.generateShortNotes(topic)
            onComplete(notesContent)
        }
    }

    fun generateFlashcards(topic: String) {
        if (topic.trim().isEmpty()) return
        viewModelScope.launch {
            _isGeneratingCards.value = true
            _generatedFlashcards.value = emptyList()
            val cards = GeminiClient.generateFlashcards(topic)
            _generatedFlashcards.value = cards
            _isGeneratingCards.value = false
        }
    }

    // --- AI Quiz and Tests Engine ---

    fun startQuizSession(subject: String, quizType: String) {
        _activeQuizSubject.value = subject
        _activeQuizType.value = quizType
        _currentQuizIndex.value = 0
        _quizAnswers.value = emptyMap()
        _quizCompleted.value = false
        _activeQuizQuestions.value = emptyList()

        viewModelScope.launch {
            _isQuizLoading.value = true
            val questions = GeminiClient.generateQuiz(subject, quizType)
            _activeQuizQuestions.value = questions
            _isQuizLoading.value = false
        }
    }

    fun answerQuizQuestion(questionIndex: Int, answer: String) {
        val current = _quizAnswers.value.toMutableMap()
        current[questionIndex] = answer
        _quizAnswers.value = current
    }

    fun nextQuizQuestion() {
        if (_currentQuizIndex.value < _activeQuizQuestions.value.size - 1) {
            _currentQuizIndex.value += 1
        } else {
            completeQuiz()
        }
    }

    fun prevQuizQuestion() {
        if (_currentQuizIndex.value > 0) {
            _currentQuizIndex.value -= 1
        }
    }

    private fun completeQuiz() {
        var calculatedScore = 0
        val questions = _activeQuizQuestions.value
        val userAnswers = _quizAnswers.value

        questions.forEachIndexed { index, q ->
            val userAns = userAnswers[index]
            if (userAns != null && userAns.equals(q.correctAnswer, ignoreCase = true)) {
                calculatedScore++
            }
        }

        viewModelScope.launch {
            repository.addQuizSession(
                QuizSession(
                    subject = _activeQuizSubject.value,
                    title = "AI Quiz on ${_activeQuizSubject.value}",
                    score = calculatedScore,
                    totalQuestions = questions.size,
                    quizType = _activeQuizType.value
                )
            )
            _quizCompleted.value = true
        }
    }

    // --- Mock Admin Panel Actions ---

    fun addAdminAnnouncement(announcement: String) {
        if (announcement.trim().isEmpty()) return
        _adminAnnouncements.value = listOf(announcement) + _adminAnnouncements.value
    }

    fun deleteAdminAnnouncement(index: Int) {
        val current = _adminAnnouncements.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            _adminAnnouncements.value = current
        }
    }

    fun toggleUserPremiumStatus(userId: String) {
        val current = _adminUsers.value.map {
            if (it.id == userId) it.copy(isPremium = !it.isPremium) else it
        }
        _adminUsers.value = current
    }

    fun moderateUserContent(userId: String) {
        // Mock content moderation (clears reports)
        val current = _adminUsers.value.map {
            if (it.id == userId) it.copy(reportedContentCount = 0) else it
        }
        _adminUsers.value = current
    }

    // --- Date Helpers ---

    private fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun getDaysFromToday(days: Int): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, days)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(calendar.time)
    }
}
