import java.util.ArrayDeque

/**
 * Day 10 – Icy Expanse.
 *
 * Robots are interchangeable (any robot may use any shelter), and they move one at a time.
 * Under these conditions blocking never costs extra moves: if robot A stands in the way of robot B,
 * the two can simply swap their roles/targets. So the minimum number of instructions per region is
 * the minimum-cost assignment of robots to shelters, where the cost is the BFS shortest path distance.
 *
 * The assignment is solved with a bitmask DP over the shelters (robot i is assigned when
 * popcount(mask) == i), which is fast for the region sizes in the input (≤ ~15 shelters).
 */
private object Day10SI {
    private const val INF = Int.MAX_VALUE / 4

    private fun bfs(grid: List<String>, startX: Int, startY: Int): Array<IntArray> {
        val dist = Array(grid.size) { IntArray(grid[it].length) { INF } }
        val queue = ArrayDeque<Int>()
        dist[startY][startX] = 0
        queue.add(startY * 10_000 + startX)
        while (queue.isNotEmpty()) {
            val cur = queue.poll()
            val y = cur / 10_000
            val x = cur % 10_000
            val d = dist[y][x] + 1
            for ((dx, dy) in DIRS) {
                val nx = x + dx
                val ny = y + dy
                if (ny !in grid.indices || nx !in grid[ny].indices) continue
                if (grid[ny][nx] == '#' || dist[ny][nx] <= d) continue
                dist[ny][nx] = d
                queue.add(ny * 10_000 + nx)
            }
        }
        return dist
    }

    private val DIRS = listOf(0 to -1, 0 to 1, -1 to 0, 1 to 0)

    fun solveRegion(grid: List<String>): Long {
        val robots = mutableListOf<Pair<Int, Int>>()
        val shelters = mutableListOf<Pair<Int, Int>>()
        grid.forEachIndexed { y, line ->
            line.forEachIndexed { x, c ->
                when (c) {
                    '@' -> robots += x to y
                    'S' -> shelters += x to y
                }
            }
        }
        require(robots.size <= shelters.size) { "Not enough shelters" }

        // cost[r][s] = shortest distance from robot r to shelter s
        val cost = robots.map { (rx, ry) ->
            val dist = bfs(grid, rx, ry)
            IntArray(shelters.size) { s -> dist[shelters[s].second][shelters[s].first] }
        }

        val n = shelters.size
        val dp = IntArray(1 shl n) { INF }
        dp[0] = 0
        var best = INF
        for (mask in 0 until (1 shl n)) {
            if (dp[mask] >= INF) continue
            val r = Integer.bitCount(mask)
            if (r == robots.size) {
                best = minOf(best, dp[mask])
                continue
            }
            for (s in 0 until n) {
                if (mask and (1 shl s) != 0 || cost[r][s] >= INF) continue
                val next = mask or (1 shl s)
                dp[next] = minOf(dp[next], dp[mask] + cost[r][s])
            }
        }
        require(best < INF) { "No valid assignment" }
        return best.toLong()
    }

    private fun regions(input: List<String>): List<List<String>> {
        val result = mutableListOf<List<String>>()
        var current = mutableListOf<String>()
        for (line in input) {
            if (line.isBlank()) {
                if (current.isNotEmpty()) result += current
                current = mutableListOf()
            } else {
                current += line
            }
        }
        if (current.isNotEmpty()) result += current
        return result
    }

    fun part1(input: List<String>): Long =
        regions(input).fold(1L) { acc, region -> acc * solveRegion(region) }

    /**
     * Part 2 – broadcast mode.
     *
     * Every robot sits alone in its own closed compartment (checked below), so robots never collide and
     * each must end on the shelter of its compartment. The joint state is the tuple of all robot positions,
     * encoded as a mixed-radix Long (cell index inside each compartment). A* over these states with the
     * heuristic "max over robots of the BFS distance to its shelter" (admissible and consistent, since one
     * instruction changes each distance by at most 1). A bucket queue keyed by f = g + h keeps it cheap.
     */
    fun solveRegionBroadcast(grid: List<String>): Long {
        val robots = mutableListOf<Pair<Int, Int>>()
        grid.forEachIndexed { y, line -> line.forEachIndexed { x, c -> if (c == '@') robots += x to y } }

        val n = robots.size
        val next = arrayOfNulls<Array<IntArray>>(n)   // next[r][dir][cell]
        val dist = arrayOfNulls<IntArray>(n)          // dist[r][cell] to the shelter
        val radix = LongArray(n)
        val seenCells = HashSet<Pair<Int, Int>>()

        for ((r, start) in robots.withIndex()) {
            // collect the compartment of this robot
            val index = HashMap<Pair<Int, Int>, Int>()
            val cells = mutableListOf<Pair<Int, Int>>()
            val queue = ArrayDeque<Pair<Int, Int>>()
            index[start] = 0; cells += start; queue += start
            while (queue.isNotEmpty()) {
                val (x, y) = queue.poll()
                for ((dx, dy) in DIRS) {
                    val p = (x + dx) to (y + dy)
                    if (p.second !in grid.indices || p.first !in grid[p.second].indices) continue
                    if (grid[p.second][p.first] == '#' || p in index) continue
                    index[p] = cells.size; cells += p; queue += p
                }
            }
            require(cells.none { it in seenCells }) { "Robots share a compartment – not supported" }
            seenCells += cells
            val shelters = cells.filter { (x, y) -> grid[y][x] == 'S' }
            val others = cells.count { (x, y) -> grid[y][x] == '@' }
            require(shelters.size == 1 && others == 1) { "Expected exactly one robot and one shelter per compartment" }

            next[r] = Array(DIRS.size) { d ->
                val (dx, dy) = DIRS[d]
                IntArray(cells.size) { i ->
                    val (x, y) = cells[i]
                    index[(x + dx) to (y + dy)] ?: i
                }
            }
            val sd = bfs(grid, shelters[0].first, shelters[0].second)
            dist[r] = IntArray(cells.size) { i -> sd[cells[i].second][cells[i].first] }
            radix[r] = cells.size.toLong()
        }

        val weight = LongArray(n)
        var w = 1L
        for (r in 0 until n) {
            weight[r] = w
            require(w <= Long.MAX_VALUE / radix[r]) { "State space does not fit into a Long" }
            w *= radix[r]
        }

        fun h(state: Long): Int {
            var s = state
            var m = 0
            for (r in 0 until n) {
                val digit = (s % radix[r]).toInt()
                s /= radix[r]
                m = maxOf(m, dist[r]!![digit])
            }
            return m
        }

        val visited = LongHashSet()
        val buckets = ArrayList<LongArrayList>()
        fun push(f: Int, state: Long) {
            while (buckets.size <= f) buckets += LongArrayList()
            buckets[f].add(state)
        }
        val start = 0L
        push(h(start), start)
        val digits = IntArray(n)
        var f = 0
        // in a bucket queue with consistent h, g = f - h(state)
        while (f < buckets.size) {
            val bucket = buckets[f]
            if (bucket.size == 0) { f++; continue }
            val state = bucket.removeLast()
            if (!visited.add(state)) continue
            var s = state
            var hs = 0
            for (r in 0 until n) {
                digits[r] = (s % radix[r]).toInt()
                s /= radix[r]
                hs = maxOf(hs, dist[r]!![digits[r]])
            }
            if (hs == 0) return f.toLong()
            val g = f - hs
            for (d in DIRS.indices) {
                var ns = 0L
                var nh = 0
                for (r in 0 until n) {
                    val nd = next[r]!![d][digits[r]]
                    ns += nd * weight[r]
                    nh = maxOf(nh, dist[r]!![nd])
                }
                if (!visited.contains(ns)) push(g + 1 + nh, ns)
            }
        }
        error("No solution")
    }

    fun part2(input: List<String>): Long =
        regions(input).fold(1L) { acc, region -> acc * solveRegionBroadcast(region) }

    /** Minimal growable list of primitive longs. */
    private class LongArrayList {
        var data = LongArray(16)
        var size = 0
        fun add(v: Long) {
            if (size == data.size) data = data.copyOf(size * 2)
            data[size++] = v
        }
        fun removeLast(): Long = data[--size]
    }

    /** Open-addressing hash set of primitive longs (no boxing). Uses -1 as the empty marker. */
    private class LongHashSet {
        private var table = LongArray(1 shl 16) { -1L }
        private var count = 0
        private fun slot(v: Long, mask: Int): Int {
            var x = v * -0x61c8864680b583ebL
            x = x xor (x ushr 29)
            return x.toInt() and mask
        }
        fun contains(v: Long): Boolean {
            val mask = table.size - 1
            var i = slot(v, mask)
            while (true) {
                val t = table[i]
                if (t == -1L) return false
                if (t == v) return true
                i = (i + 1) and mask
            }
        }
        fun add(v: Long): Boolean {
            if (count * 2 >= table.size) grow()
            val mask = table.size - 1
            var i = slot(v, mask)
            while (true) {
                val t = table[i]
                if (t == -1L) { table[i] = v; count++; return true }
                if (t == v) return false
                i = (i + 1) and mask
            }
        }
        private fun grow() {
            val old = table
            table = LongArray(old.size * 2) { -1L }
            count = 0
            for (v in old) if (v != -1L) add(v)
        }
    }
}

fun main() {
    Day10SI.part1(readInput("Day10_test")).printAndCheck(48384L)
    Day10SI.part1(readInput("Day10")).printAndCheck(41733120000L)

    Day10SI.part2(readInput("Day10_test")).printAndCheck(21L * 16 * 34)
    Day10SI.part2(readInput("Day10")).printAndCheck(928742400L)
}
