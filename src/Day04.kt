fun main() {
    fun extendPattern(pattern: List<String>, instruction: Char): List<String> {
        var newPattern: List<String>
        if (instruction == '?') {
            newPattern = extendPattern(pattern, 'r') +
                         extendPattern(pattern, 'o') +
                         extendPattern(pattern, 'y') +
                         extendPattern(pattern, 'g') +
                         extendPattern(pattern, 'b') +
                         extendPattern(pattern, 'v')
        } else if (pattern.isEmpty()) {
            newPattern = listOf(instruction.toString())
        } else {
            newPattern = pattern.map { it + instruction }
        }
        return newPattern
    }

    fun barcodeMatchesPattern(barcode: String, pattern: String):Boolean {
        val patternCode = pattern.repeat(barcode.length.div(pattern.length) + 1)
        barcode.forEachIndexed { index, instruction ->
            if (instruction != '?' && instruction != patternCode[index]) return false
        }
        return true
    }

    fun getPattern(barcode: String): String {
        var matchingPattern: String? = null
        var pattern: List<String> = listOf()
        for (instruction in barcode) {
            val newPattern = extendPattern(pattern, instruction)
            matchingPattern = newPattern.firstOrNull { barcodeMatchesPattern(barcode, it) }
            if (matchingPattern != null) {
                break
            }
            pattern = newPattern
        }
        println("Barcode $barcode => pattern: $matchingPattern")
        return matchingPattern ?: barcode
    }

    fun barcodeMatchesPatternFaster(barcode: String, pattern: String):Boolean {
        val patternCode = pattern.toCharArray()
        barcode.forEachIndexed { index, instruction ->
            val patternIndexOfInstruction = index % pattern.length
            if (instruction != '?') {
                if (patternCode[patternIndexOfInstruction] == '?') {
                    patternCode[patternIndexOfInstruction] = instruction
                }
                if (instruction != patternCode[patternIndexOfInstruction]) return false
            }
        }
        return true
    }

        fun getPatternFaster(barcode: String): String {
        var matchingPattern: String? = ""
        for (instruction in barcode) {
            matchingPattern += instruction
            if (barcodeMatchesPatternFaster(barcode, matchingPattern)) {
                break;
            }
        }
        println("Barcode $barcode => pattern: $matchingPattern")
        return matchingPattern ?: barcode
    }


    fun part1(input: List<String>): Int =  input.sumOf { getPattern(it).length }
    fun part1Faster(input: List<String>): Int =  input.sumOf { getPatternFaster(it).length }

    fun part2(input: List<String>):Int  = getPattern(input.joinToString( "" )).length
    fun part2Faster(input: List<String>):Int  = getPatternFaster(input.joinToString( "" )).length

    getPattern("rgbrgbrgbr").length.printAndCheck(3)
    getPattern("?rv").length.printAndCheck(2)
    getPattern("o??v???y").length.printAndCheck(5)
    getPattern("??bg?v??").length.printAndCheck(4)
    getPattern("??b?????").length.printAndCheck(1)
    getPattern("???").length.printAndCheck(1)
    getPatternFaster("rgbrgbrgbr").length.printAndCheck(3)
    getPatternFaster("?rv").length.printAndCheck(2)
    getPatternFaster("o??v???y").length.printAndCheck(5)
    getPatternFaster("??bg?v??").length.printAndCheck(4)
    getPatternFaster("??b?????").length.printAndCheck(1)
    getPatternFaster("???").length.printAndCheck(1)
    part1(readInput("Day04")).printAndCheck(7874)
    part1Faster(readInput("Day04")).printAndCheck(7874)

    getPattern("rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r").length.printAndCheck(16)
//    part2(readInput("Day04")).printAndCheck(1772) // produces OutOfMemoryError...

    getPatternFaster("rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r").length.printAndCheck(16)
    part2Faster(readInput("Day04")).printAndCheck(1772) // produces OutOfMemoryError...
}
