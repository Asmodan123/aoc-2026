fun main() {
    fun part1(input: List<String>): Long {
        return  input
            .groupingBy { it }
            .eachCount()                       // Map<String, Int>
            .entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key.toLong() }
            .reduce { acc, i -> acc * i };
    }

    fun part2(input: List<String>): Long {
        return  input
            .groupingBy { it }
            .eachCount()                       // Map<String, Int>
            .entries
            .sortedBy { it.value }
            .take(3)
            .map { it.key.toLong() }
            .reduce { acc, i -> acc * i };    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day01_test")
    part1(testInput).println()
    part2(testInput).println()

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day01")
    part1(input).println()
    part2(input).println()
}
