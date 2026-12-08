import kotlin.math.sqrt

fun main() {
    /** Password length after step p (1-based): n + p(p+1)/2 */
    fun lengthAfter(step: Long, n: Int): Long = n + step * (step + 1) / 2

    /** Smallest step p after which the length is >= pos. sqrt is only an estimate, corrected exactly afterwards. */
    fun stepOf(pos: Long, n: Int): Long {
        var p = (sqrt(2.0 * (pos - n))).toLong()
        while (lengthAfter(p, n) < pos) p++
        while (p > 1 && lengthAfter(p - 1, n) >= pos) p--
        return p
    }

    /** Traces a 1-based position back until it lies within the seed. */
    fun charAt(seed: String, pos: Long): Char {
        var k = pos
        while (k > seed.length) {
            val p = stepOf(k, seed.length)
            k = p + lengthAfter(p, seed.length) - k
        }
        return seed[(k - 1).toInt()]
    }

    fun solve(seed: String, pwStart: Long, pwLen: Int): String =
        (pwStart until pwStart + pwLen).map { charAt(seed, it) }.joinToString("")

    solve("abcde", 60, 8).printAndCheck("dceacbed")
    solve("swbchgpd", 1267, 16).printAndCheck("sdpbwhcbpghcssbw")
    solve("swbchgpd", 100000000000000 + 1267, 16).printAndCheck("dppcsdpghwbsdpgc")
}
