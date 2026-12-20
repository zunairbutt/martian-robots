package martianrobots.robot

import martianrobots.world.Coordinate
import martianrobots.world.Grid
import martianrobots.world.Mars
import martianrobots.world.Orientation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CommandTest {
    @Test
    fun `should resolve commands from their input symbol`() {
        // GIVEN / WHEN / THEN
        assertEquals(Command.LEFT, Command.fromSymbol('L'))
        assertEquals(Command.RIGHT, Command.fromSymbol('R'))
        assertEquals(Command.FORWARD, Command.fromSymbol('F'))
        assertNull(Command.fromSymbol('X'))
    }

    @Test
    fun `should apply the matching robot action`() {
        // GIVEN
        val mars = Mars(Grid(maxX = 5, maxY = 3))
        val robot = Robot(Coordinate(1, 1), Orientation.N)

        // WHEN / THEN
        assertEquals(robot.turnLeft(), Command.LEFT.execute(robot, mars))
        assertEquals(robot.turnRight(), Command.RIGHT.execute(robot, mars))
        assertEquals(robot.moveForward(mars), Command.FORWARD.execute(robot, mars))
    }
}
