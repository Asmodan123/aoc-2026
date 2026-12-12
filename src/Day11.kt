import kotlinx.coroutines.*

suspend fun main() {

    fun matchesCondition(acc: Long, components:List<String>): Boolean {
        if (components.size == 9) {
            if (components[7] == "<") {
                if (components[6] == "acc") {
                    return acc < components[8].toLong()
                } else {
                    return components[6].toLong() < acc
                }
            } else {
                if (components[6] == "acc") {
                    return acc > components[8].toLong()
                } else {
                    return components[6].toLong() > acc
                }
            }
        }
        return true;
    }

    fun matchesCondition(acc: Int, components:List<String>): Boolean {
        if (components.size == 9) {
            if (components[7] == "<") {
                if (components[6] == "acc") {
                    return acc < components[8].toLong()
                } else {
                    return components[6].toLong() < acc
                }
            } else {
                if (components[6] == "acc") {
                    return acc > components[8].toLong()
                } else {
                    return components[6].toLong() > acc
                }
            }
        }
        return true;
    }

    fun apply(acc: Long, components: List<String>): Long {
        if (components[3] == "+") {
            if (components[2] == "acc") {
                return acc + components[4].toLong()
            } else {
                return components[2].toLong() + acc
            }
        } else {
            if (components[2] == "acc") {
                return acc - components[4].toLong()
            } else {
                return components[2].toLong() - acc
            }
        }
    }

    fun apply(accRange: LongRange, components: List<String>): LongRange {
        if (components[3] == "+") {
            if (components[2] == "acc") {
                return LongRange(accRange.first + components[4].toLong(), accRange.last + components[4].toLong())
            } else {
                return LongRange(components[2].toLong() + accRange.first, components[2].toLong() + accRange.last)
            }
        } else {
            if (components[2] == "acc") {
                return LongRange(accRange.first - components[4].toLong(), accRange.last - components[4].toLong())
            } else {
                return LongRange(components[2].toLong() - accRange.last, components[2].toLong() - accRange.first)
            }
        }
    }

    fun applyLine(acc: Long, line: String): Long {
        val components = line.split(' ')
        if (matchesCondition(acc, components)) {
            return apply(acc, components)
        }
        return acc
    }

    fun reverseLine(accResult: Long, lineComponents: List<String>): Pair<Long, Long> {
        val accOld = apply(accResult, lineComponents)
        if (lineComponents.size == 5) {
            return Pair(accOld, 0L)
        }
        val first = if (matchesCondition(accOld, lineComponents)) accOld else 0
        val seccond = if (!matchesCondition(accResult, lineComponents)) accResult else 0
        return Pair(first, seccond)
    }

    fun reverseLine(accResult: LongRange, lineComponents: List<String>): List<LongRange> {
        val accOld = apply(accResult, lineComponents)
        if (lineComponents.size == 5) {
            return listOf(accOld)
        }
        val conditionValue = lineComponents[8].toLong()
        if (accResult.contains(conditionValue) && accResult.first != conditionValue && accResult.last != conditionValue) {
            return reverseLine(LongRange(accResult.first, conditionValue), lineComponents) +
                   reverseLine(LongRange(conditionValue + 1, accResult.last), lineComponents)
        } else {
            val resultRanges = mutableListOf<LongRange>()
            val rangeRefValueOld = if (lineComponents[7] == ">") accOld.first else accOld.last
            if (matchesCondition(rangeRefValueOld, lineComponents)) resultRanges.add(accOld)
            val rangeRefValue = if (lineComponents[7] == ">") accResult.first else accResult.last
            if (!matchesCondition(rangeRefValue, lineComponents)) resultRanges.add(accResult)
            return resultRanges
        }
    }


    fun part1(input: List<String>, start:Long): Long {
        var acc = start
        input.forEach {
            val accOld = acc
            acc = applyLine(acc, it)
            println("$acc = ${it.drop(6)} | (acc = $accOld)")
        }
        return acc;
    }

    fun Set<Long>.toRanges(): List<LongRange> {
        if (isEmpty()) return emptyList()

        val sorted = this.sorted()
        val ranges = mutableListOf<LongRange>()

        var start = sorted.first()
        var end = start

        for (value in sorted.drop(1)) {
            // Long.MAX_VALUE + 1 würde überlaufen
            if (end != Long.MAX_VALUE && value == end + 1) {
                end = value
            } else {
                ranges += start..end
                start = value
                end = value
            }
        }

        ranges += start..end
        return ranges
    }

    fun MutableList<LongRange>.consolidateInPlace(): MutableList<LongRange> {
        sortBy { it.first }

        var write = 0

        for (read in indices) {
            val range = this[read]
            if (range.isEmpty()) continue

            if (write == 0) {
                this[write++] = range
                continue
            }

            val previous = this[write - 1]

            if (range.first <= previous.last + 1L) {
                this[write - 1] = previous.first..maxOf(previous.last, range.last)
            } else {
                this[write++] = range
            }
        }

        while (size > write) {
            removeAt(lastIndex)
        }

        return this
    }

    fun part2(input: List<String>, accResult:Long): Int {
        var results = setOf(accResult)
        for (i in input.size - 1 downTo 0) {
            val nextResult = hashSetOf<Long>()
            for (acc in results) {
                val lineComponents = input[i].split(' ').toMutableList()
                if (lineComponents[3] == "+") {
                    lineComponents[3] = "-"
                } else {
                    if (lineComponents[2] == "acc") {
                        lineComponents[3] = "+"
                    }
                }

                val result = reverseLine(acc, lineComponents)
                if (result.first != 0L)  nextResult.add(result.first)
                if (result.second != 0L)  nextResult.add(result.second)
            }
            results = nextResult
            println(i.toString()+": "+input[i]+" => ("+results.size+") ")
        }
        return results.size
    }

    fun part2_LongRanges(input: List<String>, accResult:Long): Long {
        println(Runtime.getRuntime().maxMemory() / 1024 / 1024)
        var results = listOf(LongRange(accResult, accResult))
        for (i in input.size - 1 downTo 0) {
            val nextResult = mutableListOf<LongRange>()
            for (acc in results) {
                val lineComponents = input[i].split(' ').toMutableList()
                if (lineComponents[3] == "+") {
                    lineComponents[3] = "-"
                } else {
                    if (lineComponents[2] == "acc") {
                        lineComponents[3] = "+"
                    }
                }

                nextResult += reverseLine(acc, lineComponents)
            }
//            while (results.isNotEmpty()) {
//                val acc = results.removeFirst()
//                val lineComponents = input[i].split(' ').toMutableList()
//                if (lineComponents[3] == "+") {
//                    lineComponents[3] = "-"
//                } else {
//                    if (lineComponents[2] == "acc") {
//                        lineComponents[3] = "+"
//                    }
//                }
//
//                nextResult += reverseLine(acc, lineComponents)
//            }
            results = nextResult.consolidateInPlace()
            println(i.toString()+": "+input[i]+" => ("+results.size+") ")
        }
        return results.map { it.last - it.first +1 }.sum()
    }



    suspend fun part2_bruteforce(input: List<String>, itemNo:Long, min:Int, max:Int): Long = coroutineScope {
        val parallelitaet=16
        (0 until parallelitaet).map { worker ->
            async(Dispatchers.Default) {
                var anzahl = 0L
                var acc = min.toLong() + worker
                val ende = max.toLong()

                while (acc <= ende) {
                    if (part1(input,acc) == itemNo) {
                        anzahl++
                    }

                    acc += parallelitaet.toLong()
                }

                anzahl
            }
        }.awaitAll().sum()
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
//    part1(readInput("Day11_test"), 438).println()
//    part1(readInput("Day11_test"), 2026).printAndCheck(3545L)
//    part1(readInput("Day11"), 2026).printAndCheck(38347073L)
//
//    part2_bruteforce(readInput("Day11_test"), 2026, 0, 1000).printAndCheck(40L)
//    part2(readInput("Day11_test"), 2026).printAndCheck(40)
    part2_LongRanges(readInput("Day11"), 2026).printAndCheck(40)
//    part2(readInput("Day11"), 2026, 0, 10000000).printAndCheck(0L)
//    part2(readInput("Day11"), 2026, 10000000, 1000000000).printAndCheck(0L)
//    part2(readInput("Day11"), 2026, Int.MIN_VALUE, Int.MAX_VALUE).printAndCheck(0L)
}

