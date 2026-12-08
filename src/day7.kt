import java.io.File
import kotlin.io.println
import kotlin.reflect.full.declaredMemberProperties
import kotlin.reflect.full.memberProperties

object Day7Solution: Solution("input/day7") {
    sealed class RelativePosition(val id: String) {
        class Exact(id: String, val x: Int, val y: Int): RelativePosition(id)

        class Offset(id: String, val dx: Int, val dy: Int, val from: String): RelativePosition(id)

        class Between(id: String, val a: String, val b: String): RelativePosition(id)

//        class InverseBetween(id: String, val a: String, val b: String): RelativePosition(id)

        override fun toString(): String {
            return this::class.memberProperties.joinToString(
                prefix = "${this::class.simpleName}(",
                postfix = ")"
            ) { property ->
                "${property.name}=${property.getter.call(this)}"
            }
        }
    }

    private val relativePositions by lazy {
        readLines().map { line ->
            Regex("([A-Z]+) is at (\\d+),(\\d+)").find(line)?.let {
                val (_, id, x, y) = it.groupValues
                return@map listOf(RelativePosition.Exact(id, x.toInt(), y.toInt()))
            }

            Regex("([A-Z]+) is ([+-]\\d+),([+-]\\d+) from ([A-Z]+)").find(line)?.let {
                val (_, id, dx, dy, from) = it.groupValues
                return@map listOf(
                    RelativePosition.Offset(id, dx.toInt(), dy.toInt(), from),
                    RelativePosition.Offset(from, -dx.toInt(), -dy.toInt(), id)
                )
            }

            Regex("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)").find(line)?.let {
                val (_, id, a, b) = it.groupValues
                return@map listOf(
                    RelativePosition.Between(id, a, b)
                )
            }

            throw IllegalStateException("Unable to parse position relative string.\n\"$line\"")
        }.flatten().also { println(it.size) }
    }

    private val positions by lazy {
        val relativePositions = relativePositions.toMutableList()

        File("day7.dot").let { file ->
            file.writeText("digraph {\n")
            relativePositions.forEach {
                when (it) {
                    is RelativePosition.Exact ->
                        file.appendText("${it.id} [label=\"${it.id}\" color=\"red\"]\n")
                    is RelativePosition.Between ->
                        file.appendText("${it.id} [label=\"${it.id}\"]\n${it.id} -> ${it.a}\n${it.id} -> ${it.b}\n")
                    is RelativePosition.Offset ->
                        file.appendText("${it.id} [label=\"${it.id}\"]\n${it.id} -> ${it.from}\n")
                }
            }
            file.appendText("}")
        }

//        File("day7-2.dot").let { file ->
//            file.writeText("digraph {\n")
//            val nodesToCover = relativePositions.filter { it.id == "SHOVEL" }.toMutableList()
//
//            while (nodesToCover.isNotEmpty()) {
//                val it = nodesToCover.removeFirst()
//                when (it) {
//                    is RelativePosition.Exact -> {
//                        file.appendText("${it.id} [label=\"${it.id}\" color=\"red\"]\n")
//                    }
//                    is RelativePosition.Between -> {
//                        file.appendText("${it.id} [label=\"${it.id}\"]\n${it.id} -> ${it.a}\n${it.id} -> ${it.b}\n")
//                        nodesToCover.addAll(relativePositions.filter { p -> p.id == it.a || p.id == it.b })
//                    }
//                    is RelativePosition.Offset -> {
//                        file.appendText("${it.id} [label=\"${it.id}\"]\n${it.id} -> ${it.from}\n")
//                        nodesToCover.addAll(relativePositions.filter { p -> p.id == it.from })
//                    }
//                }
//            }
//            file.appendText("}")
//        }

//        File("day7-4.dot").let { file ->
//            file.writeText("digraph {\n")
//            val nodesToCover = relativePositions.filter { it.id == "X" }.toMutableList()
//
//            while (nodesToCover.isNotEmpty()) {
//                val it = nodesToCover.removeFirst()
//                when (it) {
//                    is RelativePosition.Exact -> {
//                        file.appendText("${it.id} [label=\"${it.id}\" color=\"red\"]\n")
//                    }
//                    is RelativePosition.Between -> {
//                        file.appendText("${it.id} [label=\"${it.id}\"]\n${it.id} -> ${it.a}\n${it.id} -> ${it.b}\n")
//                        nodesToCover.addAll(relativePositions.filter { p -> p.id == it.a || p.id == it.b })
//                    }
//                    is RelativePosition.Offset -> {
//                        file.appendText("${it.id} [label=\"${it.id}\"]\n${it.id} -> ${it.from}\n")
//                        nodesToCover.addAll(relativePositions.filter { p -> p.id == it.from })
//                    }
//                }
//            }
//            file.appendText("}")
//        }

        mutableMapOf<String, Pair<Int, Int>>().also { positions ->
            // Fill The Map
            relativePositions.filterIsInstance<RelativePosition.Exact>().forEach {
                positions[it.id] = it.x to it.y
                relativePositions.remove(it)
            }

            while (relativePositions.isNotEmpty() && !("SHOVEL" in positions && "X" in positions)) {
                val position = try {
                    relativePositions.first {
                        (it is RelativePosition.Between && it.a in positions && it.b in positions) ||
                        (it is RelativePosition.Offset && it.from in positions)
                    }.also { relativePositions.remove(it) }
                } catch (e: Exception) {
                    println(e)
                    println(relativePositions.size)
                    println("at this point there some relative position should be backward detectable")
                }

                if (position is RelativePosition)
                    println(position.id)
                when (position) {
                    is RelativePosition.Between -> with (position) {
                        val (ax, ay) = positions[a]!!
                        val (bx, by) = positions[b]!!
                        positions[id] = (ax + bx) / 2 to (ay + by) / 2
                    }
                    is RelativePosition.Offset -> with (position) {
                        val (x, y) = positions[from]!!
                        positions[id] = (x + dx) to (y + dy)
                    }
                    else -> { throw IllegalStateException() }
                }
            }
        }.toMap()
    }

//    override fun isTest(): Boolean = true

    override fun solvePart1(): Int {
//        relativePositions.forEach(::println)
//        positions.forEach(::println)

        println(positions["SHOVEL"])
        return 0
        TODO("Not yet implemented")
    }

    override fun solvePart2(): Int {
        println(positions["X"])
        TODO("Not yet implemented")
    }

}