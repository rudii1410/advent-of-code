package dev.rudii14.aoc.y2026

import dev.rudii14.aoc.util.Runner
import dev.rudii14.aoc.util.data.Point2

private fun List<String>.prepareData(): List<List<Point2>> {
    return this.mapIndexed { y, line ->
        line.mapIndexedNotNull { x, ch -> if (ch == '#') Point2(x, y) else null }
    }
}

private fun List<String>.isValid(points: List<Point2>): Boolean {
    return points
        .fold(true) { acc, pos ->
            val temp = if (pos.x < 0 || pos.y < 0 || pos.x >= size || pos.y >= size) false else this[pos.y][pos.x] == '#'
            acc && temp
        }
}

private fun List<String>.solve(pos: List<Point2>): Int {
    val result = mutableSetOf<List<Point2>>()
    for (a in pos.indices) {
        for (b in a + 1 until pos.size) {
            val dx = pos[b].x - pos[a].x
            val dy = pos[b].y - pos[a].y

            listOf(pos[a], pos[b], Point2(pos[b].x - dy, pos[b].y + dx), Point2(pos[a].x - dy, pos[a].y + dx))
                .let { p -> p.sortedWith(compareBy({ it.x }, { it.y })) }
                .takeIf { this.isValid(it) }
                ?.let { result.add(it) }
        }
    }

    return result.size
}

private fun part01(input: List<String>): Int {
    return input
        .prepareData()
        .sumOf { input.solve(it) }
}

private fun part02(input: List<String>): Int {
    return input
        .prepareData()
        .flatten()
        .let { input.solve(it) }
}

fun main() {
    Runner.get(::part01)
        .test("day03_test.in", 30)
        .test("day03_test1.in", 2)
        .run("day03.in")

    Runner.get(::part02)
        .test("day03_test2.in", 6)
        .test("day03_test3.in", 5)
        .test("day03_test4.in", 6)
        .test("day03_test5.in", 196)
        .test("day03_test6.in", 1)
        .run("day03.in")
}
