object Day1Solution: Solution<Int>("input/day1") {

    private var orderedInventory: List<Pair<Int, Int>> =
        readLines(String::toInt)
            .groupingBy { it }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }

    private fun solution(elements: List<Pair<Int, Int>>): Int {
        return elements.fold(1) {
                prev, (key, _) -> key * prev
        }
    }

    override fun solvePart1(): Int {
        return solution(orderedInventory.subList(0, 3))
    }

    override fun solvePart2(): Int {
        return solution(orderedInventory.asReversed().subList(0, 3))
    }

}