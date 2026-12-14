package com.example.hsk_app.ui.training

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hsk_app.data.Word
import com.example.hsk_app.data.WordDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TrainingViewModel(private val wordDao: WordDao) : ViewModel() {

    // Список слов для текущей тренировки
    private val _words = MutableStateFlow<List<Word>>(emptyList())
    val words: StateFlow<List<Word>> = _words

    // Текущий индекс слова
    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex

    // Состояние завершения тренировки
    private val _isFinished = MutableStateFlow(false)
    val isFinished: StateFlow<Boolean> = _isFinished

    // Состояние: слова закончились (список пуст)
    private val _isEmpty = MutableStateFlow(false)
    val isEmpty: StateFlow<Boolean> = _isEmpty

    // Счетчики для экрана результатов
    private var _learnedCount = 0
    val learnedCount: Int get() = _learnedCount

    private var _repeatCount = 0
    val repeatCount: Int get() = _repeatCount


    // Загрузка слов при старте тренировки
    fun loadWords(level: Int, userLogin: String) {
        viewModelScope.launch {
            val list = wordDao.getWordsForTraining(level, userLogin)
            _words.value = list
            _currentIndex.value = 0
            _learnedCount = 0
            _repeatCount = 0
            _isFinished.value = false
            _isEmpty.value = list.isEmpty()
        }
    }

    // Пользователь нажал "Знаю"
    fun onKnowClicked() {
        val currentWord = _words.value.getOrNull(_currentIndex.value) ?: return
        viewModelScope.launch {
            wordDao.markAsLearned(currentWord.id)
            _learnedCount++
            nextWord()
        }
    }

    // Пользователь нажал "Повторить"
    fun onRepeatClicked() {
        _repeatCount++
        nextWord()
    }

    // Переход к следующему слову или завершение
    private fun nextWord() {
        if (_currentIndex.value < _words.value.size - 1) {
            _currentIndex.value += 1
        } else {
            _isFinished.value = true
        }
    }
}