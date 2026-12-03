/**
 * Day 01 – alternative solution.
 *
 * Both parts share the same pipeline and differ only in the sort order of the
 * occurrence counts, so they use one helper. The sort is stable, so ties are
 * broken by first occurrence exactly as in the original.
 */
private fun productOfThree(input: List<String>, mostFrequent: Boolean): Int =
    input.groupingBy { it }
        .eachCount()
        .entries
        .sortedBy { if (mostFrequent) -it.value else it.value }
        .take(3)
        .fold(1) { product, entry -> product * entry.key.toInt() }

fun main() {
    fun part1(input: List<String>) = productOfThree(input, mostFrequent = true)

    fun part2(input: List<String>) = productOfThree(input, mostFrequent = false)

    part1(readInput("Day01_test")).printAndCheck(186276)
    part1(readInput("Day01")).printAndCheck(64195560)

    part2(readInput("Day01_test")).printAndCheck(193050)
    part2(readInput("Day01")).printAndCheck(294123312)
}
