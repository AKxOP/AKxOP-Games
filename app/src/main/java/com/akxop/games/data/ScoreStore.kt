package com.akxop.games.data

import android.content.Context

class ScoreStore(context: Context) {
    private val prefs = context.getSharedPreferences("akxop_games_prefs", Context.MODE_PRIVATE)

    fun getHighScore(gameId: String): Int = prefs.getInt("hs_$gameId", 0)

    fun saveHighScore(gameId: String, score: Int): Boolean {
        val current = getHighScore(gameId)
        if (score > current) {
            prefs.edit().putInt("hs_$gameId", score).apply()
            return true
        }
        return false
    }

    fun isFavourite(gameId: String): Boolean {
        val set = prefs.getStringSet("favourites", emptySet()) ?: emptySet()
        return set.contains(gameId)
    }

    fun toggleFavourite(gameId: String): Boolean {
        val set = (prefs.getStringSet("favourites", emptySet()) ?: emptySet()).toMutableSet()
        val added = if (set.contains(gameId)) {
            set.remove(gameId)
            false
        } else {
            set.add(gameId)
            true
        }
        prefs.edit().putStringSet("favourites", set).apply()
        return added
    }

    fun recordPlayed(gameId: String) {
        val list = getRecentlyPlayed().toMutableList()
        list.remove(gameId)
        list.add(0, gameId)
        val trimmed = list.take(8)
        prefs.edit().putString("recent_games", trimmed.joinToString(",")).apply()
    }

    fun getRecentlyPlayed(): List<String> {
        val raw = prefs.getString("recent_games", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split(",").filter { it.isNotBlank() }
    }

    var soundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", true)
        set(value) = prefs.edit().putBoolean("sound_enabled", value).apply()

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean("vibration_enabled", true)
        set(value) = prefs.edit().putBoolean("vibration_enabled", value).apply()

    var leftHanded: Boolean
        get() = prefs.getBoolean("left_handed", false)
        set(value) = prefs.edit().putBoolean("left_handed", value).apply()
}
