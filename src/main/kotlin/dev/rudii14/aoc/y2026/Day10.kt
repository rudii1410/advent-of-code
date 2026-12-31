package dev.rudii14.aoc.y2026

import dev.rudii14.aoc.util.Runner
import dev.rudii14.aoc.util.createMutableGrid
import dev.rudii14.aoc.util.data.Point2
import dev.rudii14.aoc.util.get
import dev.rudii14.aoc.util.set
import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.max

private val directions = listOf(
    Point2(1, 0),
    Point2(0, 1),
    Point2(0, -1),
    Point2(-1, 0)
)

private fun List<List<Char>>.extractLocations(idx: Int, char: Char): List<Point2> {
    return this[idx].indices
        .mapNotNull { x ->
            if (this[idx][x] == char) Point2(x, idx)
            else null
        }
}

private fun List<List<Char>>.preCompute(pos: Point2): Map<Point2, Int> {
    val state = mutableMapOf<Point2, Int>()
    val queue = PriorityQueue<Pair<Point2, Int>>(compareBy { it.second })
    directions.forEach { dir -> queue.add(pos + dir to 0) }

    while(queue.isNotEmpty()) {
        val (currentPos, step) = queue.poll()

        if (this[currentPos.y][currentPos.x] == '#') continue
        if (state.containsKey(currentPos)) continue
        state[currentPos] = step + 1
        directions.forEach { queue.add(Pair(currentPos + it, step + 1)) }
    }

    return state
}

private fun List<List<Char>>.tryBroadcast(
    starts: List<Point2>,
    preComputedMaps: List<Map<Point2, Int>>,
): Int {

    data class Node(
        val pos: List<Point2>,
        val cCost: Int,
        val hCost: Int
    ): Comparable<Node> {
        val totalCost: Int get() = cCost + hCost

        override fun compareTo(other: Node): Int {
            return totalCost.compareTo(other.totalCost)
        }
    }

    fun remainingDistance(pos: List<Point2>): Int {
        return pos.foldIndexed(0) { idx, acc, a ->
            max(acc, preComputedMaps[idx][a]!!)
        }
    }

    val visited = mutableSetOf<List<Point2>>()
    val queue = PriorityQueue<Node>()
    Node(starts, 0, remainingDistance(starts))
        .also(queue::add)
    while (queue.isNotEmpty()) {
        val (currentPos, cCost) = queue.poll()

        if (!visited.add(currentPos)) continue
        if (currentPos.all { this.get(it) == 'S' }) return cCost
        directions.forEach { dir ->
            val newPos = currentPos
                .map { (it + dir).takeIf { x -> this.get(x) != '#' } ?: it }

            queue.add(Node(newPos, cCost + 1, remainingDistance(newPos)))
        }
    }

    return 0
}

private fun String.solve(cb: (List<List<Char>>, List<Point2>, List<Map<Point2, Int>>) -> ULong): ULong {
    return split("\n\n")
        .fold(1.toULong()) { acc, rawMap ->
            val map = rawMap.split("\n").map { it.toList() }
            val startingPoints = map.extractLocations(1, '@')
            val preComputedSteps = map.extractLocations(map.lastIndex - 1, 'S')
                .map { map.preCompute(it) }

            acc * cb(map, startingPoints, preComputedSteps)
        }
}

private fun part01(input: String): ULong {
    return input.solve { _, startingPoint, preComputedMap ->
        preComputedMap
            .mapIndexed { idx, m -> m[startingPoint[idx]] ?: 0  }
            .sum()
            .toULong()
    }
}

private fun part02(input: String): ULong {
    return input.solve { map, startingPoints, preComputedMap ->
        map.tryBroadcast(startingPoints, preComputedMap)
            .toULong()
    }
}

fun main() {
    Runner.get(::part01)
        .test("day10_test.in", 48384.toULong())
        .run("day10.in")

    Runner.get(::part02)
        .test("day10_test.in", 11424.toULong())
        .run("day10.in")
}
