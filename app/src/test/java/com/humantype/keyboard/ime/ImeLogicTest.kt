package com.humantype.keyboard.ime

import android.text.InputType
import android.view.inputmethod.EditorInfo
import com.humantype.keyboard.core.KeyboardStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ImeLogicTest {

    // ---- shift ----

    @Test
    fun shift_offToOnceToOff() {
        assertEquals(ShiftState.ONCE, ShiftState.OFF.afterShiftTap(isDoubleTap = false))
        assertEquals(ShiftState.OFF, ShiftState.ONCE.afterShiftTap(isDoubleTap = false))
    }

    @Test
    fun shift_doubleTapLocksAndNextTapUnlocks() {
        assertEquals(ShiftState.LOCKED, ShiftState.ONCE.afterShiftTap(isDoubleTap = true))
        assertEquals(ShiftState.OFF, ShiftState.LOCKED.afterShiftTap(isDoubleTap = false))
    }

    @Test
    fun shift_appliesUppercaseOnlyWhenActive() {
        assertEquals("a", ShiftState.OFF.apply("a"))
        assertEquals("A", ShiftState.ONCE.apply("a"))
        assertEquals("A", ShiftState.LOCKED.apply("a"))
    }

    // ---- layouts ----

    @Test
    fun letterLayer_hasEveryLetterExactlyOnce() {
        val letters = KeyboardLayouts.rows(KeyboardLayer.LETTERS)
            .flatten()
            .filter { it.action == KeyAction.CHARACTER && it.label[0].isLetter() }
            .map { it.label }
        assertEquals(('a'..'z').map { it.toString() }.toSet(), letters.toSet())
        assertEquals(26, letters.size)
    }

    @Test
    fun bothLayers_haveRequiredFunctionKeys() {
        KeyboardLayer.entries.forEach { layer ->
            val actions = KeyboardLayouts.rows(layer).flatten().map { it.action }.toSet()
            assertTrue(layer.name, actions.containsAll(
                setOf(KeyAction.SPACE, KeyAction.BACKSPACE, KeyAction.ENTER, KeyAction.NEXT_KEYBOARD, KeyAction.SWITCH_LAYER),
            ))
        }
        val letterActions = KeyboardLayouts.rows(KeyboardLayer.LETTERS).flatten().map { it.action }
        assertTrue(KeyAction.SHIFT in letterActions)
    }

    @Test
    fun rowsAreFullWidth() {
        KeyboardLayer.entries.forEach { layer ->
            KeyboardLayouts.rows(layer).forEach { row ->
                assertEquals(10f, row.sumOf { it.weight.toDouble() }.toFloat(), 0.001f)
            }
        }
    }

    @Test
    fun initialLayer_numericFieldsStartOnSymbols() {
        assertEquals(KeyboardLayer.SYMBOLS, KeyboardLayouts.initialLayer(InputType.TYPE_CLASS_NUMBER))
        assertEquals(KeyboardLayer.SYMBOLS, KeyboardLayouts.initialLayer(InputType.TYPE_CLASS_PHONE))
        assertEquals(KeyboardLayer.LETTERS, KeyboardLayouts.initialLayer(InputType.TYPE_CLASS_TEXT))
        assertEquals(KeyboardLayer.LETTERS, KeyboardLayouts.initialLayer(InputType.TYPE_NULL))
    }

    // ---- enter key ----

    @Test
    fun enter_usesEditorActionWhenPresent() {
        assertEquals(
            EditorInfo.IME_ACTION_SEARCH,
            EnterKeyBehavior.editorAction(EditorInfo.IME_ACTION_SEARCH),
        )
    }

    @Test
    fun enter_insertsNewlineWhenNoActionOrFlagSet() {
        assertNull(EnterKeyBehavior.editorAction(EditorInfo.IME_ACTION_NONE))
        assertNull(EnterKeyBehavior.editorAction(EditorInfo.IME_ACTION_UNSPECIFIED))
        assertNull(
            EnterKeyBehavior.editorAction(
                EditorInfo.IME_ACTION_SEND or EditorInfo.IME_FLAG_NO_ENTER_ACTION,
            ),
        )
    }

    // ---- status ----

    @Test
    fun keyboardStatus_combinesEnabledAndSelected() {
        assertEquals(KeyboardStatus.NOT_ENABLED, KeyboardStatus.from(isEnabled = false, isSelected = false))
        assertEquals(KeyboardStatus.NOT_ENABLED, KeyboardStatus.from(isEnabled = false, isSelected = true))
        assertEquals(KeyboardStatus.ENABLED_NOT_SELECTED, KeyboardStatus.from(isEnabled = true, isSelected = false))
        assertEquals(KeyboardStatus.ACTIVE, KeyboardStatus.from(isEnabled = true, isSelected = true))
    }
}
