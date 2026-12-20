package martianrobots.io

import martianrobots.mission.Mission
import martianrobots.mission.RobotPlan
import martianrobots.robot.Command
import martianrobots.robot.Robot
import martianrobots.world.Coordinate
import martianrobots.world.Grid
import martianrobots.world.Orientation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class InputParserTest {
    private fun assertParseError(input: String, expectedLine: Int, expectedMessagePart: String) {
        val error = assertFailsWith<InputParseException> { InputParser.parse(input) }
        assertEquals(expectedLine, error.lineNumber)
        assertTrue(expectedMessagePart in error.message!!, "unexpected message: ${error.message}")
    }

    @Test
    fun `should parse grid and robots`() {
        // GIVEN
        val input = "5 3\n1 1 E\nRFL\n"

        // WHEN
        val mission = InputParser.parse(input)

        // THEN
        assertEquals(
            Mission(
                grid = Grid(maxX = 5, maxY = 3),
                robots =
                    listOf(
                        RobotPlan(
                            Robot(Coordinate(1, 1), Orientation.E),
                            listOf(Command.RIGHT, Command.FORWARD, Command.LEFT),
                        ),
                    ),
            ),
            mission,
        )
    }

    @Test
    fun `should tolerate blank lines between robots, extra whitespace and windows line endings`() {
        // GIVEN
        val input = "\n  5   3 \r\n\r\n 1\t1 E \r\n RF \r\n\r\n\r\n2 2 N\r\nL\r\n\r\n"

        // WHEN
        val mission = InputParser.parse(input)

        // THEN
        assertEquals(Grid(maxX = 5, maxY = 3), mission.grid)
        assertEquals(2, mission.robots.size)
        assertEquals(listOf(Command.RIGHT, Command.FORWARD), mission.robots[0].commands)
        assertEquals(Robot(Coordinate(2, 2), Orientation.N), mission.robots[1].start)
    }

    @Test
    fun `should accept unicode whitespace between values`() {
        // GIVEN an em space and a non-breaking space between the position values
        val input = "5 3\n1\u20031\u00A0E\nF\n"

        // WHEN
        val mission = InputParser.parse(input)

        // THEN
        assertEquals(Robot(Coordinate(1, 1), Orientation.E), mission.robots[0].start)
    }

    @Test
    fun `should treat a blank instruction line as a robot with no moves`() {
        // GIVEN
        val input = "5 3\n1 1 E\n\n2 2 N\nF\n"

        // WHEN
        val mission = InputParser.parse(input)

        // THEN
        assertEquals(emptyList(), mission.robots[0].commands)
        assertEquals(listOf(Command.FORWARD), mission.robots[1].commands)
    }

    @Test
    fun `should accept a grid with no robots`() {
        // GIVEN / WHEN
        val mission = InputParser.parse("5 3\n")

        // THEN
        assertEquals(emptyList(), mission.robots)
    }

    @Test
    fun `should reject empty input`() {
        assertParseError("", expectedLine = 1, expectedMessagePart = "missing grid size")
    }

    @Test
    fun `should reject a malformed grid line`() {
        assertParseError("5\n", expectedLine = 1, expectedMessagePart = "expected grid size")
        assertParseError("5 x\n", expectedLine = 1, expectedMessagePart = "'x' is not an integer")
    }

    @Test
    fun `should accept coordinates up to 50`() {
        // GIVEN
        val input = "50 50\n50 50 N\n\n"

        // WHEN
        val mission = InputParser.parse(input)

        // THEN
        assertEquals(Grid(maxX = 50, maxY = 50), mission.grid)
        assertEquals(Coordinate(50, 50), mission.robots[0].start.position)
    }

    @Test
    fun `should reject coordinates outside 0 to 50`() {
        assertParseError("51 3\n", expectedLine = 1, expectedMessagePart = "between 0 and 50")
        assertParseError("5 3\n-1 1 E\nF\n", expectedLine = 2, expectedMessagePart = "between 0 and 50")
    }

    @Test
    fun `should reject a robot starting outside the grid`() {
        assertParseError("5 3\n6 1 E\nF\n", expectedLine = 2, expectedMessagePart = "outside the grid")
    }

    @Test
    fun `should reject a malformed position line or unknown orientation`() {
        assertParseError("5 3\n1 1\nF\n", expectedLine = 2, expectedMessagePart = "expected robot position")
        assertParseError("5 3\n1 1 X\nF\n", expectedLine = 2, expectedMessagePart = "unknown orientation 'X'")
    }

    @Test
    fun `should reject unknown or lower-case instructions`() {
        assertParseError("5 3\n1 1 E\nFXF\n", expectedLine = 3, expectedMessagePart = "unknown instruction 'X'")
        assertParseError("5 3\n1 1 E\nf\n", expectedLine = 3, expectedMessagePart = "unknown instruction 'f'")
    }

    @Test
    fun `should accept 99 instructions and reject 100`() {
        // GIVEN
        val maxLength = "L".repeat(99)
        val tooLong = "L".repeat(100)

        // WHEN / THEN
        assertEquals(99, InputParser.parse("5 3\n1 1 E\n$maxLength\n").robots[0].commands.size)
        assertParseError("5 3\n1 1 E\n$tooLong\n", expectedLine = 3, expectedMessagePart = "at most 99")
    }

    @Test
    fun `should reject a position line without an instruction line`() {
        assertParseError(
            "5 3\n1 1 E\n",
            expectedLine = 3,
            expectedMessagePart = "missing instruction line for robot on line 2",
        )
    }

    @Test
    fun `should report an invalid last position line before its missing instruction line`() {
        assertParseError("5 3\n1 1 Q\n", expectedLine = 2, expectedMessagePart = "unknown orientation 'Q'")
    }
}
