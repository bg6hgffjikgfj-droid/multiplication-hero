package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class GameMode(val titleAr: String, val descriptionAr: String) {
    MIXED("مفاجأة الأبطال", "كل سؤال بطريقة لعب ممتعة ومختلفة!"),
    MULTIPLE_CHOICE("اختر الإجابة", "اختر الإجابة الصحيحة بسرعة"),
    BALLOON_POP("فرقع البالون", "اضغط على البالون الذي يحمل الإجابة الصحيحة"),
    CAR_RACE("سباق السيارات", "كل إجابة صحيحة تقرب سيارتك من خط النهاية"),
    BUILD_TOWER("ابنِ البرج", "كل إجابة صحيحة تضيف طابقاً جديداً لبرجك"),
    SPEED_CHALLENGE("تحدي السرعة", "٦٠ ثانية فقط، وكل إجابة صحيحة تمنحك +٣ ثوانٍ!"),
    BATTLE("وضع المعركة", "تحدَّ بطلاً آخر واربح كأس البطولة!")
}

enum class HeroCharacter(
    val id: String,
    val titleAr: String,
    val unlockStars: Int,
    @DrawableRes val imageRes: Int
) {
    STAR_HERO("star_hero", "بطل النجوم", 0, R.drawable.ic_app_mascot),
    DINO("dino", "ديناصور خارق", 50, R.drawable.img_char_dino),
    ROBOT("robot", "روبوت الفضاء", 100, R.drawable.img_char_robot),
    UNICORN("unicorn", "يونيكورن السحري", 150, R.drawable.img_char_unicorn),
    SOCCER("soccer", "نجم كرة القدم", 200, R.drawable.img_char_soccer);

    companion object {
        fun fromId(id: String): HeroCharacter =
            entries.firstOrNull { it.id == id } ?: STAR_HERO
    }
}

data class HeroLevel(
    val titleAr: String,
    val minStars: Int,
    val nextLevelStars: Int?
)

object LevelSystem {
    fun levelForStars(stars: Int): HeroLevel = when {
        stars >= 2000 -> HeroLevel("أسطورة الرياضيات", 2000, null)
        stars >= 1000 -> HeroLevel("ملك جدول الضرب", 1000, 2000)
        stars >= 500 -> HeroLevel("عبقري الرياضيات", 500, 1000)
        stars >= 100 -> HeroLevel("مستكشف الرياضيات", 100, 500)
        else -> HeroLevel("بطل مبتدئ", 0, 100)
    }

    private val tableThresholds = mapOf(
        1 to 0,
        2 to 0,
        3 to 20,
        4 to 45,
        5 to 75,
        6 to 110,
        7 to 150,
        8 to 200,
        9 to 260,
        10 to 330,
        11 to 410,
        12 to 500
    )

    fun requiredStarsForTable(table: Int): Int = tableThresholds[table] ?: 0
}

data class MultiplicationQuestion(
    val table: Int,
    val multiplier: Int,
    val answer: Int,
    val options: List<Int>,
    val isGolden: Boolean,
    val visualMode: GameMode
)

data class TableStats(
    val attempts: Int = 0,
    val correct: Int = 0,
    val cardUnlocked: Boolean = false
) {
    val accuracyPercent: Int
        get() = if (attempts == 0) 0 else ((correct * 100f) / attempts).toInt()
}

data class PlayerProgress(
    val stars: Int = 0,
    val coins: Int = 0,
    val bonusHearts: Int = 0,
    val selectedCharacterId: String = HeroCharacter.STAR_HERO.id,
    val unlockedExtraCharacterIds: Set<String> = emptySet(),
    val manuallyUnlockedTables: Set<Int> = emptySet(),
    val totalAnswered: Int = 0,
    val dailyAnsweredCount: Int = 0,
    val dailyGoalClaimed: Boolean = false,
    val lastDailyEpochDay: Long = 0L,
    val lastVisitEpochDay: Long = 0L,
    val comebackBonusPending: Boolean = false,
    val lastWheelSpinEpochDay: Long = 0L,
    val totalPlaySeconds: Long = 0L,
    val speedBestScore: Int = 0,
    val battleWins: Int = 0,
    val tableStats: Map<Int, TableStats> = emptyMap(),
    val soundEnabled: Boolean = true
) {
    val selectedCharacter: HeroCharacter
        get() = HeroCharacter.fromId(selectedCharacterId)

    fun isCharacterUnlocked(character: HeroCharacter): Boolean =
        stars >= character.unlockStars || character.id in unlockedExtraCharacterIds

    fun isTableUnlocked(table: Int): Boolean =
        table <= 2 ||
            stars >= LevelSystem.requiredStarsForTable(table) ||
            table in manuallyUnlockedTables

    val unlockedTablesList: List<Int>
        get() = (1..12).filter { isTableUnlocked(it) }

    val collectedCardsCount: Int
        get() = (1..12).count { tableStats[it]?.cardUnlocked == true }

    val isAllCardsMaster: Boolean
        get() = collectedCardsCount >= 12
}

sealed interface AnswerFeedback {
    data class Correct(
        val starsEarned: Int,
        val coinsEarned: Int,
        val isLightning: Boolean,
        val isGolden: Boolean,
        val fireStreak: Int,
        val addedSeconds: Int = 0
    ) : AnswerFeedback

    data class Wrong(
        val correctAnswer: Int,
        val timedOut: Boolean
    ) : AnswerFeedback
}

data class ActiveRoundState(
    val tableNumber: Int?,
    val mode: GameMode,
    val questions: List<MultiplicationQuestion>,
    val currentIndex: Int = 0,
    val scoreStars: Int = 0,
    val scoreCoins: Int = 0,
    val correctCount: Int = 0,
    val hearts: Int = 3,
    val maxHearts: Int = 3,
    val streak: Int = 0,
    val timeLeftSeconds: Int = 15,
    val maxTimeSeconds: Int = 15,
    val questionElapsedMillis: Long = 0L,
    val lastFeedback: AnswerFeedback? = null,
    val feedbackPulseId: Int = 0,
    val rivalName: String = "أحمد",
    val rivalScore: Int = 0,
    val carProgress: Int = 0,
    val towerBricks: Int = 0,
    val isFinished: Boolean = false,
    val victory: Boolean = false,
    val newlyUnlockedCardTable: Int? = null,
    val newlyUnlockedCharacters: List<HeroCharacter> = emptyList()
) {
    val currentQuestion: MultiplicationQuestion?
        get() = questions.getOrNull(currentIndex)
}

data class LeaderboardEntry(
    val rank: Int,
    val nameAr: String,
    val stars: Int,
    val isPlayer: Boolean
)

data class WheelReward(
    val labelAr: String,
    val starsGain: Int = 0,
    val coinsGain: Int = 0,
    val bonusHeartGain: Int = 0,
    val unlockedCharacter: HeroCharacter? = null
)

sealed interface ScreenRoute {
    data object Home : ScreenRoute
    data object TablesMap : ScreenRoute
    data object GamePlay : ScreenRoute
    data object LearnMode : ScreenRoute
    data object WheelOfFortune : ScreenRoute
    data object Leaderboard : ScreenRoute
    data object Characters : ScreenRoute
    data object TableCards : ScreenRoute
    data object ParentsReport : ScreenRoute
    data object PrivacyPolicy : ScreenRoute
    data object AboutUs : ScreenRoute
    data object ContactUs : ScreenRoute
}
