package com.akxop.games.engine

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot
import kotlin.math.min

class GamepadView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var onButtonDown: ((GameButton) -> Unit)? = null
    var onButtonUp: ((GameButton) -> Unit)? = null
    var onPauseClick: (() -> Unit)? = null
    var onHomeClick: (() -> Unit)? = null

    var hapticsEnabled: Boolean = true
    var leftHanded: Boolean = false
        set(value) {
            field = value
            computeLayout(width, height)
            invalidate()
        }

    private val activePointers = mutableMapOf<Int, GameButton>()
    private val pressedSet = mutableSetOf<GameButton>()

    private val dpadRects = mutableMapOf<GameButton, RectF>()
    private var btnACenter = Pair(0f, 0f)
    private var btnBCenter = Pair(0f, 0f)
    private var actionRadius = 0f
    private val pauseRect = RectF()
    private val homeRect = RectF()

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#111322")
    }
    private val padPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1D2138")
    }
    private val padStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = Color.parseColor("#353C63")
    }
    private val activeCyanPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#00F0FF")
    }
    private val btnAPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF2E93")
    }
    private val btnBPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7B2CFF")
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        computeLayout(w, h)
    }

    private fun computeLayout(w: Int, h: Int) {
        if (w <= 0 || h <= 0) return
        val wf = w.toFloat()
        val hf = h.toFloat()

        val dpadCenterX = if (leftHanded) wf * 0.76f else wf * 0.24f
        val dpadCenterY = hf * 0.56f
        val unit = min(wf * 0.115f, hf * 0.24f)

        dpadRects[GameButton.UP] = RectF(
            dpadCenterX - unit * 0.6f, dpadCenterY - unit * 1.75f,
            dpadCenterX + unit * 0.6f, dpadCenterY - unit * 0.45f
        )
        dpadRects[GameButton.DOWN] = RectF(
            dpadCenterX - unit * 0.6f, dpadCenterY + unit * 0.45f,
            dpadCenterX + unit * 0.6f, dpadCenterY + unit * 1.75f
        )
        dpadRects[GameButton.LEFT] = RectF(
            dpadCenterX - unit * 1.75f, dpadCenterY - unit * 0.6f,
            dpadCenterX - unit * 0.45f, dpadCenterY + unit * 0.6f
        )
        dpadRects[GameButton.RIGHT] = RectF(
            dpadCenterX + unit * 0.45f, dpadCenterY - unit * 0.6f,
            dpadCenterX + unit * 1.75f, dpadCenterY + unit * 0.6f
        )

        val actionCenterX = if (leftHanded) wf * 0.24f else wf * 0.76f
        actionRadius = min(wf * 0.095f, hf * 0.22f)
        btnBCenter = Pair(actionCenterX - actionRadius * 1.05f, hf * 0.64f)
        btnACenter = Pair(actionCenterX + actionRadius * 1.05f, hf * 0.46f)

        // Center Top: HOME (Back) & PAUSE buttons
        val pillW = wf * 0.16f
        val pillH = hf * 0.17f
        val gap = wf * 0.02f
        homeRect.set(
            wf * 0.5f - pillW - gap / 2f, hf * 0.09f,
            wf * 0.5f - gap / 2f, hf * 0.09f + pillH
        )
        pauseRect.set(
            wf * 0.5f + gap / 2f, hf * 0.09f,
            wf * 0.5f + pillW + gap / 2f, hf * 0.09f + pillH
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        canvas.drawLine(0f, 2f, width.toFloat(), 2f, activeCyanPaint)

        val arrows = mapOf(
            GameButton.UP to "▲",
            GameButton.DOWN to "▼",
            GameButton.LEFT to "◀",
            GameButton.RIGHT to "▶"
        )
        textPaint.textSize = actionRadius * 0.65f
        for ((btn, rect) in dpadRects) {
            val isPressed = pressedSet.contains(btn)
            canvas.drawRoundRect(rect, 18f, 18f, if (isPressed) activeCyanPaint else padPaint)
            canvas.drawRoundRect(rect, 18f, 18f, padStrokePaint)
            textPaint.color = if (isPressed) Color.parseColor("#0D0F1A") else Color.WHITE
            canvas.drawText(
                arrows[btn] ?: "",
                rect.centerX(),
                rect.centerY() + textPaint.textSize * 0.35f,
                textPaint
            )
        }

        val bPressed = pressedSet.contains(GameButton.B)
        btnBPaint.alpha = if (bPressed) 255 else 185
        canvas.drawCircle(btnBCenter.first, btnBCenter.second, actionRadius, btnBPaint)
        canvas.drawCircle(btnBCenter.first, btnBCenter.second, actionRadius, padStrokePaint)
        textPaint.color = Color.WHITE
        textPaint.textSize = actionRadius * 0.85f
        canvas.drawText("B", btnBCenter.first, btnBCenter.second + textPaint.textSize * 0.35f, textPaint)

        val aPressed = pressedSet.contains(GameButton.A)
        btnAPaint.alpha = if (aPressed) 255 else 185
        canvas.drawCircle(btnACenter.first, btnACenter.second, actionRadius, btnAPaint)
        canvas.drawCircle(btnACenter.first, btnACenter.second, actionRadius, padStrokePaint)
        canvas.drawText("A", btnACenter.first, btnACenter.second + textPaint.textSize * 0.35f, textPaint)

        // HOME / BACK Pill
        canvas.drawRoundRect(homeRect, 30f, 30f, padPaint)
        canvas.drawRoundRect(homeRect, 30f, 30f, padStrokePaint)
        textPaint.textSize = homeRect.height() * 0.44f
        textPaint.color = Color.parseColor("#FF2E93")
        canvas.drawText(
            "◀ HOME",
            homeRect.centerX(),
            homeRect.centerY() + textPaint.textSize * 0.35f,
            textPaint
        )

        // PAUSE Pill
        canvas.drawRoundRect(pauseRect, 30f, 30f, padPaint)
        canvas.drawRoundRect(pauseRect, 30f, 30f, padStrokePaint)
        textPaint.color = Color.parseColor("#00F0FF")
        canvas.drawText(
            "⏸ PAUSE",
            pauseRect.centerX(),
            pauseRect.centerY() + textPaint.textSize * 0.35f,
            textPaint
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val actionIndex = event.actionIndex
        val pointerId = event.getPointerId(actionIndex)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val x = event.getX(actionIndex)
                val y = event.getY(actionIndex)
                if (homeRect.contains(x, y)) {
                    vibrateTick()
                    onHomeClick?.invoke()
                    return true
                }
                if (pauseRect.contains(x, y)) {
                    vibrateTick()
                    onPauseClick?.invoke()
                    return true
                }
                val hit = hitTest(x, y)
                if (hit != null) {
                    activePointers[pointerId] = hit
                    if (pressedSet.add(hit)) {
                        vibrateTick()
                        onButtonDown?.invoke(hit)
                        invalidate()
                    }
                }
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val id = event.getPointerId(i)
                    val oldBtn = activePointers[id]
                    val newBtn = hitTest(event.getX(i), event.getY(i))
                    if (oldBtn != newBtn) {
                        if (oldBtn != null) {
                            activePointers.remove(id)
                            if (!activePointers.values.contains(oldBtn)) {
                                pressedSet.remove(oldBtn)
                                onButtonUp?.invoke(oldBtn)
                            }
                        }
                        if (newBtn != null) {
                            activePointers[id] = newBtn
                            if (pressedSet.add(newBtn)) {
                                vibrateTick()
                                onButtonDown?.invoke(newBtn)
                            }
                        }
                        invalidate()
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                val oldBtn = activePointers.remove(pointerId)
                if (oldBtn != null && !activePointers.values.contains(oldBtn)) {
                    pressedSet.remove(oldBtn)
                    onButtonUp?.invoke(oldBtn)
                    invalidate()
                }
            }
        }
        return true
    }

    private fun hitTest(x: Float, y: Float): GameButton? {
        if (hypot((x - btnACenter.first).toDouble(), (y - btnACenter.second).toDouble()) <= actionRadius * 1.25f) {
            return GameButton.A
        }
        if (hypot((x - btnBCenter.first).toDouble(), (y - btnBCenter.second).toDouble()) <= actionRadius * 1.25f) {
            return GameButton.B
        }
        for ((btn, rect) in dpadRects) {
            val expanded = RectF(rect.left - 18f, rect.top - 18f, rect.right + 18f, rect.bottom + 18f)
            if (expanded.contains(x, y)) return btn
        }
        return null
    }

    @Suppress("DEPRECATION")
    private fun vibrateTick() {
        if (!hapticsEnabled) return
        try {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                vibrator.vibrate(18)
            }
        } catch (_: Exception) {
        }
    }
}
