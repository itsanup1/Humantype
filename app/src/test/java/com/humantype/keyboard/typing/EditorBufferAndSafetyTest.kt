package com.humantype.keyboard.typing

import android.text.InputType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorBufferAndSafetyTest {

    // ---- editor buffer ----

    @Test
    fun appendAndBackspace() {
        val buffer = EditorBuffer()
        buffer.append("Hi")
        buffer.append("!")
        buffer.backspace()
        assertEquals("Hi", buffer.text)
    }

    @Test
    fun backspaceRemovesAWholeEmoji() {
        val buffer = EditorBuffer()
        buffer.append("a\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67")
        buffer.backspace()
        assertEquals("a", buffer.text)
    }

    @Test
    fun backspaceOnEmptyDoesNothing() {
        val buffer = EditorBuffer()
        buffer.backspace()
        assertTrue(buffer.isEmpty)
    }

    @Test
    fun pastedLineEndingsAreNormalized() {
        val buffer = EditorBuffer()
        buffer.append("a\r\nb")
        assertEquals("a\nb", buffer.text)
    }

    @Test
    fun overlongTextIsCutWithoutSplittingASurrogatePair() {
        val buffer = EditorBuffer(maxLength = 3)
        val fitted = buffer.append("ab\uD83D\uDE00")
        assertFalse(fitted)
        assertEquals("ab", buffer.text)
    }

    @Test
    fun clearEmptiesTheBuffer() {
        val buffer = EditorBuffer()
        buffer.append("text")
        buffer.clear()
        assertTrue(buffer.isEmpty)
    }

    @Test
    fun capitalizeNextAfterSentenceEndsAndNewLines() {
        val buffer = EditorBuffer()
        assertTrue(buffer.capitalizeNext())
        buffer.append("hello")
        assertFalse(buffer.capitalizeNext())
        buffer.append(". ")
        assertTrue(buffer.capitalizeNext())
        buffer.append("ok\n")
        assertTrue(buffer.capitalizeNext())
    }

    // ---- field safety ----

    @Test
    fun passwordFieldsAreSensitive() {
        assertTrue(FieldSafety.isSensitive(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD))
        assertTrue(FieldSafety.isSensitive(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD))
        assertTrue(FieldSafety.isSensitive(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))
        assertTrue(FieldSafety.isSensitive(InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD))
    }

    @Test
    fun ordinaryFieldsAreNotSensitive() {
        assertFalse(FieldSafety.isSensitive(InputType.TYPE_CLASS_TEXT))
        assertFalse(FieldSafety.isSensitive(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE))
        assertFalse(FieldSafety.isSensitive(InputType.TYPE_CLASS_NUMBER))
    }

    @Test
    fun noInputTypeMeansNoEditor() {
        assertFalse(FieldSafety.hasEditor(InputType.TYPE_NULL))
        assertTrue(FieldSafety.hasEditor(InputType.TYPE_CLASS_TEXT))
    }
}
