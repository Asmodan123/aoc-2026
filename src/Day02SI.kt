/**
 * Day 02 – alternative solution.
 *
 * The colors form a wheel of six positions. Moving from one color to the next always goes
 * forward; landing on the same color again means a full turn (distance 6). That is plain
 * modular arithmetic, no string search over a doubled path needed.
 *
 * In part 2 the order of the instructions does not matter, only how many of each color are
 * left. So we keep one counter per color instead of a mutable list (whose remove() is O(n)).
 * From the current color we take the remaining color that is farthest ahead: same color
 * first (6 steps), then the previous one (5 steps), and so on.
 */
private const val WHEEL = "roygbv"

/** Forward distance on the wheel from [from] to [to], in 1..6. */
private fun distance(from: Int, to: Int) = (to - from + WHEEL.length - 1) % WHEEL.length + 1

fun main() {
    fun part1(input: String): Int {
        var current = WHEEL.indexOf('r')
        return input.sumOf { color ->
            val next = WHEEL.indexOf(color)
            distance(current, next).also { current = next }
        }
    }

    fun part2(input: String): Int {
        val remaining = IntArray(WHEEL.length)
        input.forEach { remaining[WHEEL.indexOf(it)]++ }

        var current = WHEEL.indexOf('r')
        var total = 0
        repeat(input.length) {
            // Farthest remaining color ahead: 6 steps (same color) down to 1 step.
            val step = (WHEEL.length downTo 1).first { remaining[(current + it) % WHEEL.length] > 0 }
            current = (current + step) % WHEEL.length
            remaining[current]--
            total += step
        }
        return total
    }

    part1(readInput("Day02_test0")[0]).printAndCheck(16)
    part1(readInput("Day02_test1")[0]).printAndCheck(11)
    part1(readInput("Day02_test2")[0]).printAndCheck(30)
    part1(readInput("Day02_test3")[0]).printAndCheck(35)
    part1(readInput("Day02")[0]).printAndCheck(3544)

    part2(readInput("Day02_test4")[0]).printAndCheck(32)
    part2(readInput("Day02_test5")[0]).printAndCheck(33)
    part2(readInput("Day02_test6")[0]).printAndCheck(55)
    part2(readInput("Day02_test7")[0]).printAndCheck(103)
    part2(readInput("Day02")[0]).printAndCheck(5683)
}
