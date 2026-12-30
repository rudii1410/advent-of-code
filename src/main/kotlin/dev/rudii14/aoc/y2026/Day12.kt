package dev.rudii14.aoc.y2026

import dev.rudii14.aoc.util.Runner
import dev.rudii14.aoc.util.data.Point2
import java.math.BigInteger
import java.util.PriorityQueue

private enum class Position {
    RIGHT,
    TOP,
    BOTTOM,
    LEFT;

    fun toDirection() = when (this) {
        RIGHT -> Point2(1, 0)
        TOP -> Point2(0, -1)
        BOTTOM -> Point2(0, 1)
        LEFT -> Point2(-1, 0)
    }

    fun toDoorPosition(size: Int) = when (this) {
        RIGHT -> Point2(size - 1, size / 2)
        TOP -> Point2(size / 2, 0)
        BOTTOM -> Point2(size / 2, size - 1)
        LEFT -> Point2(0, size / 2)
    }

    fun toOpposite() = when (this) {
        TOP -> BOTTOM
        BOTTOM -> TOP
        LEFT -> RIGHT
        RIGHT -> LEFT
    }
}

typealias Schematic = Pair<List<String>, List<List<Int>>>

private fun String.preProcessInput(): Map<Char, Schematic> {
    fun explore(start: Point2, end: Point2, map: List<String>): Int {
        val visited = mutableSetOf<Point2>()
        val queue = ArrayDeque<Pair<Point2, Int>>()
            .also { it.add(start to 0) }
        val gridSize = map.size

        while (queue.isNotEmpty()) {
            val (pos, step) = queue.removeFirst()
            if (!pos.withinBound(gridSize)) continue
            if (map[pos.y][pos.x] == '#') continue
            if (!visited.add(pos)) continue
            if (pos == end) return step + 1
            Position.entries.forEach { entry ->
                queue.add(pos + entry.toDirection() to step + 1)
            }
        }
        return -1
    }
    fun String.extractGridMap(): List<String> {
        return split("\n")
            .let { if (it.last() == "") it.subList(0, it.lastIndex) else it }
    }

    return "Room \"(\\S)\":\\n\\n((?:\\S+\\n)+)\\n((?:\\S+\\n?)+)"
        .toRegex()
        .findAll(this)
        .associate {
            val res = it.groupValues
            val mundaneMap = res[3].extractGridMap()
            val mapSize = mundaneMap.size
            val preprocess = MutableList(4) { MutableList(4) { -1 } }
            for (a in 0 until 4) {
                val from = Position.entries[a].toDoorPosition(mapSize)
                for (b in a + 1 until 4) {
                    val to = Position.entries[b].toDoorPosition(mapSize)
                    explore(from, to, mundaneMap)
                        .also { s ->
                            preprocess[a][b] = s
                            preprocess[b][a] = s
                        }
                }
            }
            res[1].single() to Schematic(res[2].extractGridMap(), preprocess)
        }
}

private fun part01(input: String): BigInteger {
    val data = input.preProcessInput()
    val keys = data.keys.mapIndexed { index, ch -> ch to index }.toMap()
    val memo = MutableList(9) { MutableList(keys.size) { MutableList(4) { MutableList<BigInteger?>(4) { null } } } }
    val gridSize = data.values.first().first.size

    data.entries.forEachIndexed { idx, (_, value) ->
        for (a in 0 until 4) {
            for (b in 0 until 4) {
                memo[8][idx][a][b] = value.second[a][b].toBigInteger()
            }
        }
    }

    data class QQ(
        val position: Point2,
        val from: Position,
        val to: Position,
        val step: BigInteger
    )
    fun explore(level: Int, room: Char, from: Position, to: Position): BigInteger {
        val visited = mutableSetOf<Triple<Point2, Position, Position>>()
        val queue = PriorityQueue<QQ>(compareBy { it.step })
        (Position.entries - from)
            .forEach {
                QQ(from.toDoorPosition(gridSize), from, it, BigInteger.ZERO)
                    .also(queue::add)
            }

        while (queue.isNotEmpty()) {
            val (pos, fromDir, toDir, previousStep) = queue.poll()
            if (!pos.withinBound(gridSize)) continue
            if (!visited.add(Triple(pos, fromDir, toDir))) continue

            val currentRoom = data[room]!!.first[pos.y][pos.x]
            val key = keys[currentRoom] ?: continue
            val step = memo[level][key][fromDir.ordinal][toDir.ordinal]
                .run { this ?: explore(level + 1, currentRoom, fromDir, toDir) }
                .also { memo[level][key][fromDir.ordinal][toDir.ordinal] = it }
                .also { if (it == (-1).toBigInteger()) continue }
            val stepSoFar = previousStep + step

            if (pos == to.toDoorPosition(gridSize) && toDir == to) return stepSoFar

            (Position.entries - toDir.toOpposite())
                .forEach {
                    QQ(pos + toDir.toDirection(), toDir.toOpposite(), it, stepSoFar)
                        .also(queue::add)
                }
        }

        return (-1).toBigInteger()
    }

    return explore(0, 'T', Position.LEFT, Position.RIGHT) - BigInteger.ONE
}

fun main() {
    Runner.get(::part01)
        .test("day12_test.in", 19472200.toBigInteger())
        .run("day12.in")
}
