package com.humantype.keyboard.ime

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PorterDuff
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.LinearLayout.LayoutParams
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.humantype.keyboard.R
import kotlin.math.roundToInt

/**
 * The keyboard UI, built from plain Android views (no Compose inside the IME window).
 * It only reports key presses to its [Listener]; the service decides what to do with them.
 */
class HumanTypeKeyboardView(
    context: Context,
    private val listener: Listener,
) : LinearLayout(context) {

    interface Listener {
        fun onCharacter(text: String)
        fun onSpace()
        fun onBackspace()
        fun onEnter()
        fun onShift()
        fun onSwitchLayer()
        fun onNextKeyboard()
        fun onKeyboardPicker()
    }

    private val handler = Handler(Looper.getMainLooper())
    private var layer = KeyboardLayer.LETTERS
    private var shift = ShiftState.OFF

    private val letterKeys = mutableListOf<Pair<TextView, String>>()
    private var shiftKey: FrameLayout? = null
    private var shiftIcon: ImageView? = null

    private val basePadding = dp(4)
    private val topPadding = dp(6)
    private val bottomPadding = dp(4)

    private val repeatBackspace = object : Runnable {
        override fun run() {
            listener.onBackspace()
            handler.postDelayed(this, REPEAT_INTERVAL_MS)
        }
    }

    init {
        orientation = VERTICAL
        setBackgroundColor(color(R.color.kb_background))
        setPadding(basePadding, topPadding, basePadding, bottomPadding)

        // The IME window can extend behind the navigation bar; keep keys clear of it.
        ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
            val nav = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            v.setPadding(basePadding, topPadding, basePadding, bottomPadding + nav.bottom)
            insets
        }

        render()
    }

    fun setLayer(newLayer: KeyboardLayer) {
        if (newLayer == layer && childCount > 0) return
        layer = newLayer
        render()
    }

    fun setShift(newShift: ShiftState) {
        shift = newShift
        applyShift()
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacksAndMessages(null)
        super.onDetachedFromWindow()
    }

    // ---- building ------------------------------------------------------------------

    private fun render() {
        handler.removeCallbacksAndMessages(null)
        removeAllViews()
        letterKeys.clear()
        shiftKey = null
        shiftIcon = null

        KeyboardLayouts.rows(layer).forEachIndexed { index, row ->
            val params = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(KEY_HEIGHT_DP))
            if (index > 0) params.topMargin = dp(ROW_GAP_DP)
            addView(buildRow(row), params)
        }
        applyShift()
    }

    private fun buildRow(specs: List<KeySpec>): LinearLayout {
        val row = LinearLayout(context)
        row.orientation = HORIZONTAL
        specs.forEach { spec ->
            if (spec.action == KeyAction.SPACER) {
                row.addView(View(context), LayoutParams(0, LayoutParams.MATCH_PARENT, spec.weight))
            } else {
                val params = LayoutParams(0, LayoutParams.MATCH_PARENT, spec.weight)
                params.marginStart = dp(KEY_GAP_DP) / 2
                params.marginEnd = dp(KEY_GAP_DP) / 2
                row.addView(buildKey(spec), params)
            }
        }
        return row
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun buildKey(spec: KeySpec): View {
        val isLight = spec.action == KeyAction.CHARACTER || spec.action == KeyAction.SPACE
        val key = FrameLayout(context)
        key.isClickable = true
        key.background = keyBackground(
            normal = color(if (isLight) R.color.kb_key else R.color.kb_key_function),
            pressed = color(R.color.kb_key_pressed),
        )

        when (spec.action) {
            KeyAction.CHARACTER -> {
                val label = addLabel(key, spec.label, TEXT_SIZE_KEY_SP, R.color.kb_text)
                if (spec.label.length == 1 && spec.label[0].isLetter()) {
                    letterKeys.add(label to spec.label)
                }
                key.setOnClickListener { tap(key); listener.onCharacter(spec.label) }
            }

            KeyAction.SPACE -> {
                addLabel(key, context.getString(R.string.app_name), TEXT_SIZE_SMALL_SP, R.color.kb_text_secondary)
                key.contentDescription = context.getString(R.string.ime_key_space)
                key.setOnClickListener { tap(key); listener.onSpace() }
            }

            KeyAction.SHIFT -> {
                shiftKey = key
                shiftIcon = addIcon(key, R.drawable.ic_key_shift)
                key.contentDescription = context.getString(R.string.ime_key_shift)
                key.setOnClickListener { tap(key); listener.onShift() }
            }

            KeyAction.BACKSPACE -> {
                addIcon(key, R.drawable.ic_key_backspace)
                key.contentDescription = context.getString(R.string.ime_key_backspace)
                // Delete on press and keep deleting while held.
                key.setOnTouchListener { v, event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            v.isPressed = true
                            tap(v)
                            listener.onBackspace()
                            handler.postDelayed(repeatBackspace, REPEAT_START_DELAY_MS)
                        }

                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                            v.isPressed = false
                            handler.removeCallbacks(repeatBackspace)
                        }
                    }
                    true
                }
            }

            KeyAction.ENTER -> {
                addIcon(key, R.drawable.ic_key_enter)
                key.contentDescription = context.getString(R.string.ime_key_enter)
                key.setOnClickListener { tap(key); listener.onEnter() }
            }

            KeyAction.SWITCH_LAYER -> {
                addLabel(key, spec.label, TEXT_SIZE_SMALL_SP + 2, R.color.kb_text)
                key.contentDescription = context.getString(
                    if (layer == KeyboardLayer.LETTERS) R.string.ime_key_symbols else R.string.ime_key_letters,
                )
                key.setOnClickListener { tap(key); listener.onSwitchLayer() }
            }

            KeyAction.NEXT_KEYBOARD -> {
                addIcon(key, R.drawable.ic_key_globe)
                key.contentDescription = context.getString(R.string.ime_key_switch_keyboard)
                key.setOnClickListener { tap(key); listener.onNextKeyboard() }
                key.setOnLongClickListener { tap(key); listener.onKeyboardPicker(); true }
            }

            KeyAction.SPACER -> Unit
        }
        return key
    }

    private fun addLabel(parent: FrameLayout, text: String, sizeSp: Int, colorRes: Int): TextView {
        val label = TextView(context)
        label.text = text
        label.gravity = Gravity.CENTER
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp.toFloat())
        label.setTextColor(color(colorRes))
        label.isSingleLine = true
        parent.addView(label, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        return label
    }

    private fun addIcon(parent: FrameLayout, drawableRes: Int): ImageView {
        val icon = ImageView(context)
        icon.setImageResource(drawableRes)
        icon.setColorFilter(color(R.color.kb_text), PorterDuff.Mode.SRC_IN)
        icon.importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        val size = dp(ICON_SIZE_DP)
        parent.addView(icon, FrameLayout.LayoutParams(size, size, Gravity.CENTER))
        return icon
    }

    // ---- state ---------------------------------------------------------------------

    private fun applyShift() {
        letterKeys.forEach { (view, base) -> view.text = shift.apply(base) }

        val key = shiftKey ?: return
        val icon = shiftIcon ?: return
        val active = shift != ShiftState.OFF
        icon.setImageResource(
            when (shift) {
                ShiftState.OFF -> R.drawable.ic_key_shift
                ShiftState.ONCE -> R.drawable.ic_key_shift_on
                ShiftState.LOCKED -> R.drawable.ic_key_shift_locked
            },
        )
        icon.setColorFilter(
            color(if (active) R.color.kb_on_accent else R.color.kb_text),
            PorterDuff.Mode.SRC_IN,
        )
        key.background = keyBackground(
            normal = color(if (active) R.color.kb_accent else R.color.kb_key_function),
            pressed = color(R.color.kb_key_pressed),
        )
    }

    // ---- helpers -------------------------------------------------------------------

    private fun tap(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    private fun keyBackground(normal: Int, pressed: Int): StateListDrawable =
        StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), roundedRect(pressed))
            addState(intArrayOf(), roundedRect(normal))
        }

    private fun roundedRect(fill: Int): GradientDrawable = GradientDrawable().apply {
        cornerRadius = dp(KEY_RADIUS_DP).toFloat()
        setColor(fill)
    }

    private fun color(res: Int): Int = ContextCompat.getColor(context, res)

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()

    private companion object {
        const val KEY_HEIGHT_DP = 48
        const val ROW_GAP_DP = 6
        const val KEY_GAP_DP = 6
        const val KEY_RADIUS_DP = 8
        const val ICON_SIZE_DP = 24
        const val TEXT_SIZE_KEY_SP = 20
        const val TEXT_SIZE_SMALL_SP = 13
        const val REPEAT_START_DELAY_MS = 400L
        const val REPEAT_INTERVAL_MS = 50L
        const val MATCH_PARENT = ViewGroup.LayoutParams.MATCH_PARENT
    }
}
