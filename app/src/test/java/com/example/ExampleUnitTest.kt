package com.example

import com.example.audio.ArabicSpeechAndSound
import com.example.game.QuestionGenerator
import com.example.model.AppShareConfig
import com.example.model.GameMode
import com.example.model.HeroCharacter
import com.example.model.LevelSystem
import com.example.model.PlayerProgress
import com.example.model.TableStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun all_144_questions_are_unique_and_mathematically_valid() {
        val allPairs = mutableSetOf<Pair<Int, Int>>()
        for (table in 1..12) {
            val questions = QuestionGenerator.generateTableRound(
                table = table,
                selectedMode = GameMode.MIXED,
                startingQuestionNumber = 0
            )
            assertEquals(12, questions.size)
            val multipliersInTable = questions.map { it.multiplier }.toSet()
            assertEquals(12, multipliersInTable.size)

            questions.forEach { q ->
                assertEquals(table, q.table)
                assertEquals(table * q.multiplier, q.answer)
                assertEquals(4, q.options.size)
                assertEquals(4, q.options.toSet().size)
                assertTrue(q.answer in q.options)
                assertTrue(q.options.all { it > 0 })
                allPairs.add(q.table to q.multiplier)
            }
        }
        assertEquals(144, allPairs.size)
    }

    @Test
    fun mixed_mode_cycles_all_four_playable_modes_and_golden_every_fifth() {
        val questions = QuestionGenerator.generateTableRound(
            table = 7,
            selectedMode = GameMode.MIXED,
            startingQuestionNumber = 0
        )
        val visualModes = questions.map { it.visualMode }.toSet()
        assertTrue(GameMode.MULTIPLE_CHOICE in visualModes)
        assertTrue(GameMode.BALLOON_POP in visualModes)
        assertTrue(GameMode.CAR_RACE in visualModes)
        assertTrue(GameMode.BUILD_TOWER in visualModes)

        // Every 5th question (index 4 and 9 when startingQuestionNumber == 0) is golden
        assertTrue(questions[4].isGolden)
        assertTrue(questions[9].isGolden)
        assertFalse(questions[0].isGolden)
    }

    @Test
    fun levels_and_character_unlocks_match_star_milestones() {
        assertEquals("بطل مبتدئ", LevelSystem.levelForStars(0).titleAr)
        assertEquals("مستكشف الرياضيات", LevelSystem.levelForStars(100).titleAr)
        assertEquals("عبقري الرياضيات", LevelSystem.levelForStars(500).titleAr)
        assertEquals("ملك جدول الضرب", LevelSystem.levelForStars(1000).titleAr)
        assertEquals("أسطورة الرياضيات", LevelSystem.levelForStars(2000).titleAr)

        val p0 = PlayerProgress(stars = 0)
        assertTrue(p0.isCharacterUnlocked(HeroCharacter.STAR_HERO))
        assertFalse(p0.isCharacterUnlocked(HeroCharacter.DINO))
        assertTrue(p0.isTableUnlocked(1))
        assertTrue(p0.isTableUnlocked(2))
        assertFalse(p0.isTableUnlocked(3))

        val p200 = PlayerProgress(stars = 200)
        assertTrue(p200.isCharacterUnlocked(HeroCharacter.DINO))
        assertTrue(p200.isCharacterUnlocked(HeroCharacter.ROBOT))
        assertTrue(p200.isCharacterUnlocked(HeroCharacter.UNICORN))
        assertTrue(p200.isCharacterUnlocked(HeroCharacter.SOCCER))
    }

    @Test
    fun table_cards_master_unlocks_after_all_12_cards() {
        val all12 = (1..12).associateWith { TableStats(attempts = 12, correct = 12, cardUnlocked = true) }
        val progress = PlayerProgress(tableStats = all12)
        assertEquals(12, progress.collectedCardsCount)
        assertTrue(progress.isAllCardsMaster)
    }

    @Test
    fun arabic_speech_phrase_formats_correctly() {
        assertEquals(
            "سبعة في ثمانية يساوي ستة وخمسين",
            ArabicSpeechAndSound.arabicMultiplicationPhrase(7, 8)
        )
        assertEquals(
            "اثنا عشر في اثنا عشر يساوي مئة وأربعة وأربعين",
            ArabicSpeechAndSound.arabicMultiplicationPhrase(12, 12)
        )
    }

    @Test
    fun leaderboard_has_10_entries_and_includes_player() {
        val (entries, message) = QuestionGenerator.buildLeaderboard(350)
        assertEquals(10, entries.size)
        assertTrue(entries.any { it.isPlayer && it.stars == 350 })
        assertTrue(message.isNotBlank())
    }

    @Test
    fun sharing_messages_are_valid_without_fake_data() {
        assertTrue(AppShareConfig.buildAppShareMessage().contains("بطل جدول الضرب"))
        assertTrue(AppShareConfig.buildInviteFriendMessage().contains("بطل جدول الضرب"))
        assertTrue(AppShareConfig.buildChallengeMessage(500, 7).contains("500"))
        assertTrue(
            AppShareConfig.buildResultShareMessage(80, 10, 500, "عبقري الرياضيات", 7)
                .contains("جدول 7")
        )
    }
}
