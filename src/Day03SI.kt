/**
 * Day 03 – alternative solution.
 *
 * Idea: A square is uniquely defined by a directed edge p -> q; the other two corners
 * are obtained by rotating the edge vector (dx, dy) by 90° to (-dy, dx).
 * Of the four edge vectors of a square, exactly one lies in the quadrant dx > 0, dy >= 0.
 * Considering only this "canonical" edge counts every square exactly once
 * (no division by 4 needed). The axis-aligned squares from part 1 are exactly
 * the special case dy == 0.
 */
private data class Square(val dx: Int, val dy: Int)

private fun squares(input: List<String>): Sequence<Square> = sequence {
    fun isTree(x: Int, y: Int) = input.getOrNull(y)?.getOrNull(x) == '#'

    // Trees in row-major order: for j > i, automatically dy > 0 or (dy == 0 and dx > 0).
    val trees = input.flatMapIndexed { y, line ->
        line.indices.filter { line[it] == '#' }.map { x -> x to y }
    }

    for (i in trees.indices) {
        val (x1, y1) = trees[i]
        for (j in i + 1 until trees.size) {
            val (x2, y2) = trees[j]
            val dx = x2 - x1
            val dy = y2 - y1
            if (dx <= 0) continue // only the canonical edge (dx > 0, dy >= 0)
            if (isTree(x2 - dy, y2 + dx) && isTree(x1 - dy, y1 + dx)) yield(Square(dx, dy))
        }
    }
}

fun main() {
    fun part1(input: List<String>) = squares(input).count { it.dy == 0 }

    fun part2(input: List<String>) = squares(input).count()

    part1(readInput("Day03_test1")).printAndCheck(1)
    part1(readInput("Day03_test2")).printAndCheck(1)
    part1(readInput("Day03_test3")).printAndCheck(1)
    part1(readInput("Day03_test4")).printAndCheck(1)
    part1(readInput("Day03_test5")).printAndCheck(2)
    part1(readInput("Day03_test6")).printAndCheck(2)
    part1(readInput("Day03_test7")).printAndCheck(2)
    part1(readInput("Day03_test8")).printAndCheck(2)
    part1(readInput("Day03_test9")).printAndCheck(5)
    part1(readInput("Day03_test10")).printAndCheck(30)
    part1(readInput("Day03")).printAndCheck(361)

    part2(readInput("Day03_test1")).printAndCheck(1)
    part2(readInput("Day03_test11")).printAndCheck(1)
    part2(readInput("Day03_test12")).printAndCheck(1)
    part2(readInput("Day03_test13")).printAndCheck(1)
    part2(readInput("Day03_test14")).printAndCheck(6)
    part2(readInput("Day03_test15")).printAndCheck(6)
    part2(readInput("Day03_test16")).printAndCheck(5)
    part2(readInput("Day03_test17")).printAndCheck(196)
    part2(readInput("Day03")).printAndCheck(1880)
}
