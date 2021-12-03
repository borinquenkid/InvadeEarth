package org2.invade.gui

import org2.invade.model.*
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent

internal class ClickListener(private val invadeEarth: InvadeEarth) : MouseAdapter() {
    override fun mousePressed(e: MouseEvent) {
        //uncomment this if you want to be able to click when the the cards panel is displayed
        if (e.button == MouseEvent.BUTTON1 //if( (tabbedPane.getSelectedComponent() == gamePanel)
            //  && (e.getButton() == MouseEvent.BUTTON1)
            && invadeEarth.mapCanvas.contains(e.point)
            && invadeEarth.allowGUI()
        ) {
            if (invadeEarth.tabbedPane.selectedComponent !== invadeEarth.gamePanel) {
                invadeEarth.tabbedPane.selectedComponent = invadeEarth.gamePanel
            }
            if (invadeEarth.board.turnMode == TurnMode.BATTLE_RESULTS) {
                invadeEarth.put(SpecialMove.ACKNOWLEDGE)
                return
            } else if (invadeEarth.board.turnMode == TurnMode.CHOOSE_DESTROYED || invadeEarth.board.turnMode == TurnMode.DECLARE_ATTACK_FORCE || invadeEarth.board.turnMode == TurnMode.DECLARE_DEFENSE_FORCE) {
                invadeEarth.put(invadeEarth.forcePanel.selected)
                return
            }
            var point = e.point
            point = invadeEarth.mapCanvas.resolveZoom(point)
            val clicked = invadeEarth.mapCanvas.getTerritoryAt(point)
            if (clicked == null) {
                invadeEarth.clearSelection()
                invadeEarth.mapCanvas.repaint()
                return
            }
            if (invadeEarth.board.turnMode == TurnMode.REINFORCEMENTS || invadeEarth.board.turnMode == TurnMode.EVEN_REINFORCEMENTS) {
                invadeEarth.selectedTerritory = clicked
                invadeEarth.mapCanvas.repaint()
                invadeEarth.put(ForcePlacement(clicked, invadeEarth.reinforcementsPanel.selected))
            } else if (invadeEarth.board.turnMode == TurnMode.COMPLETE_FREE_MOVE) {
                if (clicked == invadeEarth.board.attackingTerritory) {
                    invadeEarth.put(Force())
                } else if (clicked == invadeEarth.board.defendingTerritory) {
                    invadeEarth.put(invadeEarth.forcePanel.selected)
                }
            } else if (invadeEarth.board.turnMode == TurnMode.DECLARE_INVASIONS) {
                if (clicked.owner === invadeEarth.board.currentPlayer) {
                    invadeEarth.selectedTerritory = clicked
                    invadeEarth.mapCanvas.repaint()
                } else {
                    invadeEarth.selectedTerritory2 = clicked
                    invadeEarth.mapCanvas.repaint()
                }
                if (invadeEarth.selectedTerritory != null && invadeEarth.selectedTerritory2 != null) {
                    invadeEarth.put(TerritoryDuple(invadeEarth.selectedTerritory, invadeEarth.selectedTerritory2))
                }
            } else if (invadeEarth.board.turnMode == TurnMode.DECLARE_FREE_MOVES) {
                if (clicked.owner === invadeEarth.board.currentPlayer) {
                    if (invadeEarth.selectedTerritory == null) {
                        invadeEarth.selectedTerritory = clicked
                        invadeEarth.mapCanvas.repaint()
                    } else {
                        invadeEarth.selectedTerritory2 = clicked
                        invadeEarth.mapCanvas.repaint()
                    }
                    if (invadeEarth.selectedTerritory != null && invadeEarth.selectedTerritory2 != null && invadeEarth.selectedTerritory != invadeEarth.selectedTerritory2) {
                        invadeEarth.put(TerritoryDuple(invadeEarth.selectedTerritory, invadeEarth.selectedTerritory2))
                    }
                }
            } else if (invadeEarth.board.turnMode == TurnMode.CHOOSE_TERRITORY || invadeEarth.board.turnMode == TurnMode.CLAIM_TERRITORIES || invadeEarth.board.turnMode == TurnMode.DESTROY_A_REGULAR_UNIT) {
                if (clicked != null) {
                    invadeEarth.selectedTerritory = clicked
                    invadeEarth.mapCanvas.repaint()
                    invadeEarth.put(clicked)
                    if (clicked.owner === invadeEarth.board.currentPlayer && invadeEarth.board.turnMode == TurnMode.CLAIM_TERRITORIES) {
                        SoundDriver.play("tsshh.wav")
                    } else if (invadeEarth.board.turnMode == TurnMode.CLAIM_TERRITORIES) {
                        SoundDriver.play("tss.wav")
                    }
                }
            } else if (invadeEarth.board.turnMode == TurnMode.CHOOSE_PLAYER) {
                if (clicked.owner != null && clicked.owner !== Player.NEUTRAL) {
                    invadeEarth.put(clicked.owner)
                }
            }
        }
    }
}