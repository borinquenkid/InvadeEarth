package org2.invade.gui

import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent

internal class EdgeModeClickListener(private val mapEditor: MapEditor) : MouseAdapter() {
    override fun mouseClicked(e: MouseEvent) {
        val mapCanvas = mapEditor.mapCanvas!!
        if (mapCanvas.contains(e.point)) {
            var point = e.point
            point = mapCanvas.resolveZoom(point)
            val clicked = mapCanvas.getTerritoryAt(point)
            if (e.button == MouseEvent.BUTTON1) {
                val selectedTerritory = mapEditor.selectedTerritory!!
                if (clicked != null && selectedTerritory != null) {
                    if (selectedTerritory.getEdgeType(clicked) == null
                        || selectedTerritory.getEdgeType(clicked) != mapEditor.currentEdgeType
                    ) {
                        selectedTerritory.setUndirectedEdge(clicked, mapEditor.currentEdgeType)
                    } else {
                        selectedTerritory.removeUndirectedEdge(clicked)
                    }
                }
            }
            if (e.button == MouseEvent.BUTTON3) {
                mapEditor.selectedTerritory = clicked
            }
            mapCanvas.repaint()
        }
    }
}