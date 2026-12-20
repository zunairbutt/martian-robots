package martianrobots.mission

import martianrobots.robot.Command
import martianrobots.robot.Robot

data class RobotPlan(val start: Robot, val commands: List<Command>)
