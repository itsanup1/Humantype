package com.humantype.keyboard.ime

import android.text.InputType

enum class KeyboardLayer { LETTERS, SYMBOLS }

enum class KeyAction {
    CHARACTER,
    SHIFT,
    BACKSPACE,
    ENTER,
    SPACE,
    SWITCH_LAYER,
    NEXT_KEYBOARD,

    /** Invisible filler used to indent a row. */
    SPACER,
}

/** One key (or filler) in a row. [weight] is its share of the row width. */
data class KeySpec(
    val action: KeyAction,
    val label: String = "",
    val weight: Float = 1f,
)

/** Pure description of the keyboard layouts. Contains no Android views, so it is unit-testable. */
object KeyboardLayouts {

    fun rows(layer: KeyboardLayer): List<List<KeySpec>> = when (layer) {
        KeyboardLayer.LETTERS -> letters
        KeyboardLayer.SYMBOLS -> symbols
    }

    /** Number and phone fields start on the symbols layer; everything else on letters. */
    fun initialLayer(inputType: Int): KeyboardLayer =
        when (inputType and InputType.TYPE_MASK_CLASS) {
            InputType.TYPE_CLASS_NUMBER,
            InputType.TYPE_CLASS_PHONE,
            InputType.TYPE_CLASS_DATETIME,
            -> KeyboardLayer.SYMBOLS

            else -> KeyboardLayer.LETTERS
        }

    private fun chars(text: String): List<KeySpec> =
        text.map { KeySpec(KeyAction.CHARACTER, it.toString()) }

    private fun bottomRow(layerToggleLabel: String): List<KeySpec> = listOf(
        KeySpec(KeyAction.SWITCH_LAYER, layerToggleLabel, weight = 1.5f),
        KeySpec(KeyAction.NEXT_KEYBOARD),
        KeySpec(KeyAction.CHARACTER, ","),
        KeySpec(KeyAction.SPACE, weight = 4f),
        KeySpec(KeyAction.CHARACTER, "."),
        KeySpec(KeyAction.ENTER, weight = 1.5f),
    )

    private val letters: List<List<KeySpec>> = listOf(
        chars("qwertyuiop"),
        listOf(KeySpec(KeyAction.SPACER, weight = 0.5f)) +
            chars("asdfghjkl") +
            KeySpec(KeyAction.SPACER, weight = 0.5f),
        listOf(KeySpec(KeyAction.SHIFT, weight = 1.5f)) +
            chars("zxcvbnm") +
            KeySpec(KeyAction.BACKSPACE, weight = 1.5f),
        bottomRow("?123"),
    )

    private val symbols: List<List<KeySpec>> = listOf(
        chars("1234567890"),
        chars("@#$%&-+()/"),
        listOf(KeySpec(KeyAction.SPACER, weight = 1.5f)) +
            chars("*\"':;!?") +
            KeySpec(KeyAction.BACKSPACE, weight = 1.5f),
        bottomRow("ABC"),
    )
}
