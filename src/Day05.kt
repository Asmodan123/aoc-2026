enum class Operation(val text: String) {
    ONE("[1]"),
    SEVEN("[7]"),
    NINE("[9]"),
    MULTIPLY_BY_SIX("[*6]"),
    MULTIPLY_BY_EIGHT("[*8]"),
    MULTIPLY_BY_NINE("[*9]"),
    DIVIDE_BY_TWO("[/2]"),
    ZERO_TO_3("[0->3]"),
    ONE_TO_NINE("[1->9]"),
    OCT("[oct]"),
    BACKSPACE("[bksp]");

}

fun Int.applyOperation(operation: Operation): Int = when (operation) {
    Operation.ONE -> this * 10 + 1
    Operation.SEVEN -> this * 10 + 7
    Operation.NINE-> this * 10 + 9
    Operation.MULTIPLY_BY_SIX -> this * 6
    Operation.MULTIPLY_BY_EIGHT -> this * 8
    Operation.MULTIPLY_BY_NINE -> this * 9
    Operation.DIVIDE_BY_TWO -> this.div(2)
    Operation.ZERO_TO_3 -> this.toString().replace('0','3').toInt()
    Operation.ONE_TO_NINE -> this.toString().replace('1','9').toInt()
    Operation.OCT -> this.toString(8).toInt()
    Operation.BACKSPACE -> this / 10
}

fun readString(input: String): List<Operation> = input.split(" ").map { text -> Operation.entries.find { it.text == text } ?: throw IllegalArgumentException("No operation found for $text") }

fun main() {

    fun part1(operations: List<Operation>): Int {
        var values = setOf(0)
        var valuesNew = mutableSetOf<Int>()
        for (i in 1..3) {
            valuesNew = mutableSetOf()
            for (op in operations) {
                for (value in values) {
                    valuesNew += value.applyOperation(op)
                }
            }
            values = valuesNew
        }
//        println(valuesNew.sorted())
        return valuesNew.sumOf { it }
    }

    fun part2(operations: List<Operation>): Int {

        val resultValues = mutableSetOf<Int>()
        var values = setOf(0)
        var valuesNew: MutableSet<Int>
        do {
            valuesNew = mutableSetOf()
            for (op in operations) {
                for (value in values) {
                    val res = value.applyOperation(op)
                    if (res <= 9999) {
                        valuesNew += res
                    }
                }
            }
            valuesNew.removeAll(resultValues)
            resultValues += valuesNew
//            println(valuesNew.sorted())
            values = valuesNew
        } while (valuesNew.isNotEmpty())
        return resultValues.sumOf { it }
    }


    part1(readString("[9] [*9] [/2] [1->9] [oct] [bksp]")).printAndCheck(4268)
    part1(readString("[bksp] [0->3] [*6] [7] [oct] [*8] [1] [1->9] [/2]")).printAndCheck(14771)

    part2(readString("[9] [*9] [/2] [1->9] [oct] [bksp]")).printAndCheck(35332647)
    part2(readString("[bksp] [0->3] [*6] [7] [oct] [*8] [1] [1->9] [/2]")).printAndCheck(43203833)

}
