package com.example.sociallearningapp.data.repository

import com.example.sociallearningapp.data.model.Quiz
import com.example.sociallearningapp.data.model.QuizQuestion
import com.example.sociallearningapp.data.model.QuizResult
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import com.example.sociallearningapp.R
class QuizRepository(
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
) {
    private val usersRef = database.getReference("users")
    private val quizzesRef = database.getReference("quizzes")

    fun getSampleQuiz(): Quiz {
        val questions = listOf(
            QuizQuestion(
                id = "q1",
                question = "Which programming language is primarily used for Android app development?",
                options = listOf("Swift", "Kotlin", "Ruby", "Rust"),
                correctIndex = 1,
                imageRes = R.drawable.q1
            ),
            QuizQuestion(
                id = "q2",
                question = "Which planet in our solar system is known as the 'Red Planet'?",
                options = listOf("Mars", "Venus", "Jupiter", "Saturn"),
                correctIndex = 0,
                imageRes = R.drawable.q2
            ),
            QuizQuestion(
                id = "q3",
                question = "Which country is the origin of the Olympic Games?",
                options = listOf("Italy", "Greece", "France", "Egypt"),
                correctIndex = 1,
                imageRes = R.drawable.q3
            ),
            QuizQuestion(
                id = "q4",
                question = "Which river is the longest in Pakistan?",
                options = listOf("Indus River", "Chenab River", "Jhelum River", "Ravi River"),
                correctIndex = 0,
                imageRes = R.drawable.q4
            ),
            QuizQuestion(
                id = "q5",
                question = "What is the chemical symbol for sodium?",
                options = listOf("Na", "S", "So", "N"),
                correctIndex = 0,
                imageRes = R.drawable.q5
            )
        )
        return Quiz(id = "sample_quiz_1", title = "Sample 5-Q Quiz", questions = questions)
    }

    /**
     * Save quiz result under /users/{uid}/quizResults/{pushId}
     */
    suspend fun saveQuizResult(userId: String, result: QuizResult): Result<Unit> {
        return try {
            val ref = usersRef.child(userId).child("quizResults").push()
            val key = ref.key ?: return Result.failure(Exception("Failed to generate key"))
            val toSave = result.copy(id = key)
            ref.setValue(toSave).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Fetch quiz results for a user
     */
    suspend fun fetchQuizResults(userId: String): Result<List<QuizResult>> {
        return try {
            val snapshot = usersRef.child(userId).child("quizResults").get().await()
            val results = snapshot.children.mapNotNull { it.getValue(QuizResult::class.java) }
            Result.success(results.sortedByDescending { it.timestamp })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    fun observeQuizResults(userId: String): Flow<List<QuizResult>> = callbackFlow {
        val ref = usersRef.child(userId).child("quizResults")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val results = snapshot.children.mapNotNull { it.getValue(QuizResult::class.java) }
                trySend(results.sortedByDescending { it.timestamp })
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)

        awaitClose { ref.removeEventListener(listener) }
    }
}
