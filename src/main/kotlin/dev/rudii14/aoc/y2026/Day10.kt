package dev.rudii14.aoc.y2026

import dev.rudii14.aoc.util.Runner
import dev.rudii14.aoc.util.createMutableGrid
import dev.rudii14.aoc.util.data.Point2
import dev.rudii14.aoc.util.get
import dev.rudii14.aoc.util.set
import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.max

private fun List<List<Char>>.traverse(start: Point2): List<Point2> {
    val directions = listOf(
        Point2(0, -1),
        Point2(1, 0),
        Point2(0, 1),
        Point2(-1, 0)
    )

    val visited = createMutableGrid(first().size, size) { false }

    val queue = ArrayDeque<List<Point2>>()
        .also { it.add(listOf(start)) }
    while (queue.isNotEmpty()) {
        val steps = queue.removeFirst()
        val lastStep = steps.last()

        if (visited.get(lastStep)) continue
        if (this.get(lastStep) == '#') continue
        if (this.get(lastStep) == 'S') return steps
        visited.set(lastStep, true)
        directions.forEach { queue.add(steps + (lastStep + it)) }
    }

    return emptyList()
}

private fun part01(input: String): ULong {
    return input.split("\n\n")
        .fold(1.toULong()) { acc, rawMap ->
            val map = rawMap.split("\n").map { it.toList() }
            val tmp = map[1].indices
                .sumOf { x ->
                    if (map[1][x] == '@') map.traverse(Point2(x, 1)).size - 1
                    else 0
                }
            acc * tmp.toULong()
        }
}

private fun List<List<Char>>.traverse2(
    starts: Set<Point2>,
    ends: Set<Point2>
): Int {
    val directions = listOf(
        Point2(1, 0),
        Point2(0, 1),
        Point2(0, -1),
        Point2(-1, 0)
    )

    data class Node(
        val pos: Set<Point2>,
        val steps: List<Int>,
        val cCost: Int,
        val hCost: Int
    ): Comparable<Node> {
        val totalCost: Int get() = cCost + hCost

        override fun compareTo(other: Node): Int {
            return totalCost.compareTo(other.totalCost)
        }
    }

    fun heuristic(left: Set<Point2>, right: Set<Point2>): Int {
        check(left.size == right.size)
        return left.foldIndexed(0) { idx, acc, a ->
            val b = right.elementAt(idx)
            val tmp = abs(a.x - b.x) + abs(a.y - b.y)
            max(acc, tmp)
        }
    }

    val visited = mutableSetOf<Set<Point2>>()
    val gScore = mutableMapOf<Set<Point2>, Int>()

    val queue = PriorityQueue<Node>()
        .also { it.add(Node(starts, emptyList(), 0, heuristic(starts, ends))) }
    while (queue.isNotEmpty()) {
        val (currentPos, steps, cCost) = queue.poll()

        if (!visited.add(currentPos)) continue
        val checks = currentPos
            .fold(true) { acc, pos ->
                acc && this.get(pos) == 'S'
            }
        if (checks) {
            return steps.size
        }

        directions.forEachIndexed { idx, dir ->
            val newPos = currentPos
                .map { cp -> (cp + dir).takeIf { this.get(it) != '#' } ?: cp }
                .toSet()
            if (currentPos == newPos) return@forEachIndexed
            val tmpCost = cCost + 1
            if (tmpCost >= (gScore[newPos] ?: Int.MAX_VALUE)) return@forEachIndexed
            gScore[newPos] = tmpCost
            queue.add(Node(newPos, steps + idx, tmpCost, heuristic(newPos, ends)))
        }
    }

    return 0
}

// TODO: suboptimal solution, last run is around 1hr
private fun part02(input: String): ULong {
    return input.split("\n\n")
        .fold(1.toULong()) { acc, rawMap ->
            val map = rawMap.split("\n").map { it.toList() }
            val startingPoints = map[1].indices
                .mapNotNull { x ->
                    if (map[1][x] == '@') Point2(x, 1)
                    else null
                }
                .toSet()

            val endingIdx = map.lastIndex - 1
            val endingPoints = map[endingIdx].indices
                .mapNotNull { x ->
                    if (map[endingIdx][x] == 'S') Point2(x, endingIdx)
                    else null
                }
                .toSet()
            acc * map.traverse2(startingPoints, endingPoints).toULong()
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
