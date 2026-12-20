package martianrobots.io

import martianrobots.robot.Robot

object OutputFormatter {
    fun format(robot: Robot): String {
        val positionAndOrientation = "${robot.position.x} ${robot.position.y} ${robot.orientation}"
        return if (robot.isLost) "$positionAndOrientation LOST" else positionAndOrientation
    }
}
