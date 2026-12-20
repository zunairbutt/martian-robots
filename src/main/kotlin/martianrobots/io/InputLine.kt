package martianrobots.io

/** One line of input, with its 1-based [number] so errors can point at it. */
data class InputLine(val number: Int, val text: String) {
    /** Splits the line on whitespace, failing if it doesn't have exactly [count] values. */
    fun values(count: Int, expected: String): List<String> {
        val values = text.trim().split(WHITESPACE)
        if (values.size != count) throw parseError("expected $expected but was '${text.trim()}'")
        return values
    }

    fun parseError(reason: String) = InputParseException(number, reason)

    private companion object {
        // (?U) makes \s match Unicode whitespace too, e.g. a non-breaking space.
        val WHITESPACE = Regex("(?U)\\s+")
    }
}
