package martianrobots.robot

import martianrobots.world.Coordinate
import martianrobots.world.Mars
import martianrobots.world.Orientation

/** A lost robot keeps the last position it held on the grid. */
data class Robot(val position: Coordinate, val orientation: Orientation, val isLost: Boolean = false) {
    fun turnLeft(): Robot = copy(orientation = orientation.left())

    fun turnRight(): Robot = copy(orientation = orientation.right())

    /**
     * Moves one grid point forward. A move off the grid is ignored if a previous robot left a scent here;
     * otherwise this robot is lost at its current position and leaves a scent behind.
     */
    fun moveForward(mars: Mars): Robot {
        val target = position.step(orientation)
        return when {
            target in mars -> copy(position = target)
            mars.hasScentAt(position) -> this
            else -> {
                mars.leaveScentAt(position)
                copy(isLost = true)
            }
        }
    }
}
