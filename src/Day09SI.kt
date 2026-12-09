import java.util.ArrayDeque

/**
 * Day 09 – optimized version.
 *
 * Directions are bits: N=1, E=2, S=4, W=8. A pipe is the bitmask of its two connections.
 *
 * Part 1: fill damaged cells for which exactly one pipe fits the fixed neighbours (worklist instead of
 *         repeated full scans).
 * Part 2: every non-blocked cell must hold a pipe and together they must form one single ring
 *         (Hamiltonian cycle). Modelled as edges between neighbouring cells (ON / OFF / unknown):
 *         - every cell has exactly two ON edges (degree rule)
 *         - an edge must not close a ring unless that ring contains all cells (sub-ring rule)
 *         Constraint propagation solves most of it, backtracking handles the rest.
 */
private object Day09SI {
    const val N = 1
    const val E = 2
    const val S = 4
    const val W = 8
    val DIRS = intArrayOf(N, E, S, W)

    fun opposite(d: Int) = when (d) { N -> S; S -> N; E -> W; else -> E }

    /** pipe char -> connection mask */
    val PIPES = mapOf('|' to (N or S), '-' to (E or W), 'F' to (S or E), '7' to (S or W), 'L' to (N or E), 'J' to (N or W))
    val CHAR_OF = PIPES.entries.associate { (c, m) -> m to c }
    val COST = mapOf((N or S) to 2, (E or W) to 3, (S or E) to 5, (S or W) to 7, (N or E) to 11, (N or W) to 13)

    const val BLOCK = -1
    const val DAMAGED = 0

    class Grid(input: List<String>) {
        val h = input.size
        val w = input[0].length

        /** BLOCK, DAMAGED or pipe mask */
        val cells = IntArray(w * h) { i ->
            when (val ch = input[i / w][i % w]) {
                '#' -> BLOCK
                '.' -> DAMAGED
                else -> PIPES[ch] ?: error("Unknown char $ch")
            }
        }

        /** neighbour index in direction d, or -1 outside the board */
        fun neighbour(c: Int, d: Int): Int {
            val x = c % w
            val y = c / w
            return when (d) {
                N -> if (y > 0) c - w else -1
                S -> if (y < h - 1) c + w else -1
                E -> if (x < w - 1) c + 1 else -1
                else -> if (x > 0) c - 1 else -1
            }
        }

        fun cost(masks: IntArray): Long = masks.indices.sumOf { c ->
            val cost = COST[masks[c]] ?: 0
            cost.toLong() * (1 + (c % w) * 1000 + c / w)
        }

        fun print(masks: IntArray) {
            for (y in 0..<h) println((0..<w).joinToString("") { x ->
                val m = masks[y * w + x]
                when (m) { BLOCK -> "#"; DAMAGED -> "."; else -> CHAR_OF[m].toString() }
            })
        }
    }

    // ---------------------------------------------------------------- Part 1

    fun part1(input: List<String>, print: Boolean = false): Long {
        val g = Grid(input)
        val board = g.cells.copyOf()

        fun fits(c: Int, pipe: Int): Boolean = DIRS.all { d ->
            val nb = g.neighbour(c, d)
            val nbVal = if (nb < 0) BLOCK else board[nb]
            val nbNeeds = nbVal > 0 && (nbVal and opposite(d)) != 0
            val has = (pipe and d) != 0
            !(has && !nbNeeds && nbVal != DAMAGED) && !(!has && nbNeeds)
        }

        val queue = ArrayDeque<Int>()
        board.indices.filter { board[it] == DAMAGED }.forEach(queue::add)
        while (queue.isNotEmpty()) {
            val c = queue.poll()
            if (board[c] != DAMAGED) continue
            val match = PIPES.values.singleOrNull { fits(c, it) } ?: continue
            board[c] = match
            DIRS.forEach { d -> g.neighbour(c, d).takeIf { it >= 0 && board[it] == DAMAGED }?.let(queue::add) }
        }
        if (print) g.print(board)
        return g.cost(board)
    }

    // ---------------------------------------------------------------- Part 2

    /** Mutable search state; copied on every branch of the backtracking. */
    class State(
        val on: IntArray,      // mask of ON edges per cell
        val off: IntArray,     // mask of OFF edges per cell
        val end: IntArray,     // for path endpoints: the other end of the same path segment
        var onEdges: Int,
    ) {
        fun copy() = State(on.copyOf(), off.copyOf(), end.copyOf(), onEdges)
    }

    class LoopSolver(val g: Grid) {
        val total = g.cells.count { it != BLOCK }
        private val queue = ArrayDeque<Int>()

        fun initialState(): State? {
            val n = g.w * g.h
            val s = State(IntArray(n), IntArray(n), IntArray(n) { it }, 0)
            for (c in 0..<n) {
                if (g.cells[c] == BLOCK) continue
                for (d in DIRS) {
                    val nb = g.neighbour(c, d)
                    if (nb < 0 || g.cells[nb] == BLOCK) s.off[c] = s.off[c] or d
                }
            }
            for (c in 0..<n) {
                val pipe = g.cells[c]
                if (pipe <= 0) continue
                for (d in DIRS) if (!setEdge(s, c, d, (pipe and d) != 0)) return null
            }
            for (c in 0..<n) if (g.cells[c] != BLOCK) queue.add(c)
            return if (propagate(s)) s else null
        }

        /** Sets the edge from c in direction d; false on contradiction. */
        private fun setEdge(s: State, c: Int, d: Int, value: Boolean): Boolean {
            if ((s.on[c] and d) != 0) return value
            if ((s.off[c] and d) != 0) return !value
            val nb = g.neighbour(c, d)
            if (nb < 0) return !value
            val od = opposite(d)
            if (!value) {
                s.off[c] = s.off[c] or d
                s.off[nb] = s.off[nb] or od
            } else {
                if (Integer.bitCount(s.on[c]) >= 2 || Integer.bitCount(s.on[nb]) >= 2) return false
                val ea = s.end[c]
                val eb = s.end[nb]
                s.on[c] = s.on[c] or d
                s.on[nb] = s.on[nb] or od
                s.onEdges++
                if (ea == nb) {
                    // closes a ring: only allowed as the very last edge
                    if (s.onEdges != total) return false
                } else {
                    s.end[ea] = eb
                    s.end[eb] = ea
                    queue.add(ea)
                    queue.add(eb)
                }
            }
            queue.add(c)
            queue.add(nb)
            return true
        }

        private fun propagate(s: State): Boolean {
            while (queue.isNotEmpty()) {
                val c = queue.poll()
                val onCnt = Integer.bitCount(s.on[c])
                val unknown = 15 and (s.on[c] or s.off[c]).inv()
                if (unknown == 0) {
                    if (onCnt != 2) return fail()
                    continue
                }
                val ok = when {
                    onCnt > 2 -> false
                    onCnt == 2 -> DIRS.all { d -> (unknown and d) == 0 || setEdge(s, c, d, false) }
                    onCnt + Integer.bitCount(unknown) < 2 -> false
                    onCnt + Integer.bitCount(unknown) == 2 -> DIRS.all { d -> (unknown and d) == 0 || setEdge(s, c, d, true) }
                    onCnt == 1 -> DIRS.all { d ->
                        // edge to the other end of my own path would close a premature sub-ring
                        (unknown and d) == 0 || g.neighbour(c, d) != s.end[c] || s.onEdges + 1 == total ||
                            setEdge(s, c, d, false)
                    }
                    else -> true
                }
                if (!ok) return fail()
            }
            return true
        }

        private fun fail(): Boolean {
            queue.clear()
            return false
        }

        /** Picks an unknown edge to branch on: preferably at a path endpoint (only 2 choices left). */
        private fun chooseBranch(s: State): Pair<Int, Int>? {
            var fallback: Pair<Int, Int>? = null
            for (c in s.on.indices) {
                if (g.cells[c] == BLOCK) continue
                val unknown = 15 and (s.on[c] or s.off[c]).inv()
                if (unknown == 0) continue
                val d = Integer.lowestOneBit(unknown)
                if (Integer.bitCount(s.on[c]) == 1) return c to d
                if (fallback == null) fallback = c to d
            }
            return fallback
        }

        fun solve(s: State): State? {
            if (s.onEdges == total) return s
            val (c, d) = chooseBranch(s) ?: return null
            for (value in booleanArrayOf(true, false)) {
                val next = s.copy()
                if (setEdge(next, c, d, value) && propagate(next)) {
                    solve(next)?.let { return it }
                } else {
                    queue.clear()
                }
            }
            return null
        }
    }

    fun part2(input: List<String>, print: Boolean = false): Long {
        val g = Grid(input)
        val solver = LoopSolver(g)
        val solution = solver.initialState()?.let(solver::solve) ?: error("No single ring possible")
        val masks = IntArray(g.cells.size) { c -> if (g.cells[c] == BLOCK) BLOCK else solution.on[c] }
        if (print) g.print(masks)
        return g.cost(masks)
    }
}

fun main() {
    Day09SI.part1(readInput("Day09_test1")).printAndCheck(290521L)
    Day09SI.part1(readInput("Day09_test2")).printAndCheck(50104L)
    Day09SI.part1(readInput("Day09_test3")).printAndCheck(1853455L)
    Day09SI.part1(readInput("Day09")).printAndCheck(8049128194L)

    Day09SI.part2(readInput("Day09_test4"), print = true).printAndCheck(662985L)
    Day09SI.part2(readInput("Day09_test3"), print = true).printAndCheck(2663193L)
    Day09SI.part2(readInput("Day09")).println()
}
