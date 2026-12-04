fun main() {
    /**
     * Returns the length of the shortest pattern that, repeated end to end,
     * matches [barcode]. A '?' in the barcode matches any colour.
     *
     * Idea: when a pattern of length `len` is repeated, barcode position `i`
     * always uses pattern slot `i % len`. A pattern of that length therefore
     * exists exactly when no two fixed (non-'?') characters on the same slot
     * differ. The colours of slots that only ever see '?' can be anything.
     *
     * Instead of enumerating candidate patterns (which grows as 6^n with the
     * number of '?'), the function tries each length `len = 1, 2, ...` and
     * returns the first one without a conflict. At the latest,
     * `len = barcode.length` works, since every position then has its own slot.
     *
     * For each length it makes one pass over the barcode and keeps one array
     * entry per slot:
     * - `slots[k]` holds the colour seen so far for slot `k`, or `null` if
     *   that slot has only seen '?'.
     * - A '?' is always accepted (short-circuit of `||`).
     * - Any other character is accepted if its slot is still empty or already
     *   holds the same colour; `also` then records the colour in the slot.
     * - On the first conflict `all` stops and the next length is tried.
     *
     * Example: "o??v???y" has fixed characters o@0, v@3 and y@7.
     * Lengths 1 to 4 each put two different colours on one slot
     * (e.g. len = 4: 3 % 4 == 7 % 4 == 3, but v != y). For len = 5 the slots
     * become [o, null, y, v, null], so the result is 5.
     *
     * Complexity: O(n²) time and O(n) memory for a barcode of length n,
     * however many '?' it contains.
     *
     * @param barcode the barcode, made of colour characters and '?' wildcards
     * @return the minimal length of a repeating pattern that matches [barcode]
     */
    fun getPatternLength(barcode: String): Int =
        (1..barcode.length).first { len ->
            val slots = arrayOfNulls<Char>(len)
            barcode.withIndex().all { (i, c) ->
                c == '?' || slots[i % len].let { it == null || it == c }.also { ok ->
                    if (ok) slots[i % len] = c
                }
            }
        }

    fun part1(input: List<String>): Int =  input.sumOf { getPatternLength(it) }

    fun part2(input: List<String>):Int  = getPatternLength(input.joinToString( "" ))

    part1(listOf("rgbrgbrgbr")).printAndCheck(3)
    part1(listOf("?rv")).printAndCheck(2)
    part1(listOf("o??v???y")).printAndCheck(5)
    part1(listOf("??bg?v??")).printAndCheck(4)
    part1(listOf("??b?????")).printAndCheck(1)
    part1(listOf("???")).printAndCheck(1)
    part1(readInput("Day04")).printAndCheck(7874)

    part2(listOf("rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r")).printAndCheck(16)
    part2(readInput("Day04")).printAndCheck(1772)
}
