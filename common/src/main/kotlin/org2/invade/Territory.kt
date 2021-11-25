/*
 * Territory.java
 *
 * Created on June 20, 2005, 12:32 PM
 *
 */
package org2.invade


import org2.invade.model.Board
import org2.invade.resources.ResourceAnchor
import java.awt.Image
import java.awt.Point
import java.awt.Polygon
import java.awt.Toolkit
import java.util.*
import kotlin.jvm.JvmOverloads

class Territory {
    var name = ""
    var owner = Player.NEUTRAL
    val force = Force()
    var type = TerritoryType.LAND
    val shape = Polygon()
    val center = Point()
    private val edges: MutableMap<Territory, EdgeType> = HashMap()
    private val adjacentDevastated: MutableSet<Territory> = HashSet()
    var continent: Continent? = null
    var isLandingSite = false
    var isDevastated = false
        private set
    var isPlague = false
    var territoryStatus = Status.NONE
        set(status) {
            field = status
            iconPlacedTime = System.currentTimeMillis()
        }
    var iconPlacedTime: Long = 0
        private set

    // Only temporary; should not need persistence
    var numberToDestroy = 0
    override fun toString(): String {
        return name
    }

    fun setDefaultShape() {
        shape.reset()
        val x = center.x
        val y = center.y
        shape.addPoint(x - DEFAULT_SIDE_LENGTH / 2, y - DEFAULT_HALF_HEIGHT)
        shape.addPoint(x + DEFAULT_SIDE_LENGTH / 2, y - DEFAULT_HALF_HEIGHT)
        shape.addPoint(x + DEFAULT_SIDE_LENGTH, y)
        shape.addPoint(x + DEFAULT_SIDE_LENGTH / 2, y + DEFAULT_HALF_HEIGHT)
        shape.addPoint(x - DEFAULT_SIDE_LENGTH / 2, y + DEFAULT_HALF_HEIGHT)
        shape.addPoint(x - DEFAULT_SIDE_LENGTH, y)
    }

    fun setDirectedEdge(to: Territory, edgeType: EdgeType?) {
        setDirectedEdge(to, edgeType, false)
    }

    /* Sets a directed edge from this territory to "to" of type edgeType.
     * If edgeType is null, any existing edge is removed. */
    fun setDirectedEdge(to: Territory, edgeType: EdgeType?, overrideDevastation: Boolean) {
        if (overrideDevastation || !(isDevastated || to.isDevastated)) {
            if (to !== this) {
                if (edgeType == null) {
                    edges.remove(to)
                } else {
                    edges[to] = edgeType
                }
            }
        }
    }

    fun setUndirectedEdge(to: Territory, edgeType: EdgeType?) {
        setUndirectedEdge(to, edgeType, false)
    }

    /* Sets an "undirected edge" by adding two complementary directed edges */
    fun setUndirectedEdge(to: Territory, edgeType: EdgeType?, overrideDevastation: Boolean) {
        setDirectedEdge(to, edgeType, overrideDevastation)
        to.setDirectedEdge(this, edgeType, overrideDevastation)
    }

    val adjacent: Set<Territory>
        get() = getAdjacent(false)

    fun getAdjacent(overrideDevastation: Boolean): Set<Territory> {
        return if (!overrideDevastation) {
            val result: MutableSet<Territory> = HashSet(edges.keys)
            result.removeAll(adjacentDevastated)
            result
        } else {
            Collections.unmodifiableSet(edges.keys)
        }
    }

    fun getEdgeType(to: Territory): EdgeType? {
        return getEdgeType(to, false)
    }

    fun getEdgeType(to: Territory, overrideDevastation: Boolean): EdgeType? {
        return if (!overrideDevastation && (isDevastated || to.isDevastated)) {
            null
        } else edges[to]
    }

    @JvmOverloads
    fun removeDirectedEdge(to: Territory, overrideDevastation: Boolean = false) {
        if ((overrideDevastation || !(isDevastated || to.isDevastated))
            && to !== this
        ) {
            edges.remove(to)
        }
    }

    @JvmOverloads
    fun removeUndirectedEdge(to: Territory, overrideDevastation: Boolean = false) {
        removeDirectedEdge(to, overrideDevastation)
        to.removeDirectedEdge(this, overrideDevastation)
    }

    @JvmOverloads
    fun hasEdgeTo(to: Territory, overrideDevastation: Boolean = false): Boolean {
        return if (!overrideDevastation && (isDevastated || to.isDevastated)) {
            false
        } else getEdgeType(to) != null && getEdgeType(to)!!.isPassable
    }

    fun setDevastated(devastated: Boolean, board: Board) {
        isDevastated = devastated
        for (from in board.territories) {
            from.adjacentDevastated.clear()
            for (to in from.getAdjacent(true)) {
                if (to.isDevastated) {
                    from.adjacentDevastated.add(to)
                }
            }
        }
        val deck = board.getTerritoryDeck(type)
        if (deck != null) {
            if (devastated) {
                deck.cards.remove(this)
            } else {
                deck.cards.add(0, this)
            }
        }
    }

    fun addNumberToDestroy(addend: Int) {
        numberToDestroy += addend
    }

    fun destroyUnits(force: Force) {
        force.subtract(force)
        addNumberToDestroy(-force.mobileIndependentSize)
        update()
    }

    /* Sets the owner to neutral and destroys all dependent units if no more
     * aligned, independent units are in the territory.  Should be called after destroying
     * units. */
    fun update() {
        if (force.getRegularUnits() <= 0) {
            var neutral = true
            for (special in force.specialUnits) {
                neutral = neutral and (special.isNeutral || !special.isIndependentUnit)
            }
            if (neutral) {
                val independent: MutableList<SpecialUnit> = ArrayList()
                for (special in force.specialUnits) {
                    if (special.isIndependentUnit) {
                        independent.add(special)
                    }
                }
                force.specialUnits.retainAll(independent)
                owner = Player.NEUTRAL
            }
        }
    }

    enum class Status {
        NONE, ATTACKING, DEFENDING, DAMAGED("icons/explosion.gif", -35, -10, 7000), REINFORCED(
            "icons/reinforced.gif",
            -40,
            -25,
            5000
        );

        var image: Image? = null
            private set
        var offsetX = 0
            private set
        var offsetY = 0
            private set
        var displayTime: Long = 0 // ms
            private set

        constructor() {}
        constructor(location: String, offsetX: Int, offsetY: Int, displayTime: Long) {
            if (image == null) {
                val url = ResourceAnchor::class.java.getResource(location)
                if (url != null) {
                    image = Toolkit.getDefaultToolkit().getImage(url)
                }
            }
            this.offsetX = offsetX
            this.offsetY = offsetY
            this.displayTime = displayTime
        }
    }

    companion object {
        private const val DEFAULT_HALF_HEIGHT = 38
        private const val DEFAULT_SIDE_LENGTH = 44
    }
}