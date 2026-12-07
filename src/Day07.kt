typealias RelativePoint = Pair<Point, String>
typealias BetweenPoint = Pair<String, String>

fun main() {
    data class Instructions(
        val positions: Map<String, Point>,
        val relatives: Map<String, RelativePoint>,
        val between: Map<String, BetweenPoint>
    )
    fun Instructions.getPositionOf(id: String): Point {
        val point = this.positions[id]
        if (point != null) {
            return point
        }
        val relativePoint = this.relatives[id]
        if (relativePoint != null) {
            val refPoint = getPositionOf(relativePoint.second)
            return relativePoint.first + refPoint
        }
        val betweenPoint = this.between[id]
        if (betweenPoint != null) {
            val fromPoint = getPositionOf(betweenPoint.first)
            val toPoint = getPositionOf(betweenPoint.second)
            return Point((fromPoint.first + toPoint.first).div(2), (fromPoint.second + toPoint.second).div(2))

        }
        throw IllegalArgumentException("Point with id $id not found")
    }

    fun getInstructions(input: List<String>): Instructions {
        val positions = mutableMapOf<String, Point>()
        val relative = mutableMapOf<String, RelativePoint>()
        val between = mutableMapOf<String, BetweenPoint>()
        input.forEach { line ->
            when {
                line.contains("at") -> {
                    val elements = line.split(" ")
                    val coords = elements[3].split(",")
                    positions[elements[0]] = Point(coords[0].toInt(), coords[1].toInt())
                }
                line.contains("from") -> {
                    val elements = line.split(" ")
                    val coords = elements[2].split(",")
                    relative[elements[0]] = RelativePoint(Point(coords[0].toInt(), coords[1].toInt()), elements[4])
                }
                line.contains("between") -> {
                    val elements = line.split(" ")
                    between[elements[0]] = BetweenPoint(elements[3], elements[5])
                }
            }
        }
        return Instructions(positions, relative, between)
    }

    fun part1(instructions: Instructions) = instructions.getPositionOf("SHOVEL").toString()

    fun part2(instructions: Instructions): String {
        return ""
    }

    part1(getInstructions(readInput("Day07_test"))).printAndCheck("(10185, 13797)")
    part1(getInstructions(readInput("Day07"))).printAndCheck("(13317, 17582)")

    part2(getInstructions(readInput("Day07"))).printAndCheck("(?,)")
}
