import java.math.BigInteger

/**
 * Day07 – positions as a linear system of equations.
 *
 * Every input line is a linear equation (identical coefficients for x and y):
 *     P is at x,y            ->  P             = (x, y)
 *     P is dx,dy from Q      ->  P - Q         = (dx, dy)
 *     M is between A and B   ->  2·M - A - B   = (0, 0)
 *
 * Names may be defined several times; every definition is kept as its own
 * equation. The system is solved with sparse Gauss-Jordan elimination over exact
 * rationals. A point is uniquely determined when its reduced pivot row contains
 * only the point itself. This also finds points that never get a value by plain
 * substitution, e.g. X = TJ via
 *     2·JH - DTCGGQ - X  = 0
 *     2·JH - TJ - DTCGGQ = 0
 */

private class Rational private constructor(val num: BigInteger, val den: BigInteger) {
    companion object {
        val ZERO = Rational(BigInteger.ZERO, BigInteger.ONE)

        fun of(num: BigInteger, den: BigInteger = BigInteger.ONE): Rational {
            require(den.signum() != 0) { "Denominator must not be 0" }
            val g = num.gcd(den)
            val sign = den.signum().toBigInteger()
            return Rational(num / g * sign, den / g * sign)
        }

        fun of(value: Long) = of(value.toBigInteger())
    }

    val isZero get() = num.signum() == 0
    val isInteger get() = den == BigInteger.ONE

    operator fun plus(o: Rational) = of(num * o.den + o.num * den, den * o.den)
    operator fun minus(o: Rational) = of(num * o.den - o.num * den, den * o.den)
    operator fun times(o: Rational) = of(num * o.num, den * o.den)
    operator fun div(o: Rational) = of(num * o.den, den * o.num)

    fun toInt(): Int {
        check(isInteger) { "$this is not an integer" }
        return num.intValueExact()
    }

    override fun equals(other: Any?) = other is Rational && num == other.num && den == other.den
    override fun hashCode() = 31 * num.hashCode() + den.hashCode()
    override fun toString() = if (isInteger) "$num" else "$num/$den"
}

/** Sparse linear equation: sum(coeffs[name] · name) = (rhsX, rhsY). */
private class Equation(val coeffs: MutableMap<String, Rational>, var rhsX: Rational, var rhsY: Rational) {

    /** this -= factor · other */
    fun subtract(factor: Rational, other: Equation) {
        for ((name, c) in other.coeffs) {
            val value = (coeffs[name] ?: Rational.ZERO) - factor * c
            if (value.isZero) coeffs.remove(name) else coeffs[name] = value
        }
        rhsX -= factor * other.rhsX
        rhsY -= factor * other.rhsY
    }

    /** this /= divisor */
    fun divide(divisor: Rational) {
        coeffs.replaceAll { _, c -> c / divisor }
        rhsX /= divisor
        rhsY /= divisor
    }
}

private fun parseEquation(line: String): Equation {
    val e = line.split(" ")
    fun coords(s: String) = s.split(",").map { Rational.of(it.toLong()) }

    val terms: List<Pair<String, Long>>
    val rhs: List<Rational>
    when {
        " at " in line -> {
            terms = listOf(e[0] to 1L)
            rhs = coords(e[3])
        }
        " from " in line -> {
            terms = listOf(e[0] to 1L, e[4] to -1L)
            rhs = coords(e[2])
        }
        " between " in line -> {
            terms = listOf(e[0] to 2L, e[3] to -1L, e[5] to -1L)
            rhs = listOf(Rational.ZERO, Rational.ZERO)
        }
        else -> throw IllegalArgumentException("Unknown line: $line")
    }

    // Merge duplicate names (e.g. "A is between A and B") and drop zero coefficients.
    val coeffs = terms
        .groupBy({ it.first }, { it.second })
        .mapValues { Rational.of(it.value.sum()) }
        .filterValues { !it.isZero }
        .toMutableMap()
    return Equation(coeffs, rhs[0], rhs[1])
}

/**
 * Sparse Gauss-Jordan elimination. The pivot rows are kept in reduced row echelon
 * form: no pivot row contains another pivot variable.
 *
 * @return all uniquely determined points with their exact (rational) coordinates.
 *   Midpoints of two points with an odd coordinate sum are not integral
 *   (e.g. SWCNF, VMRWJ), so the conversion to [Point] happens only on lookup.
 */
private fun solve(equations: List<Equation>): Map<String, Pair<Rational, Rational>> {
    val pivots = mutableMapOf<String, Equation>()

    for (eq in equations) {
        // Remove all known pivot variables from the new equation. Pivot rows only
        // contain free variables, so a single pass is enough.
        for (name in eq.coeffs.keys.filter { it in pivots }) {
            val factor = eq.coeffs[name] ?: continue
            eq.subtract(factor, pivots.getValue(name))
        }

        if (eq.coeffs.isEmpty()) {
            check(eq.rhsX.isZero && eq.rhsY.isZero) {
                "Contradicting input: 0 = (${eq.rhsX}, ${eq.rhsY})"
            }
            continue // redundant equation
        }

        // New pivot: normalize and eliminate it from all existing pivot rows.
        val (pivot, coefficient) = eq.coeffs.entries.first()
        eq.divide(coefficient)
        for (row in pivots.values) {
            val factor = row.coeffs[pivot] ?: continue
            row.subtract(factor, eq)
        }
        pivots[pivot] = eq
    }

    return pivots
        .filterValues { it.coeffs.size == 1 }
        .mapValues { (_, eq) -> eq.rhsX to eq.rhsY }
}

fun main() {
    fun positionOf(input: List<String>, id: String): String {
        val (x, y) = solve(input.map(::parseEquation))[id]
            ?: return "$id is not uniquely determined"
        return Point(x.toInt(), y.toInt()).toString()
    }

    fun part1(input: List<String>) = positionOf(input, "SHOVEL")

    fun part2(input: List<String>) = positionOf(input, "X")

    part1(readInput("Day07_test")).printAndCheck("(10185, 13797)")
    part1(readInput("Day07")).printAndCheck("(13317, 17582)")

    part2(readInput("Day07")).printAndCheck("(12080, 15922)")
}
