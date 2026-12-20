package martianrobots.world

import kotlin.test.Test
import kotlin.test.assertEquals

class OrientationTest {
    @Test
    fun `should turn left counter-clockwise through all orientations`() {
        // GIVEN / WHEN / THEN
        assertEquals(Orientation.W, Orientation.N.left())
        assertEquals(Orientation.S, Orientation.W.left())
        assertEquals(Orientation.E, Orientation.S.left())
        assertEquals(Orientation.N, Orientation.E.left())
    }

    @Test
    fun `should turn right clockwise through all orientations`() {
        // GIVEN / WHEN / THEN
        assertEquals(Orientation.E, Orientation.N.right())
        assertEquals(Orientation.S, Orientation.E.right())
        assertEquals(Orientation.W, Orientation.S.right())
        assertEquals(Orientation.N, Orientation.W.right())
    }
}
