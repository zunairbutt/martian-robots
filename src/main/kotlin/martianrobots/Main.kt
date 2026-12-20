package martianrobots

import martianrobots.io.InputParseException
import martianrobots.io.InputParser
import martianrobots.io.OutputFormatter
import martianrobots.mission.MissionControl
import kotlin.system.exitProcess

fun main() {
    val exitCode = runCli(System.`in`.bufferedReader().readText(), System.out, System.err)
    if (exitCode != 0) exitProcess(exitCode)
}

/** Parses the whole input before running any robot, so invalid input produces no partial output. */
fun runCli(input: String, out: Appendable, err: Appendable): Int {
    val mission =
        try {
            InputParser.parse(input)
        } catch (e: InputParseException) {
            err.appendLine("Invalid input: ${e.message}")
            return 1
        }

    val robots = MissionControl.run(mission)

    robots.forEach { robot -> out.appendLine(OutputFormatter.format(robot)) }
    return 0
}
