package com.humantype.keyboard.ime

import android.content.ClipboardManager
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.SystemClock
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import com.humantype.keyboard.R
import com.humantype.keyboard.typing.EditorBuffer
import com.humantype.keyboard.typing.FieldSafety
import com.humantype.keyboard.typing.StopReason
import com.humantype.keyboard.typing.TypingEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * HumanType's keyboard.
 *
 * Two separate destinations exist, and they are never mixed up:
 *  - the **target**: the focused text field in the other app, reached only through
 *    [currentInputConnection];
 *  - the **editor buffer**: HumanType's own in-keyboard text, a plain string that has no
 *    InputConnection at all.
 *
 * Keys go to the target by default, and to the buffer only while the user is in Edit mode.
 * Typing into the target starts only when the user presses Start Typing.
 */
class HumanTypeInputMethodService : InputMethodService(), HumanTypeKeyboardView.Listener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val engine = TypingEngine(scope)
    private val buffer = EditorBuffer()

    private var keyboardView: HumanTypeKeyboardView? = null
    private var layer = KeyboardLayer.LETTERS
    private var shiftState = ShiftState.OFF
    private var lastShiftTapAt = 0L
    private var isEditing = false
    private var notice: Int? = null

    // ---- lifecycle -----------------------------------------------------------------

    override fun onCreate() {
        super.onCreate()
        scope.launch { engine.state.collect { pushPanel() } }
    }

    override fun onCreateInputView(): View {
        val view = HumanTypeKeyboardView(this, this)
        view.setLayer(layer)
        view.setShift(shiftState)
        keyboardView = view
        pushPanel()
        return view
    }

    /** Never take over the whole screen (landscape "extract" mode); keep the app visible. */
    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (!restarting) {
            layer = KeyboardLayouts.initialLayer(info?.inputType ?: InputType.TYPE_NULL)
            keyboardView?.setLayer(layer)
        }
        shiftState = if (layer == KeyboardLayer.LETTERS) autoCapitalizedState() else ShiftState.OFF
        keyboardView?.setShift(shiftState)
        pushPanel()
    }

    /**
     * The target field was closed or replaced (another field or app, or another keyboard).
     * Any typing in progress is aimed at a connection that is now gone, so it stops here.
     */
    override fun onFinishInput() {
        super.onFinishInput()
        engine.stop(StopReason.FIELD_CHANGED)
        isEditing = false
        shiftState = ShiftState.OFF
        lastShiftTapAt = 0L
        pushPanel()
    }

    override fun onDestroy() {
        engine.stop(StopReason.FIELD_CHANGED)
        scope.cancel()
        keyboardView = null
        super.onDestroy()
    }

    // ---- key handling --------------------------------------------------------------
    // While a typing run is active the ordinary keys are ignored, so nothing the user
    // presses can be interleaved with the text being inserted.

    override fun onCharacter(text: String) {
        if (engine.isTyping) return
        val cased = shiftState.apply(text)
        if (isEditing) {
            editBuffer { it.append(cased) }
        } else {
            currentInputConnection?.commitText(cased, 1)
        }
        refreshShiftAfterEdit()
    }

    override fun onSpace() {
        if (engine.isTyping) return
        if (isEditing) {
            editBuffer { it.append(" ") }
        } else {
            currentInputConnection?.commitText(" ", 1)
        }
        refreshShiftAfterEdit()
    }

    override fun onBackspace() {
        if (engine.isTyping) return
        if (isEditing) {
            editBuffer { it.backspace(); true }
        } else {
            // A key event deletes the selection if there is one, otherwise one character,
            // and works in editors that ignore deleteSurroundingText.
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        }
        refreshShiftAfterEdit()
    }

    override fun onEnter() {
        if (engine.isTyping) return
        if (isEditing) {
            editBuffer { it.append("\n") }
        } else {
            val action = currentInputEditorInfo?.let { EnterKeyBehavior.editorAction(it.imeOptions) }
            if (action != null) {
                currentInputConnection?.performEditorAction(action)
            } else {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            }
        }
        refreshShiftAfterEdit()
    }

    override fun onShift() {
        val now = SystemClock.uptimeMillis()
        val isDoubleTap = now - lastShiftTapAt <= ViewConfiguration.getDoubleTapTimeout()
        lastShiftTapAt = now
        shiftState = shiftState.afterShiftTap(isDoubleTap)
        keyboardView?.setShift(shiftState)
    }

    override fun onSwitchLayer() {
        layer = if (layer == KeyboardLayer.LETTERS) KeyboardLayer.SYMBOLS else KeyboardLayer.LETTERS
        shiftState = if (layer == KeyboardLayer.LETTERS) autoCapitalizedState() else ShiftState.OFF
        keyboardView?.setLayer(layer)
        keyboardView?.setShift(shiftState)
    }

    // ---- editor panel actions ------------------------------------------------------

    override fun onEditorMode(editing: Boolean) {
        if (engine.isTyping) return
        isEditing = editing
        notice = null
        engine.reset()
        if (layer == KeyboardLayer.LETTERS && shiftState != ShiftState.LOCKED) {
            shiftState = autoCapitalizedState()
            keyboardView?.setShift(shiftState)
        }
        pushPanel()
    }

    override fun onPaste() {
        if (engine.isTyping) return
        val clipboard = getSystemService(ClipboardManager::class.java)
        val clip = clipboard?.primaryClip
        val pasted = if (clip != null && clip.itemCount > 0 && clip.description.hasMimeType("text/*")) {
            clip.getItemAt(0).coerceToText(this)?.toString()
        } else {
            null
        }
        if (pasted.isNullOrEmpty()) {
            notice = R.string.ime_notice_clipboard_empty
            pushPanel()
            return
        }
        // This pastes into HumanType's own editor buffer only, never into the target app.
        editBuffer { it.append(pasted) }
        refreshShiftAfterEdit()
    }

    override fun onClear() {
        if (engine.isTyping) return
        editBuffer { it.clear(); true }
        refreshShiftAfterEdit()
    }

    /** Runs only when the user presses Start Typing. Nothing starts automatically. */
    override fun onStartTyping() {
        if (engine.isTyping) return
        val info = currentInputEditorInfo
        val connection = currentInputConnection
        notice = when {
            buffer.isEmpty -> R.string.ime_notice_empty
            connection == null || info == null || !FieldSafety.hasEditor(info.inputType) ->
                R.string.ime_notice_no_field

            FieldSafety.isSensitive(info.inputType) -> R.string.ime_notice_secure
            else -> null
        }
        if (notice != null) {
            pushPanel()
            return
        }

        isEditing = false
        if (layer == KeyboardLayer.LETTERS && shiftState != ShiftState.LOCKED) {
            shiftState = autoCapitalizedState()
            keyboardView?.setShift(shiftState)
        }
        engine.start(buffer.text, ::commitToTarget)
    }

    override fun onStopTyping() {
        engine.stop(StopReason.USER)
    }

    /**
     * Inserts one unit into the target field with [android.view.inputmethod.InputConnection.commitText].
     * The connection is looked up fresh every time rather than kept, so a connection that
     * has been replaced or closed is never reused. Returns false when the target can no
     * longer accept text, which makes the engine stop.
     */
    private fun commitToTarget(text: String): Boolean {
        val connection = currentInputConnection ?: return false
        val info = currentInputEditorInfo ?: return false
        if (!FieldSafety.hasEditor(info.inputType) || FieldSafety.isSensitive(info.inputType)) return false
        return connection.commitText(text, 1)
    }

    // ---- switching to other keyboards ---------------------------------------------

    override fun onNextKeyboard() {
        val manager = getSystemService(InputMethodManager::class.java) ?: return
        val switched = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            switchToNextInputMethod(false)
        } else {
            val token = window?.window?.attributes?.token
            @Suppress("DEPRECATION")
            token != null && manager.switchToNextInputMethod(token, false)
        }
        // Only one keyboard in the rotation: fall back to the system picker.
        if (!switched) manager.showInputMethodPicker()
    }

    override fun onKeyboardPicker() {
        getSystemService(InputMethodManager::class.java)?.showInputMethodPicker()
    }

    // ---- helpers -------------------------------------------------------------------

    private fun pushPanel() {
        keyboardView?.renderPanel(
            PanelUiState(
                text = buffer.text,
                isEditing = isEditing,
                typing = engine.state.value,
                notice = notice,
            ),
        )
    }

    /** Applies an edit to the editor buffer and refreshes the panel. */
    private fun editBuffer(edit: (EditorBuffer) -> Boolean) {
        val fitted = edit(buffer)
        notice = if (fitted) null else R.string.ime_notice_truncated
        engine.reset()
        pushPanel()
    }

    private fun autoCapitalizedState(): ShiftState =
        if (isEditing) {
            if (buffer.capitalizeNext()) ShiftState.ONCE else ShiftState.OFF
        } else {
            targetCapitalizedState()
        }

    private fun targetCapitalizedState(): ShiftState {
        val info = currentInputEditorInfo ?: return ShiftState.OFF
        val capsMode = currentInputConnection?.getCursorCapsMode(info.inputType) ?: 0
        return if (capsMode != 0) ShiftState.ONCE else ShiftState.OFF
    }

    /** After an edit, drop one-shot shift and re-apply sentence capitalization (unless caps lock). */
    private fun refreshShiftAfterEdit() {
        if (shiftState == ShiftState.LOCKED || layer != KeyboardLayer.LETTERS) return
        val updated = autoCapitalizedState()
        if (updated != shiftState) {
            shiftState = updated
            keyboardView?.setShift(shiftState)
        }
    }
}
