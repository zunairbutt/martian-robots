package martianrobots.robot

import martianrobots.world.Mars

/**
 * A robot instruction, identified in the input by [symbol].
 * To add an instruction: add an entry here and its branch in [execute] (the compiler enforces the branch).
 */
enum class Command(val symbol: Char) {
    LEFT('L'),
    RIGHT('R'),
    FORWARD('F'),
    ;

    fun execute(robot: Robot, mars: Mars): Robot =
        when (this) {
            LEFT -> robot.turnLeft()
            RIGHT -> robot.turnRight()
            FORWARD -> robot.moveForward(mars)
        }

    companion object {
        fun fromSymbol(symbol: Char): Command? = entries.find { it.symbol == symbol }
    }
}
