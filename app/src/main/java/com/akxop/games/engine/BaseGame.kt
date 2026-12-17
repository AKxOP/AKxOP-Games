package com.akxop.games.engine

import android.graphics.Canvas

enum class GameButton {
    UP, DOWN, LEFT, RIGHT, A, B
}

abstract class BaseGame {
    var width: Float = 0f
    var height: Float = 0f
    var score: Int = 0
        protected set
    var isGameOver: Boolean = false
        protected set
    var isPaused: Boolean = false

    var onScoreChanged: ((Int) -> Unit)? = null
    var onGameOver: ((Int) -> Unit)? = null
    var onSound: ((SoundType) -> Unit)? = null

    protected val pressedButtons = mutableSetOf<GameButton>()

    open fun onSizeChanged(w: Int, h: Int) {
        width = w.toFloat()
        height = h.toFloat()
    }

    abstract fun reset()
    abstract fun update(dt: Float)
    abstract fun draw(canvas: Canvas)

    open fun onButtonDown(button: GameButton) {
        pressedButtons.add(button)
    }

    open fun onButtonUp(button: GameButton) {
        pressedButtons.remove(button)
    }

    open fun onSwipe(dx: Float, dy: Float) {}
    open fun onTap(x: Float, y: Float) {}

    protected fun addScore(points: Int) {
        score += points
        onScoreChanged?.invoke(score)
    }

    protected fun triggerGameOver() {
        if (!isGameOver) {
            isGameOver = true
            onSound?.invoke(SoundType.GAME_OVER)
            onGameOver?.invoke(score)
        }
    }

    protected fun resetBase() {
        score = 0
        isGameOver = false
        isPaused = false
        pressedButtons.clear()
        onScoreChanged?.invoke(0)
    }
}

enum class SoundType {
    CLICK, JUMP, SCORE, HIT, GAME_OVER, POWERUP
}
