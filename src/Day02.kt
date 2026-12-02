fun main() {
    val path = "roygbvroygbv"

    fun distanceToNext(current: Char, next: Char): Int {
        val posCurrent = path.indexOf(current)
        val posNext = path.indexOf(next, posCurrent + 1)
        return posNext - posCurrent
    }

    fun part1(input: String): Int {
        var current = 'r'
        var distance = 0
        for (next in input) {
            distance += distanceToNext(current, next)
            current = next
        }
        return distance
    }

    fun priorPosition(current: Char): Char {
        return when (current) {
            'r' ->  'v'
            'v' -> 'b'
            'b' -> 'g'
            'g' -> 'y'
            'y' -> 'o'
            'o' -> 'r'
            else -> 'x'
        }
    }

    fun part2(input: String): Int {
        val instructions = input.toMutableList()
        var current = 'r'
        var next: Char
        var distance = 0
        while (instructions.isNotEmpty()) {

            next = current
            while (!instructions.remove(next)) {
                next = priorPosition(next)
            }
            distance += distanceToNext(current, next)
            current = next
        }
        return distance
    }

    part1(readInput("Day02_test0")[0]).println()
    part1(readInput("Day02_test1")[0]).println()
    part1(readInput("Day02_test2")[0]).println()
    part1(readInput("Day02_test3")[0]).println()
    part1(readInput("Day02")[0]).println()

    part2(readInput("Day02_test4")[0]).println()
    part2(readInput("Day02_test5")[0]).println()
    part2(readInput("Day02_test6")[0]).println()
    part2(readInput("Day02_test7")[0]).println()
    part2(readInput("Day02")[0]).println()
}
