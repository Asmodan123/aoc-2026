fun main() {
    fun countSuqares (input: List<String>, line: String, x: Int, y: Int): Int {
        fun isTree(x: Int, y: Int): Boolean {
            try {
                return input[y][x] == '#'
            } catch (_: IndexOutOfBoundsException) {
                return false
            }
        }

        if (!isTree(x,y)) return 0

        return line.withIndex().drop(x + 1).sumOf { (x2, c) ->
            val size = x2 - x
            if (c=='#' && isTree(x, y + size) && isTree(x + size, y + size)) {
                1
            } else {
                0
            }
        }
    }

    fun part1(input: List<String>): Int  {
        var count = 0
        input.forEachIndexed { i, line ->
            line.forEachIndexed { j, c ->
                if (c == '#') {
                    count += countSuqares(input, line, j, i)
                }
            }
        }
        return count;
    }

    fun countRotatedSquares(input: List<String>, x: Int, y: Int): Int {
        fun isTree(x: Int, y: Int): Boolean {
            try {
                return input[y][x] == '#'
            } catch (_: IndexOutOfBoundsException) {
                return false
            }
        }

        if (!isTree(x,y)) return 0

        var count = 0
        for (by in input.indices) {
            for (bx in input[by].indices) {
                val dx = bx - x
                val dy = by - y

                if (dx == 0 && dy == 0) continue
                val x2=bx
                val y2=by
                val x3=x + dx - dy
                val y3=y + dy + dx
                val x4=x - dy
                val y4=y + dx


                if (isTree(x2, y2) && isTree(x3, y3) && isTree(x4, y4)) {
//                    println("$dx $dy ($x,$y) ($x2,$y2) ($x3,$y3) ($x4,$y4)")
                    count++
                }
            }
        }
        return count
    }

    fun part2(input: List<String>): Int {
        var count = 0
        for (y in input.indices) {
            for (x in input[y].indices) {
                count += countRotatedSquares(input, x, y)
            }
        }
        return count.div(4)
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    part1(readInput("Day03_test1")).println()
    part1(readInput("Day03_test2")).println()
    part1(readInput("Day03_test3")).println()
    part1(readInput("Day03_test4")).println()
    part1(readInput("Day03_test5")).println()
    part1(readInput("Day03_test6")).println()
    part1(readInput("Day03_test7")).println()
    part1(readInput("Day03_test8")).println()
    part1(readInput("Day03_test9")).println()
    part1(readInput("Day03_test10")).println()
    part1(readInput("Day03")).println()

    part2(readInput("Day03_test1")).println()
    part2(readInput("Day03_test11")).println()
    part2(readInput("Day03_test12")).println()
    part2(readInput("Day03_test13")).println()
    part2(readInput("Day03_test14")).println()
    part2(readInput("Day03_test15")).println()
    part2(readInput("Day03_test16")).println()
    part2(readInput("Day03_test17")).println()
    part2(readInput("Day03")).println()
}
