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
        // Top Keypad & Movie Classics
        GameMeta("nokia_cricket", "Nokia 1600 Cricket", "Classic", "🏏", "#00FF88"),
        GameMeta("avatar_pandora", "Avatar: Pandora Run", "Action", "🏹", "#00BBF9"),
        GameMeta("nokia_bounce", "Nokia Bounce", "Classic", "🔴", "#FF2E4C"),
        GameMeta("space_impact", "Space Impact", "Action", "👾", "#00F0FF"),
        GameMeta("prince_sands", "Prince of Sands", "Action", "🗡️", "#FFD166"),

        // Racing & Simulators
        GameMeta("asphalt_nitro", "Asphalt Nitro", "Arcade", "🏁", "#FF2E93"),
        GameMeta("turbo_highway", "Turbo Highway", "Arcade", "🏎️", "#FFB800"),
        GameMeta("moto_stunt", "Moto Stunt", "Arcade", "🏍️", "#FF9F1C"),
        GameMeta("sky_pilot", "Sky Pilot Sim", "Action", "✈️", "#00F0FF"),
        GameMeta("heli_rescue", "Heli Rescue", "Arcade", "🚁", "#00FF88"),

        // Action & Adventure
        GameMeta("zombie_outbreak", "Zombie Outbreak", "Action", "🧟", "#22C55E"),
        GameMeta("tank_battle", "Tank Battle 1990", "Action", "🛡️", "#FFD166"),
        GameMeta("subway_dash", "Subway Dash", "Arcade", "🏃", "#00FF88"),
        GameMeta("space_shooter", "Space Shooter", "Action", "🚀", "#7B2CFF"),
        GameMeta("alien_invaders", "Alien Invaders", "Classic", "🛸", "#7B2CFF"),

        // Sports, Puzzle & Classic Arcade
        GameMeta("penalty_kick", "Penalty Kick", "Arcade", "⚽", "#22C55E"),
        GameMeta("block_stack", "Block Stack (Tetris)", "Classic", "🧩", "#00F0FF"),
        GameMeta("memory_simon", "Memory Simon", "Classic", "🧠", "#FF2E93"),
        GameMeta("stack_tower", "Stack Tower", "Arcade", "🏗️", "#FFD166"),
        GameMeta("fruit_slice", "Fruit Slice Pad", "Arcade", "🍉", "#00FF88"),
        GameMeta("dino_run", "Dino Run", "Classic", "🦖", "#00FF88"),
        GameMeta("neon_snake", "Neon Snake", "Classic", "🐍", "#00F0FF"),
        GameMeta("brick_breaker", "Brick Breaker", "Arcade", "🧱", "#FF2E93"),
        GameMeta("flappy_neon", "Flappy Neon", "Arcade", "⚡", "#00FF88"),
        GameMeta("neon_pong", "Neon Pong", "Classic", "🏓", "#FFB800")
    )

    fun findById(id: String): GameMeta? = allGames.find { it.id == id }

    fun createGame(id: String): BaseGame {
        return when (id) {
            "nokia_cricket" -> NokiaCricketGame()
            "avatar_pandora" -> AvatarPandoraGame()
            "nokia_bounce" -> NokiaBounceGame()
            "space_impact" -> SpaceImpactGame()
            "prince_sands" -> PrinceOfSandsGame()
            "asphalt_nitro" -> AsphaltNitroGame()
            "turbo_highway" -> TurboHighwayGame()
            "moto_stunt" -> MotoStuntGame()
            "sky_pilot" -> SkyPilotSimGame()
            "heli_rescue" -> HeliRescueGame()
            "zombie_outbreak" -> ZombieOutbreakGame()
            "tank_battle" -> TankBattleGame()
            "subway_dash" -> SubwayDashGame()
            "space_shooter" -> SpaceShooterGame()
            "alien_invaders" -> AlienInvadersGame()
            "penalty_kick" -> PenaltyKickGame()
            "block_stack" -> BlockStackGame()
            "memory_simon" -> MemorySimonGame()
            "stack_tower" -> StackTowerGame()
            "fruit_slice" -> FruitSliceGame()
            "dino_run" -> DinoRunGame()
            "neon_snake" -> NeonSnakeGame()
            "brick_breaker" -> BrickBreakerGame()
            "flappy_neon" -> FlappyNeonGame()
            "neon_pong" -> NeonPongGame()
            else -> NeonSnakeGame()
        }
    }
}
