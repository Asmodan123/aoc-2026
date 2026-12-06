/**
 * Day06 – reconstruct a square grid from its adjacency list.
 *
 * Ideas compared to Day06.kt:
 * - The grid is never laid out row by row. Instead, the position of every node
 *   is derived from graph distances alone: in an n×n grid graph, the BFS distance
 *   between two nodes is exactly their Manhattan distance.
 * - Pick a corner A (degree 2) and an adjacent corner B (distance n-1 from A).
 *   With A = (0,0) and B = (n-1,0), every node (x,y) satisfies
 *       dA = x + y
 *       dB = (n-1 - x) + y
 *   and therefore
 *       x = (dA - dB + n - 1) / 2
 *       y = (dA + dB - n + 1) / 2
 *   Two BFS runs give all coordinates: O(V + E), no searching inside the map,
 *   no "exclude" lists, no indexOf scans.
 * - Part 1: the center is simply the node at ((n-1)/2, (n-1)/2).
 * - Part 2: the reconstructed grid is only unique up to the 8 symmetries of the
 *   square (choice of corner A and of B). So all 8 rotations/reflections are
 *   tried; the one that maps 1, 2, 3 onto the given reference points (after a
 *   translation) is applied to 2026. Trying reflections too makes the solution
 *   independent of which corners were chosen.
 */

private class GridGraph(input: List<String>) {
    val adj: Array<MutableList<Int>>
    val nodes: List<Int>

    init {
        val edges = input.flatMap { line ->
            val (id, rest) = line.split("-")
            rest.split(",").map { id.toInt() to it.toInt() }
        }
        val maxId = edges.maxOf { maxOf(it.first, it.second) }
        adj = Array(maxId + 1) { mutableListOf() }
        for ((a, b) in edges) {
            adj[a] += b
            adj[b] += a
        }
        nodes = (0..maxId).filter { adj[it].isNotEmpty() }
    }

    val n = Math.round(Math.sqrt(nodes.size.toDouble())).toInt()

    fun bfs(start: Int): IntArray {
        val dist = IntArray(adj.size) { -1 }
        val queue = ArrayDeque<Int>()
        dist[start] = 0
        queue += start
        while (queue.isNotEmpty()) {
            val v = queue.removeFirst()
            for (w in adj[v]) if (dist[w] < 0) {
                dist[w] = dist[v] + 1
                queue += w
            }
        }
        return dist
    }

    /** Coordinates of every node id (index = id), x/y in 0 until n. */
    val coords: Array<Pair<Int, Int>?> by lazy {
        val a = nodes.first { adj[it].size == 2 }
        val dA = bfs(a)
        val b = nodes.first { adj[it].size == 2 && dA[it] == n - 1 }
        val dB = bfs(b)
        Array(adj.size) { id ->
            if (dA[id] < 0) null
            else Pair((dA[id] - dB[id] + n - 1) / 2, (dA[id] + dB[id] - n + 1) / 2)
        }
    }
}

/** The 8 symmetries of the square (dihedral group D4). */
private val symmetries: List<(Pair<Int, Int>) -> Pair<Int, Int>> = listOf(
    { (x, y) -> x to y }, { (x, y) -> -y to x }, { (x, y) -> -x to -y }, { (x, y) -> y to -x },
    { (x, y) -> -x to y }, { (x, y) -> y to x }, { (x, y) -> x to -y }, { (x, y) -> -y to -x },
)

private operator fun Pair<Int, Int>.plus(o: Pair<Int, Int>) = (first + o.first) to (second + o.second)
private operator fun Pair<Int, Int>.minus(o: Pair<Int, Int>) = (first - o.first) to (second - o.second)

fun main() {
    fun part1(input: List<String>): Int {
        val g = GridGraph(input)
        val c = (g.n - 1) / 2
        return g.nodes.first { g.coords[it] == c to c }
    }

    fun part2(input: List<String>, r1: Pair<Int, Int>, r2: Pair<Int, Int>, r3: Pair<Int, Int>): String {
        val g = GridGraph(input)
        val (p1, p2, p3, p2026) = listOf(1, 2, 3, 2026).map { g.coords[it]!! }
        for (t in symmetries) {
            val offset = r1 - t(p1)
            if (t(p2) + offset == r2 && t(p3) + offset == r3) return (t(p2026) + offset).toString()
        }
        error("No matching orientation found")
    }

    part1(readInput("Day06_test")).printAndCheck(6)
    part1(readInput("Day06")).printAndCheck(1249)

    part2(readInput("Day06"), 47 to 30, 29 to 59, 56 to 35).printAndCheck("(30, 52)")
}
