package com.humantype.keyboard.ime

import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.SystemClock
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager

/**
 * HumanType's keyboard. In Stage 2 it behaves as an ordinary keyboard: every key press
 * is sent to the focused text field through [InputMethodService.getCurrentInputConnection].
 * Nothing is typed automatically, stored, or sent anywhere.
 */
class HumanTypeInputMethodService : InputMethodService(), HumanTypeKeyboardView.Listener {

    private var keyboardView: HumanTypeKeyboardView? = null
    private var layer = KeyboardLayer.LETTERS
    private var shiftState = ShiftState.OFF
    private var lastShiftTapAt = 0L

    // ---- lifecycle -----------------------------------------------------------------

    override fun onCreate() {
        super.onCreate()
    }

    override fun onCreateInputView(): View {
        val view = HumanTypeKeyboardView(this, this)
        view.setLayer(layer)
        view.setShift(shiftState)
        keyboardView = view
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
    }

    override fun onFinishInput() {
        super.onFinishInput()
        shiftState = ShiftState.OFF
        lastShiftTapAt = 0L
    }

    override fun onDestroy() {
        keyboardView = null
        super.onDestroy()
    }

    // ---- key handling --------------------------------------------------------------

    override fun onCharacter(text: String) {
        currentInputConnection?.commitText(shiftState.apply(text), 1)
        refreshShiftAfterEdit()
    }

    override fun onSpace() {
        currentInputConnection?.commitText(" ", 1)
        refreshShiftAfterEdit()
    }

    override fun onBackspace() {
        // A key event deletes the selection if there is one, otherwise one character,
        // and works in editors that ignore deleteSurroundingText.
        sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        refreshShiftAfterEdit()
    }

    override fun onEnter() {
        val action = currentInputEditorInfo?.let { EnterKeyBehavior.editorAction(it.imeOptions) }
        if (action != null) {
            currentInputConnection?.performEditorAction(action)
        } else {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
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

    // ---- shift helpers -------------------------------------------------------------

    private fun autoCapitalizedState(): ShiftState {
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
