import kotlin.math.sqrt

private typealias Grid = MutableMap<Int, MutableSet<Int>>
private typealias GridMap = Array<Array<Int>>
private typealias Point = Pair<Int, Int>

fun main() {
    fun Grid.isCorner(id: Int): Boolean = this[id]?.size == 2
    fun Grid.getCorners():List<Int> = this.filter { isCorner(it.key) }.map { it.key }
    fun Grid.getStartCorner():Int = getCorners().min()
    fun Grid.isEdge(id: Int): Boolean = this[id]?.size == 3
    fun Grid.isInner(id: Int): Boolean = this[id]?.size == 4
    fun Grid.lenght():Int = sqrt(this.size.toDouble()).toInt()
    fun Grid.getNextEdge(id: Int, exclude: Collection<Int> = emptyList()): Int =
        this[id]?.firstOrNull { !isInner(it) && it !in exclude } ?: 0
    fun Grid.getNextIntersect(id1: Int, id2: Int, exclude: Collection<Int> = emptyList()): Int =
        this.getValue(id1).firstOrNull { it in this.getValue(id2) && it !in exclude } ?: 0

    fun GridMap.find(id: Int): Point? {
        for (y in indices) {
            val x = this[y].indexOf(id)
            if (x >= 0) return x to y
        }
        return null
    }

    fun Point.rotateLeft(): Point = Pair(-1 * this.second, this.first)
    operator fun Point.plus(other: Point) = Pair(first + other.first, second + other.second)
    operator fun Point.minus(other: Point) = Point(first - other.first, second - other.second)

    fun buildGridMap(grid: Grid): GridMap {
        val length = grid.lenght()
        val map = Array(length) { Array(length) { 0 } }
        map[0][0] = grid.getStartCorner()
        var row = map[0]
        for (i in 1 until length) {
            row[i] = grid.getNextEdge(row[i-1], row.toList())
        }

        for (r in 1 until length) {
            val above = map[r - 1]
            val nextRow = map[r]
            val exclude = above.toList() + if (r >= 2) listOf(map[r - 2][0]) else emptyList()
            nextRow[0] = grid.getNextEdge(above[0], exclude)
            for (j in 1 until length) {
                nextRow[j] = grid.getNextIntersect(nextRow[j - 1], above[j], listOf(above[j - 1]))
            }
        }

        return map

    }

    fun getGrid(input: List<String>): Grid {
        val grid = mutableMapOf<Int, MutableSet<Int>>()
        for (line in input) {
            val (idPart, neighboursPart) = line.split("-")
            val id = idPart.toInt()
            val neighbours = neighboursPart.split(",").map { it.toInt() }
            grid.getOrPut(id) { mutableSetOf() }.addAll(neighbours)
            for (n in neighbours) {
                grid.getOrPut(n) { mutableSetOf() }.add(id)
            }
        }
        return grid
    }

    fun part1(input: List<String>): Int {
        val grid = getGrid(input)
        val gridMap = buildGridMap(grid)
        return gridMap[gridMap.size / 2][gridMap.size / 2]
    }

    fun part2(input: List<String>, r1: Point, r2: Point, r3: Point): String {
        val grid = getGrid(input)
        val gridMap = buildGridMap(grid)
        var p1 = gridMap.find(1) as Point
        var p2 = gridMap.find(2) as Point
        var p3 = gridMap.find(3) as Point
        var p2026 = gridMap.find(2026) as Point

        for (i in 1..4) {
            val offset = r1 - p1

            if (p2 + offset == r2 && p3 + offset == r3) {
                return (p2026 + offset).toString()
            }
            p1 = p1.rotateLeft()
            p2 = p2.rotateLeft()
            p3 = p3.rotateLeft()
            p2026 = p2026.rotateLeft()
        }
        return "";
    }

    part1(readInput("Day06_test")).printAndCheck(6)
    part1(readInput("Day06")).printAndCheck(1249)

    part2(readInput("Day06"), Point(47, 30), Point(29, 59), Point(56, 35)).printAndCheck("(30, 52)")
}
