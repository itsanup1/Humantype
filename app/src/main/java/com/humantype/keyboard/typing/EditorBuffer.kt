package com.humantype.keyboard.typing

/**
 * The text the user has prepared in the keyboard's own editor.
 *
 * This is a plain string held in memory. It is not an Android text field and has no
 * InputConnection, so it can never be confused with the app being typed into. Editing is
 * append-and-delete-at-the-end only.
 */
class EditorBuffer(private val maxLength: Int = MAX_LENGTH) {

    var text: String = ""
        private set

    val isEmpty: Boolean get() = text.isEmpty()

    /** Appends [addition]. Returns false if it did not fit and was cut short. */
    fun append(addition: String): Boolean {
        val clean = TextUnits.normalize(addition)
        val room = maxLength - text.length
        if (room <= 0) return clean.isEmpty()
        if (clean.length <= room) {
            text += clean
            return true
        }
        var end = room
        if (Character.isHighSurrogate(clean[end - 1])) end -= 1 // never split a surrogate pair
        text += clean.substring(0, end)
        return false
    }

    /** Removes the last user-visible character (a whole emoji counts as one). */
    fun backspace() {
        val last = TextUnits.split(text).lastOrNull() ?: return
        text = text.dropLast(last.length)
    }

    fun clear() {
        text = ""
    }

    /** True when the next letter should be capitalised: empty, new line, or after . ! ? */
    fun capitalizeNext(): Boolean =
        text.isEmpty() || text.endsWith("\n") || SENTENCE_END.containsMatchIn(text)

    companion object {
        const val MAX_LENGTH = 10_000
        private val SENTENCE_END = Regex("[.!?]\\s$")
    }
}
