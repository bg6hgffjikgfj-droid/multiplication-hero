package com.example.game

import com.example.model.GameMode
import com.example.model.LeaderboardEntry
import com.example.model.MultiplicationQuestion
import kotlin.random.Random

object QuestionGenerator {

    private val fourVisualModes = listOf(
        GameMode.MULTIPLE_CHOICE,
        GameMode.BALLOON_POP,
        GameMode.CAR_RACE,
        GameMode.BUILD_TOWER
    )

    /**
     * Generates 12 unique shuffled questions for a single multiplication table (1..12).
     * Total across tables 1..12 = 144 unique questions without repetition inside any table.
     */
    fun generateTableRound(
        table: Int,
        selectedMode: GameMode,
        startingQuestionNumber: Int
    ): List<MultiplicationQuestion> {
        val multipliers = (1..12).shuffled()
        return multipliers.mapIndexed { index, multiplier ->
            val globalQNum = startingQuestionNumber + index + 1
            val isGolden = (globalQNum % 5 == 0)
            val visualMode = when (selectedMode) {
                GameMode.MIXED -> fourVisualModes[index % fourVisualModes.size]
                GameMode.SPEED_CHALLENGE, GameMode.BATTLE -> fourVisualModes[index % fourVisualModes.size]
                else -> selectedMode
            }
            buildQuestion(table, multiplier, isGolden, visualMode)
        }
    }

    /**
     * Generates a varied deck from unlocked tables without repeating any (table, multiplier) pair.
     */
    fun generateMixedDeck(
        unlockedTables: List<Int>,
        selectedMode: GameMode,
        count: Int,
        startingQuestionNumber: Int
    ): List<MultiplicationQuestion> {
        val safeTables = if (unlockedTables.isEmpty()) listOf(1, 2) else unlockedTables
        val allPairs = buildList {
            for (t in safeTables) {
                for (m in 1..12) {
                    add(t to m)
                }
            }
        }.shuffled()

        val selectedPairs = if (allPairs.size >= count) {
            allPairs.take(count)
        } else {
            // If fewer than count total pairs are unlocked, cycle cleanly without adjacent duplicates
            buildList {
                while (size < count) {
                    addAll(allPairs.shuffled())
                }
            }.take(count)
        }

        return selectedPairs.mapIndexed { index, (t, m) ->
            val globalQNum = startingQuestionNumber + index + 1
            val isGolden = (globalQNum % 5 == 0)
            val visualMode = when (selectedMode) {
                GameMode.MIXED, GameMode.SPEED_CHALLENGE, GameMode.BATTLE ->
                    fourVisualModes[index % fourVisualModes.size]
                else -> selectedMode
            }
            buildQuestion(t, m, isGolden, visualMode)
        }
    }

    fun buildQuestion(
        table: Int,
        multiplier: Int,
        isGolden: Boolean,
        visualMode: GameMode
    ): MultiplicationQuestion {
        val answer = table * multiplier
        val distractors = linkedSetOf<Int>()

        val candidates = listOf(
            table * (multiplier + 1),
            table * (multiplier - 1).coerceAtLeast(1),
            (table + 1) * multiplier,
            (table - 1).coerceAtLeast(1) * multiplier,
            answer + 2,
            answer - 2,
            answer + 4,
            answer + 10,
            (answer - 10).coerceAtLeast(1),
            answer + 1,
            (answer - 1).coerceAtLeast(1)
        ).shuffled()

        for (candidate in candidates) {
            if (candidate > 0 && candidate != answer) {
                distractors.add(candidate)
            }
            if (distractors.size == 3) break
        }

        while (distractors.size < 3) {
            val fallback = (answer + Random.nextInt(-8, 12)).coerceAtLeast(1)
            if (fallback != answer) {
                distractors.add(fallback)
            }
        }

        val options = (distractors.toList() + answer).shuffled()
        return MultiplicationQuestion(
            table = table,
            multiplier = multiplier,
            answer = answer,
            options = options,
            isGolden = isGolden,
            visualMode = visualMode
        )
    }

    fun buildLeaderboard(playerStars: Int): Pair<List<LeaderboardEntry>, String> {
        val rivals = listOf(
            "سارة المتفوقة" to 1850,
            "عمر البطل" to 1420,
            "ليان الذكية" to 1100,
            "يوسف السريع" to 820,
            "نور النجمة" to 590,
            "حمزة الشجاع" to 380,
            "مريم المبدعة" to 240,
            "زيد المغامر" to 130,
            "جنى اللطيفة" to 60
        )

        val combined = (rivals.map { (name, stars) -> Triple(name, stars, false) } +
            Triple("أنت (البطل)", playerStars, true))
            .sortedWith(compareByDescending<Triple<String, Int, Boolean>> { it.second }.thenByDescending { it.third })
            .take(10)
            .mapIndexed { idx, (name, stars, isPlayer) ->
                LeaderboardEntry(
                    rank = idx + 1,
                    nameAr = name,
                    stars = stars,
                    isPlayer = isPlayer
                )
            }

        val playerRank = combined.firstOrNull { it.isPlayer }?.rank
        val encouragement = when {
            playerRank == 1 -> "أنت في المركز الأول يا بطل الأبطال!"
            playerRank != null && playerRank <= 5 -> "أنت قريب من المركز الأول!"
            else -> "أنت قريب من المركز الأول! اجمع المزيد من النجوم لتتقدم!"
        }
        return combined to encouragement
    }
}
