package martianrobots.io

/** Reads input one line at a time, numbering each line. Returns null once the input is exhausted. */
class InputLineReader(input: String) {
    private val reader = input.reader().buffered()
    private var lineNumber = 0

    fun readLine(): InputLine? {
        val text = reader.readLine() ?: return null
        lineNumber++
        return InputLine(lineNumber, text)
    }

    fun readNonBlankLine(): InputLine? {
        while (true) {
            val line = readLine() ?: return null
            if (line.text.isNotBlank()) return line
        }
    }
}
