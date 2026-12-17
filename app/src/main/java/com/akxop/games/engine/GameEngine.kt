package com.akxop.games.engine

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.abs

class GameEngine @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : SurfaceView(context, attrs), SurfaceHolder.Callback {

    private var gameThread: Thread? = null
    @Volatile
    private var running = false
    private var game: BaseGame? = null

    private var downX = 0f
    private var downY = 0f
    private var touchStartTime = 0L

    init {
        holder.addCallback(this)
        isFocusable = true
    }

    fun setGame(newGame: BaseGame) {
        game = newGame
        if (width > 0 && height > 0) {
            newGame.onSizeChanged(width, height)
            newGame.reset()
        }
    }

    fun getGame(): BaseGame? = game

    override fun surfaceCreated(holder: SurfaceHolder) {
        game?.let {
            if (width > 0 && height > 0) {
                it.onSizeChanged(width, height)
                if (it.score == 0 && !it.isGameOver) {
                    it.reset()
                }
            }
        }
        startLoop()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        game?.onSizeChanged(width, height)
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        stopLoop()
    }

    fun resumeGame() {
        game?.isPaused = false
        if (holder.surface.isValid && !running) {
            startLoop()
        }
    }

    fun pauseGame() {
        game?.isPaused = true
    }

    private fun startLoop() {
        if (running) return
        running = true
        gameThread = Thread {
            val fixedDt = 1f / 60f
            var lastTime = System.nanoTime()
            var accumulator = 0f

            while (running) {
                val now = System.nanoTime()
                var frameTime = (now - lastTime) / 1_000_000_000f
                lastTime = now
                if (frameTime > 0.05f) frameTime = 0.05f

                accumulator += frameTime
                val currentGame = game

                if (currentGame != null && !currentGame.isPaused) {
                    while (accumulator >= fixedDt) {
                        currentGame.update(fixedDt)
                        accumulator -= fixedDt
                    }
                } else {
                    accumulator = 0f
                }

                val canvas = try {
                    holder.lockCanvas()
                } catch (_: Exception) {
                    null
                }

                if (canvas != null) {
                    try {
                        synchronized(holder) {
                            canvas.drawColor(Color.parseColor("#0D0F1A"))
                            currentGame?.draw(canvas)
                        }
                    } finally {
                        try {
                            holder.unlockCanvasAndPost(canvas)
                        } catch (_: Exception) {
                        }
                    }
                }

                val elapsedMs = (System.nanoTime() - now) / 1_000_000L
                val sleepMs = 16L - elapsedMs
                if (sleepMs > 0) {
                    try {
                        Thread.sleep(sleepMs)
                    } catch (_: InterruptedException) {
                        break
                    }
                }
            }
        }.apply { start() }
    }

    fun stopLoop() {
        running = false
        try {
            gameThread?.join(500)
        } catch (_: InterruptedException) {
        }
        gameThread = null
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val currentGame = game ?: return false
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                touchStartTime = System.currentTimeMillis()
                return true
            }
            MotionEvent.ACTION_UP -> {
                val dx = event.x - downX
                val dy = event.y - downY
                val dist = abs(dx) + abs(dy)
                if (dist > 60f) {
                    currentGame.onSwipe(dx, dy)
                } else if (System.currentTimeMillis() - touchStartTime < 350L) {
                    currentGame.onTap(event.x, event.y)
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
