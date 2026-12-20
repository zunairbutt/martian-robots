package martianrobots.mission

import martianrobots.robot.Robot
import martianrobots.world.Mars

object MissionControl {
    /** Runs the robots one after another on a shared Mars, so scents carry over to later robots. */
    fun run(mission: Mission): List<Robot> {
        val mars = Mars(mission.grid)
        return mission.robots.map { plan -> runRobot(plan, mars) }
    }

    private fun runRobot(plan: RobotPlan, mars: Mars): Robot {
        var robot = plan.start
        for (command in plan.commands) {
            if (robot.isLost) break
            robot = command.execute(robot, mars)
        }
        return robot
    }
}
