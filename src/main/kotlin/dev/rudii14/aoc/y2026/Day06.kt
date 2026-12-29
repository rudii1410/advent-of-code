package dev.rudii14.aoc.y2026

import dev.rudii14.aoc.util.Runner
import dev.rudii14.aoc.util.data.Point2
import dev.rudii14.aoc.util.get
import java.util.ArrayDeque
import kotlin.math.sqrt

private fun List<String>.prepareInput(): Map<String, List<String>> {
    fun MutableMap<String, List<String>>.safeAdd(
        key: String,
        value: String
    ) {
        getOrDefault(key, emptyList())
            .plus(value)
            .let { this[key] = it }
    }

    val data = mutableMapOf<String, List<String>>()
    val pattern = "(\\d+)-(\\S+)".toRegex()
    forEach { line ->
        val (key, values) = pattern.find(line)
            ?.groupValues
            ?.let { it[1] to it[2].split(",") }
            ?: return@forEach

        values.forEach {
            data.safeAdd(key, it)
            data.safeAdd(it, key)
        }
    }

    return data.toList().sortedBy { it.second.size }.toMap()
}

private fun Map<String, List<String>>.constructGrid(): MutableList<MutableList<String>> {
    val data = this.toMutableMap()
    val gridSize = sqrt(keys.size.toDouble()).toInt()
    val grid = MutableList(gridSize) { MutableList(gridSize) { "" } }

    fun findGridEdge(parentNode: String, start: String, ends: List<String>): List<String> {
        val queue = ArrayDeque(listOf(start))
        val parents = mutableMapOf<String, String>().also {
            it[parentNode] = ""
            it[start] = parentNode
        }
        val visited = mutableSetOf<String>().also { it.add(parentNode) }
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()

            if (current != parentNode && ends.contains(current)) {
                var tmp = current
                val path = mutableListOf<String>()
                while (tmp != "") {
                    path.add(tmp)
                    tmp = parents[tmp]!!
                }
                return path.reversed()
            }
            if (!visited.add(current)) continue
            data[current]?.forEach {
                queue.add(it)
                if (!parents.containsKey(it)) parents[it] = current
            }
        }

        return emptyList()
    }
    fun updateGrid(pos: Point2, value: String) {
        grid[pos.y][pos.x] = value
        data.remove(value)
    }

    val corners = data.toList().take(4)
    val topLeft = corners.first()
    val topEdges = findGridEdge(topLeft.first, topLeft.second[0], corners.map { it.first })
    val leftEdges = findGridEdge(topLeft.first, topLeft.second[1], corners.map { it.first })

    for (y in 0 until gridSize) {
        for (x in 0 until gridSize) {
            val pos = Point2(x, y)
            if (y == 0) updateGrid(pos, topEdges[x])
            if (x == 0) updateGrid(pos, leftEdges[y])
            if (x == 0 || y == 0) continue

            val connections = listOf(grid[y][x - 1], grid[y - 1][x])
            data.entries
                .find { it.value.containsAll(connections) }
                ?.key
                ?.also { updateGrid(pos, it) }
        }
    }
    return grid
}

private fun List<List<String>>.centerPos(): Point2 {
    return Point2(size / 2, size / 2)
}

private fun part01(input: List<String>): String {
    return input.prepareInput()
        .constructGrid()
        .let { it.get(it.centerPos()) }
}

private fun part02(input: List<String>): String {
    val grid = input.prepareInput().constructGrid()
    val centerPos = grid.centerPos()
    val comparator = compareBy<Pair<String, Point2>> { it.second.x }.thenBy { it.second.y }
    val fixedCoordinate = listOf(
        "1" to Point2(47, 30),
        "2" to Point2(29, 59),
        "3" to Point2(56, 35),
    ).sortedWith(comparator).toMap()

    val refPoints = mutableListOf<Pair<String, Point2>>()
    var target: Point2? = null
    for ((y, element) in grid.withIndex()) for (x in grid.indices) {
        val cell = element[x]
        if (fixedCoordinate.keys.contains(cell)) {
            refPoints.add(cell to Point2(x, y))
        }
        if (cell == "2026") target = Point2(x, y)
        if (refPoints.size == 3 && target != null) break
    }

    fun sameOrder(a: Map<String, Point2>, b: Map<String, Point2>): Boolean {
        return a.keys == b.keys
    }
    fun Point2.rotate(center: Point2): Point2 {
        return Point2(
            center.x + (y - centerPos.y),
            center.y - (x - centerPos.x)
        )
    }
    fun Point2.verticalFlip(center: Point2): Point2 {
        return Point2(2 * center.x - x, y)
    }

    var current = refPoints.toList()
    repeat(2) {
        repeat(4) {
            if (sameOrder(fixedCoordinate, current.sortedWith(comparator).toMap())) {
                current
                    .map { (key, value) -> fixedCoordinate[key]!! - value }
                    .toSet()
                    .singleOrNull()
                    ?.let { it + target!! }
                    ?.also { return "${it.x},${it.y}" }
            }

            current = current.map { (key, pos) -> key to pos.rotate(centerPos) }
            target = target!!.rotate(centerPos)
        }
        current = current.map { (key, pos) -> key to pos.verticalFlip(centerPos) }
        target = target!!.verticalFlip(centerPos)
    }

    return ""
}

fun main() {
    Runner.get(::part01)
        .test("day06_test.in", "6")
        .run("day06.in")

    Runner.get(::part02)
        .run("day06.in")
}