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

// 6. ASPHALT NITRO
class AsphaltNitroGame : BaseGame() {
    private var cx = 0f; private var off = 0f; private var nitro = 60f; private var spT = 0.7f; private var nT = 1.8f; private var acc = 0f
    private data class Car(var x: Float, var y: Float, val c: Int)
    private val cars = mutableListOf<Car>(); private val cans = mutableListOf<Pair<Float, Float>>()
    private val pRoad = Paint().apply { color = Color.parseColor("#181A28") }
    private val pMe = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00F0FF") }
    private val pNit = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00FF88") }
    private val pCar = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun reset() { resetBase(); cx = width * 0.5f; nitro = 60f; cars.clear(); cans.clear() }
    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        val rl = width * 0.1f; val rr = width * 0.9f
        if (pressedButtons.contains(GameButton.LEFT)) cx -= width * 0.85f * dt
        if (pressedButtons.contains(GameButton.RIGHT)) cx += width * 0.85f * dt
        cx = cx.coerceIn(rl + 32f, rr - 32f)
        val boost = (pressedButtons.contains(GameButton.A) || pressedButtons.contains(GameButton.UP)) && nitro > 2f
        nitro = if (boost) max(0f, nitro - 30f * dt) else min(100f, nitro + 4f * dt)
        val spd = (480f + min(340f, score * 0.4f)) * if (boost) 1.55f else 1f
        off = (off + spd * dt) % 100f
        acc += dt * if (boost) 2.5f else 1f; if (acc >= 0.2f) { acc = 0f; addScore(3) }
        spT -= dt; if (spT <= 0f) { cars.add(Car(rl + 40f + Random.nextFloat() * (rr - rl - 80f), 80f, Color.parseColor(listOf("#FF2E93", "#FFB800", "#7B2CFF").random()))); spT = max(0.35f, 0.95f - score * 0.0008f) }
        nT -= dt; if (nT <= 0f) { cans.add(Pair(rl + 40f + Random.nextFloat() * (rr - rl - 80f), 80f)); nT = 2.4f }
        val py = height - 125f
        val nextCans = mutableListOf<Pair<Float, Float>>()
        for (c in cans) { val ny = c.second + spd * 0.7f * dt; if (abs(c.first - cx) < 44f && abs(ny - py) < 60f) { nitro = min(100f, nitro + 35f); addScore(25); onSound?.invoke(SoundType.POWERUP) } else if (ny < height + 40f) nextCans.add(Pair(c.first, ny)) }
        cans.clear(); cans.addAll(nextCans)
        val ci = cars.iterator(); while (ci.hasNext()) { val r = ci.next(); r.y += spd * 0.72f * dt; if (abs(r.x - cx) < 48f && abs(r.y - py) < 86f) { triggerGameOver(); return }; if (r.y > height + 80f) { addScore(10); ci.remove() } }
    }
    override fun draw(canvas: Canvas) {
        canvas.drawRect(width * 0.1f, 85f, width * 0.9f, height, pRoad)
        for (c in cans) canvas.drawCircle(c.first, c.second, 17f, pNit)
        for (r in cars) { pCar.color = r.c; canvas.drawRoundRect(RectF(r.x - 26f, r.y - 46f, r.x + 26f, r.y + 46f), 12f, 12f, pCar) }
        val py = height - 125f; canvas.drawRoundRect(RectF(cx - 26f, py - 46f, cx + 26f, py + 46f), 12f, 12f, pMe)
    }
}

// 7. TURBO HIGHWAY
class TurboHighwayGame : BaseGame() {
    private var lane = 1; private var cx = 0f; private var spT = 0.8f; private var acc = 0f
    private data class TCar(val lane: Int, var y: Float, val c: Int)
    private val cars = mutableListOf<TCar>()
    private val pRoad = Paint().apply { color = Color.parseColor("#1A1D2E") }
    private val pMe = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00F0FF") }
    private val pCar = Paint(Paint.ANTI_ALIAS_FLAG)

    private fun lx(l: Int): Float { val rw = min(width * 0.78f, 520f); val left = (width - rw) / 2f; return left + (rw / 3f) * (l + 0.5f) }
    override fun reset() { resetBase(); lane = 1; cx = if (width > 0f) lx(1) else 0f; cars.clear() }
    override fun onButtonDown(button: GameButton) { super.onButtonDown(button); if (button == GameButton.LEFT && lane > 0) lane--; if (button == GameButton.RIGHT && lane < 2) lane++ }
    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        val spd = (440f + min(350f, score * 0.45f)) * if (pressedButtons.contains(GameButton.A)) 1.45f else 1f
        cx += (lx(lane) - cx) * min(1f, dt * 16f)
        acc += dt; if (acc >= 0.25f) { acc = 0f; addScore(2) }
        spT -= dt; if (spT <= 0f) { cars.add(TCar(Random.nextInt(3), 80f, Color.parseColor(listOf("#FF2E93", "#FFB800", "#00FF88").random()))); spT = max(0.42f, 1.05f - score * 0.001f) }
        val py = height - 130f
        val ci = cars.iterator(); while (ci.hasNext()) { val t = ci.next(); t.y += spd * 0.78f * dt; if (abs(lx(t.lane) - cx) < 50f && abs(t.y - py) < 90f) { triggerGameOver(); return }; if (t.y > height + 80f) { addScore(10); ci.remove() } }
    }
    override fun draw(canvas: Canvas) {
        val rw = min(width * 0.78f, 520f); val left = (width - rw) / 2f
        canvas.drawRect(left, 85f, left + rw, height, pRoad)
        for (t in cars) { pCar.color = t.c; val tx = lx(t.lane); canvas.drawRoundRect(RectF(tx - 30f, t.y - 50f, tx + 30f, t.y + 50f), 12f, 12f, pCar) }
        canvas.drawRoundRect(RectF(cx - 30f, height - 180f, cx + 30f, height - 80f), 12f, 12f, pMe)
    }
}

// 8. SKY PILOT SIM
class SkyPilotSimGame : BaseGame() {
    private var py = 0f; private var pvy = 0f; private var fuel = 100f; private var rT = 1f; private var sT = 1.5f
    private data class Ring(var x: Float, var y: Float, var ok: Boolean = false)
    private data class Storm(var x: Float, var y: Float, val r: Float)
    private val rings = mutableListOf<Ring>(); private val storms = mutableListOf<Storm>()
    private val pSky = Paint().apply { color = Color.parseColor("#0B1D3A") }
    private val pPln = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00F0FF") }
    private val pRng = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00FF88"); style = Paint.Style.STROKE; strokeWidth = 8f }
    private val pStm = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF2E63") }
    private val pHud = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD166"); textSize = 30f; isFakeBoldText = true }

    override fun reset() { resetBase(); py = height * 0.5f; pvy = 0f; fuel = 100f; rings.clear(); storms.clear() }
    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        val spd = if (pressedButtons.contains(GameButton.A)) 390f else 260f
        if (pressedButtons.contains(GameButton.UP)) pvy -= 900f * dt else if (pressedButtons.contains(GameButton.DOWN)) pvy += 900f * dt else pvy *= 0.92f
        pvy = pvy.coerceIn(-420f, 420f); py += pvy * dt
        fuel -= 5f * dt; if (py < 110f || py > height - 30f || fuel <= 0f) { triggerGameOver(); return }
        rT -= dt; if (rT <= 0f) { rings.add(Ring(width + 30f, 160f + Random.nextFloat() * (height - 260f))); rT = 1.7f }
        sT -= dt; if (sT <= 0f) { storms.add(Storm(width + 40f, 150f + Random.nextFloat() * (height - 230f), 32f)); sT = max(0.9f, 1.9f - score * 0.001f) }
        val px = width * 0.24f
        rings.removeAll { it.x -= spd * dt; if (!it.ok && abs(it.x - px) < 30f && abs(it.y - py) < 52f) { it.ok = true; fuel = min(100f, fuel + 24f); addScore(30); onSound?.invoke(SoundType.POWERUP) }; it.x < -40f }
        val si = storms.iterator(); while (si.hasNext()) { val s = si.next(); s.x -= spd * 1.1f * dt; if (hypot((s.x - px).toDouble(), (s.y - py).toDouble()) < s.r + 18f) { triggerGameOver(); return }; if (s.x < -50f) si.remove() }
    }
    override fun draw(canvas: Canvas) {
        canvas.drawRect(0f, 85f, width, height, pSky)
        for (r in rings) if (!r.ok) canvas.drawOval(RectF(r.x - 14f, r.y - 42f, r.x + 14f, r.y + 42f), pRng)
        for (s in storms) canvas.drawCircle(s.x, s.y, s.r, pStm)
        val px = width * 0.24f; canvas.drawCircle(px, py, 20f, pPln)
        canvas.drawText("FUEL: ${fuel.toInt()}%", 26f, 136f, pHud)
    }
}

// 9. ZOMBIE OUTBREAK
class ZombieOutbreakGame : BaseGame() {
    private var px = 0f; private var py = 0f; private var dx = 1f; private var dy = 0f; private var hp = 3; private var inv = 0f; private var fCd = 0f; private var spT = 0.8f
    private data class Bul(var x: Float, var y: Float, val vx: Float, val vy: Float)
    private data class Zom(var x: Float, var y: Float, val spd: Float)
    private val buls = mutableListOf<Bul>(); private val zoms = mutableListOf<Zom>()
    private val pMe = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00F0FF") }
    private val pBul = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD166") }
    private val pZom = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#22C55E") }

    override fun reset() { resetBase(); px = width * 0.5f; py = height * 0.55f; dx = 1f; dy = 0f; hp = 3; inv = 0f; buls.clear(); zoms.clear() }
    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        var mx = 0f; var my = 0f
        if (pressedButtons.contains(GameButton.LEFT)) mx -= 1f; if (pressedButtons.contains(GameButton.RIGHT)) mx += 1f
        if (pressedButtons.contains(GameButton.UP)) my -= 1f; if (pressedButtons.contains(GameButton.DOWN)) my += 1f
        if (mx != 0f || my != 0f) { val l = hypot(mx.toDouble(), my.toDouble()).toFloat(); dx = mx / l; dy = my / l; px = (px + dx * 320f * dt).coerceIn(30f, width - 30f); py = (py + dy * 320f * dt).coerceIn(130f, height - 30f) }
        if (inv > 0f) inv -= dt; fCd -= dt
        if (fCd <= 0f) { buls.add(Bul(px, py, dx * 760f, dy * 760f)); fCd = if (pressedButtons.contains(GameButton.A)) 0.16f else 0.30f }
        spT -= dt; if (spT <= 0f) { zoms.add(Zom(if (Random.nextBoolean()) 10f else width - 10f, 130f + Random.nextFloat() * (height - 160f), 110f + min(130f, score * 0.2f))); spT = max(0.45f, 1.2f - score * 0.001f) }
        buls.removeAll { it.x += it.vx * dt; it.y += it.vy * dt; it.x < 0f || it.x > width || it.y < 90f || it.y > height }
        val zi = zoms.iterator()
        while (zi.hasNext()) {
            val z = zi.next(); val vx = px - z.x; val vy = py - z.y; val d = max(1f, hypot(vx.toDouble(), vy.toDouble()).toFloat())
            z.x += (vx / d) * z.spd * dt; z.y += (vy / d) * z.spd * dt
            if (buls.removeAll { abs(it.x - z.x) < 26f && abs(it.y - z.y) < 26f }) { addScore(15); onSound?.invoke(SoundType.SCORE); zi.remove(); continue }
            if (inv <= 0f && d < 34f) { hp--; inv = 1f; zi.remove(); onSound?.invoke(SoundType.HIT); if (hp <= 0) { triggerGameOver(); return } }
        }
    }
    override fun draw(canvas: Canvas) {
        for (b in buls) canvas.drawCircle(b.x, b.y, 7f, pBul)
        for (z in zoms) canvas.drawCircle(z.x, z.y, 20f, pZom)
        canvas.drawCircle(px, py, 22f, pMe)
    }
}

// 10. BLOCK STACK (Tetris)
class BlockStackGame : BaseGame() {
    private val cols = 10; private val rows = 18; private var cell = 36f; private var ox = 0f; private var oy = 105f
    private val board = Array(rows) { IntArray(cols) }
    private val shapes = listOf(arrayOf(intArrayOf(1, 1, 1, 1)), arrayOf(intArrayOf(1, 1), intArrayOf(1, 1)), arrayOf(intArrayOf(0, 1, 0), intArrayOf(1, 1, 1)), arrayOf(intArrayOf(1, 0, 0), intArrayOf(1, 1, 1)), arrayOf(intArrayOf(1, 1, 0), intArrayOf(0, 1, 1)))
    private val clrs = listOf("#00F0FF", "#FFD166", "#7B2CFF", "#FF2E93", "#00FF88")
    private var cur = shapes[0]; private var clr = Color.CYAN; private var cx = 3; private var cy = 0; private var dT = 0f
    private val pGrid = Paint().apply { color = Color.parseColor("#1D223B"); style = Paint.Style.STROKE; strokeWidth = 2f }
    private val pBlk = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onSizeChanged(w: Int, h: Int) { super.onSizeChanged(w, h); cell = min((w - 40f) / cols, (h - 125f) / rows); ox = (w - cols * cell) / 2f }
    override fun reset() { resetBase(); for (r in 0 until rows) for (c in 0 until cols) board[r][c] = 0; spawn() }
    private fun spawn() { val i = Random.nextInt(shapes.size); cur = shapes[i]; clr = Color.parseColor(clrs[i]); cx = 3; cy = 0; if (!ok(cur, cx, cy)) triggerGameOver() }
    private fun ok(s: Array<IntArray>, nx: Int, ny: Int): Boolean {
        for (r in s.indices) for (c in s[r].indices) if (s[r][c] != 0) { val bx = nx + c; val by = ny + r; if (bx !in 0 until cols || by >= rows || (by >= 0 && board[by][bx] != 0)) return false }
        return true
    }
    private fun lock() {
        for (r in cur.indices) for (c in cur[r].indices) if (cur[r][c] != 0 && cy + r in 0 until rows) board[cy + r][cx + c] = clr
        var r = rows - 1; while (r >= 0) { if (board[r].all { it != 0 }) { addScore(100); onSound?.invoke(SoundType.POWERUP); for (y in r downTo 1) board[y] = board[y - 1].clone(); board[0] = IntArray(cols) } else r-- }
        addScore(10); spawn()
    }
    override fun onButtonDown(button: GameButton) {
        super.onButtonDown(button); if (isGameOver) return
        when (button) {
            GameButton.LEFT -> if (ok(cur, cx - 1, cy)) cx--
            GameButton.RIGHT -> if (ok(cur, cx + 1, cy)) cx++
            GameButton.UP, GameButton.A -> { val h = cur.size; val w = cur[0].size; val rot = Array(w) { r -> IntArray(h) { c -> cur[h - 1 - c][r] } }; if (ok(rot, cx, cy)) cur = rot }
            GameButton.DOWN, GameButton.B -> if (ok(cur, cx, cy + 1)) cy++ else lock()
        }
    }
    override fun update(dt: Float) { if (isGameOver) return; dT += dt; if (dT >= 0.45f) { dT = 0f; if (ok(cur, cx, cy + 1)) cy++ else lock() } }
    override fun draw(canvas: Canvas) {
        for (r in 0 until rows) for (c in 0 until cols) { val l = ox + c * cell; val t = oy + r * cell; canvas.drawRect(l, t, l + cell, t + cell, pGrid); if (board[r][c] != 0) { pBlk.color = board[r][c]; canvas.drawRect(l + 2f, t + 2f, l + cell - 2f, t + cell - 2f, pBlk) } }
        pBlk.color = clr; for (r in cur.indices) for (c in cur[r].indices) if (cur[r][c] != 0) { val l = ox + (cx + c) * cell; val t = oy + (cy + r) * cell; canvas.drawRect(l + 2f, t + 2f, l + cell - 2f, t + cell - 2f, pBlk) }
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
            canvas.drawText(labels[i], pos[i].first, pos[i].second + 10f, pTxt)
        }
        canvas.drawText(if (showing) "WATCH SEQUENCE..." else "YOUR TURN!", cx, 145f, pTxt)
    }
}

// 20. STACK TOWER
class StackTowerGame : BaseGame() {
    private data class Slab(val x: Float, val w: Float, val c: Int)
    private val stack = mutableListOf<Slab>()
    private var curX = 0f; private var curW = 240f; private var dir = 1f
    private val pBlk = Paint(Paint.ANTI_ALIAS_FLAG)
    private val clrs = listOf("#00F0FF", "#FF2E93", "#7B2CFF", "#00FF88", "#FFD166")

    override fun reset() {
        resetBase(); stack.clear()
        curW = min(260f, width * 0.5f); curX = (width - curW) / 2f; dir = 1f
        stack.add(Slab(curX, curW, Color.parseColor(clrs[0])))
    }
    private fun drop() {
        if (isGameOver) return
        val top = stack.last()
        val left = max(curX, top.x); val right = min(curX + curW, top.x + top.w)
        val overlap = right - left
        if (overlap <= 12f) { triggerGameOver(); return }
        curW = overlap; curX = left
        stack.add(Slab(curX, curW, Color.parseColor(clrs[stack.size % clrs.size])))
        addScore(15); onSound?.invoke(SoundType.SCORE)
    }
    override fun onButtonDown(button: GameButton) { super.onButtonDown(button); if (button == GameButton.A || button == GameButton.DOWN) drop() }
    override fun onTap(x: Float, y: Float) { drop() }
    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        curX += dir * (240f + min(300f, stack.size * 14f)) * dt
        if (curX < 20f) { curX = 20f; dir = 1f }
        if (curX + curW > width - 20f) { curX = width - 20f - curW; dir = -1f }
    }
    override fun draw(canvas: Canvas) {
        val sh = 38f; val visible = stack.takeLast(12)
        visible.forEachIndexed { idx, s ->
            val y = height - 40f - idx * sh
            pBlk.color = s.c; canvas.drawRoundRect(RectF(s.x, y - sh, s.x + s.w, y - 4f), 8f, 8f, pBlk)
        }
        val cy = height - 40f - visible.size * sh
        pBlk.color = Color.WHITE; canvas.drawRoundRect(RectF(curX, cy - sh, curX + curW, cy - 4f), 8f, 8f, pBlk)
    }
}
