package com.humantype.keyboard.ime

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PorterDuff
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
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
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.humantype.keyboard.R
import com.humantype.keyboard.typing.StopReason
import com.humantype.keyboard.typing.TypingState
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * The keyboard UI, built from plain Android views (no Compose inside the IME window).
 *
 * Top: the editor panel, where text to be typed is prepared. Bottom: the keys.
 * The view only reports presses to its [Listener]; the service decides what they do.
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

        fun onEditorMode(editing: Boolean)
        fun onPaste()
        fun onClear()
        fun onStartTyping()
        fun onStopTyping()
    }

    private val uiHandler = Handler(Looper.getMainLooper())
    private var layer = KeyboardLayer.LETTERS
    private var shift = ShiftState.OFF
    private var panelState = PanelUiState()
    private var lastShownText: String? = null

    // Short screens (landscape phones) get smaller keys and a smaller editor.
    private val compact = resources.configuration.screenHeightDp < COMPACT_SCREEN_HEIGHT_DP
    private val keyHeightDp = if (compact) 40 else 48
    private val editorHeightDp = if (compact) 40 else 64

    private val letterKeys = mutableListOf<Pair<TextView, String>>()
    private var shiftKey: FrameLayout? = null
    private var shiftIcon: ImageView? = null

    private val panel = LinearLayout(context)
    private val keysContainer = LinearLayout(context)
    private val statusView = TextView(context)
    private val editorText = TextView(context)
    private val editorScroll = ScrollView(context)
    private val editButton = TextView(context)
    private val pasteButton = TextView(context)
    private val clearButton = TextView(context)
    private val startButton = TextView(context)

    private val basePadding = dp(4)
    private val topPadding = dp(6)
    private val bottomPadding = dp(4)

    private val repeatBackspace = object : Runnable {
        override fun run() {
            listener.onBackspace()
            uiHandler.postDelayed(this, REPEAT_INTERVAL_MS)
        }
    }

    init {
        orientation = VERTICAL
        setBackgroundColor(color(R.color.kb_background))
        setPadding(basePadding, topPadding, basePadding, bottomPadding)

        buildPanel()
        keysContainer.orientation = VERTICAL
        addView(panel, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        addView(keysContainer, LayoutParams(MATCH_PARENT, WRAP_CONTENT))

        // The IME window can extend behind the navigation bar; keep keys clear of it.
        ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
            val nav = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            v.setPadding(basePadding, topPadding, basePadding, bottomPadding + nav.bottom)
            insets
        }

        render()
        renderPanel(panelState)
    }

    fun setLayer(newLayer: KeyboardLayer) {
        if (newLayer == layer && keysContainer.childCount > 0) return
        layer = newLayer
        render()
    }

    fun setShift(newShift: ShiftState) {
        shift = newShift
        applyShift()
    }

    override fun onDetachedFromWindow() {
        uiHandler.removeCallbacksAndMessages(null)
        super.onDetachedFromWindow()
    }

    // ---- editor panel --------------------------------------------------------------

    private fun buildPanel() {
        panel.orientation = VERTICAL
        panel.setPadding(dp(4), dp(2), dp(4), dp(6))

        statusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        statusView.setTextColor(color(R.color.kb_text_secondary))
        statusView.isSingleLine = true
        statusView.ellipsize = TextUtils.TruncateAt.END
        panel.addView(statusView, LayoutParams(MATCH_PARENT, WRAP_CONTENT))

        editorText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        editorText.setPadding(dp(10), dp(6), dp(10), dp(6))
        editorText.isClickable = true
        editorText.setOnClickListener { listener.onEditorMode(true) }
        editorScroll.isFillViewport = true
        editorScroll.addView(editorText, FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        val scrollParams = LayoutParams(MATCH_PARENT, dp(editorHeightDp))
        scrollParams.topMargin = dp(4)
        scrollParams.bottomMargin = dp(6)
        panel.addView(editorScroll, scrollParams)

        val buttons = LinearLayout(context)
        buttons.orientation = HORIZONTAL
        configureButton(editButton, accent = false) {
            listener.onEditorMode(!panelState.isEditing)
        }
        configureButton(pasteButton, accent = false) { listener.onPaste() }
        configureButton(clearButton, accent = false) { listener.onClear() }
        configureButton(startButton, accent = true) {
            if (panelState.typing is TypingState.Typing) listener.onStopTyping() else listener.onStartTyping()
        }
        pasteButton.setText(R.string.ime_btn_paste)
        clearButton.setText(R.string.ime_btn_clear)
        listOf(
            editButton to 1f,
            pasteButton to 1f,
            clearButton to 1f,
            startButton to 1.7f,
        ).forEach { (button, weight) ->
            val params = LayoutParams(0, dp(36), weight)
            params.marginStart = dp(3)
            params.marginEnd = dp(3)
            buttons.addView(button, params)
        }
        panel.addView(buttons, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
    }

    private fun configureButton(button: TextView, accent: Boolean, onClick: () -> Unit) {
        button.gravity = Gravity.CENTER
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        button.typeface = Typeface.DEFAULT_BOLD
        button.isSingleLine = true
        button.isClickable = true
        button.setTextColor(color(if (accent) R.color.kb_on_accent else R.color.kb_text))
        button.background = keyBackground(
            normal = color(if (accent) R.color.kb_accent else R.color.kb_key_function),
            pressed = color(R.color.kb_key_pressed),
        )
        button.setOnClickListener {
            tap(button)
            onClick()
        }
    }

    /** Redraws the editor panel from [state]. Safe to call as often as needed. */
    fun renderPanel(state: PanelUiState) {
        panelState = state
        val typing = state.typing is TypingState.Typing
        val hasText = state.text.isNotEmpty()

        if (hasText) {
            editorText.text = state.text
            editorText.setTextColor(color(R.color.kb_text))
        } else {
            editorText.setText(if (state.isEditing) R.string.ime_hint_editing else R.string.ime_hint_idle)
            editorText.setTextColor(color(R.color.kb_text_secondary))
        }
        editorScroll.background = editorBackground(state.isEditing)
        statusView.text = statusText(state)

        editButton.setText(if (state.isEditing) R.string.ime_btn_done else R.string.ime_btn_edit)
        startButton.setText(if (typing) R.string.ime_btn_stop else R.string.ime_btn_start)

        setButtonEnabled(editButton, !typing)
        setButtonEnabled(pasteButton, !typing)
        setButtonEnabled(clearButton, !typing && hasText)
        setButtonEnabled(startButton, typing || hasText)
        editorText.isClickable = !typing

        // While editing, keep the newest text in view.
        if (state.isEditing && state.text != lastShownText) {
            editorScroll.post {
                editorScroll.scrollTo(0, max(0, editorText.height - editorScroll.height))
            }
        }
        lastShownText = state.text
    }

    private fun statusText(state: PanelUiState): String {
        val typing = state.typing
        if (typing is TypingState.Typing) {
            return context.getString(R.string.ime_status_typing, typing.typed, typing.total)
        }
        state.notice?.let { return context.getString(it) }
        if (state.isEditing) return context.getString(R.string.ime_status_editing)
        return when (typing) {
            TypingState.Idle -> context.getString(R.string.ime_status_idle)
            is TypingState.Typing -> ""
            is TypingState.Finished -> context.getString(R.string.ime_status_finished, typing.total)
            is TypingState.Stopped -> when (typing.reason) {
                StopReason.USER ->
                    context.getString(R.string.ime_status_stopped_user, typing.typed, typing.total)
                StopReason.FIELD_CHANGED ->
                    context.getString(R.string.ime_status_stopped_field, typing.typed, typing.total)
                StopReason.TARGET_LOST ->
                    context.getString(R.string.ime_status_stopped_lost, typing.typed, typing.total)
            }
        }
    }

    private fun setButtonEnabled(button: TextView, enabled: Boolean) {
        button.isEnabled = enabled
        button.alpha = if (enabled) 1f else 0.4f
    }

    private fun editorBackground(editing: Boolean): GradientDrawable = GradientDrawable().apply {
        cornerRadius = dp(KEY_RADIUS_DP).toFloat()
        setColor(color(R.color.kb_key))
        setStroke(
            dp(if (editing) 2 else 1),
            color(if (editing) R.color.kb_accent else R.color.kb_key_function),
        )
    }

    // ---- keys ----------------------------------------------------------------------

    private fun render() {
        uiHandler.removeCallbacks(repeatBackspace)
        keysContainer.removeAllViews()
        letterKeys.clear()
        shiftKey = null
        shiftIcon = null

        KeyboardLayouts.rows(layer).forEachIndexed { index, row ->
            val params = LayoutParams(MATCH_PARENT, dp(keyHeightDp))
            if (index > 0) params.topMargin = dp(ROW_GAP_DP)
            keysContainer.addView(buildRow(row), params)
        }
        applyShift()
    }

    private fun buildRow(specs: List<KeySpec>): LinearLayout {
        val row = LinearLayout(context)
        row.orientation = HORIZONTAL
        specs.forEach { spec ->
            if (spec.action == KeyAction.SPACER) {
                row.addView(View(context), LayoutParams(0, MATCH_PARENT, spec.weight))
            } else {
                val params = LayoutParams(0, MATCH_PARENT, spec.weight)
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
                            uiHandler.postDelayed(repeatBackspace, REPEAT_START_DELAY_MS)
                        }

                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                            v.isPressed = false
                            uiHandler.removeCallbacks(repeatBackspace)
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
        const val COMPACT_SCREEN_HEIGHT_DP = 480
        const val ROW_GAP_DP = 6
        const val KEY_GAP_DP = 6
        const val KEY_RADIUS_DP = 8
        const val ICON_SIZE_DP = 24
        const val TEXT_SIZE_KEY_SP = 20
        const val TEXT_SIZE_SMALL_SP = 13
        const val REPEAT_START_DELAY_MS = 400L
        const val REPEAT_INTERVAL_MS = 50L
        const val MATCH_PARENT = ViewGroup.LayoutParams.MATCH_PARENT
        const val WRAP_CONTENT = ViewGroup.LayoutParams.WRAP_CONTENT
    }
}
