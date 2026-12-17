package com.akxop.games.games

import com.akxop.games.engine.BaseGame

data class GameMeta(
    val id: String,
    val title: String,
    val category: String,
    val emoji: String,
    val accentColor: String
)

object GameRegistry {
    val allGames = listOf(
        GameMeta("neon_snake", "Neon Snake", "Classic", "🐍", "#00F0FF"),
        GameMeta("brick_breaker", "Brick Breaker", "Arcade", "🧱", "#FF2E93"),
        GameMeta("space_shooter", "Space Shooter", "Action", "🚀", "#7B2CFF"),
        GameMeta("flappy_neon", "Flappy Neon", "Arcade", "⚡", "#00FF88"),
        GameMeta("neon_pong", "Neon Pong", "Classic", "🏓", "#FFB800")
    )

    fun findById(id: String): GameMeta? = allGames.find { it.id == id }

    fun createGame(id: String): BaseGame {
        return when (id) {
            "neon_snake" -> NeonSnakeGame()
            "brick_breaker" -> BrickBreakerGame()
            "space_shooter" -> SpaceShooterGame()
            "flappy_neon" -> FlappyNeonGame()
            "neon_pong" -> NeonPongGame()
            else -> NeonSnakeGame()
        }
    }
}
