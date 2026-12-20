package martianrobots.io

import martianrobots.robot.Robot
import martianrobots.world.Coordinate
import martianrobots.world.Orientation
import kotlin.test.Test
import kotlin.test.assertEquals

class OutputFormatterTest {
    @Test
    fun `returns position and orientation for a robot on the grid`() {
        assertEquals("1 1 E", OutputFormatter.format(Robot(Coordinate(1, 1), Orientation.E)))
    }

    @Test
    fun `returns LOST after position and orientation for a lost robot`() {
        assertEquals("3 3 N LOST", OutputFormatter.format(Robot(Coordinate(3, 3), Orientation.N, isLost = true)))
    }
}
