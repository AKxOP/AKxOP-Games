package com.akxop.games.games

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.akxop.games.engine.BaseGame
import com.akxop.games.engine.GameButton
import com.akxop.games.engine.SoundType
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

// 1. NEON SNAKE
class NeonSnakeGame : BaseGame() {
    private val cols = 18
    private var rows = 24
    private var cell = 40f
    private var offsetX = 0f
    private var offsetY = 100f

    private val snake = ArrayDeque<Pair<Int, Int>>()
    private var dirX = 1
    private var dirY = 0
    private var nextDirX = 1
    private var nextDirY = 0
    private var food = Pair(9, 9)
    private var timer = 0f
    private var stepTime = 0.13f

    private val gridPaint = Paint().apply { color = Color.parseColor("#161A2E"); style = Paint.Style.STROKE; strokeWidth = 2f }
    private val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00F0FF") }
    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00A8B5") }
    private val foodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF2E93") }

    override fun onSizeChanged(w: Int, h: Int) {
        super.onSizeChanged(w, h)
        val topPad = 110f
        cell = min(w.toFloat() / cols, (h - topPad - 20f) / 24f)
        rows = max(12, ((h - topPad - 20f) / cell).toInt())
        offsetX = (w - cols * cell) / 2f
        offsetY = topPad
    }

    override fun reset() {
        resetBase()
        snake.clear()
        val cx = cols / 2
        val cy = rows / 2
        snake.addLast(Pair(cx, cy))
        snake.addLast(Pair(cx - 1, cy))
        snake.addLast(Pair(cx - 2, cy))
        dirX = 1; dirY = 0; nextDirX = 1; nextDirY = 0
        timer = 0f
        stepTime = 0.13f
        spawnFood()
    }

    private fun spawnFood() {
        var tries = 0
        while (tries < 200) {
            val fx = Random.nextInt(cols)
            val fy = Random.nextInt(rows)
            if (!snake.contains(Pair(fx, fy))) {
                food = Pair(fx, fy)
                return
            }
            tries++
        }
    }

    override fun onButtonDown(button: GameButton) {
        super.onButtonDown(button)
        when (button) {
            GameButton.UP -> if (dirY != 1) { nextDirX = 0; nextDirY = -1 }
            GameButton.DOWN -> if (dirY != -1) { nextDirX = 0; nextDirY = 1 }
            GameButton.LEFT -> if (dirX != 1) { nextDirX = -1; nextDirY = 0 }
            GameButton.RIGHT -> if (dirX != -1) { nextDirX = 1; nextDirY = 0 }
            else -> {}
        }
    }

    override fun onSwipe(dx: Float, dy: Float) {
        if (abs(dx) > abs(dy)) {
            onButtonDown(if (dx > 0) GameButton.RIGHT else GameButton.LEFT)
        } else {
            onButtonDown(if (dy > 0) GameButton.DOWN else GameButton.UP)
        }
    }

    override fun update(dt: Float) {
        if (isGameOver) return
        timer += dt
        if (timer < stepTime) return
        timer = 0f

        dirX = nextDirX
        dirY = nextDirY
        val head = snake.first()
        val nx = head.first + dirX
        val ny = head.second + dirY

        if (nx < 0 || nx >= cols || ny < 0 || ny >= rows || snake.contains(Pair(nx, ny))) {
            triggerGameOver()
            return
        }

        snake.addFirst(Pair(nx, ny))
        if (nx == food.first && ny == food.second) {
            addScore(10)
            onSound?.invoke(SoundType.SCORE)
            stepTime = max(0.065f, stepTime - 0.003f)
            spawnFood()
        } else {
            snake.removeLast()
        }
    }

    override fun draw(canvas: Canvas) {
        for (x in 0..cols) {
            val px = offsetX + x * cell
            canvas.drawLine(px, offsetY, px, offsetY + rows * cell, gridPaint)
        }
        for (y in 0..rows) {
            val py = offsetY + y * cell
            canvas.drawLine(offsetX, py, offsetX + cols * cell, py, gridPaint)
        }
        val fx = offsetX + (food.first + 0.5f) * cell
        val fy = offsetY + (food.second + 0.5f) * cell
        canvas.drawCircle(fx, fy, cell * 0.38f, foodPaint)

        snake.forEachIndexed { idx, part ->
            val left = offsetX + part.first * cell + 3f
            val top = offsetY + part.second * cell + 3f
            val rect = RectF(left, top, left + cell - 6f, top + cell - 6f)
            canvas.drawRoundRect(rect, 8f, 8f, if (idx == 0) headPaint else bodyPaint)
        }
    }
}

// 2. BRICK BREAKER
class BrickBreakerGame : BaseGame() {
    private var paddleX = 0f
    private var paddleW = 180f
    private val paddleH = 26f
    private var ballX = 0f
    private var ballY = 0f
    private var ballVX = 340f
    private var ballVY = -420f
    private val ballR = 16f

    private data class Brick(val rect: RectF, val color: Int, var alive: Boolean = true)
    private val bricks = mutableListOf<Brick>()

    private val paddlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00F0FF") }
    private val ballPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val brickPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun reset() {
        resetBase()
        paddleW = max(140f, width * 0.26f)
        paddleX = (width - paddleW) / 2f
        ballX = width / 2f
        ballY = height - 140f
        ballVX = 320f * if (Random.nextBoolean()) 1 else -1
        ballVY = -440f
        buildBricks()
    }

    private fun buildBricks() {
        bricks.clear()
        if (width <= 0f) return
        val cols = 6
        val rows = 5
        val gap = 10f
        val bw = (width - gap * (cols + 1)) / cols
        val bh = 38f
        val colors = listOf("#FF2E93", "#7B2CFF", "#00F0FF", "#00FF88", "#FFB800")
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val left = gap + c * (bw + gap)
                val top = 120f + r * (bh + gap)
                bricks.add(Brick(RectF(left, top, left + bw, top + bh), Color.parseColor(colors[r % colors.size])))
            }
        }
    }

    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        val speed = width * 0.95f
        if (pressedButtons.contains(GameButton.LEFT)) paddleX -= speed * dt
        if (pressedButtons.contains(GameButton.RIGHT)) paddleX += speed * dt
        paddleX = paddleX.coerceIn(0f, width - paddleW)

        ballX += ballVX * dt
        ballY += ballVY * dt

        if (ballX - ballR < 0f) { ballX = ballR; ballVX = abs(ballVX); onSound?.invoke(SoundType.CLICK) }
        if (ballX + ballR > width) { ballX = width - ballR; ballVX = -abs(ballVX); onSound?.invoke(SoundType.CLICK) }
        if (ballY - ballR < 90f) { ballY = 90f + ballR; ballVY = abs(ballVY); onSound?.invoke(SoundType.CLICK) }

        val paddleTop = height - 70f
        if (ballVY > 0 && ballY + ballR >= paddleTop && ballY - ballR <= paddleTop + paddleH &&
            ballX >= paddleX - ballR && ballX <= paddleX + paddleW + ballR) {
            val hitPos = ((ballX - (paddleX + paddleW / 2f)) / (paddleW / 2f)).coerceIn(-1f, 1f)
            ballVX = hitPos * 520f
            ballVY = -abs(ballVY) * 1.02f
            ballY = paddleTop - ballR
            onSound?.invoke(SoundType.JUMP)
        }

        if (ballY - ballR > height) {
            triggerGameOver()
            return
        }

        for (b in bricks) {
            if (b.alive && b.rect.intersects(ballX - ballR, ballY - ballR, ballX + ballR, ballY + ballR)) {
                b.alive = false
                ballVY = -ballVY
                addScore(15)
                onSound?.invoke(SoundType.SCORE)
                break
            }
        }

        if (bricks.all { !it.alive }) {
            addScore(100)
            onSound?.invoke(SoundType.POWERUP)
            buildBricks()
        }
    }

    override fun draw(canvas: Canvas) {
        for (b in bricks) {
            if (b.alive) {
                brickPaint.color = b.color
                canvas.drawRoundRect(b.rect, 10f, 10f, brickPaint)
            }
        }
        val paddleTop = height - 70f
        canvas.drawRoundRect(RectF(paddleX, paddleTop, paddleX + paddleW, paddleTop + paddleH), 14f, 14f, paddlePaint)
        canvas.drawCircle(ballX, ballY, ballR, ballPaint)
    }
}

// 3. SPACE SHOOTER
class SpaceShooterGame : BaseGame() {
    private var shipX = 0f
    private val shipW = 70f
    private val shipH = 44f
    private var fireCooldown = 0f
    private var spawnTimer = 0f

    private data class Bullet(var x: Float, var y: Float)
    private data class Enemy(var x: Float, var y: Float, var speed: Float)

    private val bullets = mutableListOf<Bullet>()
    private val enemies = mutableListOf<Enemy>()

    private val shipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00F0FF") }
    private val bulletPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00FF88") }
    private val enemyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF2E93") }

    override fun reset() {
        resetBase()
        shipX = width / 2f
        bullets.clear()
        enemies.clear()
        fireCooldown = 0f
        spawnTimer = 0f
    }

    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        val moveSpeed = width * 0.85f
        if (pressedButtons.contains(GameButton.LEFT)) shipX -= moveSpeed * dt
        if (pressedButtons.contains(GameButton.RIGHT)) shipX += moveSpeed * dt
        shipX = shipX.coerceIn(shipW / 2f, width - shipW / 2f)

        fireCooldown -= dt
        if (fireCooldown <= 0f) {
            val fast = pressedButtons.contains(GameButton.A)
            bullets.add(Bullet(shipX, height - 100f))
            onSound?.invoke(SoundType.CLICK)
            fireCooldown = if (fast) 0.16f else 0.28f
        }

        spawnTimer -= dt
        if (spawnTimer <= 0f) {
            val ex = Random.nextFloat() * (width - 80f) + 40f
            val espeed = 160f + min(260f, score * 0.4f)
            enemies.add(Enemy(ex, 100f, espeed))
            spawnTimer = max(0.35f, 1.0f - score * 0.0015f)
        }

        val bIter = bullets.iterator()
        while (bIter.hasNext()) {
            val b = bIter.next()
            b.y -= 820f * dt
            if (b.y < 80f) bIter.remove()
        }

        val eIter = enemies.iterator()
        while (eIter.hasNext()) {
            val e = eIter.next()
            e.y += e.speed * dt
            if (e.y > height - 60f) {
                triggerGameOver()
                return
            }
            var hit = false
            val bi = bullets.iterator()
            while (bi.hasNext()) {
                val b = bi.next()
                if (abs(b.x - e.x) < 34f && abs(b.y - e.y) < 34f) {
                    bi.remove()
                    hit = true
                    break
                }
            }
            if (hit) {
                eIter.remove()
                addScore(20)
                onSound?.invoke(SoundType.SCORE)
            }
        }
    }

    override fun draw(canvas: Canvas) {
        for (b in bullets) {
            canvas.drawRoundRect(RectF(b.x - 5f, b.y - 16f, b.x + 5f, b.y + 16f), 4f, 4f, bulletPaint)
        }
        for (e in enemies) {
            canvas.drawRoundRect(RectF(e.x - 26f, e.y - 22f, e.x + 26f, e.y + 22f), 12f, 12f, enemyPaint)
        }
        val sy = height - 80f
        canvas.drawRoundRect(RectF(shipX - shipW / 2f, sy, shipX + shipW / 2f, sy + shipH), 14f, 14f, shipPaint)
        canvas.drawRect(shipX - 10f, sy - 16f, shipX + 10f, sy + 4f, shipPaint)
    }
}

// 4. FLAPPY NEON
class FlappyNeonGame : BaseGame() {
    private var birdY = 0f
    private var birdVY = 0f
    private val birdR = 24f

    private data class Pipe(var x: Float, val gapY: Float, val gapH: Float, var passed: Boolean = false)
    private val pipes = mutableListOf<Pipe>()
    private var spawnTimer = 0f

    private val birdPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00FF88") }
    private val pipePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#7B2CFF") }

    override fun reset() {
        resetBase()
        birdY = height * 0.45f
        birdVY = 0f
        pipes.clear()
        spawnTimer = 0.6f
    }

    private fun flap() {
        if (isGameOver) return
        birdVY = -520f
        onSound?.invoke(SoundType.JUMP)
    }

    override fun onButtonDown(button: GameButton) {
        super.onButtonDown(button)
        if (button == GameButton.A || button == GameButton.UP) flap()
    }

    override fun onTap(x: Float, y: Float) {
        flap()
    }

    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        birdVY += 1350f * dt
        birdY += birdVY * dt

        if (birdY - birdR < 85f || birdY + birdR > height) {
            triggerGameOver()
            return
        }

        spawnTimer -= dt
        if (spawnTimer <= 0f) {
            val gapH = max(210f, height * 0.25f)
            val gapY = Random.nextFloat() * (height - gapH - 220f) + 140f
            pipes.add(Pipe(width + 60f, gapY, gapH))
            spawnTimer = 1.65f
        }

        val birdX = width * 0.28f
        val pipeW = 86f
        val iter = pipes.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.x -= 260f * dt
            if (!p.passed && p.x + pipeW < birdX) {
                p.passed = true
                addScore(10)
                onSound?.invoke(SoundType.SCORE)
            }
            if (birdX + birdR > p.x && birdX - birdR < p.x + pipeW) {
                if (birdY - birdR < p.gapY || birdY + birdR > p.gapY + p.gapH) {
                    triggerGameOver()
                    return
                }
            }
            if (p.x + pipeW < -20f) iter.remove()
        }
    }

    override fun draw(canvas: Canvas) {
        val pipeW = 86f
        for (p in pipes) {
            canvas.drawRoundRect(RectF(p.x, 85f, p.x + pipeW, p.gapY), 12f, 12f, pipePaint)
            canvas.drawRoundRect(RectF(p.x, p.gapY + p.gapH, p.x + pipeW, height), 12f, 12f, pipePaint)
        }
        canvas.drawCircle(width * 0.28f, birdY, birdR, birdPaint)
    }
}

// 5. NEON PONG (Endless Arcade vs AI)
class NeonPongGame : BaseGame() {
    private var playerX = 0f
    private var aiX = 0f
    private var paddleW = 170f
    private val paddleH = 24f

    private var ballX = 0f
    private var ballY = 0f
    private var ballVX = 320f
    private var ballVY = 420f
    private val ballR = 16f

    private val playerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00F0FF") }
    private val aiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFB800") }
    private val ballPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val linePaint = Paint().apply { color = Color.parseColor("#252B4A"); strokeWidth = 4f }

    override fun reset() {
        resetBase()
        paddleW = max(140f, width * 0.25f)
        playerX = (width - paddleW) / 2f
        aiX = (width - paddleW) / 2f
        resetBall()
    }

    private fun resetBall() {
        ballX = width / 2f
        ballY = height / 2f
        ballVX = 300f * if (Random.nextBoolean()) 1 else -1
        ballVY = 420f
    }

    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        val speed = width * 0.95f
        if (pressedButtons.contains(GameButton.LEFT)) playerX -= speed * dt
        if (pressedButtons.contains(GameButton.RIGHT)) playerX += speed * dt
        playerX = playerX.coerceIn(0f, width - paddleW)

        // Smooth AI tracking
        val aiCenter = aiX + paddleW / 2f
        val aiSpeed = width * 0.62f
        if (ballX > aiCenter + 12f) aiX += aiSpeed * dt
        else if (ballX < aiCenter - 12f) aiX -= aiSpeed * dt
        aiX = aiX.coerceIn(0f, width - paddleW)

        ballX += ballVX * dt
        ballY += ballVY * dt

        if (ballX - ballR < 0f) { ballX = ballR; ballVX = abs(ballVX); onSound?.invoke(SoundType.CLICK) }
        if (ballX + ballR > width) { ballX = width - ballR; ballVX = -abs(ballVX); onSound?.invoke(SoundType.CLICK) }

        val playerTop = height - 70f
        if (ballVY > 0 && ballY + ballR >= playerTop && ballY - ballR <= playerTop + paddleH &&
            ballX >= playerX - ballR && ballX <= playerX + paddleW + ballR) {
            val hit = ((ballX - (playerX + paddleW / 2f)) / (paddleW / 2f)).coerceIn(-1f, 1f)
            ballVX = hit * 540f
            ballVY = -min(760f, abs(ballVY) * 1.05f)
            ballY = playerTop - ballR
            addScore(10)
            onSound?.invoke(SoundType.JUMP)
        }

        val aiBottom = 120f + paddleH
        if (ballVY < 0 && ballY - ballR <= aiBottom && ballY + ballR >= 120f &&
            ballX >= aiX - ballR && ballX <= aiX + paddleW + ballR) {
            ballVY = abs(ballVY) * 1.03f
            ballY = aiBottom + ballR
            onSound?.invoke(SoundType.CLICK)
        }

        if (ballY < 90f) {
            addScore(50)
            onSound?.invoke(SoundType.POWERUP)
            resetBall()
        } else if (ballY > height) {
            triggerGameOver()
        }
    }

    override fun draw(canvas: Canvas) {
        canvas.drawLine(0f, height / 2f, width, height / 2f, linePaint)
        canvas.drawRoundRect(RectF(aiX, 120f, aiX + paddleW, 120f + paddleH), 12f, 12f, aiPaint)
        val playerTop = height - 70f
        canvas.drawRoundRect(RectF(playerX, playerTop, playerX + paddleW, playerTop + paddleH), 12f, 12f, playerPaint)
        canvas.drawCircle(ballX, ballY, ballR, ballPaint)
    }
}
