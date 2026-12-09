import MainBoard.Direction.*
import MainBoard.Part.*


class MainBoard(val input: List<String>) {
    enum class Direction() {
        N, S, E, W
    }

    enum class Part(val char:Char, val connections:Set<Direction>, val cost: Int) {
        VERT('|', setOf(N, S), 2),
        HORI('-', setOf(W, E), 3),
        NORTH_WEST('F', setOf(S, E), 5),
        NORTH_EAST('7', setOf(S, W), 7),
        SOUTH_WEST('L', setOf(N, E), 11),
        SOUTH_EAST('J', setOf(N, W), 13),
        BLOCK('#', emptySet(), 0),
        DAMAGED('.', emptySet(), 0);

        companion object {
            fun ofChar(char: Char) = entries.first { it.char == char }
        }
        fun isDamagad() = this == DAMAGED
    }

    val board = input.map { line ->
        line.map { char ->
            val part = Part.ofChar(char)
            val possibleParts = mutableSetOf<Part>()
            if (part == DAMAGED) {
                possibleParts.add(VERT)
                possibleParts.add(HORI)
                possibleParts.add(NORTH_WEST)
                possibleParts.add(NORTH_EAST)
                possibleParts.add(SOUTH_WEST)
                possibleParts.add(SOUTH_EAST)
            }
            part to possibleParts
        }.toTypedArray()
    }.toTypedArray()

    fun getPartAt(x:Int, y:Int): Part {
        try {
            return board[y][x].first
        } catch (_: ArrayIndexOutOfBoundsException) {
            return BLOCK
        }
    }

    fun needsConnetionInDirection(direciton: Direction, x:Int, y:Int): Boolean = direciton in getPartAt(x, y).connections

    fun isDamaged(x:Int, y:Int): Boolean = getPartAt(x, y).isDamagad()

    fun partFitsAtPosition(part:Part, x: Int, y: Int): Boolean {
          return partFitToNeigbour(N in part.connections, S, x, y-1) &&
                 partFitToNeigbour(S in part.connections, N, x, y+1) &&
                 partFitToNeigbour(E in part.connections, W, x+1, y) &&
                 partFitToNeigbour(W in part.connections, E, x-1, y)
    }

    fun partFitToNeigbour(hasConnectionToNeigbour:Boolean, neighbourDirection: Direction, x:Int, y: Int):Boolean {
        val needsConnection = needsConnetionInDirection(neighbourDirection, x, y)
        val isDamaged = isDamaged(x, y)
        if (hasConnectionToNeigbour && !needsConnection && !isDamaged ||
            !hasConnectionToNeigbour && needsConnection) {
            return false
        }
        return true
    }

    fun partFitsAtPositionPossibly(part:Part, x: Int, y: Int): Boolean {
        return partFitToPossibleNeigbour(N in part.connections, S, x, y-1) &&
               partFitToPossibleNeigbour(S in part.connections, N, x, y+1) &&
               partFitToPossibleNeigbour(E in part.connections, W, x+1, y) &&
               partFitToPossibleNeigbour(W in part.connections, E, x-1, y)
    }

    fun partFitToPossibleNeigbour(hasConnectionToNeigbour:Boolean, neighbourDirection: Direction, x:Int, y: Int):Boolean {
        if (isDamaged(x, y)) {
            return board[y][x].second.any() { neighbourDirection in it.connections }
        } else {
            return hasConnectionToNeigbour == needsConnetionInDirection(neighbourDirection, x, y)
        }
    }

    fun setPossbileMatchingPart(x: Int, y: Int):Boolean {
        if (getPartAt(x, y).isDamagad()) {
            val matchingPart = board[y][x].second.singleOrNull() { partFitsAtPositionPossibly(it, x,y) }
            if (matchingPart != null) {
                board[y][x] = Pair(matchingPart, mutableSetOf())
                return true
            }
        }
        return false
    }


    fun setMatchingPart(x: Int, y: Int):Boolean {
        if (getPartAt(x, y).isDamagad()) {
            val matchingPart = board[y][x].second.singleOrNull() { partFitsAtPosition(it, x,y) }
            if (matchingPart != null) {
                board[y][x] = Pair(matchingPart, mutableSetOf())
                return true
            }
        }
        return false
    }

    fun getHeight() = board.size
    fun getWidth() = board[0].size

    fun printBoard() {
        for (y in 0 ..< getHeight()) {
            for (x in 0 ..< getWidth()) {
                print(board[y][x].first.char)
            }
            println("")
        }
    }

    fun removeNotMatchingPart(x:Int, y:Int):Boolean {
        if (getPartAt(x, y).isDamagad()) {
            val part = board[y][x]
            val removed = part.second.removeIf { !partFitsAtPosition(it, x,y) }
            if (part.second.size == 1) {
                board[y][x] = Pair(part.second.first(), mutableSetOf())
            }
            if (part.second.isEmpty()) {
                println("No remaining parts found for $x/$y")
            }
            return removed
        }
        return false
    }

    fun getPrintingCosts(): Long {
        var total = 0L
        for (y in 0 ..< getHeight()) {
            for (x in 0 ..< getWidth()) {
                val posFactor = 1 + x * 1000 + y
                total += getPartAt(x, y).cost * posFactor
            }
        }
        return total
    }
}

fun main() {
    fun part1(input: List<String>): Long {
        val board = MainBoard(input)
        var partChanged: Boolean
        do {
            partChanged = false
            for (y in 0 ..< board.getHeight()) {
                for (x in 0 ..< board.getWidth()) {
                    partChanged = board.setMatchingPart(x, y) || partChanged
                }
            }
        } while (partChanged)
        board.printBoard()
        return board.getPrintingCosts();
    }

    fun part2(input: List<String>): Long {
        val board = MainBoard(input)
        var partChanged: Boolean
        do {
            partChanged = false
            for (y in 0 ..< board.getHeight()) {
                for (x in 0 ..< board.getWidth()) {
                    partChanged = board.removeNotMatchingPart(x, y) || partChanged
                }
            }
        } while (partChanged)
        do {
            partChanged = false
            for (y in 0 ..< board.getHeight()) {
                for (x in 0 ..< board.getWidth()) {
                    partChanged = board.setPossbileMatchingPart(x, y) || partChanged
                }
            }
        } while (partChanged)
        board.printBoard()
        return board.getPrintingCosts();
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    part1(readInput("Day09_test1")).printAndCheck(290521L)
    part1(readInput("Day09_test2")).printAndCheck(50104L)
    part1(readInput("Day09_test3")).printAndCheck(1853455L)
    part1(readInput("Day09")).printAndCheck(8049128194L)

//    part2(readInput("Day09_test4")).printAndCheck(662985L)
//    part2(readInput("Day09_test3")).printAndCheck(2663193L)
}
