import kotlin.math.sqrt

fun main() {
    fun part1(seed: String, pwStart: Int, pwLen:Int): String {
        var pw = seed
        var p = 1
        while (pw.length < pwStart + pwLen) {
            for (i in (p * 2 - 1) downTo p) {
                pw += pw[i - 1]
            }
            p++
        }
        return pw.drop(pwStart - 1).take(pwLen);
    }

    fun getIterationCount(requiredPwLength: Long): Long {
        return (sqrt  (requiredPwLength * 2 + 0.25) - 0.5).toLong()
    }

    fun getPwLength(iterationCount: Long, seedLength: Int): Long {
        return seedLength + (iterationCount * (iterationCount + 1)).div(2)
    }

    fun getSourceIdxOfPwId(index: Long, seedLength: Int): Long {
        var iterationCount = getIterationCount(index - seedLength)
        var pwLength = getPwLength(iterationCount, seedLength)
        if (pwLength < index) {
            iterationCount++
            pwLength = getPwLength(iterationCount, seedLength)
        }
        return iterationCount + pwLength - index
    }

    fun part2(seed: String, pwStart: Long, pwLen:Int): String {
        val charIdxMap = mutableMapOf<Long,String>()
        for (i in pwStart..< pwStart + pwLen) {
            charIdxMap[i] = ""
        }
        seed.forEachIndexed { i, c ->
            charIdxMap[(i+1).toLong()] = c.toString()
        }
        do {
            charIdxMap.filter { it.value.isEmpty() }.forEach {
                val idx  = getSourceIdxOfPwId(it.key, seed.length)
                if (idx <= seed.length) {
                    charIdxMap[it.key] = charIdxMap[idx].toString()

                } else {
                    charIdxMap[it.key] = idx.toString()
                    if (!charIdxMap.containsKey(idx)) {
                        charIdxMap[idx] = ""
                    }
                }
            }
        } while (charIdxMap.any { it.value == "" })

        var pw=""
        for (i in pwStart..< pwStart + pwLen) {
            var value = charIdxMap[i]
            if (value?.toLongOrNull() == null) {
                pw += value
            } else {
                while (value?.toLongOrNull() != null) {
                    value = charIdxMap[value.toLong()]
                }
                pw += value
            }
        }
        return pw;
    }

    part1("abcde", 60, 8).printAndCheck("dceacbed")
    part1("swbchgpd", 1267, 16).printAndCheck("sdpbwhcbpghcssbw")

    part2("abcde", 60, 8).printAndCheck("dceacbed")
    part2("swbchgpd", 1267, 16).printAndCheck("sdpbwhcbpghcssbw")
    part2("swbchgpd", 100000000000000 + 1267, 16).printAndCheck("dppcsdpghwbsdpgc")
}
