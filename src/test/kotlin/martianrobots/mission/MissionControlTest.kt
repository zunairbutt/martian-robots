package martianrobots.mission

import martianrobots.robot.Command
import martianrobots.robot.Robot
import martianrobots.world.Coordinate
import martianrobots.world.Grid
import martianrobots.world.Orientation
import kotlin.test.Test
import kotlin.test.assertEquals

class MissionControlTest {
    private val grid = Grid(maxX = 5, maxY = 3)

    private fun plan(x: Int, y: Int, orientation: Orientation, instructions: String) = RobotPlan(
        start = Robot(Coordinate(x, y), orientation),
        commands = instructions.map { Command.fromSymbol(it)!! },
    )

    @Test
    fun `should not execute remaining instructions once a robot is lost`() {
        // GIVEN robot falls off the north edge, then would turn and move back onto the grid
        val mission = Mission(grid, listOf(plan(0, 3, Orientation.N, "FRRF")))

        // WHEN
        val result = MissionControl.run(mission)

        // THEN
        assertEquals(listOf(Robot(Coordinate(0, 3), Orientation.N, isLost = true)), result)
    }

    @Test
    fun `should let a later robot survive the same edge thanks to the scent and continue its instructions`() {
        // GIVEN
        val mission =
            Mission(
                grid,
                listOf(
                    plan(0, 3, Orientation.N, "F"),
                    plan(0, 2, Orientation.N, "FFRF"),
                ),
            )

        // WHEN
        val result = MissionControl.run(mission)

        // THEN
        assertEquals(Robot(Coordinate(0, 3), Orientation.N, isLost = true), result[0])
        assertEquals(Robot(Coordinate(1, 3), Orientation.E), result[1])
    }

    @Test
    fun `should not protect a robot leaving from a different grid point than the scent`() {
        // GIVEN the first robot is lost at 0 3; the second robot is lost at a different edge point
        val mission =
            Mission(
                grid,
                listOf(
                    plan(0, 3, Orientation.N, "F"),
                    plan(1, 3, Orientation.N, "F"),
                ),
            )

        // WHEN
        val result = MissionControl.run(mission)

        // THEN
        assertEquals(Robot(Coordinate(1, 3), Orientation.N, isLost = true), result[1])
    }

    @Test
    fun `should treat the scent as per grid point so it protects both edges of a corner`() {
        // GIVEN the first robot is lost north from corner 5 3, the second tries to leave east from the same corner
        val mission =
            Mission(
                grid,
                listOf(
                    plan(5, 3, Orientation.N, "F"),
                    plan(5, 3, Orientation.E, "FL"),
                ),
            )

        // WHEN
        val result = MissionControl.run(mission)

        // THEN
        assertEquals(Robot(Coordinate(5, 3), Orientation.N), result[1])
    }

    @Test
    fun `should not share scents between separate missions`() {
        // GIVEN
        val mission = Mission(grid, listOf(plan(0, 3, Orientation.N, "F")))

        // WHEN
        MissionControl.run(mission)
        val secondRun = MissionControl.run(mission)

        // THEN
        assertEquals(listOf(Robot(Coordinate(0, 3), Orientation.N, isLost = true)), secondRun)
    }
}
