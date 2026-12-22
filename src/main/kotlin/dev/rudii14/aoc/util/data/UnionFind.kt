package dev.rudii14.aoc.util.data

class UnionFind<T>(vertices: Set<T>) {

    private data class Change<T>(
        val child: T,
        val parent: T,
        val parentSize: Int
    )

    private val root = mutableMapOf<T, T>()
    private val sizes = mutableMapOf<T, Int>()
    private val history = mutableListOf<Change<T>?>()

    init {
        for (v in vertices) {
            root[v] = v
            sizes[v] = 1
        }
    }
    
    fun findRoot(data: T): T {
        if (root[data] == data) return data

        return findRoot(root[data]!!)
    }
    
    fun isSameSet(i: T, j: T): Boolean {
        return findRoot(i) == findRoot(j)
    }
    
    fun union(i: T, j: T) {
        var rootI = findRoot(i)
        var rootJ = findRoot(j)
        if (rootI == rootJ) {
            history.add(null)
            return
        }

        if (sizes.getValue(rootI) > sizes.getValue(rootJ)) {
            val swap = rootI
            rootI = rootJ
            rootJ = swap
        }
        val parentSize = sizes.getValue(rootJ)
        history.add(Change(rootI, rootJ, parentSize))
        sizes[rootJ] = parentSize + sizes.getValue(rootI)

        root[rootI] = rootJ
    }

    fun undo(): Boolean {
        if (history.isEmpty()) return false

        history.removeLast()
            ?.let {
                root[it.child] = it.child
                sizes[it.parent] = it.parentSize
            }
        return true
    }
}
