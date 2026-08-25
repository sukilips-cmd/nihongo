package com.sukilips.nihongo.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sukilips.nihongo.NihongoApp
import com.sukilips.nihongo.core.settings.Settings
import com.sukilips.nihongo.core.settings.ThemeMode
import com.sukilips.nihongo.data.ItemType
import com.sukilips.nihongo.data.StudyCard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PracticeState(
    val type: ItemType = ItemType.KANA,
    val queue: List<StudyCard> = emptyList(),
    val index: Int = 0,
    val revealed: Boolean = false,
    val correct: Int = 0,
    val startedAt: Long = 0L,
    val finished: Boolean = false,
    val loading: Boolean = true,
)

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val nihongo = app as NihongoApp
    val repo = nihongo.repo
    val settingsStore = nihongo.settings
    val tts = nihongo.tts

    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready

    val settings: StateFlow<Settings> = settingsStore.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    val stats = repo.progress.stats().stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val dueCount = repo.progress.dueCount(System.currentTimeMillis())
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val kana = repo.content.kana().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val vocab = repo.content.vocab().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val grammar = repo.content.grammar().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val kanji = repo.content.kanji().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val phrases = repo.content.phrases().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val questions = repo.content.questions().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allReviews = repo.progress.allReviews().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val mistakes = repo.progress.openMistakes().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val sessions = repo.progress.recentSessions().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _practice = MutableStateFlow(PracticeState())
    val practice: StateFlow<PracticeState> = _practice

    init {
        viewModelScope.launch {
            nihongo.seed.importIfNeeded()
            _ready.value = true
        }
        viewModelScope.launch { settings.collect { tts.setRate(it.ttsRate) } }
    }

    fun speak(text: String) = tts.speak(text)

    fun setTheme(m: ThemeMode) = viewModelScope.launch { settingsStore.setTheme(m) }
    fun setTripDate(d: String) = viewModelScope.launch { settingsStore.setTripDate(d) }
    fun setDailyGoal(g: Int) = viewModelScope.launch { settingsStore.setDailyGoal(g) }
    fun setTtsRate(r: Float) = viewModelScope.launch { settingsStore.setTtsRate(r) }

    fun startPractice(type: ItemType, limit: Int = 10) {
        _practice.value = PracticeState(type = type, loading = true)
        viewModelScope.launch {
            val q = repo.buildQueue(type, limit)
            _practice.value = PracticeState(type = type, queue = q, startedAt = System.currentTimeMillis(),
                loading = false, finished = q.isEmpty())
        }
    }

    fun reveal() { _practice.value = _practice.value.copy(revealed = true) }

    fun answer(quality: Int) {
        val s = _practice.value
        val card = s.queue.getOrNull(s.index) ?: return
        viewModelScope.launch {
            repo.answer(card, quality)
            val correct = s.correct + if (quality >= 3) 1 else 0
            val next = s.index + 1
            if (next >= s.queue.size) {
                repo.logSession(s.type, s.startedAt, s.queue.size, correct)
                _practice.value = s.copy(index = next, correct = correct, finished = true, revealed = false)
            } else {
                _practice.value = s.copy(index = next, correct = correct, revealed = false)
            }
        }
    }
}
