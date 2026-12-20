package martianrobots.io

class InputParseException(val lineNumber: Int, reason: String) : RuntimeException("line $lineNumber: $reason")
