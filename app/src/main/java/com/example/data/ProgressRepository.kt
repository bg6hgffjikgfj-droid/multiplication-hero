package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.HeroCharacter
import com.example.model.PlayerProgress
import com.example.model.TableStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore(name = "math_hero_progress")

class ProgressRepository(private val context: Context) {

    private val progressJsonKey = stringPreferencesKey("player_progress_json")

    val progressFlow: Flow<PlayerProgress> = context.progressDataStore.data.map { prefs ->
        val raw = prefs[progressJsonKey]
        if (raw.isNullOrBlank()) {
            PlayerProgress()
        } else {
            decodeProgress(raw)
        }
    }

    suspend fun updateProgress(transform: (PlayerProgress) -> PlayerProgress) {
        context.progressDataStore.edit { prefs ->
            val current = prefs[progressJsonKey]?.let { decodeProgress(it) } ?: PlayerProgress()
            val updated = transform(current)
            prefs[progressJsonKey] = encodeProgress(updated)
        }
    }

    suspend fun checkDailyAndComeback(todayEpochDay: Long) {
        updateProgress { current ->
            var updated = current
            if (current.lastDailyEpochDay != todayEpochDay) {
                updated = updated.copy(
                    dailyAnsweredCount = 0,
                    dailyGoalClaimed = false,
                    lastDailyEpochDay = todayEpochDay
                )
            }
            if (current.lastVisitEpochDay != 0L &&
                (todayEpochDay - current.lastVisitEpochDay) >= 2L
            ) {
                updated = updated.copy(comebackBonusPending = true)
            }
            updated.copy(lastVisitEpochDay = todayEpochDay)
        }
    }

    private fun encodeProgress(p: PlayerProgress): String {
        val root = JSONObject()
        root.put("stars", p.stars)
        root.put("coins", p.coins)
        root.put("bonusHearts", p.bonusHearts)
        root.put("selectedCharacterId", p.selectedCharacterId)
        root.put("unlockedExtraCharacters", JSONArray(p.unlockedExtraCharacterIds.toList()))
        root.put("manuallyUnlockedTables", JSONArray(p.manuallyUnlockedTables.toList()))
        root.put("totalAnswered", p.totalAnswered)
        root.put("dailyAnsweredCount", p.dailyAnsweredCount)
        root.put("dailyGoalClaimed", p.dailyGoalClaimed)
        root.put("lastDailyEpochDay", p.lastDailyEpochDay)
        root.put("lastVisitEpochDay", p.lastVisitEpochDay)
        root.put("comebackBonusPending", p.comebackBonusPending)
        root.put("lastWheelSpinEpochDay", p.lastWheelSpinEpochDay)
        root.put("totalPlaySeconds", p.totalPlaySeconds)
        root.put("speedBestScore", p.speedBestScore)
        root.put("battleWins", p.battleWins)
        root.put("soundEnabled", p.soundEnabled)

        val statsObj = JSONObject()
        p.tableStats.forEach { (table, stats) ->
            val item = JSONObject()
            item.put("attempts", stats.attempts)
            item.put("correct", stats.correct)
            item.put("cardUnlocked", stats.cardUnlocked)
            statsObj.put(table.toString(), item)
        }
        root.put("tableStats", statsObj)
        return root.toString()
    }

    private fun decodeProgress(raw: String): PlayerProgress {
        return try {
            val root = JSONObject(raw)
            val extraChars = mutableSetOf<String>()
            val extraArr = root.optJSONArray("unlockedExtraCharacters")
            if (extraArr != null) {
                for (i in 0 until extraArr.length()) {
                    extraChars.add(extraArr.optString(i))
                }
            }

            val manualTables = mutableSetOf<Int>()
            val manualArr = root.optJSONArray("manuallyUnlockedTables")
            if (manualArr != null) {
                for (i in 0 until manualArr.length()) {
                    manualTables.add(manualArr.optInt(i))
                }
            }

            val statsMap = mutableMapOf<Int, TableStats>()
            val statsObj = root.optJSONObject("tableStats")
            if (statsObj != null) {
                val keys = statsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val tableNum = key.toIntOrNull() ?: continue
                    val item = statsObj.optJSONObject(key) ?: continue
                    statsMap[tableNum] = TableStats(
                        attempts = item.optInt("attempts", 0),
                        correct = item.optInt("correct", 0),
                        cardUnlocked = item.optBoolean("cardUnlocked", false)
                    )
                }
            }

            PlayerProgress(
                stars = root.optInt("stars", 0),
                coins = root.optInt("coins", 0),
                bonusHearts = root.optInt("bonusHearts", 0),
                selectedCharacterId = root.optString("selectedCharacterId", HeroCharacter.STAR_HERO.id),
                unlockedExtraCharacterIds = extraChars,
                manuallyUnlockedTables = manualTables,
                totalAnswered = root.optInt("totalAnswered", 0),
                dailyAnsweredCount = root.optInt("dailyAnsweredCount", 0),
                dailyGoalClaimed = root.optBoolean("dailyGoalClaimed", false),
                lastDailyEpochDay = root.optLong("lastDailyEpochDay", 0L),
                lastVisitEpochDay = root.optLong("lastVisitEpochDay", 0L),
                comebackBonusPending = root.optBoolean("comebackBonusPending", false),
                lastWheelSpinEpochDay = root.optLong("lastWheelSpinEpochDay", 0L),
                totalPlaySeconds = root.optLong("totalPlaySeconds", 0L),
                speedBestScore = root.optInt("speedBestScore", 0),
                battleWins = root.optInt("battleWins", 0),
                tableStats = statsMap,
                soundEnabled = root.optBoolean("soundEnabled", true)
            )
        } catch (_: Exception) {
            PlayerProgress()
        }
    }
}
