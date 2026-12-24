package com.humantype.keyboard.typing

import org.junit.Assert.assertEquals
import org.junit.Test

class TextUnitsTest {

    @Test
    fun plainTextIsOneUnitPerCharacter() {
        assertEquals(
            listOf("H", "i", ",", " ", "y", "o", "u", ".", "\n", "!"),
            TextUnits.split("Hi, you.\n!"),
        )
    }

    @Test
    fun unitsJoinBackToTheOriginalText() {
        val text = "Hello, this is my first HumanType test.\nLine two: \uD83D\uDE00 e\u0301 \uD83C\uDDEE\uD83C\uDDF3!"
        assertEquals(text, TextUnits.split(text).joinToString(""))
    }

    @Test
    fun emojiOutsideTheBmpIsNotSplitInHalf() {
        assertEquals(listOf("a", "\uD83D\uDE00", "b"), TextUnits.split("a\uD83D\uDE00b"))
    }

    @Test
    fun zeroWidthJoinerSequenceStaysTogether() {
        val family = "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67"
        assertEquals(listOf("x", family, "y"), TextUnits.split("x${family}y"))
    }

    @Test
    fun flagIsOneUnitAndTwoFlagsAreTwo() {
        val india = "\uD83C\uDDEE\uD83C\uDDF3"
        val usa = "\uD83C\uDDFA\uD83C\uDDF8"
        assertEquals(listOf(india, usa), TextUnits.split(india + usa))
    }

    @Test
    fun skinToneAndVariationSelectorStayAttached() {
        val wave = "\uD83D\uDC4B\uD83C\uDFFD"
        val heart = "\u2764\uFE0F"
        assertEquals(listOf(wave, heart), TextUnits.split(wave + heart))
    }

    @Test
    fun combiningMarkStaysWithItsLetter() {
        assertEquals(listOf("e\u0301", "x"), TextUnits.split("e\u0301x"))
    }

    @Test
    fun keycapSequenceIsOneUnit() {
        assertEquals(listOf("1\uFE0F\u20E3"), TextUnits.split("1\uFE0F\u20E3"))
    }

    @Test
    fun loneSurrogateDoesNotHangOrDropText() {
        val text = "a\uD83Db"
        assertEquals(text, TextUnits.split(text).joinToString(""))
    }

    @Test
    fun emptyTextHasNoUnits() {
        assertEquals(emptyList<String>(), TextUnits.split(""))
    }

    @Test
    fun lineEndingsAreNormalizedToNewline() {
        assertEquals("a\nb\nc", TextUnits.normalize("a\r\nb\rc"))
    }
}
