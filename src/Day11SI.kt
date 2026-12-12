/**
 * Day 11 - Part 2 ohne JavaHeapSpaceError.
 *
 * Idee: Wir rechnen VORWÄRTS und merken uns nicht einzelne Startwerte, sondern eine
 * Zählfunktion  count(a) = "wie viele Startwerte x haben aktuell acc == a".
 * Diese Funktion ist stückweise konstant und wird als sortierte Liste disjunkter
 * Segmente [lo, hi] mit Anzahl gespeichert.
 *
 * Jede Zeile ist entweder
 *  - acc = acc + n      -> Verschiebung
 *  - acc = n - acc      -> Spiegelung
 * und wird ggf. nur auf den Teil mit acc < v bzw. acc > v angewendet. Das zerlegt
 * höchstens ein Segment an der Schwelle; die verschobenen/gespiegelten Segmente werden
 * anschließend mit den unveränderten zusammengeführt (Überlappungen addieren sich).
 * Pro Zeile kommen dadurch nur konstant viele Segmentgrenzen hinzu - der Speicherbedarf
 * wächst linear mit der Zeilenzahl statt exponentiell.
 *
 * Ergebnis: count(target) nach der letzten Zeile.
 */

private data class Segment(val lo: Long, val hi: Long, val count: Long)

private sealed interface AccOp {
    /** acc = acc + n */
    data class Add(val n: Long) : AccOp
    /** acc = n - acc */
    data class SubtractFrom(val n: Long) : AccOp
}

private data class Condition(val lessThan: Boolean, val value: Long) {
    fun matches(acc: Long) = if (lessThan) acc < value else acc > value
}

private data class Instruction(val operation: AccOp, val condition: Condition?)

private fun parseInstruction(line: String): Instruction {
    // acc = A op B [if L cmp R]
    val c = line.trim().split(' ')
    val operation = when {
        c[2] == "acc" && c[3] == "+" -> AccOp.Add(c[4].toLong())
        c[2] == "acc" && c[3] == "-" -> AccOp.Add(-c[4].toLong())
        c[4] == "acc" && c[3] == "+" -> AccOp.Add(c[2].toLong())
        c[4] == "acc" && c[3] == "-" -> AccOp.SubtractFrom(c[2].toLong())
        else -> error("Unbekannte Operation: $line")
    }
    val condition = if (c.size == 9) {
        // "acc < v" bzw. "v < acc" (= acc > v) normalisieren
        if (c[6] == "acc") Condition(c[7] == "<", c[8].toLong())
        else Condition(c[7] == ">", c[6].toLong())
    } else null
    return Instruction(operation, condition)
}

private fun AccOp.applyTo(acc: Long): Long = when (this) {
    is AccOp.Add -> acc + n
    is AccOp.SubtractFrom -> n - acc
}

private fun Segment.transform(op: AccOp): Segment = when (op) {
    is AccOp.Add -> Segment(lo + op.n, hi + op.n, count)
    is AccOp.SubtractFrom -> Segment(op.n - hi, op.n - lo, count)
}

/** Zerlegt ein Segment in (Teil mit erfüllter Bedingung, Teil ohne). */
private fun Segment.split(cond: Condition): Pair<Segment?, Segment?> {
    val (mLo, mHi) =
        if (cond.lessThan) lo to minOf(hi, cond.value - 1)
        else maxOf(lo, cond.value + 1) to hi
    if (mLo > mHi) return null to this
    val match = Segment(mLo, mHi, count)
    val rest = when {
        mLo == lo && mHi == hi -> null
        mLo == lo -> Segment(mHi + 1, hi, count)
        else -> Segment(lo, mLo - 1, count)
    }
    return match to rest
}

/** Führt (ggf. überlappende) Segmente zu disjunkten, sortierten Segmenten zusammen. */
private fun normalize(segments: List<Segment>): List<Segment> {
    // Differenz-Ereignisse: +count bei lo, -count bei hi + 1
    val events = java.util.TreeMap<Long, Long>()
    for (s in segments) {
        events.merge(s.lo, s.count, Math::addExact)
        events.merge(s.hi + 1, -s.count, Math::addExact)
    }
    val result = ArrayList<Segment>()
    var current = 0L
    var start = 0L
    for ((pos, delta) in events) {
        if (delta == 0L) continue
        if (current != 0L) {
            val last = result.lastOrNull()
            // angrenzende Segmente mit gleicher Anzahl verschmelzen
            if (last != null && last.count == current && last.hi + 1 == start) {
                result[result.lastIndex] = last.copy(hi = pos - 1)
            } else {
                result += Segment(start, pos - 1, current)
            }
        }
        current = Math.addExact(current, delta)
        start = pos
    }
    return result
}

private fun part2SI(input: List<String>, target: Long): Long {
    // Alle Additionen zusammen bleiben deutlich unter 1e17. Jeder Startwert, der auf
    // target führen kann, liegt daher sicher in [-2^60, 2^60] - und es gibt keinen Überlauf.
    val bound = 1L shl 60
    var segments = listOf(Segment(-bound, bound, 1L))

    for (line in input) {
        val instr = parseInstruction(line)
        val cond = instr.condition
        segments = if (cond == null) {
            // Verschiebung/Spiegelung erhält Disjunktheit; nur Reihenfolge ggf. umdrehen
            segments.map { it.transform(instr.operation) }.sortedBy { it.lo }
        } else {
            val parts = ArrayList<Segment>(segments.size + 2)
            for (s in segments) {
                val (match, rest) = s.split(cond)
                if (match != null) parts += match.transform(instr.operation)
                if (rest != null) parts += rest
            }
            normalize(parts)
        }
    }
    println("Anzahl Segmente: ${segments.size}")

    return segments.firstOrNull { target in it.lo..it.hi }?.count ?: 0L
}

/** Vorwärtsrechnung für einen einzelnen Startwert - zum Gegenprüfen mit Part 1. */
private fun part1SI(input: List<String>, start: Long): Long =
    input.map(::parseInstruction).fold(start) { acc, instr ->
        if (instr.condition == null || instr.condition.matches(acc)) instr.operation.applyTo(acc) else acc
    }

fun main() {
//    part1SI(readInput("Day11_test"), 2026).printAndCheck(3545L)
//    part1SI(readInput("Day11"), 2026).printAndCheck(38347073L)
//
//    part2SI(readInput("Day11_test"), 2026).printAndCheck(40L)
    part2SI(readInput("Day11"), 2026).println()
}
