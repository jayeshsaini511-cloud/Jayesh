package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- Entities ---

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val email: String,
    val className: String,
    val board: String,
    val stream: String,
    val examGoal: String,
    val isPremium: Boolean = false,
    val streak: Int = 0,
    val lastActiveDate: String = ""
)

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val iconName: String,
    val colorHex: String
)

@Entity(tableName = "study_tasks")
data class StudyTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subjectName: String,
    val date: String, // YYYY-MM-DD
    val isCompleted: Boolean = false,
    val time: String = "" // HH:MM
)

@Entity(tableName = "quiz_sessions")
data class QuizSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val title: String,
    val score: Int,
    val totalQuestions: Int,
    val date: Long = System.currentTimeMillis(),
    val isMockTest: Boolean = false,
    val quizType: String = "MCQ" // MCQ, True/False, Short
)

@Entity(tableName = "study_sessions")
data class StudySession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectName: String,
    val durationMinutes: Int,
    val date: String // YYYY-MM-DD
)

@Entity(tableName = "study_notes")
data class StudyNote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val summary: String = "",
    val keyPoints: String = "", // Comma-separated or bullet points
    val isBookmarked: Boolean = false,
    val dateAdded: Long = System.currentTimeMillis(),
    val fileType: String = "Text" // Text, PDF, Image
)

@Entity(tableName = "study_habits")
data class StudyHabit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val streak: Int = 0,
    val isCompletedToday: Boolean = false,
    val lastCompletedDate: String = "" // YYYY-MM-DD
)

// --- DAO ---

@Dao
interface StudyDao {
    // Profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    // Subjects
    @Query("SELECT * FROM subjects ORDER BY name ASC")
    fun getAllSubjects(): Flow<List<Subject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: Subject)

    @Delete
    suspend fun deleteSubject(subject: Subject)

    // Study Tasks
    @Query("SELECT * FROM study_tasks ORDER BY date ASC, time ASC")
    fun getAllTasks(): Flow<List<StudyTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: StudyTask)

    @Query("UPDATE study_tasks SET isCompleted = :completed WHERE id = :id")
    suspend fun updateTaskStatus(id: Int, completed: Boolean)

    @Query("DELETE FROM study_tasks WHERE id = :id")
    suspend fun deleteTask(id: Int)

    // Quiz Sessions
    @Query("SELECT * FROM quiz_sessions ORDER BY date DESC")
    fun getAllQuizSessions(): Flow<List<QuizSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizSession(session: QuizSession)

    // Study Sessions
    @Query("SELECT * FROM study_sessions ORDER BY date DESC")
    fun getAllStudySessions(): Flow<List<StudySession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudySession(session: StudySession)

    // Study Notes
    @Query("SELECT * FROM study_notes ORDER BY dateAdded DESC")
    fun getAllNotes(): Flow<List<StudyNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: StudyNote)

    @Query("UPDATE study_notes SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun updateNoteBookmark(id: Int, bookmarked: Boolean)

    @Query("DELETE FROM study_notes WHERE id = :id")
    suspend fun deleteNote(id: Int)

    // Habits
    @Query("SELECT * FROM study_habits")
    fun getAllHabits(): Flow<List<StudyHabit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: StudyHabit)

    @Query("UPDATE study_habits SET streak = :streak, isCompletedToday = :completed, lastCompletedDate = :date WHERE id = :id")
    suspend fun updateHabitStatus(id: Int, streak: Int, completed: Boolean, date: String)

    @Query("DELETE FROM study_habits WHERE id = :id")
    suspend fun deleteHabit(id: Int)
}

// --- Database ---

@Database(
    entities = [
        UserProfile::class,
        Subject::class,
        StudyTask::class,
        QuizSession::class,
        StudySession::class,
        StudyNote::class,
        StudyHabit::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StudyDatabase : RoomDatabase() {
    abstract fun studyDao(): StudyDao

    companion object {
        @Volatile
        private var INSTANCE: StudyDatabase? = null

        fun getDatabase(context: Context): StudyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudyDatabase::class.java,
                    "study_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// --- Repository ---

class StudyRepository(private val studyDao: StudyDao) {
    val userProfile: Flow<UserProfile?> = studyDao.getUserProfile()
    val allSubjects: Flow<List<Subject>> = studyDao.getAllSubjects()
    val allTasks: Flow<List<StudyTask>> = studyDao.getAllTasks()
    val allQuizSessions: Flow<List<QuizSession>> = studyDao.getAllQuizSessions()
    val allStudySessions: Flow<List<StudySession>> = studyDao.getAllStudySessions()
    val allNotes: Flow<List<StudyNote>> = studyDao.getAllNotes()
    val allHabits: Flow<List<StudyHabit>> = studyDao.getAllHabits()

    suspend fun saveUserProfile(profile: UserProfile) {
        studyDao.insertUserProfile(profile)
    }

    suspend fun addSubject(subject: Subject) {
        studyDao.insertSubject(subject)
    }

    suspend fun deleteSubject(subject: Subject) {
        studyDao.deleteSubject(subject)
    }

    suspend fun addTask(task: StudyTask) {
        studyDao.insertTask(task)
    }

    suspend fun updateTaskStatus(id: Int, completed: Boolean) {
        studyDao.updateTaskStatus(id, completed)
    }

    suspend fun deleteTask(id: Int) {
        studyDao.deleteTask(id)
    }

    suspend fun addQuizSession(session: QuizSession) {
        studyDao.insertQuizSession(session)
    }

    suspend fun addStudySession(session: StudySession) {
        studyDao.insertStudySession(session)
    }

    suspend fun addNote(note: StudyNote) {
        studyDao.insertNote(note)
    }

    suspend fun updateNoteBookmark(id: Int, bookmarked: Boolean) {
        studyDao.updateNoteBookmark(id, bookmarked)
    }

    suspend fun deleteNote(id: Int) {
        studyDao.deleteNote(id)
    }

    suspend fun addHabit(habit: StudyHabit) {
        studyDao.insertHabit(habit)
    }

    suspend fun updateHabitStatus(id: Int, streak: Int, completed: Boolean, date: String) {
        studyDao.updateHabitStatus(id, streak, completed, date)
    }

    suspend fun deleteHabit(id: Int) {
        studyDao.deleteHabit(id)
    }
}
