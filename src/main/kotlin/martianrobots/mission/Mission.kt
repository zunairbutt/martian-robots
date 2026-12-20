package martianrobots.mission

import martianrobots.world.Grid

data class Mission(val grid: Grid, val robots: List<RobotPlan>)
