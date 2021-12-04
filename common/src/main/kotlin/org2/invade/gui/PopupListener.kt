package org2.invade.gui


import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent

internal class PopupListener(private val mapEditor: MapEditor) : MouseAdapter() {
    override fun mousePressed(e: MouseEvent) {
        maybeShowPopup(e)
    }

    override fun mouseReleased(e: MouseEvent) {
        maybeShowPopup(e)
    }

    private fun maybeShowPopup(e: MouseEvent) {
        if (mapEditor.territoriesRadioButton!!.isSelected && e.isPopupTrigger) {
            var point = e.point
            val mapCanvas = mapEditor.mapCanvas!!
            point = mapCanvas.resolveZoom(point)
            if (mapEditor.definingBoundary) {
                mapEditor.endBoundaryDefinition()
            }
            val clicked = mapCanvas.getTerritoryAt(point)
            if (clicked != null) {
                mapEditor.selectedTerritory = clicked
                mapCanvas.repaint()
                mapEditor.popupLocation.location = e.point
                mapEditor.setLandingSite!!.isSelected = mapEditor.selectedTerritory!!.isLandingSite
                mapEditor.setDevastated!!.isSelected = mapEditor.selectedTerritory!!.isDevastated
                mapEditor.setPlague!!.isSelected = mapEditor.selectedTerritory!!.isPlague
                mapEditor.jPopupMenu!!.show(
                    e.component,
                    e.x, e.y
                )
            } else {
                // Right-clicked empty space
                mapEditor.selectedTerritory = null
                mapCanvas.repaint()
            }
        }
    }
}