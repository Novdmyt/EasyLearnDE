package com.example.easylearn.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.easylearn.dictionaryword.DictionaryRepository
import com.example.easylearn.dictionaryword.DictionaryWord
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.ceil

class DictionaryViewModel(
    private val repository: DictionaryRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // null — все слова
    // true — выученные
    // false — ещё не выученные
    private val _learnedFilter = MutableStateFlow<Boolean?>(null)
    val learnedFilter: StateFlow<Boolean?> = _learnedFilter.asStateFlow()

    // Все слова
    val allWords: StateFlow<List<DictionaryWord>> =
        repository.allWords.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Время проверки очереди повторения
    private val _reviewTime = MutableStateFlow(System.currentTimeMillis())

    // Слова, которые пора повторять
    @OptIn(ExperimentalCoroutinesApi::class)
    val reviewWords: StateFlow<List<DictionaryWord>> =
        _reviewTime
            .flatMapLatest { currentTime ->
                repository.getWordsForReview(currentTime)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    // Количество слов для повторения
    val reviewCount: StateFlow<Int> =
        reviewWords
            .map { words -> words.size }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0
            )

    // Поиск и фильтрация слов
    val displayedWords: StateFlow<List<DictionaryWord>> =
        combine(
            searchQuery,
            learnedFilter,
            allWords
        ) { query, filter, words ->
            words.filter { word ->
                val matchesSearch =
                    query.isBlank() ||
                            word.germanWord.contains(query, ignoreCase = true) ||
                            word.translation.contains(query, ignoreCase = true)

                val matchesFilter =
                    filter == null || word.isLearned == filter

                matchesSearch && matchesFilter
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setLearnedFilter(isLearned: Boolean?) {
        _learnedFilter.value = isLearned
    }

    // Обновить очередь повторения
    fun refreshReviewQueue() {
        _reviewTime.value = System.currentTimeMillis()
    }

    // Отметить слово как выученное или невыученное
    fun toggleLearned(word: DictionaryWord) {
        viewModelScope.launch {
            repository.updateWord(
                word.copy(isLearned = !word.isLearned)
            )
        }
    }

    // Добавить новое слово
    // Добавить новое слово
    fun addWord(
        word: DictionaryWord,
        onResult: (added: Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val newKey = wordKey(word.germanWord, word.article, word.isPlural)
            val alreadyExists = repository.getAllWordsOnce().any {
                wordKey(it.germanWord, it.article, it.isPlural) == newKey
            }

            if (alreadyExists) {
                onResult(false)
            } else {
                repository.insertWord(word)
                refreshReviewQueue()
                onResult(true)
            }
        }
    }

    // Импорт списка слов из резервной копии без дубликатов
    fun importWords(
        importedWords: List<DictionaryWord>,
        onResult: (added: Int, skipped: Int) -> Unit
    ) {
        viewModelScope.launch {
            val existingKeys = repository.getAllWordsOnce()
                .map { wordKey(it.germanWord, it.article, it.isPlural) }
                .toMutableSet()

            var addedCount = 0
            var skippedCount = 0

            for (word in importedWords) {
                val key = wordKey(word.germanWord, word.article, word.isPlural)
                if (existingKeys.add(key)) {
                    repository.insertWord(word.copy(id = 0))
                    addedCount++
                } else {
                    skippedCount++
                }
            }

            if (addedCount > 0) {
                refreshReviewQueue()
            }

            onResult(addedCount, skippedCount)
        }
    }

    private fun wordKey(
        germanWord: String,
        article: String?,
        isPlural: Boolean = false
    ): String {
        val cleanWord = germanWord.trim().lowercase()
        val cleanArticle = article?.trim()?.lowercase().orEmpty()
        return "$cleanArticle|$isPlural|$cleanWord"
    }

    private fun wordKey(germanWord: String, article: String?): String {
        val cleanWord = germanWord.trim().lowercase()
        val cleanArticle = article?.trim()?.lowercase().orEmpty()
        return "$cleanArticle|$cleanWord"
    }

    // Редактировать слово
    fun updateWord(word: DictionaryWord) {
        viewModelScope.launch {
            repository.updateWord(word)
            refreshReviewQueue()
        }
    }

    // Удалить слово
    fun deleteWord(word: DictionaryWord) {
        viewModelScope.launch {
            repository.deleteWord(word)
            refreshReviewQueue()
        }
    }

    // Обработка результата повторения
    fun reviewWord(
        word: DictionaryWord,
        result: ReviewResult
    ) {
        viewModelScope.launch {
            val currentTime = System.currentTimeMillis()

            val interval = when (result) {
                ReviewResult.FORGOT -> 0

                ReviewResult.HARD ->
                    if (word.repetitionInterval <= 1) {
                        1
                    } else {
                        ceil(word.repetitionInterval * 1.2).toInt()
                    }

                ReviewResult.GOOD ->
                    if (word.repetitionInterval == 0) {
                        3
                    } else {
                        ceil(word.repetitionInterval * 2.0).toInt()
                    }

                ReviewResult.EASY ->
                    if (word.repetitionInterval == 0) {
                        7
                    } else {
                        ceil(word.repetitionInterval * 2.5).toInt()
                    }
            }

            val nextReview = when (result) {
                ReviewResult.FORGOT ->
                    currentTime + 10 * 60 * 1000L

                else ->
                    currentTime + interval * 24 * 60 * 60 * 1000L
            }

            val updatedWord = word.copy(
                lastReviewedAt = currentTime,
                nextReviewAt = nextReview,
                reviewCount = word.reviewCount + 1,
                repetitionInterval = interval
            )

            repository.updateWord(updatedWord)
            refreshReviewQueue()
        }
    }
}