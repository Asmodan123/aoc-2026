fun main() {
    fun part1(input: List<String>): Int {
        return  input
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key.toInt() }
            .reduce { acc, i -> acc * i };
    }

    fun part2(input: List<String>): Int {
        return  input
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedBy { it.value }
            .take(3)
            .map { it.key.toInt() }
            .reduce { acc, i -> acc * i };    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    part1(readInput("Day01_test")).printAndCheck(186276)
    part1(readInput("Day01")).printAndCheck(64195560)

    part2(readInput("Day01_test")).printAndCheck(193050)
    part2(readInput("Day01")).printAndCheck(294123312)
}
