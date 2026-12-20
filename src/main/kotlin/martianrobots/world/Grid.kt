package martianrobots.world

/** The rectangular grid of Mars. The bottom-left corner is always (0, 0); [maxX] and [maxY] give the top-right. */
data class Grid(val maxX: Int, val maxY: Int) {
    operator fun contains(coordinate: Coordinate): Boolean = coordinate.x in 0..maxX && coordinate.y in 0..maxY
}
