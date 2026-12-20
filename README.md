# Martian Robots

A Kotlin command-line program that moves robots around a bounded grid on Mars and reports where each one ends up.
Robots that fall off the grid are marked `LOST`.

## Build, test and run

With **Docker** (no local Java needed; the image builds with JDK 25 and runs the tests):

```bash
docker build -t martian-robots .
docker run -i --rm martian-robots < src/test/resources/sample-input.txt
```

With **Gradle** (built and tested with JDK 25):

```bash
./gradlew test                                               # run the tests
./gradlew build                                              # compile + run tests
./gradlew -q run < src/test/resources/sample-input.txt       # run on the sample
```

Input is read from stdin and results go to stdout. Invalid input prints the error with its line number to stderr
(e.g. `Invalid input: line 3: unknown instruction 'Z'`), exits with code `1`, and prints no partial results.

To run without Gradle in the way, for example to see a clean exit code:

```bash
./gradlew -q installDist
build/install/martian-robots/bin/martian-robots < src/test/resources/sample-input.txt
```

## Design

```
world/     Coordinate, Orientation          grid geometry
           Grid                             grid size: (0, 0) up to (maxX, maxY)
           Mars                             grid + scents (mutable, one per mission)
robot/     Robot                            immutable robot state + turn / move-forward rules
           Command                          maps L / R / F to the robot action it triggers
mission/   Mission, RobotPlan               parsed input: the grid + each robot's start and commands
           MissionControl                   runs robots one after another on a shared Mars
io/        InputParser                      text in -> Mission (InputLineReader numbers lines for errors)
           OutputFormatter                  Robot -> "x y O[ LOST]"
Main.kt    stdin -> parse -> run -> format -> stdout
```

Packages only depend on the ones listed above them (`world` ← `robot` ← `mission` ← `io`).

- **Validate, then simulate.** The whole input is parsed and validated before any robot moves.
- **New command types** are one new `Command` entry (its symbol) plus one `when` branch saying which robot action it
  runs. The `when` covers every entry, so the compiler won't let you forget that branch. The parser looks commands
  up by symbol, so it doesn't change. If a command ever needs parameters, the enum can become a sealed interface.
- **Moving forward:** if the target is on the grid, move there. Otherwise, if the current point has a scent, ignore
  the instruction. Otherwise, leave a scent and become `LOST` at the current point. A lost robot skips its remaining
  instructions.

## Assumptions

- **Scents are per grid point, not per direction** ("the same grid point" in the brief). A scent on a corner
  protects both of its edges.
- A robot must start inside the grid. Coordinates are `0..50`, and instructions are upper-case `L`/`R`/`F`, fewer
  than 100 characters.
- Robots don't collide.
- Blank lines between robots are ignored. The line right after a position is always its instructions, so a blank
  one means the robot doesn't move.

## Tests

Plain `kotlin.test` unit tests. They focus on the edge cases: getting lost, leaving a scent, ignoring a move because
of a scent (while still allowing on-grid moves from that point), corners, the parser validation rules, and an
end-to-end run on the sample in `src/test/resources`.

## With more time

- Confirm the scent interpretation. Per-direction scents would mean passing the direction into `Mars`' scent
  methods.
- Report all input errors at once instead of failing on the first.
- Property-based tests (e.g. a robot is always on the grid unless `LOST`).
- ktlint and a CI workflow.
