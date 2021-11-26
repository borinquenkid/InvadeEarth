/*
 * EdgeType.java
 *
 * Created on June 22, 2005, 11:13 AM
 *
 */
package org2.invade.model

import java.awt.BasicStroke
import java.awt.Color
import java.awt.Stroke

/**
 * Primary edges are those that are most important visually; for example, edges
 * between water colonies.  Secondary edges may be understood through other
 * visual cues, like physical adjacency of land or moon territories.
 * Wrapping edges appear to "wrap" around the visible board, moving out of the
 * board on one side and reappearing on the other.
 * @author jcrosm
 */
enum class EdgeType(private val edgeTypeName: String, val stroke: Stroke, val color: Color) {
    PRIMARY("Primary", BasicStroke(), Color.WHITE), SECONDARY(
        "Secondary",
        BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, floatArrayOf(5.0f, 5.0f), 0.0f),
        Color.WHITE
    ),
    WRAP_HORIZONTAL(
        "Wrapping",
        BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, floatArrayOf(5.0f, 5.0f), 0.0f),
        Color.WHITE
    ),
    MAELSTROM(
        "Maelstrom (Impassable)",
        BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, floatArrayOf(2.0f, 2.0f), 0.0f),
        Color.BLUE
    );

    override fun toString(): String {
        return edgeTypeName
    }

    val isWrapHorizontal: Boolean
        get() = equals(WRAP_HORIZONTAL)
    val isPassable: Boolean
        get() = !equals(MAELSTROM)
}