package com.example.sociallearningapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sociallearningapp.data.model.Quiz
import com.example.sociallearningapp.data.model.QuizResult
import com.example.sociallearningapp.data.repository.QuizRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class QuizViewModel(
    private val repository: QuizRepository = QuizRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _isStarted = MutableStateFlow(false)
    val isStarted: StateFlow<Boolean> = _isStarted.asStateFlow()

    private val _quiz = MutableStateFlow<Quiz?>(null)
    val quiz: StateFlow<Quiz?> = _quiz.asStateFlow()

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    private val _timeLeft = MutableStateFlow(10)
    val timeLeft: StateFlow<Int> = _timeLeft.asStateFlow()

    private val _chosenAnswers = MutableStateFlow<List<Int>>(emptyList())
    val chosenAnswers: StateFlow<List<Int>> = _chosenAnswers.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _isFinished = MutableStateFlow(false)
    val isFinished: StateFlow<Boolean> = _isFinished.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private var timerJob: Job? = null
    private val _quizHistory = MutableStateFlow<List<QuizResult>>(emptyList())
    val quizHistory: StateFlow<List<QuizResult>> = _quizHistory.asStateFlow()

    init {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            viewModelScope.launch {
                repository.observeQuizResults(uid).collect { results ->
                    _quizHistory.value = results
                }
            }
        }
    }
    init {
        loadQuiz()
    }

    fun loadQuiz() {
        _quiz.value = repository.getSampleQuiz()
        resetState()
    }

    private fun resetState() {
        val q = repository.getSampleQuiz()
        _currentIndex.value = 0
        _score.value = 0
        _chosenAnswers.value = List(q.questions.size) { -1 }
        _isFinished.value = false
        _timeLeft.value = 10
        _isStarted.value = false
    }

    fun startQuiz() {
        _isStarted.value = true
        _timeLeft.value = 10
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timeLeft.value > 0) {
                delay(1000)
                _timeLeft.value -= 1
                if (_timeLeft.value <= 0) handleNoAnswerThenNext()
            }
        }
    }

    private fun handleNoAnswerThenNext() {
        viewModelScope.launch { nextQuestion() }
    }

    fun selectAnswer(selectedIndex: Int) {
        val q = _quiz.value ?: return
        val idx = _currentIndex.value
        val updated = _chosenAnswers.value.toMutableList()
        updated[idx] = selectedIndex
        _chosenAnswers.value = updated

        val question = q.questions.getOrNull(idx) ?: return
        if (selectedIndex == question.correctIndex) _score.value += 1

        viewModelScope.launch {
            timerJob?.cancel()
            delay(600)
            nextQuestion()
            startTimer()
        }
    }

    private fun nextQuestion() {
        val q = _quiz.value ?: return
        val next = _currentIndex.value + 1
        if (next >= q.questions.size) finishQuiz()
        else {
            _currentIndex.value = next
            _timeLeft.value = 10
        }
    }

    private fun finishQuiz() {
        timerJob?.cancel()
        _isFinished.value = true
        saveResult()
    }

    private fun saveResult() {
        val uid = auth.currentUser?.uid ?: return
        val q = _quiz.value ?: return
        val result = QuizResult(
            quizId = q.id,
            score = _score.value,
            total = q.questions.size,
            timestamp = System.currentTimeMillis(),
            chosenAnswers = _chosenAnswers.value
        )
        _loading.value = true
        viewModelScope.launch {
            repository.saveQuizResult(uid, result)
            _loading.value = false
        }
    }

    fun retry() {
        _isStarted.value = false
        _isFinished.value = false
        loadQuiz()
    }

    suspend fun getHistory(): Result<List<QuizResult>> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("User not logged in"))
        return repository.fetchQuizResults(uid)
    }
}
