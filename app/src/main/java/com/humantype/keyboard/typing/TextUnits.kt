package com.humantype.keyboard.typing

/**
 * Splits text into the units that are inserted one at a time.
 *
 * A unit is a whole Unicode code point plus everything that must stay attached to it
 * (combining marks, variation selectors, skin-tone modifiers, zero-width-joiner
 * sequences, flags, keycaps). Committing half of an emoji would corrupt it, so these
 * sequences are never split. Plain text yields one unit per character.
 *
 * This is deliberately self-contained (no ICU / BreakIterator) so it behaves the same
 * on every Android version and in plain JVM unit tests.
 */
object TextUnits {

    private const val ZWJ = 0x200D

    /** Converts Windows and old-Mac line endings so every newline is a single `\n`. */
    fun normalize(text: String): String =
        text.replace("\r\n", "\n").replace('\r', '\n')

    fun split(text: String): List<String> {
        val units = ArrayList<String>(text.length)
        var i = 0
        while (i < text.length) {
            val start = i
            val first = text.codePointAt(i)
            i += Character.charCount(first)

            // A flag is two regional-indicator symbols.
            if (isRegionalIndicator(first) && i < text.length) {
                val second = text.codePointAt(i)
                if (isRegionalIndicator(second)) i += Character.charCount(second)
            }

            while (i < text.length) {
                val next = text.codePointAt(i)
                if (isExtender(next)) {
                    i += Character.charCount(next)
                } else if (next == ZWJ) {
                    i += 1 // the joiner
                    if (i < text.length) {
                        // ...and the code point it joins on to.
                        i += Character.charCount(text.codePointAt(i))
                    }
                } else {
                    break
                }
            }
            units.add(text.substring(start, i))
        }
        return units
    }

    private fun isRegionalIndicator(cp: Int): Boolean = cp in 0x1F1E6..0x1F1FF

    private fun isExtender(cp: Int): Boolean {
        if (cp in 0xFE00..0xFE0F || cp in 0xE0100..0xE01EF) return true // variation selectors
        if (cp in 0x1F3FB..0x1F3FF) return true // emoji skin tones
        if (cp in 0xE0020..0xE007F) return true // tag characters (subdivision flags)
        return when (Character.getType(cp)) {
            Character.NON_SPACING_MARK.toInt(),
            Character.ENCLOSING_MARK.toInt(),
            Character.COMBINING_SPACING_MARK.toInt(),
            -> true

            else -> false
        }
    }
}
