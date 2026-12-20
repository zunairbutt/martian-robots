package martianrobots.world

data class Coordinate(val x: Int, val y: Int) {
    fun step(orientation: Orientation): Coordinate = Coordinate(x + orientation.dx, y + orientation.dy)
}
