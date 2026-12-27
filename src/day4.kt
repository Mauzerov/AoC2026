object Day4Solution: Solution<Int>("input/day4") {
    private fun validBarcode(barcode: CharArray, length: Int): Boolean {
        val instruction = MutableList(length) { '?' }

        for (i in 0 .. barcode.size step length) {
            for (j in 0 ..< length) {
                if (i + j >= barcode.size)
                    break
                val x = barcode[i + j]
                val value = instruction[j]

                if (value == '?' || value == x)
                    instruction[j] = x
                else if (x != '?')
                    return false
            }
        }
        return true
    }

    private fun solve(vararg lines: CharArray): Int {
        return lines.map {
            for (i in 1..< it.size) {
                if (validBarcode(it, i))
                    return@map i
            }
            return@map it.size
        }.sum()
    }

    override fun solvePart1(): Int {
        return solve(*readLines().map(String::toCharArray).toTypedArray())
    }

    override fun solvePart2(): Int {
        return solve(readLines().joinToString(separator = "").toCharArray())
    }

}