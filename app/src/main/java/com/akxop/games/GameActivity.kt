package com.akxop.games

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.akxop.games.data.ScoreStore
import com.akxop.games.engine.BaseGame
import com.akxop.games.engine.GameEngine
import com.akxop.games.engine.GamepadView
import com.akxop.games.engine.SoundSynth
import com.akxop.games.games.GameRegistry

class GameActivity : AppCompatActivity() {

    private lateinit var gameEngine: GameEngine
    private lateinit var gamepadView: GamepadView
    private lateinit var scoreText: TextView
    private lateinit var bestText: TextView
    private lateinit var store: ScoreStore

    private var gameId: String = ""
    private var gameTitle: String = "Game"
    private var activeGame: BaseGame? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        store = ScoreStore(this)
        SoundSynth.enabled = store.soundEnabled

        gameId = intent.getStringExtra("GAME_ID") ?: "neon_snake"
        val meta = GameRegistry.findById(gameId)
        gameTitle = meta?.title ?: "AKxOP Game"
        store.recordPlayed(gameId)

        // Root 70/30 vertical split layout
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0D0F1A"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Top 70%: Game Container + Floating HUD
        val topContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                70f
            )
        }

        gameEngine = GameEngine(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        topContainer.addView(gameEngine)

        // Top HUD bar (Title | Score | Best)
        val hud = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#AA0D0F1A"))
            setPadding(28, 18, 28, 18)
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
            )
        }

        val titleView = TextView(this).apply {
            text = gameTitle
            setTextColor(Color.parseColor("#00F0FF"))
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f)
        }

        scoreText = TextView(this).apply {
            text = "SCORE: 0"
            setTextColor(Color.WHITE)
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val savedBest = store.getHighScore(gameId)
        bestText = TextView(this).apply {
            text = "BEST: $savedBest"
            setTextColor(Color.parseColor("#FF2E93"))
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        hud.addView(titleView)
        hud.addView(scoreText)
        hud.addView(bestText)
        topContainer.addView(hud)

        // Bottom 30%: Neon Gamepad
        gamepadView = GamepadView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                30f
            )
            hapticsEnabled = store.vibrationEnabled
            leftHanded = store.leftHanded
        }

        root.addView(topContainer)
        root.addView(gamepadView)
        setContentView(root)

        setupGame()
    }

    private fun setupGame() {
        val game = GameRegistry.createGame(gameId)
        activeGame = game

        game.onScoreChanged = { newScore ->
            runOnUiThread {
                scoreText.text = "SCORE: $newScore"
                val best = store.getHighScore(gameId)
                if (newScore > best) {
                    bestText.text = "BEST: $newScore"
                }
            }
        }

        game.onSound = { soundType ->
            SoundSynth.play(soundType)
        }

        game.onGameOver = { finalScore ->
            val isNewBest = store.saveHighScore(gameId, finalScore)
            runOnUiThread {
                bestText.text = "BEST: ${store.getHighScore(gameId)}"
                showGameOverDialog(finalScore, isNewBest)
            }
        }

        gamepadView.onButtonDown = { btn -> game.onButtonDown(btn) }
        gamepadView.onButtonUp = { btn -> game.onButtonUp(btn) }
        gamepadView.onPauseClick = { showPauseDialog() }

        gameEngine.setGame(game)
    }

    private fun showPauseDialog() {
        gameEngine.pauseGame()
        val items = arrayOf(
            "Resume",
            "Restart",
            "Sound: ${if (store.soundEnabled) "ON" else "OFF"}",
            "Vibration: ${if (store.vibrationEnabled) "ON" else "OFF"}",
            "Controls: ${if (store.leftHanded) "Left-Handed" else "Right-Handed"}",
            "Exit to Launcher"
        )
        AlertDialog.Builder(this)
            .setTitle("⏸ $gameTitle")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> gameEngine.resumeGame()
                    1 -> {
                        activeGame?.reset()
                        gameEngine.resumeGame()
                    }
                    2 -> {
                        store.soundEnabled = !store.soundEnabled
                        SoundSynth.enabled = store.soundEnabled
                        gameEngine.resumeGame()
                    }
                    3 -> {
                        store.vibrationEnabled = !store.vibrationEnabled
                        gamepadView.hapticsEnabled = store.vibrationEnabled
                        gameEngine.resumeGame()
                    }
                    4 -> {
                        store.leftHanded = !store.leftHanded
                        gamepadView.leftHanded = store.leftHanded
                        gameEngine.resumeGame()
                    }
                    5 -> finish()
                }
            }
            .setOnCancelListener { gameEngine.resumeGame() }
            .show()
    }

    private fun showGameOverDialog(finalScore: Int, isNewBest: Boolean) {
        val msg = buildString {
            append("Final Score: $finalScore\n")
            append("Best Score: ${store.getHighScore(gameId)}")
            if (isNewBest && finalScore > 0) append("\n\n🔥 NEW HIGH SCORE!")
        }
        AlertDialog.Builder(this)
            .setTitle("GAME OVER")
            .setMessage(msg)
            .setCancelable(false)
            .setPositiveButton("Play Again") { _, _ ->
                activeGame?.reset()
            }
            .setNegativeButton("Exit") { _, _ ->
                finish()
            }
            .show()
    }

    override fun onPause() {
        super.onPause()
        gameEngine.pauseGame()
    }

    override fun onResume() {
        super.onResume()
        gameEngine.resumeGame()
    }

    override fun onDestroy() {
        gameEngine.stopLoop()
        super.onDestroy()
    }
}
