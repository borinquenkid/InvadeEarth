package org2.invade.gui

import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent

internal class EdgeModeClickListener(private val mapEditor: MapEditor) : MouseAdapter() {
    override fun mouseClicked(e: MouseEvent) {
        if (mapEditor.mapCanvas.contains(e.point)) {
            var point = e.point
            point = mapEditor.mapCanvas.resolveZoom(point)
            val clicked = mapEditor.mapCanvas.getTerritoryAt(point)
            if (e.button == MouseEvent.BUTTON1) {
                if (clicked != null && mapEditor.selectedTerritory != null) {
                    if (mapEditor.selectedTerritory.getEdgeType(clicked) == null
                        || mapEditor.selectedTerritory.getEdgeType(clicked) != mapEditor.currentEdgeType
                    ) {
                        mapEditor.selectedTerritory.setUndirectedEdge(clicked, mapEditor.currentEdgeType)
                    } else {
                        mapEditor.selectedTerritory.removeUndirectedEdge(clicked)
                    }
                }
            }
            if (e.button == MouseEvent.BUTTON3) {
                mapEditor.selectedTerritory = clicked
            }
            mapEditor.mapCanvas.repaint()
        }
    }
}