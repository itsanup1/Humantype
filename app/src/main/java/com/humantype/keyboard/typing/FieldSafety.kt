package com.humantype.keyboard.typing

import android.text.InputType

/** Checks on the target field. HumanType respects what a field declares about itself. */
object FieldSafety {

    /** True when the target is a real editor (a field with no input type has none). */
    fun hasEditor(inputType: Int): Boolean =
        inputType and InputType.TYPE_MASK_CLASS != InputType.TYPE_NULL

    /** True for password-style fields, which HumanType refuses to type into. */
    fun isSensitive(inputType: Int): Boolean {
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        return when (inputType and InputType.TYPE_MASK_CLASS) {
            InputType.TYPE_CLASS_TEXT ->
                variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD

            InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
            else -> false
        }
    }
}
