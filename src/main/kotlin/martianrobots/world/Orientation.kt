package martianrobots.world

/** Compass orientation; [dx]/[dy] is the one-step offset when moving forward. North is +y. */
enum class Orientation(val dx: Int, val dy: Int) {
    N(0, 1),
    E(1, 0),
    S(0, -1),
    W(-1, 0),
    ;

    fun left(): Orientation =
        when (this) {
            N -> W
            W -> S
            S -> E
            E -> N
        }

    fun right(): Orientation =
        when (this) {
            N -> E
            E -> S
            S -> W
            W -> N
        }

    companion object {
        fun fromSymbol(symbol: String): Orientation? = entries.find { it.name == symbol }
    }
}
