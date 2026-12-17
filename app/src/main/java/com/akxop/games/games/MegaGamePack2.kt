package com.akxop.games.games

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.akxop.games.engine.BaseGame
import com.akxop.games.engine.GameButton
import com.akxop.games.engine.SoundType
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

// 11. SUBWAY DASH
class SubwayDashGame : BaseGame() {
    private var lane = 1; private var jumpT = 0f; private var spT = 0.8f; private var cT = 0.6f
    private data class Train(val lane: Int, var y: Float)
    private data class Coin(val lane: Int, var y: Float)
    private val trains = mutableListOf<Train>(); private val coins = mutableListOf<Coin>()
    private val pMe = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00FF88") }
    private val pTrn = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF2E63") }
    private val pCoin = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD166") }
    private fun lx(l: Int) = width * (0.25f + l * 0.25f)

    override fun reset() { resetBase(); lane = 1; jumpT = 0f; trains.clear(); coins.clear() }
    override fun onButtonDown(button: GameButton) {
        super.onButtonDown(button)
        if (button == GameButton.LEFT && lane > 0) lane--
        if (button == GameButton.RIGHT && lane < 2) lane++
        if ((button == GameButton.UP || button == GameButton.A) && jumpT <= 0f) { jumpT = 0.55f; onSound?.invoke(SoundType.JUMP) }
    }
    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        if (jumpT > 0f) jumpT -= dt
        val spd = 420f + min(300f, score * 0.4f)
        spT -= dt; if (spT <= 0f) { trains.add(Train(Random.nextInt(3), 80f)); spT = max(0.45f, 1.0f - score * 0.0008f) }
        cT -= dt; if (cT <= 0f) { coins.add(Coin(Random.nextInt(3), 80f)); cT = 0.7f }
        val py = height - 130f
        coins.removeAll { it.y += spd * dt; if (it.lane == lane && abs(it.y - py) < 48f) { addScore(10); onSound?.invoke(SoundType.SCORE); true } else it.y > height + 40f }
        val ti = trains.iterator(); while (ti.hasNext()) { val t = ti.next(); t.y += spd * dt; if (t.lane == lane && abs(t.y - py) < 68f && jumpT <= 0f) { triggerGameOver(); return }; if (t.y > height + 90f) { addScore(5); ti.remove() } }
    }
    override fun draw(canvas: Canvas) {
        for (c in coins) canvas.drawCircle(lx(c.lane), c.y, 15f, pCoin)
        for (t in trains) { val x = lx(t.lane); canvas.drawRoundRect(RectF(x - 32f, t.y - 56f, x + 32f, t.y + 56f), 10f, 10f, pTrn) }
        val r = if (jumpT > 0f) 32f else 22f; canvas.drawCircle(lx(lane), height - 130f, r, pMe)
    }
}

// 12. TANK BATTLE 1990
class TankBattleGame : BaseGame() {
    private var tx = 0f; private var ty = 0f; private var dx = 0f; private var dy = -1f; private var cd = 0f; private var spT = 1f
    private data class Shell(var x: Float, var y: Float, val vx: Float, val vy: Float)
    private data class ETank(var x: Float, var y: Float, val spd: Float)
    private val shells = mutableListOf<Shell>(); private val tanks = mutableListOf<ETank>()
    private val pMe = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD166") }
    private val pEn = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF2E63") }
    private val pSh = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }

    override fun reset() { resetBase(); tx = width * 0.5f; ty = height * 0.7f; dx = 0f; dy = -1f; shells.clear(); tanks.clear() }
    override fun onButtonDown(button: GameButton) {
        super.onButtonDown(button)
        if ((button == GameButton.A || button == GameButton.B) && cd <= 0f && !isGameOver) { shells.add(Shell(tx, ty, dx * 700f, dy * 700f)); cd = 0.25f; onSound?.invoke(SoundType.CLICK) }
    }
    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        if (cd > 0f) cd -= dt
        when {
            pressedButtons.contains(GameButton.LEFT) -> { dx = -1f; dy = 0f; tx -= 260f * dt }
            pressedButtons.contains(GameButton.RIGHT) -> { dx = 1f; dy = 0f; tx += 260f * dt }
            pressedButtons.contains(GameButton.UP) -> { dx = 0f; dy = -1f; ty -= 260f * dt }
            pressedButtons.contains(GameButton.DOWN) -> { dx = 0f; dy = 1f; ty += 260f * dt }
        }
        tx = tx.coerceIn(30f, width - 30f); ty = ty.coerceIn(130f, height - 30f)
        spT -= dt; if (spT <= 0f) { tanks.add(ETank(40f + Random.nextFloat() * (width - 80f), 110f, 100f + min(120f, score * 0.2f))); spT = max(0.6f, 1.5f - score * 0.001f) }
        shells.removeAll { it.x += it.vx * dt; it.y += it.vy * dt; it.x < 0f || it.x > width || it.y < 90f || it.y > height }
        val ti = tanks.iterator()
        while (ti.hasNext()) {
            val e = ti.next(); val vx = tx - e.x; val vy = ty - e.y; val d = max(1f, hypot(vx.toDouble(), vy.toDouble()).toFloat())
            e.x += (vx / d) * e.spd * dt; e.y += (vy / d) * e.spd * dt
            if (shells.removeAll { abs(it.x - e.x) < 28f && abs(it.y - e.y) < 28f }) { addScore(25); onSound?.invoke(SoundType.SCORE); ti.remove(); continue }
            if (d < 40f) { triggerGameOver(); return }
        }
    }
    override fun draw(canvas: Canvas) {
        for (s in shells) canvas.drawCircle(s.x, s.y, 8f, pSh)
        for (e in tanks) canvas.drawRoundRect(RectF(e.x - 22f, e.y - 22f, e.x + 22f, e.y + 22f), 6f, 6f, pEn)
        canvas.drawRoundRect(RectF(tx - 24f, ty - 24f, tx + 24f, ty + 24f), 6f, 6f, pMe)
    }
}

// 13. MOTO STUNT
class MotoStuntGame : BaseGame() {
    private var gy = 0f; private var by = 0f; private var bvy = 0f; private var onG = true; private var spT = 1f
    private data class Ramp(var x: Float, val h: Float)
    private val ramps = mutableListOf<Ramp>()
    private val pGnd = Paint().apply { color = Color.parseColor("#2A2F4F") }
    private val pBike = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF9F1C") }
    private val pRmp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF2E63") }

    override fun reset() { resetBase(); gy = height * 0.78f; by = gy; bvy = 0f; onG = true; ramps.clear() }
    override fun onButtonDown(button: GameButton) { super.onButtonDown(button); if ((button == GameButton.UP || button == GameButton.A) && onG && !isGameOver) { bvy = -780f; onG = false; onSound?.invoke(SoundType.JUMP) } }
    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        gy = height * 0.78f; val spd = 340f + min(280f, score * 0.4f)
        bvy += 1900f * dt; by += bvy * dt; if (by >= gy) { by = gy; bvy = 0f; onG = true }
        spT -= dt; if (spT <= 0f) { ramps.add(Ramp(width + 40f, 38f + Random.nextFloat() * 35f)); spT = max(0.75f, 1.5f - score * 0.001f) }
        val px = width * 0.25f
        val ri = ramps.iterator(); while (ri.hasNext()) { val r = ri.next(); r.x -= spd * dt; if (abs(r.x - px) < 34f && by > gy - r.h) { triggerGameOver(); return }; if (r.x < -40f) { addScore(15); onSound?.invoke(SoundType.SCORE); ri.remove() } }
    }
    override fun draw(canvas: Canvas) {
        canvas.drawRect(0f, gy, width, height, pGnd)
        for (r in ramps) canvas.drawRect(r.x - 20f, gy - r.h, r.x + 20f, gy, pRmp)
        val px = width * 0.25f; canvas.drawRoundRect(RectF(px - 28f, by - 36f, px + 28f, by), 10f, 10f, pBike)
    }
}

// 14. PENALTY KICK
class PenaltyKickGame : BaseGame() {
    private var gkX = 0f; private var gkDir = 1f; private var aimX = 0f; private var bx = 0f; private var by = 0f; private var bvx = 0f; private var bvy = 0f; private var kicking = false
    private val pFld = Paint().apply { color = Color.parseColor("#14532D") }
    private val pGoal = Paint().apply { color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 8f }
    private val pGk = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF2E63") }
    private val pBall = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val pAim = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD166") }

    override fun reset() { resetBase(); gkX = width * 0.5f; aimX = width * 0.5f; resetBall() }
    private fun resetBall() { bx = width * 0.5f; by = height * 0.82f; kicking = false }
    override fun onButtonDown(button: GameButton) {
        super.onButtonDown(button)
        if ((button == GameButton.A || button == GameButton.UP) && !kicking && !isGameOver) {
            kicking = true; bvx = (aimX - bx) * 2.2f; bvy = -900f; onSound?.invoke(SoundType.JUMP)
        }
    }
    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        val gl = width * 0.16f; val gr = width * 0.84f
        if (pressedButtons.contains(GameButton.LEFT)) aimX -= 460f * dt
        if (pressedButtons.contains(GameButton.RIGHT)) aimX += 460f * dt
        aimX = aimX.coerceIn(gl + 20f, gr - 20f)
        gkX += gkDir * (260f + min(260f, score * 3f)) * dt
        if (gkX < gl + 40f) gkDir = 1f; if (gkX > gr - 40f) gkDir = -1f
        if (kicking) {
            bx += bvx * dt; by += bvy * dt
            if (by <= height * 0.28f) {
                if (abs(bx - gkX) < 58f) { triggerGameOver(); return }
                else { addScore(10); onSound?.invoke(SoundType.POWERUP); resetBall() }
            }
        }
    }
    override fun draw(canvas: Canvas) {
        canvas.drawRect(0f, 85f, width, height, pFld)
        canvas.drawRect(width * 0.16f, height * 0.18f, width * 0.84f, height * 0.30f, pGoal)
        canvas.drawRoundRect(RectF(gkX - 42f, height * 0.24f, gkX + 42f, height * 0.30f), 10f, 10f, pGk)
        if (!kicking) canvas.drawCircle(aimX, height * 0.26f, 10f, pAim)
        canvas.drawCircle(bx, by, 20f, pBall)
    }
}

// 15. HELI RESCUE
class HeliRescueGame : BaseGame() {
    private var hy = 0f; private var hvy = 0f; private var spT = 0.9f
    private data class Wall(var x: Float, val y: Float, val h: Float)
    private val walls = mutableListOf<Wall>()
    private val pHeli = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00FF88") }
    private val pWall = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#7B2CFF") }

    override fun reset() { resetBase(); hy = height * 0.5f; hvy = 0f; walls.clear() }
    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        val lift = pressedButtons.contains(GameButton.A) || pressedButtons.contains(GameButton.UP)
        hvy += (if (lift) -1100f else 950f) * dt; hvy = hvy.coerceIn(-460f, 460f); hy += hvy * dt
        if (hy < 110f || hy > height - 30f) { triggerGameOver(); return }
        spT -= dt; if (spT <= 0f) { walls.add(Wall(width + 40f, 150f + Random.nextFloat() * (height - 280f), 130f)); spT = max(0.75f, 1.4f - score * 0.001f) }
        val hx = width * 0.25f
        val wi = walls.iterator(); while (wi.hasNext()) { val w = wi.next(); w.x -= (280f + min(200f, score * 0.3f)) * dt; if (abs(w.x - hx) < 34f && hy > w.y && hy < w.y + w.h) { triggerGameOver(); return }; if (w.x < -40f) { addScore(10); onSound?.invoke(SoundType.SCORE); wi.remove() } }
    }
    override fun draw(canvas: Canvas) {
        for (w in walls) canvas.drawRoundRect(RectF(w.x - 22f, w.y, w.x + 22f, w.y + w.h), 10f, 10f, pWall)
        canvas.drawRoundRect(RectF(width * 0.25f - 26f, hy - 16f, width * 0.25f + 26f, hy + 16f), 10f, 10f, pHeli)
    }
}

// 16. FRUIT SLICE PAD
class FruitSliceGame : BaseGame() {
    private var bx = 0f; private var by = 0f; private var spT = 0.7f
    private data class Item(var x: Float, var y: Float, var vx: Float, var vy: Float, val bomb: Boolean)
    private val items = mutableListOf<Item>()
    private val pBlade = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00F0FF") }
    private val pFruit = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00FF88") }
    private val pBomb = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF2E63") }

    override fun reset() { resetBase(); bx = width * 0.5f; by = height * 0.5f; items.clear() }
    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        if (pressedButtons.contains(GameButton.LEFT)) bx -= 560f * dt; if (pressedButtons.contains(GameButton.RIGHT)) bx += 560f * dt
        if (pressedButtons.contains(GameButton.UP)) by -= 560f * dt; if (pressedButtons.contains(GameButton.DOWN)) by += 560f * dt
        bx = bx.coerceIn(25f, width - 25f); by = by.coerceIn(120f, height - 25f)
        spT -= dt; if (spT <= 0f) { items.add(Item(60f + Random.nextFloat() * (width - 120f), height, (Random.nextFloat() - 0.5f) * 200f, -850f - Random.nextFloat() * 200f, Random.nextFloat() < 0.22f)); spT = max(0.35f, 0.85f - score * 0.001f) }
        val ii = items.iterator()
        while (ii.hasNext()) {
            val it = ii.next(); it.x += it.vx * dt; it.y += it.vy * dt; it.vy += 900f * dt
            if (hypot((it.x - bx).toDouble(), (it.y - by).toDouble()) < 44f) {
                if (it.bomb) { triggerGameOver(); return }
                addScore(15); onSound?.invoke(SoundType.SCORE); ii.remove(); continue
            }
            if (it.y > height + 60f) ii.remove()
        }
    }
    override fun draw(canvas: Canvas) {
        for (it in items) canvas.drawCircle(it.x, it.y, 24f, if (it.bomb) pBomb else pFruit)
        canvas.drawCircle(bx, by, 22f, pBlade)
    }
}

// 17. DINO RUN
class DinoRunGame : BaseGame() {
    private var gy = 0f; private var dy = 0f; private var dvy = 0f; private var onG = true; private var spT = 1f; private var acc = 0f
    private data class Cac(var x: Float, val h: Float)
    private val cacs = mutableListOf<Cac>()
    private val pGnd = Paint().apply { color = Color.parseColor("#334155"); strokeWidth = 6f }
    private val pDino = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00FF88") }
    private val pCac = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF2E63") }

    override fun reset() { resetBase(); gy = height * 0.78f; dy = gy; dvy = 0f; onG = true; cacs.clear() }
    override fun onButtonDown(button: GameButton) { super.onButtonDown(button); if ((button == GameButton.UP || button == GameButton.A) && onG && !isGameOver) { dvy = -780f; onG = false; onSound?.invoke(SoundType.JUMP) } }
    override fun onTap(x: Float, y: Float) { if (onG && !isGameOver) { dvy = -780f; onG = false; onSound?.invoke(SoundType.JUMP) } }
    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        gy = height * 0.78f; val spd = 340f + min(300f, score * 0.35f)
        dvy += 1950f * dt; dy += dvy * dt; if (dy >= gy) { dy = gy; dvy = 0f; onG = true }
        acc += dt; if (acc >= 0.15f) { acc = 0f; addScore(1) }
        spT -= dt; if (spT <= 0f) { cacs.add(Cac(width + 30f, 44f + Random.nextFloat() * 34f)); spT = max(0.7f, 1.4f - score * 0.001f) }
        val px = width * 0.2f
        val ci = cacs.iterator(); while (ci.hasNext()) { val c = ci.next(); c.x -= spd * dt; if (abs(c.x - px) < 28f && dy > gy - c.h) { triggerGameOver(); return }; if (c.x < -30f) ci.remove() }
    }
    override fun draw(canvas: Canvas) {
        canvas.drawLine(0f, gy, width, gy, pGnd)
        for (c in cacs) canvas.drawRect(c.x - 16f, gy - c.h, c.x + 16f, gy, pCac)
        canvas.drawRoundRect(RectF(width * 0.2f - 20f, dy - 54f, width * 0.2f + 20f, dy), 8f, 8f, pDino)
    }
}

// 18. ALIEN INVADERS
class AlienInvadersGame : BaseGame() {
    private var sx = 0f; private var dir = 1f; private var cd = 0f
    private data class Inv(var x: Float, var y: Float)
    private data class Las(var x: Float, var y: Float)
    private val invs = mutableListOf<Inv>(); private val lass = mutableListOf<Las>()
    private val pMe = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00F0FF") }
    private val pInv = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#7B2CFF") }
    private val pLas = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00FF88") }

    override fun reset() { resetBase(); sx = width * 0.5f; dir = 1f; lass.clear(); spawnWave() }
    private fun spawnWave() {
        invs.clear(); if (width <= 0f) return
        val cols = 6; val gap = width / (cols + 1)
        for (r in 0..3) for (c in 1..cols) invs.add(Inv(c * gap, 130f + r * 54f))
    }
    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        if (pressedButtons.contains(GameButton.LEFT)) sx -= 420f * dt; if (pressedButtons.contains(GameButton.RIGHT)) sx += 420f * dt
        sx = sx.coerceIn(30f, width - 30f)
        cd -= dt; if (cd <= 0f && pressedButtons.contains(GameButton.A)) { lass.add(Las(sx, height - 95f)); cd = 0.24f; onSound?.invoke(SoundType.CLICK) }
        lass.removeAll { it.y -= 780f * dt; it.y < 90f }
        var hitEdge = false
        for (i in invs) { i.x += dir * (90f + min(140f, score * 0.2f)) * dt; if (i.x < 30f || i.x > width - 30f) hitEdge = true }
        if (hitEdge) { dir = -dir; for (i in invs) { i.y += 28f; if (i.y > height - 100f) { triggerGameOver(); return } } }
        val ii = invs.iterator(); while (ii.hasNext()) { val i = ii.next(); if (lass.removeAll { abs(it.x - i.x) < 28f && abs(it.y - i.y) < 24f }) { addScore(20); onSound?.invoke(SoundType.SCORE); ii.remove() } }
        if (invs.isEmpty()) { addScore(100); onSound?.invoke(SoundType.POWERUP); spawnWave() }
    }
    override fun draw(canvas: Canvas) {
        for (l in lass) canvas.drawRect(l.x - 4f, l.y - 14f, l.x + 4f, l.y + 14f, pLas)
        for (i in invs) canvas.drawRoundRect(RectF(i.x - 20f, i.y - 15f, i.x + 20f, i.y + 15f), 8f, 8f, pInv)
        canvas.drawRoundRect(RectF(sx - 30f, height - 80f, sx + 30f, height - 50f), 10f, 10f, pMe)
    }
}

// 19. MEMORY SIMON
class MemorySimonGame : BaseGame() {
    private val seq = mutableListOf<Int>(); private var showIdx = 0; private var inputIdx = 0; private var showing = true; private var timer = 0f; private var activePad = -1
    private val clrs = listOf("#00F0FF", "#FF2E93", "#00FF88", "#FFD166")
    private val labels = listOf("▲ UP", "▶ RIGHT", "▼ DOWN", "◀ LEFT")
    private val pPad = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textAlign = Paint.Align.CENTER; textSize = 32f; isFakeBoldText = true }

    override fun reset() { resetBase(); seq.clear(); addNext() }
    private fun addNext() { seq.add(Random.nextInt(4)); showing = true; showIdx = 0; inputIdx = 0; timer = 0.5f; activePad = -1 }
    override fun onButtonDown(button: GameButton) {
        super.onButtonDown(button); if (showing || isGameOver) return
        val idx = when (button) { GameButton.UP -> 0; GameButton.RIGHT -> 1; GameButton.DOWN -> 2; GameButton.LEFT -> 3; else -> return }
        activePad = idx; timer = 0.2f; onSound?.invoke(SoundType.CLICK)
        if (idx == seq[inputIdx]) {
            inputIdx++
            if (inputIdx >= seq.size) { addScore(seq.size * 10); onSound?.invoke(SoundType.POWERUP); addNext() }
        } else triggerGameOver()
    }
    override fun update(dt: Float) {
        if (isGameOver) return
        timer -= dt
        if (showing) {
            if (timer <= 0f) {
                if (activePad != -1) { activePad = -1; timer = 0.22f }
                else if (showIdx < seq.size) { activePad = seq[showIdx++]; onSound?.invoke(SoundType.JUMP); timer = 0.5f }
                else showing = false
            }
        } else if (timer <= 0f) activePad = -1
    }
    override fun draw(canvas: Canvas) {
        val cx = width * 0.5f; val cy = height * 0.52f; val r = min(width, height) * 0.16f
        val pos = listOf(Pair(cx, cy - r * 1.6f), Pair(cx + r * 1.6f, cy), Pair(cx, cy + r * 1.6f), Pair(cx - r * 1.6f, cy))
        for (i in 0..3) {
            pPad.color = Color.parseColor(clrs[i]); pPad.alpha = if (activePad == i) 255 else 90
            canvas.drawCircle(pos[i].first, pos[i].second, r, pPad)
            canvas.drawText(labels[i], pos[i].first, po
