package org2.invade.gui


import org2.invade.model.Continent
import org2.invade.model.Territory
import org2.invade.model.TerritoryType
import java.awt.Cursor
import java.awt.event.MouseEvent
import javax.swing.event.MouseInputAdapter

internal class TerritoryModeClickListener(private val mapEditor: MapEditor) : MouseInputAdapter() {
    override fun mousePressed(e: MouseEvent) {
        val mapCanvas = mapEditor.mapCanvas!!
        if (e.button == MouseEvent.BUTTON1 && mapCanvas.contains(e.point)) {
            var point = e.point
            point = mapCanvas.resolveZoom(point)
            val clicked = mapCanvas.getTerritoryAt(point)
            if (!mapEditor.definingBoundary && !mapEditor.draggingCenter && !mapEditor.draggingTerritory) {
                mapEditor.selectedTerritory = clicked
                if (clicked != null) {
                    mapEditor.draggingCenter = true
                    mapEditor.draggingTerritory = !mapCanvas.getCenterEllipse(clicked).contains(point)
                    mapEditor.selectedTerritory = clicked
                    mapEditor.startDrag(point)
                    mapCanvas.repaint()
                }
            }
        }
    }

    override fun mouseReleased(e: MouseEvent) {
        val mapCanvas = mapEditor.mapCanvas!!
        if (e.button == MouseEvent.BUTTON1 && mapCanvas.contains(e.point)) {
            // Double click: redefine boundaries
            val selectedTerritory = mapEditor.selectedTerritory!!
            if (!mapEditor.definingBoundary && selectedTerritory != null && e.clickCount > 1) {
                mapEditor.redefinePolygon()
            }
            if (mapEditor.draggingCenter || mapEditor.draggingTerritory) {
                mapEditor.endDrag()
            } else {
                var point = e.point
                point = mapCanvas.resolveZoom(point)
                val clicked = mapCanvas.getTerritoryAt(point)
                if (!mapEditor.definingBoundary) {
                    if (clicked == null) {
                        // No territory clicked; add new
                        mapEditor.selectedTerritory = Territory()
                        selectedTerritory!!.center.location = point
                        selectedTerritory!!.type =
                            (mapEditor.territoryTypeComboBox!!.selectedItem as TerritoryType)
                        if (mapEditor.continentComboBox!!.selectedItem is Continent) {
                            selectedTerritory!!.continent =
                                mapEditor.continentComboBox!!.selectedItem as Continent
                        }
                        mapEditor.board!!.territories.add(selectedTerritory)
                        if (e.clickCount == 1) {
                            // Single click:  define polygon
                            mapEditor.definingBoundary = true
                            mapCanvas.cursor = Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR)
                        }
                        mapCanvas.repaint()
                    }
                } else {
                    if (selectedTerritory != null) {
                        if (e.clickCount == 1) {
                            // Single click:  add point
                            selectedTerritory.shape.addPoint(point.x, point.y)
                        } else if (e.clickCount > 1) {
                            // Double click:  end shape
                            if (selectedTerritory.shape.npoints <= 2) {
                                selectedTerritory.setDefaultShape()
                            }
                            mapCanvas.repaint()
                            mapEditor.endBoundaryDefinition()
                        }
                        mapCanvas.repaint()
                    }
                }
            }
        }
    }

    override fun mouseMoved(e: MouseEvent) {
        mouseMovedOrDragged(e)
    }

    override fun mouseDragged(e: MouseEvent) {
        mouseMovedOrDragged(e)
    }

    fun mouseMovedOrDragged(e: MouseEvent) {
        var point = e.point
        point = mapEditor.mapCanvas!!.resolveZoom(point)
        val selectedTerritory = mapEditor.selectedTerritory!!
        if (selectedTerritory != null) {
            var repaint = false
            if (mapEditor.draggingCenter) {
                selectedTerritory.center.translate(
                    point.x - mapEditor.dragHandle.x,
                    point.y - mapEditor.dragHandle.y
                )
                repaint = true
            }
            if (mapEditor.draggingTerritory) {
                selectedTerritory.shape.translate(
                    point.x - mapEditor.dragHandle.x,
                    point.y - mapEditor.dragHandle.y
                )
                repaint = true
            }
            mapEditor.dragHandle.location = point
            if (repaint) {
                mapEditor.repaint()
            }
        }
    }

    override fun mouseExited(e: MouseEvent) {
        if (mapEditor.draggingCenter || mapEditor.draggingTerritory) {
            mapEditor.endDrag()
        }
    }
}