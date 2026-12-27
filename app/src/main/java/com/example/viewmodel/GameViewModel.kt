package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ArabicSpeechAndSound
import com.example.data.ProgressRepository
import com.example.game.QuestionGenerator
import com.example.model.ActiveRoundState
import com.example.model.AnswerFeedback
import com.example.model.GameMode
import com.example.model.HeroCharacter
import com.example.model.PlayerProgress
import com.example.model.ScreenRoute
import com.example.model.TableStats
import com.example.model.WheelReward
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProgressRepository(application)
    val audio = ArabicSpeechAndSound(application)

    val progress: StateFlow<PlayerProgress> = repository.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PlayerProgress()
    )

    private val _currentRoute = MutableStateFlow<ScreenRoute>(ScreenRoute.Home)
    val currentRoute: StateFlow<ScreenRoute> = _currentRoute.asStateFlow()

    private val routeBackStack = mutableListOf<ScreenRoute>()

    private val _activeRound = MutableStateFlow<ActiveRoundState?>(null)
    val activeRound: StateFlow<ActiveRoundState?> = _activeRound.asStateFlow()

    private val _dailyGoalBannerVisible = MutableStateFlow(false)
    val dailyGoalBannerVisible: StateFlow<Boolean> = _dailyGoalBannerVisible.asStateFlow()

    private val _selectedLearningTable = MutableStateFlow(1)
    val selectedLearningTable: StateFlow<Int> = _selectedLearningTable.asStateFlow()

    private var timerJob: Job? = null
    private var advanceJob: Job? = null
    private var answerLocked = false
    private var questionStartTimeMs = 0L

    init {
        viewModelScope.launch {
            repository.checkDailyAndComeback(currentEpochDay())
        }
    }

    fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L

    fun navigateTo(route: ScreenRoute) {
        if (_currentRoute.value != route) {
            routeBackStack.add(_currentRoute.value)
            _currentRoute.value = route
        }
    }

    fun navigateBack(): Boolean {
        if (_currentRoute.value == ScreenRoute.GamePlay) {
            stopRoundTimers()
            _activeRound.value = null
        }
        return if (routeBackStack.isNotEmpty()) {
            _currentRoute.value = routeBackStack.removeAt(routeBackStack.lastIndex)
            true
        } else if (_currentRoute.value != ScreenRoute.Home) {
            _currentRoute.value = ScreenRoute.Home
            true
        } else {
            false
        }
    }

    fun navigateHome() {
        stopRoundTimers()
        _activeRound.value = null
        routeBackStack.clear()
        _currentRoute.value = ScreenRoute.Home
    }

    fun selectLearningTable(table: Int) {
        _selectedLearningTable.value = table
    }

    fun speakMultiplication(a: Int, b: Int) {
        audio.speakMultiplication(a, b, progress.value.soundEnabled)
    }

    fun toggleSound() {
        viewModelScope.launch {
            repository.updateProgress { it.copy(soundEnabled = !it.soundEnabled) }
        }
    }

    fun selectCharacter(character: HeroCharacter) {
        if (!progress.value.isCharacterUnlocked(character)) return
        viewModelScope.launch {
            repository.updateProgress { it.copy(selectedCharacterId = character.id) }
        }
    }

    fun unlockTableWithCoins(table: Int): Boolean {
        val current = progress.value
        val cost = 40
        if (current.isTableUnlocked(table) || current.coins < cost) return false
        viewModelScope.launch {
            repository.updateProgress { p ->
                if (p.coins >= cost) {
                    p.copy(
                        coins = p.coins - cost,
                        manuallyUnlockedTables = p.manuallyUnlockedTables + table
                    )
                } else {
                    p
                }
            }
        }
        return true
    }

    fun claimComebackBonus() {
        viewModelScope.launch {
            repository.updateProgress { p ->
                if (p.comebackBonusPending) {
                    p.copy(stars = p.stars + 100, comebackBonusPending = false)
                } else {
                    p
                }
            }
            audio.playVictoryFanfare(progress.value.soundEnabled)
        }
    }

    fun dismissDailyGoalBanner() {
        _dailyGoalBannerVisible.value = false
    }

    fun startRound(tableNumber: Int?, mode: GameMode) {
        stopRoundTimers()
        answerLocked = false
        val currentProgress = progress.value

        val questions = when {
            mode == GameMode.SPEED_CHALLENGE -> QuestionGenerator.generateMixedDeck(
                unlockedTables = currentProgress.unlockedTablesList,
                selectedMode = mode,
                count = 45,
                startingQuestionNumber = currentProgress.totalAnswered
            )
            mode == GameMode.BATTLE -> QuestionGenerator.generateMixedDeck(
                unlockedTables = currentProgress.unlockedTablesList,
                selectedMode = mode,
                count = 10,
                startingQuestionNumber = currentProgress.totalAnswered
            )
            tableNumber != null -> QuestionGenerator.generateTableRound(
                table = tableNumber,
                selectedMode = mode,
                startingQuestionNumber = currentProgress.totalAnswered
            )
            else -> QuestionGenerator.generateMixedDeck(
                unlockedTables = currentProgress.unlockedTablesList,
                selectedMode = mode,
                count = 12,
                startingQuestionNumber = currentProgress.totalAnswered
            )
        }

        val initialHearts = if (currentProgress.bonusHearts > 0) 4 else 3
        if (currentProgress.bonusHearts > 0) {
            viewModelScope.launch {
                repository.updateProgress { p ->
                    p.copy(bonusHearts = (p.bonusHearts - 1).coerceAtLeast(0))
                }
            }
        }

        val maxSeconds = if (mode == GameMode.SPEED_CHALLENGE) 60 else 15
        val rivals = listOf("أحمد", "سلمى", "كريم")

        _activeRound.value = ActiveRoundState(
            tableNumber = tableNumber,
            mode = mode,
            questions = questions,
            hearts = initialHearts,
            maxHearts = initialHearts,
            timeLeftSeconds = maxSeconds,
            maxTimeSeconds = maxSeconds,
            rivalName = rivals.random()
        )
        questionStartTimeMs = System.currentTimeMillis()
        navigateTo(ScreenRoute.GamePlay)
        startTimerLoop()
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var tickCounter = 0
            while (true) {
                delay(1000L)
                val state = _activeRound.value ?: break
                if (state.isFinished) break

                tickCounter++
                viewModelScope.launch {
                    repository.updateProgress { it.copy(totalPlaySeconds = it.totalPlaySeconds + 1L) }
                }

                // Rival AI progress in Battle Mode
                var newRivalScore = state.rivalScore
                if (state.mode == GameMode.BATTLE && !answerLocked && tickCounter % 5 == 0) {
                    if (Random.nextFloat() < 0.72f) {
                        newRivalScore += 1
                    }
                }

                if (answerLocked && state.mode != GameMode.SPEED_CHALLENGE) {
                    _activeRound.value = state.copy(rivalScore = newRivalScore)
                    continue
                }

                val nextTime = state.timeLeftSeconds - 1
                if (nextTime <= 0) {
                    if (state.mode == GameMode.SPEED_CHALLENGE) {
                        finishRound(state.copy(timeLeftSeconds = 0), victory = true)
                        break
                    } else {
                        _activeRound.value = state.copy(timeLeftSeconds = 0, rivalScore = newRivalScore)
                        handleAnswerInternal(selectedOption = null, timedOut = true)
                    }
                } else {
                    _activeRound.value = state.copy(
                        timeLeftSeconds = nextTime,
                        rivalScore = newRivalScore
                    )
                }
            }
        }
    }

    fun submitAnswer(option: Int) {
        if (answerLocked) return
        handleAnswerInternal(selectedOption = option, timedOut = false)
    }

    private fun handleAnswerInternal(selectedOption: Int?, timedOut: Boolean) {
        val state = _activeRound.value ?: return
        val question = state.currentQuestion ?: return
        if (state.isFinished || answerLocked) return

        answerLocked = true
        val elapsedMs = System.currentTimeMillis() - questionStartTimeMs
        val isCorrect = !timedOut && selectedOption == question.answer
        val soundOn = progress.value.soundEnabled

        val newStreak = if (isCorrect) state.streak + 1 else 0
        val isLightning = isCorrect && elapsedMs < 5000L
        val streakMultiplier = if (newStreak >= 3) 2 else 1
        val goldenMultiplier = if (question.isGolden) 3 else 1

        val baseStars = if (isCorrect) 10 + (if (isLightning) 20 else 0) else 0
        val starsEarned = baseStars * streakMultiplier * goldenMultiplier
        val coinsEarned = if (isCorrect) 10 else 0
        val addedSeconds = if (isCorrect && state.mode == GameMode.SPEED_CHALLENGE) 3 else 0

        val feedback: AnswerFeedback = if (isCorrect) {
            if (question.visualMode == GameMode.BALLOON_POP) {
                audio.playBalloonPop(soundOn)
            }
            audio.playCorrectChime(soundOn, isGolden = question.isGolden)
            val praise = when {
                isLightning -> "إجابة صاعقة! أحسنت!"
                newStreak >= 3 -> "رائع! سلسلة نارية!"
                else -> "أحسنت! رائع!"
            }
            audio.speakArabic(praise, soundOn)

            AnswerFeedback.Correct(
                starsEarned = starsEarned,
                coinsEarned = coinsEarned,
                isLightning = isLightning,
                isGolden = question.isGolden,
                fireStreak = newStreak,
                addedSeconds = addedSeconds
            )
        } else {
            audio.playWrongTone(soundOn)
            AnswerFeedback.Wrong(
                correctAnswer = question.answer,
                timedOut = timedOut
            )
        }

        val updatedHearts = if (isCorrect || state.mode == GameMode.SPEED_CHALLENGE) {
            state.hearts
        } else {
            (state.hearts - 1).coerceAtLeast(0)
        }

        val updatedTime = if (state.mode == GameMode.SPEED_CHALLENGE) {
            (state.timeLeftSeconds + addedSeconds).coerceAtMost(90)
        } else {
            state.timeLeftSeconds
        }

        val newCorrectCount = state.correctCount + (if (isCorrect) 1 else 0)
        val newCarProgress = if (isCorrect) state.carProgress + 1 else state.carProgress
        val newTowerBricks = if (isCorrect) state.towerBricks + 1 else state.towerBricks

        val updatedState = state.copy(
            scoreStars = state.scoreStars + starsEarned,
            scoreCoins = state.scoreCoins + coinsEarned,
            correctCount = newCorrectCount,
            hearts = updatedHearts,
            streak = newStreak,
            timeLeftSeconds = updatedTime,
            lastFeedback = feedback,
            feedbackPulseId = state.feedbackPulseId + 1,
            carProgress = newCarProgress,
            towerBricks = newTowerBricks
        )
        _activeRound.value = updatedState

        viewModelScope.launch {
            val beforeStars = progress.value.stars
            var reachedDailyGoalNow = false
            repository.updateProgress { p ->
                val oldStats = p.tableStats[question.table] ?: TableStats()
                val newStats = oldStats.copy(
                    attempts = oldStats.attempts + 1,
                    correct = oldStats.correct + (if (isCorrect) 1 else 0)
                )
                val nextDailyCount = p.dailyAnsweredCount + 1
                var bonusDailyStars = 0
                var bonusDailyCoins = 0
                var nextGoalClaimed = p.dailyGoalClaimed
                if (nextDailyCount >= 10 && !p.dailyGoalClaimed) {
                    nextGoalClaimed = true
                    bonusDailyStars = 50
                    bonusDailyCoins = 50
                    reachedDailyGoalNow = true
                }
                p.copy(
                    stars = p.stars + starsEarned + bonusDailyStars,
                    coins = p.coins + coinsEarned + bonusDailyCoins,
                    totalAnswered = p.totalAnswered + 1,
                    dailyAnsweredCount = nextDailyCount,
                    dailyGoalClaimed = nextGoalClaimed,
                    tableStats = p.tableStats + (question.table to newStats)
                )
            }
            if (reachedDailyGoalNow) {
                _dailyGoalBannerVisible.value = true
            }
            val afterStars = beforeStars + starsEarned
            val newlyUnlocked = HeroCharacter.entries.filter {
                it.unlockStars in (beforeStars + 1)..afterStars
            }
            if (newlyUnlocked.isNotEmpty()) {
                _activeRound.value = _activeRound.value?.let { cur ->
                    cur.copy(newlyUnlockedCharacters = (cur.newlyUnlockedCharacters + newlyUnlocked).distinct())
                }
            }
        }

        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(950L)
            val cur = _activeRound.value ?: return@launch
            if (cur.isFinished) return@launch

            if (cur.hearts <= 0) {
                finishRound(cur, victory = false)
                return@launch
            }

            val nextIndex = cur.currentIndex + 1
            if (nextIndex >= cur.questions.size) {
                val wonBattle = if (cur.mode == GameMode.BATTLE) {
                    cur.correctCount >= cur.rivalScore
                } else {
                    true
                }
                finishRound(cur, victory = wonBattle)
            } else {
                answerLocked = false
                questionStartTimeMs = System.currentTimeMillis()
                _activeRound.value = cur.copy(
                    currentIndex = nextIndex,
                    timeLeftSeconds = if (cur.mode == GameMode.SPEED_CHALLENGE) cur.timeLeftSeconds else 15,
                    lastFeedback = null
                )
            }
        }
    }

    private fun finishRound(state: ActiveRoundState, victory: Boolean) {
        stopRoundTimers()
        answerLocked = true
        val soundOn = progress.value.soundEnabled
        if (victory) {
            audio.playVictoryFanfare(soundOn)
        }

        var unlockedCardTable: Int? = null
        val tableNum = state.tableNumber
        if (victory && tableNum != null && state.hearts > 0) {
            val alreadyHad = progress.value.tableStats[tableNum]?.cardUnlocked == true
            if (!alreadyHad) {
                unlockedCardTable = tableNum
            }
        }

        val battleBonusStars = if (state.mode == GameMode.BATTLE && victory) 30 else 0

        _activeRound.value = state.copy(
            scoreStars = state.scoreStars + battleBonusStars,
            isFinished = true,
            victory = victory,
            newlyUnlockedCardTable = unlockedCardTable
        )

        viewModelScope.launch {
            repository.updateProgress { p ->
                var updatedStats = p.tableStats
                if (unlockedCardTable != null) {
                    val prev = p.tableStats[unlockedCardTable] ?: TableStats()
                    updatedStats = updatedStats + (unlockedCardTable to prev.copy(cardUnlocked = true))
                }
                val newSpeedBest = if (state.mode == GameMode.SPEED_CHALLENGE) {
                    maxOf(p.speedBestScore, state.correctCount)
                } else {
                    p.speedBestScore
                }
                val newBattleWins = if (state.mode == GameMode.BATTLE && victory) {
                    p.battleWins + 1
                } else {
                    p.battleWins
                }
                p.copy(
                    stars = p.stars + battleBonusStars,
                    tableStats = updatedStats,
                    speedBestScore = newSpeedBest,
                    battleWins = newBattleWins
                )
            }
        }
    }

    fun spinWheelAndGrantReward(sliceIndex: Int): WheelReward {
        val current = progress.value
        val lockedChar = HeroCharacter.entries.firstOrNull { !current.isCharacterUnlocked(it) }
        val reward = when (sliceIndex % 8) {
            0 -> WheelReward("٢٥ نجمة ذهبية!", starsGain = 25)
            1 -> WheelReward("قلب إضافي للجولة القادمة!", bonusHeartGain = 1)
            2 -> WheelReward("٥٠ نجمة ذهبية!", starsGain = 50)
            3 -> WheelReward("٣٠ عملة لامعة!", coinsGain = 30)
            4 -> if (lockedChar != null) {
                WheelReward("شخصية جديدة: ${lockedChar.titleAr}!", unlockedCharacter = lockedChar)
            } else {
                WheelReward("٧٥ نجمة ذهبية!", starsGain = 75)
            }
            5 -> WheelReward("١٠٠ نجمة خارقة!", starsGain = 100)
            6 -> WheelReward("٢٠ عملة + ٢٠ نجمة!", starsGain = 20, coinsGain = 20)
            else -> WheelReward("٤٠ نجمة ذهبية!", starsGain = 40)
        }

        val today = currentEpochDay()
        viewModelScope.launch {
            repository.updateProgress { p ->
                p.copy(
                    stars = p.stars + reward.starsGain,
                    coins = p.coins + reward.coinsGain,
                    bonusHearts = (p.bonusHearts + reward.bonusHeartGain).coerceAtMost(2),
                    unlockedExtraCharacterIds = if (reward.unlockedCharacter != null) {
                        p.unlockedExtraCharacterIds + reward.unlockedCharacter.id
                    } else {
                        p.unlockedExtraCharacterIds
                    },
                    lastWheelSpinEpochDay = today
                )
            }
            audio.playVictoryFanfare(progress.value.soundEnabled)
        }
        return reward
    }

    fun getChallengeShareText(): String {
        val p = progress.value
        val masteredTable = (1..12).lastOrNull { p.tableStats[it]?.cardUnlocked == true }
            ?: p.unlockedTablesList.lastOrNull()
            ?: 2
        return "أنا جبت ${p.stars} نجمة في بطل جدول الضرب، وحفظت جدول $masteredTable، هل تقدر تهزمني؟"
    }

    private fun stopRoundTimers() {
        timerJob?.cancel()
        timerJob = null
        advanceJob?.cancel()
        advanceJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopRoundTimers()
        audio.release()
    }
}
