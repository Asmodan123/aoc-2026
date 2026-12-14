import java.util.PriorityQueue

/**
 * Day 12 - Unfathomable Workshop
 *
 * Idee: Die fertige Karte ist viel zu groß (19^10 x 19^10 Felder), um sie aufzubauen.
 * Stattdessen fassen wir jeden "Block" hierarchisch zusammen:
 *
 *  - block(X, 0) = Raum X im mundane mode (n x n Felder).
 *  - block(X, k) = n x n Gitter aus block(Y, k-1) gemäß dem recursive-Diagramm von X.
 *  - Die Gesamtkarte ist block(T, expansions + 1).
 *
 * Ein Block wird nur über seine "Ports" beschrieben: die begehbaren Randfelder (Türen)
 * auf den vier Seiten, jeweils mit Position entlang der Seite, plus die kürzesten
 * Distanzen zwischen allen Ports innerhalb des Blocks.
 *
 * Für block(X, k) bauen wir einen Graphen aus den Ports der n x n Teilblöcke:
 * Innerhalb eines Teilblocks gelten dessen Port-Distanzen, zwischen zwei benachbarten
 * Teilblöcken verbindet ein Schritt (Kosten 1) gegenüberliegende Ports an gleicher Position.
 * Per Dijkstra von jedem äußeren Port erhalten wir die Zusammenfassung des größeren Blocks.
 * Äußere Ports, die keinen anderen äußeren Port erreichen, sind Sackgassen und werden
 * verworfen - dadurch bleibt die Anzahl der Ports klein.
 *
 * Die Zusammenfassungen werden pro (Raumtyp, Level) memoisiert.
 */

private const val NORTH = 0
private const val EAST = 1
private const val SOUTH = 2
private const val WEST = 3

private data class Port(val side: Int, val pos: Long)

/** Zusammenfassung eines Blocks: Ports und Distanzmatrix (Long.MAX_VALUE = unerreichbar). */
private class BlockSummary(val ports: List<Port>, val dist: Array<LongArray>)

private class Room(val recursive: List<String>, val mundane: List<String>)

private const val INF = Long.MAX_VALUE

private fun parseRooms(input: List<String>): Map<Char, Room> {
    val rooms = mutableMapOf<Char, Room>()
    var i = 0
    while (i < input.size) {
        val line = input[i]
        if (line.startsWith("Room \"")) {
            val name = line[6]
            val grid = mutableListOf<String>()
            i++
            while (i < input.size && !input[i].startsWith("Room \"")) {
                if (input[i].isNotBlank()) grid += input[i].trim()
                i++
            }
            val n = grid[0].length
            rooms[name] = Room(grid.subList(0, n), grid.subList(n, 2 * n))
        } else {
            i++
        }
    }
    return rooms
}

private class Workshop(private val rooms: Map<Char, Room>) {
    val n = rooms.values.first().recursive.size
    private val memo = mutableMapOf<Pair<Char, Int>, BlockSummary>()

    /** Kantenlänge von block(_, level) in Feldern. */
    private fun sizeOf(level: Int): Long {
        var s = n.toLong()
        repeat(level) { s *= n }
        return s
    }

    fun summary(name: Char, level: Int): BlockSummary =
        memo[name to level] ?: (if (level == 0) mundaneSummary(name) else composedSummary(name, level))
            .also { memo[name to level] = it }

    /** Level 0: BFS über das Feldgitter des Raums im mundane mode. */
    private fun mundaneSummary(name: Char): BlockSummary {
        val grid = rooms.getValue(name).mundane
        val ports = mutableListOf<Port>()
        val cells = mutableListOf<Pair<Int, Int>>()
        for (j in 0 until n) if (grid[0][j] == '.') { ports += Port(NORTH, j.toLong()); cells += 0 to j }
        for (r in 0 until n) if (grid[r][n - 1] == '.') { ports += Port(EAST, r.toLong()); cells += r to n - 1 }
        for (j in 0 until n) if (grid[n - 1][j] == '.') { ports += Port(SOUTH, j.toLong()); cells += n - 1 to j }
        for (r in 0 until n) if (grid[r][0] == '.') { ports += Port(WEST, r.toLong()); cells += r to 0 }

        val dist = Array(ports.size) { LongArray(ports.size) { INF } }
        for ((a, start) in cells.withIndex()) {
            val d = Array(n) { IntArray(n) { -1 } }
            d[start.first][start.second] = 0
            val queue = ArrayDeque(listOf(start))
            while (queue.isNotEmpty()) {
                val (r, c) = queue.removeFirst()
                for ((dr, dc) in listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)) {
                    val nr = r + dr
                    val nc = c + dc
                    if (nr in 0 until n && nc in 0 until n && grid[nr][nc] == '.' && d[nr][nc] < 0) {
                        d[nr][nc] = d[r][c] + 1
                        queue.addLast(nr to nc)
                    }
                }
            }
            for ((b, target) in cells.withIndex()) {
                val v = d[target.first][target.second]
                if (v >= 0) dist[a][b] = v.toLong()
            }
        }
        return prune(ports, dist)
    }

    /** Level k > 0: Graph aus den Ports der n x n Teilblöcke, Dijkstra von jedem äußeren Port. */
    private fun composedSummary(name: Char, level: Int): BlockSummary {
        val layout = rooms.getValue(name).recursive
        val subSize = sizeOf(level - 1)
        val subs = Array(n) { r -> Array(n) { c -> summary(layout[r][c], level - 1) } }

        // Knoten-IDs: Offset je Teilblock + Portindex
        val offset = Array(n) { IntArray(n) }
        var total = 0
        for (r in 0 until n) for (c in 0 until n) {
            offset[r][c] = total
            total += subs[r][c].ports.size
        }
        val adjacency = Array(total) { mutableListOf<Pair<Int, Long>>() }

        for (r in 0 until n) for (c in 0 until n) {
            val s = subs[r][c]
            val base = offset[r][c]
            // Distanzen innerhalb des Teilblocks
            for (a in s.ports.indices) for (b in s.ports.indices) {
                if (a != b && s.dist[a][b] != INF) adjacency[base + a] += (base + b) to s.dist[a][b]
            }
            // Übergänge nach Osten und Süden (jeweils in beide Richtungen)
            fun connect(other: BlockSummary, otherBase: Int, mySide: Int, otherSide: Int) {
                val otherByPos = other.ports.withIndex()
                    .filter { it.value.side == otherSide }
                    .associate { it.value.pos to it.index }
                for ((a, p) in s.ports.withIndex()) {
                    if (p.side != mySide) continue
                    val b = otherByPos[p.pos] ?: continue
                    adjacency[base + a] += (otherBase + b) to 1L
                    adjacency[otherBase + b] += (base + a) to 1L
                }
            }
            if (c + 1 < n) connect(subs[r][c + 1], offset[r][c + 1], EAST, WEST)
            if (r + 1 < n) connect(subs[r + 1][c], offset[r + 1][c], SOUTH, NORTH)
        }

        // Äußere Ports sammeln
        val outerPorts = mutableListOf<Port>()
        val outerNodes = mutableListOf<Int>()
        fun addOuter(r: Int, c: Int, side: Int, outerSide: Int, along: Int) {
            for ((i, p) in subs[r][c].ports.withIndex()) {
                if (p.side == side) {
                    outerPorts += Port(outerSide, along * subSize + p.pos)
                    outerNodes += offset[r][c] + i
                }
            }
        }
        for (c in 0 until n) addOuter(0, c, NORTH, NORTH, c)
        for (r in 0 until n) addOuter(r, n - 1, EAST, EAST, r)
        for (c in 0 until n) addOuter(n - 1, c, SOUTH, SOUTH, c)
        for (r in 0 until n) addOuter(r, 0, WEST, WEST, r)

        val dist = Array(outerNodes.size) { a ->
            val d = dijkstra(adjacency, outerNodes[a])
            LongArray(outerNodes.size) { b -> d[outerNodes[b]] }
        }
        return prune(outerPorts, dist)
    }

    /** Entfernt Ports, die keinen anderen Port erreichen (Sackgassen). */
    private fun prune(ports: List<Port>, dist: Array<LongArray>): BlockSummary {
        val keep = ports.indices.filter { a -> ports.indices.any { b -> b != a && dist[a][b] != INF } }
        return BlockSummary(
            keep.map { ports[it] },
            Array(keep.size) { i -> LongArray(keep.size) { j -> dist[keep[i]][keep[j]] } },
        )
    }

    private fun dijkstra(adjacency: Array<MutableList<Pair<Int, Long>>>, start: Int): LongArray {
        val d = LongArray(adjacency.size) { INF }
        d[start] = 0
        val queue = PriorityQueue<Pair<Long, Int>>(compareBy { it.first })
        queue += 0L to start
        while (queue.isNotEmpty()) {
            val (du, u) = queue.poll()
            if (du > d[u]) continue
            for ((v, w) in adjacency[u]) {
                val nd = du + w
                if (nd < d[v]) {
                    d[v] = nd
                    queue += nd to v
                }
            }
        }
        return d
    }
}

private fun solveSI(input: List<String>, expansions: Int, startRoom: Char = 'T'): Long {
    val workshop = Workshop(parseRooms(input))
    val top = workshop.summary(startRoom, expansions + 1)
    var best = INF
    for ((a, pa) in top.ports.withIndex()) {
        if (pa.side != WEST) continue
        for ((b, pb) in top.ports.withIndex()) {
            if (pb.side == EAST) best = minOf(best, top.dist[a][b])
        }
    }
    return best
}

fun main() {
    solveSI(readInput("Day12_test"), 0).printAndCheck(40L)
    solveSI(readInput("Day12_test"), 8).printAndCheck(19472200L)
    solveSI(readInput("Day12"), 8).printAndCheck(856517188256424L)
}
