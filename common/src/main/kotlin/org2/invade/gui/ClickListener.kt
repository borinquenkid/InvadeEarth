package org2.invade.gui

import org2.invade.model.*
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent

internal class ClickListener(private val invadeEarth: InvadeEarth) : MouseAdapter() {
    override fun mousePressed(e: MouseEvent) {
        //uncomment this if you want to be able to click when the the cards panel is displayed
        val mapCanvas = invadeEarth.mapCanvas!!
        if (e.button == MouseEvent.BUTTON1 //if( (tabbedPane.getSelectedComponent() == gamePanel)
            //  && (e.getButton() == MouseEvent.BUTTON1)
            && mapCanvas.contains(e.point)
            && invadeEarth.allowGUI()
        ) {
            val tabbedPane = invadeEarth.tabbedPane!!
            if (tabbedPane.selectedComponent !== invadeEarth.gamePanel) {
                tabbedPane.selectedComponent = invadeEarth.gamePanel
            }
            val board = invadeEarth.board!!
            val forcePanel = invadeEarth.forcePanel!!
            if (board.turnMode == TurnMode.BATTLE_RESULTS) {
                invadeEarth.put(SpecialMove.ACKNOWLEDGE)
                return
            } else if (board.turnMode == TurnMode.CHOOSE_DESTROYED || board.turnMode == TurnMode.DECLARE_ATTACK_FORCE || board.turnMode == TurnMode.DECLARE_DEFENSE_FORCE) {
                invadeEarth.put(forcePanel.selected)
                return
            }
            var point = e.point
            point = mapCanvas.resolveZoom(point)
            val clicked = mapCanvas.getTerritoryAt(point)
            if (clicked == null) {
                invadeEarth.clearSelection()
                mapCanvas.repaint()
                return
            }
            if (board.turnMode == TurnMode.REINFORCEMENTS || board.turnMode == TurnMode.EVEN_REINFORCEMENTS) {
                invadeEarth.setSelectedTerritory(clicked)
                mapCanvas.repaint()
                invadeEarth.put(ForcePlacement(clicked, invadeEarth.reinforcementsPanel!!.selected))
            } else if (board.turnMode == TurnMode.COMPLETE_FREE_MOVE) {
                if (clicked == board.attackingTerritory) {
                    invadeEarth.put(Force())
                } else if (clicked == board.defendingTerritory) {
                    invadeEarth.put(forcePanel.selected)
                }
            } else if (board.turnMode == TurnMode.DECLARE_INVASIONS) {
                if (clicked.owner === board.currentPlayer) {
                    invadeEarth.setSelectedTerritory(clicked)
                    mapCanvas.repaint()
                } else {
                    invadeEarth.setSelectedTerritory2(clicked)
                    mapCanvas.repaint()
                }
                if (invadeEarth.getSelectedTerritory() != null && invadeEarth.getSelectedTerritory2() != null) {
                    invadeEarth.put(TerritoryDuple(invadeEarth.getSelectedTerritory(), invadeEarth.getSelectedTerritory2()))
                }
            } else if (board.turnMode == TurnMode.DECLARE_FREE_MOVES) {
                if (clicked.owner === board.currentPlayer) {
                    if (invadeEarth.getSelectedTerritory() == null) {
                        invadeEarth.setSelectedTerritory(clicked)
                        mapCanvas.repaint()
                    } else {
                        invadeEarth.setSelectedTerritory2(clicked)
                        mapCanvas.repaint()
                    }
                    if (invadeEarth.getSelectedTerritory() != null && invadeEarth.getSelectedTerritory2() != null && invadeEarth.getSelectedTerritory() != invadeEarth.getSelectedTerritory2()) {
                        invadeEarth.put(TerritoryDuple(invadeEarth.getSelectedTerritory(), invadeEarth.getSelectedTerritory2()))
                    }
                }
            } else if (board.turnMode == TurnMode.CHOOSE_TERRITORY || board.turnMode == TurnMode.CLAIM_TERRITORIES || board.turnMode == TurnMode.DESTROY_A_REGULAR_UNIT) {
                if (clicked != null) {
                    invadeEarth.setSelectedTerritory(clicked)
                    mapCanvas.repaint()
                    invadeEarth.put(clicked)
                    if (clicked.owner === board.currentPlayer && board.turnMode == TurnMode.CLAIM_TERRITORIES) {
                        SoundDriver.play("tsshh.wav")
                    } else if (board.turnMode == TurnMode.CLAIM_TERRITORIES) {
                        SoundDriver.play("tss.wav")
                    }
                }
            } else if (board.turnMode == TurnMode.CHOOSE_PLAYER) {
                if (clicked.owner != null && clicked.owner !== Player.NEUTRAL) {
                    invadeEarth.put(clicked.owner)
                }
            }
        }
    }
}