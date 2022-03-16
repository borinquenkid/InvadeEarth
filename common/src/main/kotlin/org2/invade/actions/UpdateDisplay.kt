package org2.invade.actions

import org.invade.Card
import org.invade.Force
import org2.invade.gui.InvadeEarth
import org2.invade.model.SpecialMove
import org2.invade.model.TurnMode

class UpdateDisplay(private val invadeEarth: InvadeEarth) {

    fun updateDisplay() {
        val playerInfoPanel1 = invadeEarth.playerInfoPanel
        val tabbedPane2 = invadeEarth.tabbedPane
        val playerPanel1 = invadeEarth.playerPanel
        val globalPanel1 = invadeEarth.globalPanel
        val mapCanvas2 = invadeEarth.mapCanvas
        val forcePanel1 = invadeEarth.forcePanel
        val endMoves1 = invadeEarth.endMoves
        val useDefaultBattleLossesItem1 = invadeEarth.useDefaultBattleLossesItem
        val useDefaultDefenseItem1 = invadeEarth.useDefaultDefenseItem
        val purchasedForcePanel1 = invadeEarth.purchasedForcePanel
        val reinforcementsPanel1 = invadeEarth.reinforcementsPanel
        val acknowledgePanel1 = invadeEarth.acknowledgePanel
        val bidField1 = invadeEarth.bidField
        val bidPlayerList1 = invadeEarth.bidPlayerList
        val bidTurnOrderPanel1 = invadeEarth.bidTurnOrderPanel
        val buyUnitComboBox1 = invadeEarth.buyUnitComboBox
        val cardsPanel1 = invadeEarth.cardsPanel
        val decksList1 = invadeEarth.decksList
        val attackerDicePanel1 = invadeEarth.attackerDicePanel
        val useDefaultAttackItem1 = invadeEarth.useDefaultAttackItem
        val yearLabel1 = invadeEarth.yearLabel
        val playerCardsComboBox1 = invadeEarth.playerCardsComboBox
        val choosePlayerComboBox1 = invadeEarth.choosePlayerComboBox
        val debugDialog1 = invadeEarth.debugDialog
        val board1 = invadeEarth.board
        val playerInfoTextPane1 = invadeEarth.playerInfoTextPane
        val waitingPanel1 = invadeEarth.waitingPanel
        val defenderDicePanel1 = invadeEarth.defenderDicePanel
        val drawCardPanel1 = invadeEarth.drawCardPanel
        val chooseTurnOrderPanel1 = invadeEarth.chooseTurnOrderPanel
        val doneDrawingCardsButton1 = invadeEarth.doneDrawingCardsButton
        val placeReinforcementsPanel1 = invadeEarth.placeReinforcementsPanel
        val declareMovesPanel1 = invadeEarth.declareMovesPanel
        val skipAcknowledgeInvasionEnemyItem1 = invadeEarth.skipAcknowledgeInvasionEnemyItem
        val battleResultsPanel1 = invadeEarth.battleResultsPanel
        val dismissButton1 = invadeEarth.dismissButton
        val skipAcknowledgeInvasionSelfItem1 = invadeEarth.skipAcknowledgeInvasionSelfItem
        val gamePanel = invadeEarth.gamePanel
        val chooseForcePanel = invadeEarth.chooseForcePanel

        if (debugDialog1.isVisible) {
            debugDialog1.refresh()
        }



        board1?.let { safeBoard ->
            safeBoard.currentPlayer?.let { currentPlayer ->
                globalPanel1.isVisible = true
                playerPanel1.isVisible = true
                tabbedPane2.isVisible = true

                if (tabbedPane2.tabCount < 2) {
                    tabbedPane2.removeAll()
                    tabbedPane2.insertTab("Game", null, gamePanel, null, 0)
                    tabbedPane2.insertTab("Cards", null, cardsPanel1, null, 1)
                }
                playerInfoPanel1.isVisible = true
                playerPanel1.setPlayer(
                    safeBoard.rules.currencyName,
                    currentPlayer
                )

                if (safeBoard.year == 0) {
                    yearLabel1.text = "Prologue"
                } else {
                    yearLabel1.text = (safeBoard.rules.turnName
                            + " " + safeBoard.year)
                }
                invadeEarth.populatePlayerComboBox(playerCardsComboBox1)
                invadeEarth.populatePlayerComboBox(choosePlayerComboBox1)

                //update the playerInfoPanel
                invadeEarth.updatePlayerInfoTextPane(playerInfoTextPane1)
                cardsPanel1.isEnabled = (invadeEarth.allowGUI()
                        && !safeBoard.equalsTurnMode(TurnMode.BUY_CARDS.name))
                invadeEarth.checkForAgentMove()

                // Highlight invasion, in case it was not declared by local GUI
                if (
                    safeBoard.equalsTurnMode(TurnMode.DECLARE_ATTACK_FORCE.name)
                    || safeBoard.equalsTurnMode(TurnMode.DECLARE_DEFENSE_FORCE.name)
                    || safeBoard.equalsTurnMode(TurnMode.BATTLE_RESULTS.name)
                    || safeBoard.equalsTurnMode(TurnMode.COMPLETE_FREE_MOVE.name)
                    || safeBoard.equalsTurnMode(TurnMode.ACKNOWLEDGE_INVASION.name)
                ) {
                    invadeEarth.setSelectedTerritory(safeBoard.attackingTerritory)
                    invadeEarth.setSelectedTerritory2(safeBoard.defendingTerritory)
                }
                if (!invadeEarth.allowGUI()) {
                    tabbedPane2.remove(cardsPanel1)
                    tabbedPane2.selectedComponent = gamePanel
                }
                if (!invadeEarth.allowGUI() && !(safeBoard.equalsTurnMode(TurnMode.GAME_OVER.name)
                            || safeBoard.equalsTurnMode(TurnMode.BATTLE_RESULTS.name)
                            )
                ) {

                    invadeEarth.showCard(waitingPanel1)
                } else if (tabbedPane2.selectedComponent === cardsPanel1) {
                    invadeEarth.updateCardsDisplay()
                } else {
                    if (safeBoard.equalsTurnMode(TurnMode.BID.name)) {

                        invadeEarth.showCard(bidTurnOrderPanel1)
                        invadeEarth.clearSelection()

                        invadeEarth.populatePlayerList(bidPlayerList1, true)

                        bidField1.text = ""
                    } else if (safeBoard.equalsTurnMode(TurnMode.CHOOSE_ORDER.name)) {

                        invadeEarth.showCard(chooseTurnOrderPanel1)
                        invadeEarth.clearSelection()
                        invadeEarth.populatePlayerList(invadeEarth.chooseTurnPlayerList, true)
                        invadeEarth.populateChooseTurnComboBox()
                    } else if (safeBoard.equalsTurnMode(TurnMode.BUY_UNITS.name)) {
                        invadeEarth.showCard(invadeEarth.buyUnitsPanel)

                        purchasedForcePanel1.available = currentPlayer.reinforcements
                        purchasedForcePanel1.isEnabled = false
                        invadeEarth.populateBuyUnitComboBox()

                        if (buyUnitComboBox1.itemCount == 0) {
                            invadeEarth.autoMove(SpecialMove.END_MOVE)
                        }
                    } else {



                        if (safeBoard.equalsTurnMode(TurnMode.BUY_CARDS.name)) {
                            invadeEarth.showCard(drawCardPanel1)
                            tabbedPane2.remove(cardsPanel1)
                            doneDrawingCardsButton1.isVisible = true
                            invadeEarth.populateDrawCardList()
                            if (decksList1.model.size <= 0) {
                                invadeEarth.autoMove(SpecialMove.END_MOVE)
                            } else {
                                decksList1.requestFocusInWindow()
                            }
                        } else if (safeBoard.equalsTurnMode(TurnMode.DRAW_CARD.name)) {
                            invadeEarth.showCard(drawCardPanel1)
                            doneDrawingCardsButton1.isVisible = false
                            invadeEarth.populateDrawCardList()
                            if (decksList1.model.size <= 0) {
                                invadeEarth.autoMove(SpecialMove.END_MOVE)
                            } else {
                                decksList1.requestFocusInWindow()
                            }
                        } else {
                            if (safeBoard.equalsTurnMode(TurnMode.REINFORCEMENTS.name)) {
                                reinforcementsPanel1.title = "Reinforcements"
                                invadeEarth. showCard(placeReinforcementsPanel1)
                                invadeEarth.clearSelection()
                                val player = currentPlayer
                                reinforcementsPanel1.available = player.reinforcements
                            } else if (safeBoard.equalsTurnMode(TurnMode.EVEN_REINFORCEMENTS.name)) {
                                reinforcementsPanel1.available = currentPlayer.reinforcements
                                reinforcementsPanel1.selected =
                                    currentPlayer.reinforcements.getDefaultPlace(safeBoard.numberToPlace)
                                reinforcementsPanel1.title =
                                    "Place " + Math.min(safeBoard.numberToPlace, currentPlayer.reinforcements.size)
                                invadeEarth.showCard(placeReinforcementsPanel1)
                                invadeEarth.clearSelection()
                            } else {
                                if (safeBoard.equalsTurnMode(TurnMode.DECLARE_INVASIONS.name)) {
                                    invadeEarth.showCard(declareMovesPanel1)
                                    endMoves1.text = "End Invasions"
                                    if (safeBoard.attackingTerritory != null
                                        && safeBoard.attackingTerritory.owner !== currentPlayer
                                    ) {
                                        safeBoard.attackingTerritory = null
                                    }
                                    invadeEarth.setSelectedTerritory(safeBoard.attackingTerritory)
                                    invadeEarth.setSelectedTerritory2(safeBoard.defendingTerritory)
                                    if (invadeEarth.getSelectedTerritory2() != null
                                        && invadeEarth.getSelectedTerritory2()!!.owner === currentPlayer
                                    ) {
                                        invadeEarth.setSelectedTerritory(invadeEarth.getSelectedTerritory2())
                                        invadeEarth.setSelectedTerritory2(null)
                                    }
                                } else if (safeBoard.equalsTurnMode(TurnMode.ACKNOWLEDGE_INVASION.name)
                                    || safeBoard.equalsTurnMode(TurnMode.ACKNOWLEDGE_GAME_OVER.name)
                                    || safeBoard.equalsTurnMode(TurnMode.ACKNOWLEDGE_EACH_PLAYER.name)
                                ) {

                                    invadeEarth.showCard(acknowledgePanel1)
                                    if (safeBoard.equalsTurnMode(TurnMode.ACKNOWLEDGE_INVASION.name)) {
                                        if (safeBoard.defendingTerritory.owner
                                            === currentPlayer
                                        ) {

                                            if (skipAcknowledgeInvasionSelfItem1.isSelected) {
                                                invadeEarth.autoMove(SpecialMove.ACKNOWLEDGE)
                                            }
                                        } else {

                                            if (skipAcknowledgeInvasionEnemyItem1.isSelected) {
                                                invadeEarth.autoMove(SpecialMove.ACKNOWLEDGE)
                                            }
                                        }
                                    } else if (safeBoard.equalsTurnMode(TurnMode.ACKNOWLEDGE_GAME_OVER.name) && invadeEarth.autoEndGameItem.isSelected) {
                                        var use: Card? = null
                                        for (card in currentPlayer.cards) {
                                            if (card.canPlay(board1)) {
                                                use = card
                                            }
                                        }
                                        if (use != null) {
                                            invadeEarth.autoMove(use)
                                        } else {
                                            invadeEarth.autoMove(SpecialMove.ACKNOWLEDGE)
                                        }
                                    }
                                } else {

                                    if (safeBoard.equalsTurnMode(TurnMode.DECLARE_ATTACK_FORCE.name)) {
                                        forcePanel1.title = "Attack Force"
                                        invadeEarth.showCard(chooseForcePanel)
                                        forcePanel1.available = safeBoard.attackingTerritory.force
                                        forcePanel1.selected =
                                            safeBoard.attackingTerritory.force.getDefaultAttack(safeBoard.rules)

                                        if (useDefaultAttackItem1.isSelected) {
                                            invadeEarth.autoMove(forcePanel1.selected)
                                        }
                                    } else if (safeBoard.equalsTurnMode(TurnMode.DECLARE_DEFENSE_FORCE.name)) {
                                        if (safeBoard.defendingTerritory.force.mobileIndependentSize == 0) {
                                            invadeEarth.autoMove(safeBoard.defendingTerritory.force)
                                        } else {
                                            forcePanel1.title = "Defense Force"
                                            invadeEarth.showCard(chooseForcePanel)
                                            forcePanel1.available = safeBoard.defendingTerritory.force
                                            forcePanel1.selected =
                                                safeBoard.defendingTerritory.force.getDefaultDefense(safeBoard.rules)

                                            if (useDefaultDefenseItem1.isSelected) {
                                                invadeEarth.autoMove(forcePanel1.selected)
                                            }
                                        }
                                    } else if (safeBoard.equalsTurnMode(TurnMode.BATTLE_RESULTS.name)) {

                                        invadeEarth.showCard(battleResultsPanel1)

                                        attackerDicePanel1.dice = safeBoard.attackerDice

                                        defenderDicePanel1.dice = safeBoard.defenderDice

                                        dismissButton1.isEnabled = invadeEarth.allowGUI()
                                        if (invadeEarth.skipDiceItem.isSelected) {
                                            invadeEarth.autoMove(SpecialMove.ACKNOWLEDGE)
                                        }
                                    } else if (safeBoard.equalsTurnMode(TurnMode.CHOOSE_DESTROYED.name)) {
                                        val removeFrom = safeBoard.damagedTerritory
                                        if (removeFrom != null) {
                                            val available = removeFrom.force.mobileIndependentForce
                                            if (removeFrom.force.mobileIndependentSize <= removeFrom.numberToDestroy) {
                                                // All units must be killed; do it automatically
                                                invadeEarth.autoMove(available.mobileIndependentForce)
                                            } else if (available.specialUnits.size == 0) {
                                                /* Only regular units; automatically kill them
                                               * to save the user the trouble of clicking "Accept" */
                                                val destroy = Force()
                                                destroy.regularUnits = removeFrom.numberToDestroy
                                                invadeEarth.autoMove(destroy)
                                            } else {
                                                invadeEarth.clearSelection()
                                                invadeEarth.setSelectedTerritory(removeFrom)
                                                forcePanel1.title = "Destroy " + removeFrom.numberToDestroy
                                                invadeEarth.showCard(chooseForcePanel)
                                                forcePanel1.available = available
                                                val defaultForce =
                                                    removeFrom.force.getDefaultDestroyed(removeFrom.numberToDestroy)
                                                forcePanel1.selected = defaultForce

                                                if (useDefaultBattleLossesItem1.isSelected && defaultForce.specialUnits.isEmpty()) {
                                                    invadeEarth.autoMove(defaultForce)
                                                }
                                            }
                                        } else {
                                            // Nothing to destroy!
                                            invadeEarth.autoMove(Force())
                                        }
                                    } else if (safeBoard.equalsTurnMode(TurnMode.DECLARE_FREE_MOVES.name)) {
                                        invadeEarth.showCard(declareMovesPanel1)
                                        invadeEarth.clearSelection()
                                        endMoves1.text = "End Turn"
                                    } else if (safeBoard.equalsTurnMode(TurnMode.COMPLETE_FREE_MOVE.name)) {
                                        forcePanel1.title = "Free Move"
                                        invadeEarth.showCard(chooseForcePanel)
                                        forcePanel1.available = safeBoard.attackingTerritory.force.mobileForce
                                        forcePanel1.selected = safeBoard.attackingTerritory.force.defaultFreeMove
                                    } else if (safeBoard.equalsTurnMode(TurnMode.CHOOSE_TERRITORY.name)
                                        || safeBoard.equalsTurnMode(TurnMode.DESTROY_A_REGULAR_UNIT.name)
                                        || safeBoard.equalsTurnMode(TurnMode.CLAIM_TERRITORIES.name)
                                    ) {
                                        invadeEarth.showCard(invadeEarth.blankPanel)

                                        //Dan Goggins commented this out.....personally, i dont think a territory should be unhighlighted
                                        //in this section of the game
                                        //clearSelection();
                                    } else if (safeBoard.equalsTurnMode(TurnMode.CHOOSE_COMMANDER.name)) {
                                        invadeEarth. setSelectedTerritory(safeBoard.defendingTerritory)
                                        forcePanel1.title = "Select a unit"
                                        invadeEarth.showCard(chooseForcePanel)
                                        forcePanel1.available = invadeEarth.getSelectedTerritory()!!.force
                                        forcePanel1.selected = Force()
                                    } else if (safeBoard.equalsTurnMode(TurnMode.CHOOSE_PLAYER.name)) {
                                        invadeEarth.showCard(invadeEarth.choosePlayerPanel)
                                        invadeEarth.clearSelection()
                                    } else if (safeBoard.equalsTurnMode(TurnMode.CHOOSE_YES_NO.name)) {
                                        invadeEarth.showCard(invadeEarth.yesNoPanel)
                                        invadeEarth.clearSelection()
                                    } else if (safeBoard.equalsTurnMode(TurnMode.GAME_OVER.name)) {
                                        invadeEarth.showCard(invadeEarth.gameOverPanel)
                                        invadeEarth.clearSelection()
                                    } else if (safeBoard.equalsTurnMode(TurnMode.FORCE_PLAY_CARD.name)) {
                                        tabbedPane2.remove(gamePanel)
                                        tabbedPane2.selectedComponent = cardsPanel1
                                    }
                                }
                            }
                        }
                    }
                }
                if (mapCanvas2.isScrollToHighlighted && !mapCanvas2.highlighted.isEmpty()) {
                    val rectangle = mapCanvas2.highlighted[mapCanvas2.highlighted.size - 1]
                        .shape.bounds
                    rectangle.x *= mapCanvas2.zoomFactor.toInt()
                    rectangle.y *= mapCanvas2.zoomFactor.toInt()
                    rectangle.width *= mapCanvas2.zoomFactor.toInt()
                    rectangle.height *= mapCanvas2.zoomFactor.toInt()
                    mapCanvas2.scrollRectToVisible(rectangle)
                }
                invadeEarth.repaint()
            }
        } ?: run {
            mapCanvas2.repaint()
            globalPanel1.isVisible = false
            playerPanel1.isVisible = false
            tabbedPane2.isVisible = false
            playerInfoPanel1.isVisible = false
            invadeEarth.showCard(invadeEarth.blankPanel)
            return
        }
    }
}