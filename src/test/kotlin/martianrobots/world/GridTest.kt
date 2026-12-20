package martianrobots.world

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GridTest {
    private val grid = Grid(maxX = 5, maxY = 3)

    @Test
    fun `should include both corners`() {
        assertTrue(Coordinate(0, 0) in grid)
        assertTrue(Coordinate(5, 3) in grid)
    }

    @Test
    fun `should exclude points one step past each edge`() {
        assertFalse(Coordinate(-1, 0) in grid)
        assertFalse(Coordinate(0, -1) in grid)
        assertFalse(Coordinate(6, 3) in grid)
        assertFalse(Coordinate(5, 4) in grid)
    }
}
