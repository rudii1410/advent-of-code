package dev.rudii14.aoc.y2026

import dev.rudii14.aoc.util.Runner
import dev.rudii14.aoc.util.data.Point2
import dev.rudii14.aoc.util.data.UnionFind
import kotlin.collections.fold

private enum class Positions(val value: Point2) {
    TOP(Point2(0, -1)),
    RIGHT(Point2(1, 0)),
    BOTTOM(Point2(0, 1)),
    LEFT(Point2(-1, 0));
}

private fun calculateSumCost(
    positions: List<Point2>,
    adjacent: List<List<Int>>,
    edges: List<CircuitEdge>
): ULong {
    val cost = mapOf(
        '|' to 2,
        '-' to 3,
        'F' to 5,
        '7' to 7,
        'L' to 11,
        'J' to 13
    )

    val shapes = traceMasks
        .filterKeys { it != '.' }
        .entries
        .associate { it.value to it.key }

    return positions
        .withIndex()
        .sumOf { (id, pos) ->
            adjacent[id]
                .fold(0) { acc, i ->
                    val edge = edges[i].takeIf { it.state == 1 } ?: return@fold acc

                    Positions.entries
                        .indexOfFirst {
                            val other = positions[if (edge.a == id) edge.b else edge.a]
                            pos + it.value == other
                        }
                        .let { acc or (1 shl it) }
                }
                .let { shapes[it] }
                ?.let {
                    val posFactor = 1 + pos.y + (pos.x * 1000)
                    posFactor.toULong() * (cost[it] ?: 0).toULong()
                } ?: 0.toULong()
        }
}

private data class CircuitEdge(
    val a: Int,
    val b: Int,
    val state: Int = 0
)

private fun forcedEdgeState(selected: Int, remaining: Int): Int = when {
    selected == 2 -> -1
    selected + remaining == 2 -> 1
    else -> 0
}

private class CircuitSearch(
    private val size: Int,
    private val adjacent: List<List<Int>>,
    private val edges: MutableList<CircuitEdge>,
) {
    private data class Change(val edge: Int, val merged: Boolean)

    private val components = UnionFind((0 until size).toSet())
    private var componentCount = size
    private val selected = MutableList(size) { 0 }
    private val remaining = MutableList(size) { 0 }
    private val trail = mutableListOf<Change>()

    private fun connect(a: Int, b: Int): Boolean {
        if (components.isSameSet(a, b)) return componentCount == 1

        components.union(a, b)
        componentCount--
        return true
    }

    private fun assign(id: Int, state: Int, queue: ArrayDeque<Int>): Boolean {
        val edge = edges[id]
        if (edge.state != 0) return edge.state == state

        val previousCount = componentCount
        if (state == 1 && !connect(edge.a, edge.b)) return false

        edges[id] = edge.copy(state = state)
        trail.add(Change(id, componentCount < previousCount))

        fun update(edge: Int) {
            remaining[edge]--
            if (state == 1) selected[edge]++
            queue.addLast(edge)
        }
        update(edge.a)
        update(edge.b)

        return true
    }

    private fun undo(checkpoint: Int) {
        while (trail.size > checkpoint) {
            val change = trail.removeLast()
            val edge = edges[change.edge]
            if (edge.state == 1) {
                selected[edge.a]--
                selected[edge.b]--
                if (change.merged) {
                    components.undo()
                    componentCount++
                }
            }
            remaining[edge.a]++
            remaining[edge.b]++
            edges[change.edge] = edge.copy(state = 0)
        }
    }

    private fun propagate(queue: ArrayDeque<Int>): Boolean {
        while (true) {
            while (queue.isNotEmpty()) {
                val top = queue.removeFirst()
                val forced = forcedEdgeState(selected[top], remaining[top])
                    .takeIf { it != 0 } ?: continue
                for (id in adjacent[top]) {
                    if (edges[id].state == 0 && !assign(id, forced, queue))
                        return false
                }
            }

            var changed = false
            for (id in edges.indices) {
                val edge = edges[id].takeIf { it.state == 0 } ?: continue
                if (componentCount > 1 && components.isSameSet(edge.a, edge.b)) {
                    if (!assign(id, -1, queue)) return false
                    changed = true
                }
            }
            if (!changed) return true
        }
    }

    fun solve() {
        for ((a, b, state) in edges) {
            when (state) {
                1 -> {
                    selected[a]++
                    selected[b]++
                    if (!connect(a, b)) return
                }
                0 -> {
                    remaining[a]++
                    remaining[b]++
                }
            }
        }

        val search = DeepRecursiveFunction { queue ->
            if (!propagate(queue)) return@DeepRecursiveFunction false

            val (choice, _) = (0 until size)
                .fold(-1 to Int.MAX_VALUE) { acc, node ->
                    if (remaining[node] == 0) return@fold acc

                    val score = (remaining[node] * 2) - selected[node]
                    if (score < acc.second) {
                        val nextChoice = adjacent[node].first { edges[it].state == 0 }
                        return@fold nextChoice to score
                    }

                    acc
                }
            if (choice == -1) {
                return@DeepRecursiveFunction componentCount == 1 && selected.all { it == 2 }
            }

            val checkpoint = trail.size
            for (state in listOf(1, -1)) {
                val next = ArrayDeque<Int>()
                if (assign(choice, state, next) && callRecursive(next))
                    return@DeepRecursiveFunction true
                undo(checkpoint)
            }

            false
        }

        ArrayDeque<Int>()
            .apply { repeat(size, ::addLast) }
            .let { search(it) }
    }
}

private val traceMasks = mapOf(
    '|' to 5,
    '-' to 10,
    'F' to 6,
    '7' to 12,
    'L' to 3,
    'J' to 9,
    '.' to 15,
)

private fun List<String>.prepareData(): Triple<List<List<Int>>, List<Point2>, List<Int>> {
    val ids = MutableList(size) { MutableList(size) { -1 } }
    val positions = mutableListOf<Point2>()
    val masks = mutableListOf<Int>()

    for (y in indices) for (x in indices) {
        val tile = this[y][x]
            .takeIf { it != '#' }
            ?.let { traceMasks[it] } ?: continue

        ids[y][x] = positions.size
        positions.add(Point2(x, y))
        masks.add(tile)
    }

    return Triple(ids, positions, masks)
}

private fun List<String>.partialRepair(
    ids: List<List<Int>>,
    positions: List<Point2>,
    masks: List<Int>,
    adjacent: MutableList<MutableList<Int>>,
    edges: MutableList<CircuitEdge>
) {
    for ((id, pos) in positions.withIndex()) {
        for (dir in listOf(1, 2)) {
            val next = (pos + Positions.entries[dir].value)
                .takeIf { it.withinBound(size) } ?: continue
            val other = ids[next.y][next.x]
                .takeIf { it != -1 } ?: continue
            if (masks[id] and (1 shl dir) == 0 || masks[other] and (1 shl ((dir + 2) % 4)) == 0) continue
            adjacent[id].add(edges.size)
            adjacent[other].add(edges.size)
            val required = this[pos.y][pos.x] != '.' || this[next.y][next.x] != '.'
            edges.add(CircuitEdge(id, other, if (required) 1 else 0))
        }
    }

    val queue = ArrayDeque(positions.indices.toList())
    while (queue.isNotEmpty()) {
        val top = queue.removeFirst()
        val (selected, undecided) = adjacent[top]
            .let { adj ->
                adj.count { edges[it].state == 1 } to adj.filter { edges[it].state == 0 }
            }
        val state = forcedEdgeState(selected, undecided.size)
            .takeIf { it != 0 } ?: continue

        for (edgeId in undecided) {
            val edge = edges[edgeId]
            edges[edgeId] = edge.copy(state = state)
            queue.addLast(edge.a)
            queue.addLast(edge.b)
        }
    }
}

private fun part01(input: List<String>): ULong {
    val (ids, positions, masks) = input.prepareData()
    val adjacent = MutableList(positions.size) { mutableListOf<Int>() }
    val edges = mutableListOf<CircuitEdge>()

    input.partialRepair(ids, positions, masks, adjacent, edges)

    return calculateSumCost(positions, adjacent, edges)
}

private fun part02(input: List<String>): ULong {
    val (ids, positions, masks) = input.prepareData()
    val adjacent = MutableList(positions.size) { mutableListOf<Int>() }
    val edges = mutableListOf<CircuitEdge>()

    input.partialRepair(ids, positions, masks, adjacent, edges)
    CircuitSearch(positions.size, adjacent, edges)
        .solve()

    return calculateSumCost(positions, adjacent, edges)
}

fun main() {
    Runner.get(::part01)
        .test("day09_test.in", 1853455.toULong())
        .run("day09.in")

    Runner.get(::part02)
        .test("day09_test.in", 2663193.toULong())
        .run("day09.in")
}
