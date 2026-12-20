package martianrobots.robot

import martianrobots.world.Coordinate
import martianrobots.world.Grid
import martianrobots.world.Mars
import martianrobots.world.Orientation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RobotTest {
    private fun mars() = Mars(Grid(maxX = 5, maxY = 3))

    @Test
    fun `should turn without moving`() {
        // GIVEN
        val robot = Robot(Coordinate(1, 1), Orientation.N)

        // WHEN
        val left = robot.turnLeft()
        val right = robot.turnRight()

        // THEN
        assertEquals(Robot(Coordinate(1, 1), Orientation.W), left)
        assertEquals(Robot(Coordinate(1, 1), Orientation.E), right)
    }

    @Test
    fun `should move forward one grid point in the current orientation`() {
        // GIVEN
        val start = Coordinate(2, 2)

        // WHEN / THEN
        assertEquals(Coordinate(2, 3), Robot(start, Orientation.N).moveForward(mars()).position)
        assertEquals(Coordinate(3, 2), Robot(start, Orientation.E).moveForward(mars()).position)
        assertEquals(Coordinate(2, 1), Robot(start, Orientation.S).moveForward(mars()).position)
        assertEquals(Coordinate(1, 2), Robot(start, Orientation.W).moveForward(mars()).position)
    }

    @Test
    fun `should mark robot lost at its last position and leave a scent when moving off the grid`() {
        // GIVEN
        val mars = mars()
        val robot = Robot(Coordinate(5, 1), Orientation.E)

        // WHEN
        val result = robot.moveForward(mars)

        // THEN
        assertEquals(Robot(Coordinate(5, 1), Orientation.E, isLost = true), result)
        assertTrue(mars.hasScentAt(Coordinate(5, 1)))
    }

    @Test
    fun `should ignore a move off the grid from a scented point`() {
        // GIVEN
        val mars = mars().apply { leaveScentAt(Coordinate(5, 1)) }
        val robot = Robot(Coordinate(5, 1), Orientation.E)

        // WHEN
        val result = robot.moveForward(mars)

        // THEN
        assertEquals(robot, result)
    }

    @Test
    fun `should not block a move that stays on the grid from a scented point`() {
        // GIVEN
        val mars = mars().apply { leaveScentAt(Coordinate(5, 1)) }
        val robot = Robot(Coordinate(5, 1), Orientation.W)

        // WHEN
        val result = robot.moveForward(mars)

        // THEN
        assertEquals(Coordinate(4, 1), result.position)
        assertFalse(result.isLost)
    }
}
