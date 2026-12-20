package martianrobots.io

import martianrobots.mission.Mission
import martianrobots.mission.RobotPlan
import martianrobots.robot.Command
import martianrobots.robot.Robot
import martianrobots.world.Coordinate
import martianrobots.world.Grid
import martianrobots.world.Orientation

/**
 * Parses the mission text: a grid line, then a position line and an instruction line per robot.
 * Blank lines are skipped before the grid line and before each position line. The line right after a
 * position line is always its instructions, so a blank instruction line means "no moves".
 */
object InputParser {
    private const val MAX_COORDINATE = 50
    private const val MAX_INSTRUCTION_LENGTH = 99

    fun parse(input: String): Mission {
        val lines = InputLineReader(input)

        val gridLine = lines.readNonBlankLine() ?: throw InputParseException(1, "missing grid size line")
        val grid = parseGrid(gridLine)

        val robots = mutableListOf<RobotPlan>()
        while (true) {
            val positionLine = lines.readNonBlankLine() ?: break
            val start = parseRobotStart(positionLine, grid)

            val instructionLine =
                lines.readLine() ?: throw InputParseException(
                    positionLine.number + 1,
                    "missing instruction line for robot on line ${positionLine.number}",
                )
            val commands = parseCommands(instructionLine)

            robots += RobotPlan(start, commands)
        }

        return Mission(grid, robots)
    }

    private fun parseGrid(line: InputLine): Grid {
        val (maxX, maxY) = line.values(count = 2, expected = "grid size as 'x y'")
        return Grid(maxX = parseCoordinateValue(maxX, line), maxY = parseCoordinateValue(maxY, line))
    }

    private fun parseRobotStart(line: InputLine, grid: Grid): Robot {
        val (x, y, orientationSymbol) = line.values(count = 3, expected = "robot position as 'x y orientation'")

        val position = Coordinate(parseCoordinateValue(x, line), parseCoordinateValue(y, line))
        if (position !in grid) {
            throw line.parseError(
                "robot position ${position.x} ${position.y} is outside the grid (0 0 to ${grid.maxX} ${grid.maxY})",
            )
        }

        val orientation =
            Orientation.fromSymbol(orientationSymbol)
                ?: throw line.parseError("unknown orientation '$orientationSymbol', expected one of N, E, S, W")

        return Robot(position, orientation)
    }

    private fun parseCommands(line: InputLine): List<Command> {
        val symbols = line.text.trim()
        if (symbols.length > MAX_INSTRUCTION_LENGTH) {
            throw line.parseError(
                "instructions must be at most $MAX_INSTRUCTION_LENGTH characters but were ${symbols.length}",
            )
        }
        return symbols.map { symbol ->
            Command.fromSymbol(symbol) ?: throw line.parseError("unknown instruction '$symbol'")
        }
    }

    private fun parseCoordinateValue(value: String, line: InputLine): Int {
        val number = value.toIntOrNull() ?: throw line.parseError("'$value' is not an integer")
        if (number !in 0..MAX_COORDINATE) {
            throw line.parseError("coordinate $number must be between 0 and $MAX_COORDINATE")
        }
        return number
    }
}
