package org2.invade.actions

import org.invade.*
import org2.invade.gui.InvadeEarth
import org2.invade.model.SpecialMove
import org2.invade.model.TurnMode
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent

class MouseClickListener(val invadeEarth: InvadeEarth) :  MouseAdapter() {

    override fun mousePressed(e: MouseEvent) {
        //uncomment this if you want to be able to click when the the cards panel is displayed
        if (e.button == MouseEvent.BUTTON1 //if( (invadeEarth.tabbedPane.getSelectedComponent() == invadeEarth.gamePanel)
            //  && (e.getButton() == MouseEvent.BUTTON1)
            && invadeEarth.mapCanvas.contains(e.point)
            && invadeEarth.allowGUI()
        ) {
            if (invadeEarth.tabbedPane.selectedComponent !== invadeEarth.gamePanel) {
                invadeEarth.tabbedPane.selectedComponent = invadeEarth.gamePanel
            }
            if (invadeEarth.board!!.equalsTurnMode(TurnMode.BATTLE_RESULTS.name)) {
                invadeEarth.put(SpecialMove.ACKNOWLEDGE)
                return
            } else if (invadeEarth.board!!.equalsTurnMode(TurnMode.CHOOSE_DESTROYED.name)
                || invadeEarth.board!!.equalsTurnMode(TurnMode.DECLARE_ATTACK_FORCE.name)
                || invadeEarth.board!!.equalsTurnMode(TurnMode.DECLARE_DEFENSE_FORCE.name)
            ) {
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
            if (invadeEarth.board!!.equalsTurnMode(TurnMode.REINFORCEMENTS.name)
                || invadeEarth.board!!.equalsTurnMode(TurnMode.EVEN_REINFORCEMENTS.name)
            ) {
                invadeEarth.setSelectedTerritory(clicked)
                invadeEarth.mapCanvas.repaint()
                invadeEarth.put(ForcePlacement(clicked, invadeEarth.reinforcementsPanel.selected))
            } else if (invadeEarth.board!!.equalsTurnMode(TurnMode.COMPLETE_FREE_MOVE.name)) {
                if (clicked === invadeEarth.board!!.attackingTerritory) {
                    invadeEarth.put(Force())
                } else if (clicked === invadeEarth.board!!.defendingTerritory) {
                    invadeEarth.put(invadeEarth.forcePanel.selected)
                }
            } else if (invadeEarth.board!!.equalsTurnMode(TurnMode.DECLARE_INVASIONS.name)) {
                if (clicked.owner === invadeEarth.board!!.currentPlayer) {
                    invadeEarth.setSelectedTerritory(clicked)
                    invadeEarth.mapCanvas.repaint()
                } else {
                    invadeEarth.setSelectedTerritory2(clicked)
                    invadeEarth.mapCanvas.repaint()
                }
                if (invadeEarth.getSelectedTerritory() != null && invadeEarth.getSelectedTerritory2() != null) {
                    invadeEarth.put(TerritoryDuple(invadeEarth.getSelectedTerritory(), invadeEarth.getSelectedTerritory2()))
                }
            } else if (invadeEarth.board!!.equalsTurnMode(TurnMode.DECLARE_FREE_MOVES.name)) {
                if (clicked.owner === invadeEarth.board!!.currentPlayer) {
                    if (invadeEarth.getSelectedTerritory() == null) {
                        invadeEarth.setSelectedTerritory(clicked)
                        invadeEarth.mapCanvas.repaint()
                    } else {
                        invadeEarth.setSelectedTerritory2(clicked)
                        invadeEarth.mapCanvas.repaint()
                    }
                    if (invadeEarth.getSelectedTerritory() != null && invadeEarth.getSelectedTerritory2() != null && invadeEarth.getSelectedTerritory() !== invadeEarth.getSelectedTerritory2()) {
                        invadeEarth.put(TerritoryDuple(invadeEarth.getSelectedTerritory(), invadeEarth.getSelectedTerritory2()))
                    }
                }
            } else if (invadeEarth.board!!.equalsTurnMode(TurnMode.CHOOSE_TERRITORY.name)
                || invadeEarth.board!!.equalsTurnMode(TurnMode.CLAIM_TERRITORIES.name)
                || invadeEarth.board!!.equalsTurnMode(TurnMode.DESTROY_A_REGULAR_UNIT.name)
            ) {
                if (clicked != null) {
                    invadeEarth.setSelectedTerritory(clicked)
                    invadeEarth.mapCanvas.repaint()
                    invadeEarth.put(clicked)
                    if (clicked.owner === invadeEarth.board!!.currentPlayer
                        && invadeEarth.board!!.equalsTurnMode(TurnMode.CLAIM_TERRITORIES.name)
                    ) {
                        SoundDriver.play("tsshh.wav")
                    } else if (invadeEarth.board!!.equalsTurnMode(TurnMode.CLAIM_TERRITORIES.name)) {
                        SoundDriver.play("tss.wav")
                    }
                }
            } else if (invadeEarth.board!!.equalsTurnMode(TurnMode.CHOOSE_PLAYER.name)) {
                if (clicked.owner != null && clicked.owner !== Player.NEUTRAL) {
                    invadeEarth.put(clicked.owner)
                }
            }
        }
    }
}