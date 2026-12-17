package com.akxop.games.games

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.akxop.games.engine.BaseGame
import com.akxop.games.engine.GameButton
import com.akxop.games.engine.SoundType
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

// 1. NOKIA 1600 CRICKET
class NokiaCricketGame : BaseGame() {
    private var wickets = 3; private var balls = 0
    private var bx = 0f; private var by = 0f; private var bvx = 0f; private var bvy = 0f
    private var state = 0; private var timer = 0.8f; private var swing = 0f; private var dir = 0
    private var msg = "PRESS A / ARROWS TO BAT!"; private var msgT = 1.5f
    private val pField = Paint().apply { color = Color.parseColor("#0F2A1D") }
    private val pPitch = Paint().apply { color = Color.parseColor("#C2A679") }
    private val pLine = Paint().apply { color = Color.WHITE; strokeWidth = 4f }
    private val pStump = Paint().apply { color = Color.parseColor("#FFD166"); strokeWidth = 6f }
    private val pBat = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFB800"); strokeWidth = 14f }
    private val pBall = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF2E63") }
    private val pText = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textAlign = Paint.Align.CENTER; isFakeBoldText = true }

    override fun reset() { resetBase(); wickets = 3; balls = 0; state = 0; timer = 0.7f; swing = 0f; msg = "TAP A TO BAT!"; msgT = 1.4f }

    private fun hit(d: Int) {
        if (isGameOver || swing > 0f) return
        dir = d; swing = 0.24f; onSound?.invoke(SoundType.CLICK)
        if (state != 1) return
        val dist = abs(by - height * 0.78f)
        when {
            dist < 44f -> { state = 2; timer = 0.85f; bvy = -950f; bvx = d * 400f; addScore(6); msg = "🔥 SIX! +6"; msgT = 1f; onSound?.invoke(SoundType.POWERUP) }
            dist < 84f -> { state = 2; timer = 0.8f; bvy = -720f; bvx = d * 340f; addScore(4); msg = "⚡ FOUR! +4"; msgT = 1f; onSound?.invoke(SoundType.SCORE) }
            dist < 130f -> { val r = if (dist < 105f) 2 else 1; state = 2; timer = 0.75f; bvy = -450f; bvx = d * 220f; addScore(r); msg = "+$r RUN"; msgT = 0.8f; onSound?.invoke(SoundType.JUMP) }
        }
    }

    override fun onButtonDown(button: GameButton) {
        super.onButtonDown(button)
        when (button) { GameButton.LEFT -> hit(-1); GameButton.RIGHT -> hit(1); GameButton.A, GameButton.B, GameButton.UP -> hit(0); else -> {} }
    }
    override fun onTap(x: Float, y: Float) { hit(if (x < width * 0.35f) -1 else if (x > width * 0.65f) 1 else 0) }

    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        if (swing > 0f) swing -= dt; if (msgT > 0f) msgT -= dt
        when (state) {
            0 -> { timer -= dt; if (timer <= 0f) { state = 1; balls++; bx = width * 0.5f; by = height * 0.24f; bvy = 420f + min(340f, score * 2f) + Random.nextFloat() * 100f; bvx = (Random.nextFloat() - 0.5f) * 110f } }
            1 -> {
                bx += bvx * dt; by += bvy * dt
                if (by >= height * 0.86f) {
                    if (abs(bx - width * 0.5f) < 62f) {
                        wickets--; onSound?.invoke(SoundType.HIT)
                        if (wickets <= 0) { triggerGameOver(); return }
                        msg = "💥 BOWLED! $wickets WKT LEFT"; msgT = 1.1f
                    } else { msg = "DOT BALL"; msgT = 0.7f }
                    state = 0; timer = 0.9f
                }
            }
            2 -> { bx += bvx * dt; by += bvy * dt; timer -= dt; if (timer <= 0f) { state = 0; timer = 0.55f } }
        }
    }

    override fun draw(canvas: Canvas) {
        canvas.drawRect(0f, 85f, width, height, pField)
        val cx = width * 0.5f; val pw = min(200f, width * 0.35f)
        canvas.drawRoundRect(RectF(cx - pw / 2, height * 0.22f, cx + pw / 2, height * 0.88f), 12f, 12f, pPitch)
        val sy = height * 0.78f
        canvas.drawLine(cx - pw / 2, sy, cx + pw / 2, sy, pLine)
        for (i in -1..1) {
            val sx = cx + i * 16f
            canvas.drawLine(sx, height * 0.20f, sx, height * 0.23f, pStump)
            canvas.drawLine(sx, height * 0.86f, sx, height * 0.89f, pStump)
        }
        val batX = cx + 42f
        if (swing > 0f) canvas.drawLine(batX - 8f, sy + 8f, cx + dir * 68f, sy - 24f, pBat)
        else canvas.drawRoundRect(RectF(batX - 24f, sy - 6f, batX - 10f, sy + 42f), 5f, 5f, pBat)
        if (state == 1 || state == 2) canvas.drawCircle(bx, by, 14f, pBall)
        pText.textSize = 32f; pText.color = Color.parseColor("#FFD166")
        canvas.drawText("WKTS: $wickets   OVERS: ${balls / 6}.${balls % 6}", cx, 136f, pText)
        if (msgT > 0f) { pText.textSize = 42f; pText.color = Color.parseColor("#00F0FF"); canvas.drawText(msg, cx, height * 0.5f, pText) }
    }
}

// 2. AVATAR: PANDORA RUN
class AvatarPandoraGame : BaseGame() {
    private var gy = 0f; private var py = 0f; private var pvy = 0f; private var onG = true
    private var hp = 3; private var inv = 0f; private var cd = 0f; private var spT = 1f; private var orbT = 1.5f
    private data class Arrow(var x: Float, var y: Float)
    private data class Foe(var x: Float, var y: Float, val air: Boolean, val spd: Float)
    private data class Orb(var x: Float, var y: Float)
    private val arrows = mutableListOf<Arrow>(); private val foes = mutableListOf<Foe>(); private val orbs = mutableListOf<Orb>()
    private val pSky = Paint().apply { color = Color.parseColor("#081126") }
    private val pGnd = Paint().apply { color = Color.parseColor("#11334A") }
    private val pNavi = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00BBF9") }
    private val pArr = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00FF88"); strokeWidth = 7f }
    private val pFoe = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF2E63") }
    private val pOrb = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F15BB5") }
    private val pHud = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00F5D4"); textSize = 32f; isFakeBoldText = true }

    override fun reset() { resetBase(); gy = height * 0.82f; py = gy; pvy = 0f; onG = true; hp = 3; inv = 0f; arrows.clear(); foes.clear(); orbs.clear() }
    private fun jump() { if (onG && !isGameOver) { pvy = -760f; onG = false; onSound?.invoke(SoundType.JUMP) } }
    private fun shoot() { if (cd <= 0f && !isGameOver) { arrows.add(Arrow(width * 0.22f + 30f, py - 45f)); cd = 0.24f; onSound?.invoke(SoundType.CLICK) } }
    override fun onButtonDown(button: GameButton) { super.onButtonDown(button); if (button == GameButton.UP || button == GameButton.A) jump(); if (button == GameButton.B || button == GameButton.RIGHT) shoot() }
    override fun onTap(x: Float, y: Float) { if (x < width * 0.5f) jump() else shoot() }

    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        gy = height * 0.82f; val px = width * 0.22f; val spd = 290f + min(240f, score * 0.3f)
        if (inv > 0f) inv -= dt; if (cd > 0f) cd -= dt
        pvy += 1900f * dt; py += pvy * dt; if (py >= gy) { py = gy; pvy = 0f; onG = true }
        spT -= dt; if (spT <= 0f) { val air = Random.nextBoolean(); foes.add(Foe(width + 40f, if (air) gy - 130f else gy - 26f, air, spd + 60f)); spT = max(0.55f, 1.3f - score * 0.001f) }
        orbT -= dt; if (orbT <= 0f) { orbs.add(Orb(width + 30f, gy - 60f - Random.nextFloat() * 130f)); orbT = 1.6f }
        arrows.removeAll { it.x += 820f * dt; it.x > width + 30f }
        val oi = orbs.iterator(); while (oi.hasNext()) { val o = oi.next(); o.x -= spd * dt; if (abs(o.x - px) < 40f && abs(o.y - (py - 40f)) < 50f) { addScore(25); onSound?.invoke(SoundType.POWERUP); oi.remove() } else if (o.x < -30f) oi.remove() }
        val fi = foes.iterator()
        while (fi.hasNext()) {
            val f = fi.next(); f.x -= f.spd * dt
            val hit = arrows.removeAll { abs(it.x - f.x) < 36f && abs(it.y - f.y) < 34f }
            if (hit) { addScore(15); onSound?.invoke(SoundType.SCORE); fi.remove(); continue }
            if (inv <= 0f && abs(f.x - px) < 32f && abs(f.y - (py - 40f)) < 46f) { hp--; inv = 1f; fi.remove(); onSound?.invoke(SoundType.HIT); if (hp <= 0) { triggerGameOver(); return }; continue }
            if (f.x < -40f) { addScore(2); fi.remove() }
        }
    }

    override fun draw(canvas: Canvas) {
        canvas.drawRect(0f, 85f, width, height, pSky); canvas.drawRect(0f, gy, width, height, pGnd)
        for (o in orbs) canvas.drawCircle(o.x, o.y, 15f, pOrb)
        for (a in arrows) canvas.drawLine(a.x - 20f, a.y, a.x + 20f, a.y, pArr)
        for (f in foes) canvas.drawRoundRect(RectF(f.x - 24f, f.y - 20f, f.x + 24f, f.y + 20f), 10f, 10f, pFoe)
        val px = width * 0.22f
        if (inv <= 0f || ((inv * 12).toInt() % 2 == 0)) { canvas.drawRoundRect(RectF(px - 16f, py - 70f, px + 16f, py), 10f, 10f, pNavi); canvas.drawCircle(px, py - 82f, 15f, pNavi) }
        canvas.drawText("HP: " + "💙".repeat(max(0, hp)), 26f, 138f, pHud)
    }
}

// 3. NOKIA BOUNCE
class NokiaBounceGame : BaseGame() {
    private var bx = 0f; private var by = 0f; private var bvy = 0f; private var onG = true; private var gy = 0f
    private data class Ring(var x: Float, var y: Float, var got: Boolean = false)
    private data class Spike(var x: Float)
    private val rings = mutableListOf<Ring>(); private val spikes = mutableListOf<Spike>()
    private var rT = 1f; private var sT = 1.3f
    private val pBg = Paint().apply { color = Color.parseColor("#2B1E3D") }
    private val pFl = Paint().apply { color = Color.parseColor("#B5384B") }
    private val pBall = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF2E4C") }
    private val pRing = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD166"); style = Paint.Style.STROKE; strokeWidth = 9f }
    private val pSpk = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }

    override fun reset() { resetBase(); gy = height * 0.8f; bx = width * 0.28f; by = gy - 24f; bvy = 0f; onG = true; rings.clear(); spikes.clear() }
    private fun jmp() { if (onG && !isGameOver) { bvy = -740f; onG = false; onSound?.invoke(SoundType.JUMP) } }
    override fun onButtonDown(button: GameButton) { super.onButtonDown(button); if (button == GameButton.UP || button == GameButton.A) jmp() }
    override fun onTap(x: Float, y: Float) { jmp() }

    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        gy = height * 0.8f
        if (pressedButtons.contains(GameButton.LEFT)) bx -= width * 0.6f * dt
        if (pressedButtons.contains(GameButton.RIGHT)) bx += width * 0.6f * dt
        bx = bx.coerceIn(30f, width * 0.72f)
        bvy += 1750f * dt; by += bvy * dt; if (by + 24f >= gy) { by = gy - 24f; bvy = 0f; onG = true }
        val spd = 270f + min(220f, score * 0.3f)
        rT -= dt; if (rT <= 0f) { rings.add(Ring(width + 30f, gy - 60f - Random.nextFloat() * 140f)); rT = 1.4f }
        sT -= dt; if (sT <= 0f) { spikes.add(Spike(width + 30f)); sT = max(0.85f, 1.65f - score * 0.001f) }
        rings.removeAll { it.x -= spd * dt; if (!it.got && abs(it.x - bx) < 36f && abs(it.y - by) < 40f) { it.got = true; addScore(20); onSound?.invoke(SoundType.SCORE) }; it.x < -40f }
        val si = spikes.iterator(); while (si.hasNext()) { val s = si.next(); s.x -= spd * dt; if (abs(s.x - bx) < 34f && by + 24f > gy - 42f) { triggerGameOver(); return }; if (s.x < -50f) { addScore(5); si.remove() } }
    }

    override fun draw(canvas: Canvas) {
        canvas.drawRect(0f, 85f, width, gy, pBg); canvas.drawRect(0f, gy, width, height, pFl)
        for (r in rings) if (!r.got) canvas.drawOval(RectF(r.x - 14f, r.y - 28f, r.x + 14f, r.y + 28f), pRing)
        for (s in spikes) { val p = Path().apply { moveTo(s.x - 22f, gy); lineTo(s.x, gy - 48f); lineTo(s.x + 22f, gy); close() }; canvas.drawPath(p, pSpk) }
        canvas.drawCircle(bx, by, 24f, pBall)
    }
}

// 4. SPACE IMPACT (Nokia Horizontal Shooter)
class SpaceImpactGame : BaseGame() {
    private var sx = 0f; private var sy = 0f; private var lives = 3; private var fCd = 0f; private var mCd = 0f; private var spT = 0.8f
    private data class Shot(var x: Float, var y: Float, val big: Boolean)
    private data class Alien(var x: Float, var y: Float, var hp: Int, val spd: Float, var ph: Float)
    private val shots = mutableListOf<Shot>(); private val aliens = mutableListOf<Alien>()
    private val pShip = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00FF88") }
    private val pShot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00F0FF") }
    private val pBig = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFB800") }
    private val pAli = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF2E93") }

    override fun reset() { resetBase(); sx = width * 0.16f; sy = height * 0.5f; lives = 3; shots.clear(); aliens.clear() }
    override fun onButtonDown(button: GameButton) { super.onButtonDown(button); if (button == GameButton.B && mCd <= 0f && !isGameOver) { shots.add(Shot(sx + 32f, sy, true)); mCd = 1.4f; onSound?.invoke(SoundType.POWERUP) } }

    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        if (pressedButtons.contains(GameButton.UP)) sy -= 420f * dt; if (pressedButtons.contains(GameButton.DOWN)) sy += 420f * dt
        if (pressedButtons.contains(GameButton.LEFT)) sx -= 420f * dt; if (pressedButtons.contains(GameButton.RIGHT)) sx += 420f * dt
        sx = sx.coerceIn(40f, width * 0.55f); sy = sy.coerceIn(130f, height - 40f)
        fCd -= dt; if (mCd > 0f) mCd -= dt
        if (fCd <= 0f) { shots.add(Shot(sx + 30f, sy, false)); fCd = if (pressedButtons.contains(GameButton.A)) 0.15f else 0.28f }
        spT -= dt; if (spT <= 0f) { aliens.add(Alien(width + 30f, 140f + Random.nextFloat() * (height - 200f), if (Random.nextFloat() < 0.25f) 3 else 1, 190f + min(220f, score * 0.25f), Random.nextFloat() * 6f)); spT = max(0.38f, 1f - score * 0.001f) }
        shots.removeAll { it.x += 850f * dt; it.x > width + 30f }
        val ai = aliens.iterator()
        while (ai.hasNext()) {
            val a = ai.next(); a.ph += dt * 4f; a.x -= a.spd * dt; a.y = (a.y + sin(a.ph) * 65f * dt).coerceIn(130f, height - 40f)
            var dead = false
            val si = shots.iterator(); while (si.hasNext()) { val s = si.next(); if (abs(s.x - a.x) < 34f && abs(s.y - a.y) < 34f) { a.hp -= if (s.big) 3 else 1; si.remove(); if (a.hp <= 0) { dead = true; break } } }
            if (dead) { ai.remove(); addScore(20); onSound?.invoke(SoundType.SCORE); continue }
            if (abs(a.x - sx) < 36f && abs(a.y - sy) < 32f) { ai.remove(); lives--; onSound?.invoke(SoundType.HIT); if (lives <= 0) { triggerGameOver(); return }; continue }
            if (a.x < -40f) ai.remove()
        }
    }

    override fun draw(canvas: Canvas) {
        for (s in shots) if (s.big) canvas.drawCircle(s.x, s.y, 13f, pBig) else canvas.drawRect(s.x - 12f, s.y - 4f, s.x + 12f, s.y + 4f, pShot)
        for (a in aliens) canvas.drawRoundRect(RectF(a.x - 22f, a.y - 18f, a.x + 22f, a.y + 18f), 8f, 8f, pAli)
        val p = Path().apply { moveTo(sx + 30f, sy); lineTo(sx - 22f, sy - 20f); lineTo(sx - 12f, sy); lineTo(sx - 22f, sy + 20f); close() }
        canvas.drawPath(p, pShip)
    }
}

// 5. PRINCE OF SANDS (Adventure)
class PrinceOfSandsGame : BaseGame() {
    private var gy = 0f; private var py = 0f; private var pvy = 0f; private var onG = true; private var slash = 0f; private var hp = 3; private var inv = 0f; private var spT = 1f; private var gT = 1.4f
    private data class Haz(var x: Float, val guard: Boolean)
    private data class Gem(var x: Float, var y: Float)
    private val hazs = mutableListOf<Haz>(); private val gems = mutableListOf<Gem>()
    private val pBg = Paint().apply { color = Color.parseColor("#1B1226") }
    private val pSand = Paint().apply { color = Color.parseColor("#C98A4B") }
    private val pHero = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD166") }
    private val pSwd = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00F0FF"); strokeWidth = 9f }
    private val pGrd = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF2E63") }
    private val pGem = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00FF88") }

    override fun reset() { resetBase(); gy = height * 0.8f; py = gy; pvy = 0f; onG = true; slash = 0f; hp = 3; inv = 0f; hazs.clear(); gems.clear() }
    override fun onButtonDown(button: GameButton) {
        super.onButtonDown(button)
        if ((button == GameButton.UP || button == GameButton.A) && onG && !isGameOver) { pvy = -780f; onG = false; onSound?.invoke(SoundType.JUMP) }
        if ((button == GameButton.B || button == GameButton.RIGHT) && slash <= 0f && !isGameOver) { slash = 0.22f; onSound?.invoke(SoundType.CLICK) }
    }

    override fun update(dt: Float) {
        if (isGameOver || width <= 0f) return
        gy = height * 0.8f; val px = width * 0.22f; val spd = 300f + min(260f, score * 0.35f)
        if (slash > 0f) slash -= dt; if (inv > 0f) inv -= dt
        pvy += 1950f * dt; py += pvy * dt; if (py >= gy) { py = gy; pvy = 0f; onG = true }
        spT -= dt; if (spT <= 0f) { hazs.add(Haz(width + 40f, Random.nextBoolean())); spT = max(0.65f, 1.4f - score * 0.001f) }
        gT -= dt; if (gT <= 0f) { gems.add(Gem(width + 30f, gy - 60f - Random.nextFloat() * 120f)); gT = 1.5f }
        val gi = gems.iterator(); while (gi.hasNext()) { val g = gi.next(); g.x -= spd * dt; if (abs(g.x - px) < 38f && abs(g.y - (py - 40f)) < 48f) { addScore(25); onSound?.invoke(SoundType.POWERUP); gi.remove() } else if (g.x < -30f) gi.remove() }
        val hi = hazs.iterator()
        while (hi.hasNext()) {
            val h = hi.next(); h.x -= spd * dt
            if (h.guard && slash > 0f && h.x > px && h.x - px < 105f && abs(py - gy) < 60f) { addScore(20); onSound?.invoke(SoundType.SCORE); hi.remove(); continue }
            if (inv <= 0f && abs(h.x - px) < 30f && py > gy - 46f) { hp--; inv = 1f; hi.remove(); onSound?.invoke(SoundType.HIT); if (hp <= 0) { triggerGameOver(); return }; continue }
            if (h.x < -40f) { addScore(5); hi.remove() }
        }
    }

    override fun draw(canvas: Canvas) {
        canvas.drawRect(0f, 85f, width, gy, pBg); canvas.drawRect(0f, gy, width, height, pSand)
        for (g in gems) canvas.drawCircle(g.x, g.y, 14f, pGem)
        for (h in hazs) if (h.guard) canvas.drawRoundRect(RectF(h.x - 18f, gy - 68f, h.x + 18f, gy), 8f, 8f, pGrd) else canvas.drawRect(h.x - 18f, gy - 40f, h.x + 18f, gy, pSwd)
        val px = width * 0.22f
        canvas.drawRoundRect(RectF(px - 16f, py - 68f, px + 16f, py), 8f, 8f, pHero)
        if (slash > 0f) canvas.drawLine(px + 12f, py - 42f, px + 92f, py - 42f, pSwd)
    }
}

// 6. ASPHALT NITRO (Racing)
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
        val
