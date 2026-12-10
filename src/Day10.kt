

fun main() {
    class Plan(val input: List<String>) {
        val robots: MutableMap<Pair<Int, Int>, Int> = mutableMapOf()
        val shelters = mutableListOf<Pair<Int, Int>>()
        private val visited: Array<Array<Boolean>> = Array(input.size) { Array(input[0].length) { false } }
        fun isCristal(x: Int, y: Int) = input[y][x] == '#'

        init {
            input.forEachIndexed { y, line ->
                line.indices.filter { line[it] == 'S' }.forEach { shelters.add(Pair(it, y)) }
            }
        }
        fun isRobot(x: Int, y: Int) = input[y][x] == '@'
        fun visit(x: Int, y: Int) {
            visited[y][x] = true
        }
        fun isVisited(x: Int, y: Int) = visited[y][x]
    }

    fun pathToRobot(x:Int, y:Int, length:Int, plan: Plan): Boolean {
        if (plan.isVisited(x,y)) {
            return false
        }
        if (plan.isCristal(x, y)) {
            return false
        }
        plan.visit(x,y)
        if (plan.isRobot(x,y)) {
            val robot = Pair(x,y)
            val path = plan.robots[robot]
            if (path == null || path > length) {
                plan.robots[robot] = length
                return true
            }
        }

        return  pathToRobot(x, y-1, length+1, plan) ||
                pathToRobot(x, y+1, length+1, plan) ||
                pathToRobot(x-1, y, length+1, plan) ||
                pathToRobot(x+1, y, length+1, plan)
    }

    fun checkShelterPath(shelter: Pair<Int, Int>, plan: Plan) {
        pathToRobot(shelter.first, shelter.second,0, plan)
    }

    fun countInstructionsOnPlan(plan: Plan): Int {
        plan.shelters.forEach { checkShelterPath(it, plan) }

        return plan.robots.values.sum()
    }

    fun part1(input: List<String>): Long {
        var count = 1L
        val plan = mutableListOf<String>()
        input.forEach {
            if (it.isEmpty()) {
                count *= countInstructionsOnPlan(Plan(plan))
                plan.clear()
            } else {
                plan.add(it)
            }
        }
        count *= countInstructionsOnPlan(Plan(plan))
        return count;
    }

    fun part2(input: List<String>): Int {
        return 0;
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    part1(readInput("Day10_test")).printAndCheck(48384L)
    part1(readInput("Day10")).printAndCheck(41733120000L)
}


