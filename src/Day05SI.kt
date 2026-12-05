/**
 * Day05 – calculator with special keys.
 *
 * Ideas compared to Day05.kt:
 * - Each key is translated into a function (Int) -> Int while parsing.
 *   The parser is generic ("[d]", "[*k]", "[/k]", "[a->b]", "[oct]", "[bksp]"),
 *   so no enum with a fixed set of variants is needed.
 * - All keys work purely arithmetically instead of via toString()/toInt():
 *     append digit d  -> x * 10 + d   (for x == 0 this yields d automatically)
 *     backspace       -> x / 10       (a single-digit number yields 0 automatically)
 *     digit a -> b    -> walk the digits with % 10
 *     octal           -> compute the digits with % 8 and reassemble them as decimal
 * - Part 2 is a breadth-first search over the state space 0..9999 with a
 *   BooleanArray as the "visited" set. Each value is expanded exactly once:
 *   O(10_000 * number of keys), no set copies per round.
 *
 *   Why is this equivalent to a round-by-round fixpoint iteration? 0 is a
 *   fixpoint (e.g. bksp(0) = 0, 0 * k = 0). So every value reachable in k steps
 *   is also reachable in k + 1 steps, the per-round sets grow monotonically, and
 *   their fixpoint is exactly the set of all reachable values.
 */

private fun parseKey(token: String): (Int) -> Int {
    val t = token.removeSurrounding("[", "]")
    return when {
        t == "bksp" -> { x: Int -> x / 10 }
        t == "oct" -> ::toOctalDigits
        t.startsWith("*") -> t.drop(1).toInt().let { k -> { x: Int -> x * k } }
        t.startsWith("/") -> t.drop(1).toInt().let { k -> { x: Int -> x / k } }
        "->" in t -> t.split("->").map { it.single().digitToInt() }
            .let { (from, to) -> { x: Int -> replaceDigit(x, from, to) } }
        t.length == 1 && t[0].isDigit() -> t[0].digitToInt().let { d -> { x: Int -> x * 10 + d } }
        else -> throw IllegalArgumentException("Unknown key $token")
    }
}

/** Replaces every digit [from] in [x] with [to]. */
private fun replaceDigit(x: Int, from: Int, to: Int): Int {
    var n = x
    var result = 0
    var place = 1
    do {
        val d = n % 10
        result += (if (d == from) to else d) * place
        place *= 10
        n /= 10
    } while (n > 0)
    return result
}

/** Writes [x] in octal and reads the result back as a decimal number. */
private fun toOctalDigits(x: Int): Int {
    var n = x
    var result = 0
    var place = 1
    do {
        result += (n % 8) * place
        place *= 10
        n /= 8
    } while (n > 0)
    return result
}

private fun parseKeys(input: String): List<(Int) -> Int> = input.split(" ").map(::parseKey)

fun main() {

    /** Sum of all distinct values after exactly [presses] key presses. */
    fun part1(keys: List<(Int) -> Int>, presses: Int = 3): Int =
        (1..presses)
            .fold(setOf(0)) { values, _ -> values.flatMapTo(HashSet()) { v -> keys.map { it(v) } } }
            .sum()

    /** Sum of all values <= [limit] reachable with any number of key presses. */
    fun part2(keys: List<(Int) -> Int>, limit: Int = 9999): Int {
        val seen = BooleanArray(limit + 1)
        val queue = ArrayDeque<Int>()
        seen[0] = true
        queue.add(0)
        var sum = 0
        while (queue.isNotEmpty()) {
            val v = queue.removeFirst()
            sum += v
            for (key in keys) {
                val next = key(v)
                if (next <= limit && !seen[next]) {
                    seen[next] = true
                    queue.add(next)
                }
            }
        }
        return sum
    }

    part1(parseKeys("[9] [*9] [/2] [1->9] [oct] [bksp]")).printAndCheck(4268)
    part1(parseKeys("[bksp] [0->3] [*6] [7] [oct] [*8] [1] [1->9] [/2]")).printAndCheck(14771)

    part2(parseKeys("[9] [*9] [/2] [1->9] [oct] [bksp]")).printAndCheck(35332647)
    part2(parseKeys("[bksp] [0->3] [*6] [7] [oct] [*8] [1] [1->9] [/2]")).printAndCheck(43203833)
}
