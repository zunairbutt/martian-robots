package martianrobots.world

/**
 * The [grid] robots move on, plus the scents left by lost robots.
 * Scents are recorded per grid point, so one scent protects every edge at that point (e.g. a corner).
 */
class Mars(val grid: Grid) {
    private val scents = mutableSetOf<Coordinate>()

    operator fun contains(coordinate: Coordinate): Boolean = coordinate in grid

    fun hasScentAt(coordinate: Coordinate): Boolean = coordinate in scents

    fun leaveScentAt(coordinate: Coordinate) {
        scents += coordinate
    }
}
