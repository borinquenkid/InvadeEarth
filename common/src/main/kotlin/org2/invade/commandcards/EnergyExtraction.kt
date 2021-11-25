/*
 * EnergyExtraction.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.*
import org2.invade.model.AutomaticCard
import org2.invade.model.Board

/**
 *
 * @author Jonathan Crosmer
 */
class EnergyExtraction(requiredCommander: SpecialUnit?, powerUpCost: Int, private val territoryType: TerritoryType) :
    AbstractCommandCard(requiredCommander, powerUpCost, "Energy Extraction"), AutomaticCard {
    override fun canPlay(board: Board): Boolean {
        return super.canPlay(board) && board!!.isBeforeFirstInvasion
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.cardsInPlay.add(this)
    }

    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
        if (board!!.turnMode == TurnMode.DECLARE_FREE_MOVES) {
            var receiveEnergy = true
            for (territory in board.territories) {
                if (territory.type == territoryType && territory.owner !== board.currentPlayer) {
                    receiveEnergy = false
                }
            }
            if (receiveEnergy) {
                board.sendMessage("The energy extraction operation was successful")
                board.currentPlayer.addEnergy(7)
            }
            board.cardsInPlay.remove(this)
        }
    }

    override val descriptionString: String
        get() = ("If you occupy all the " + territoryType.noun.toLowerCase()
                + " territories at the end of this turn, collect 7 energy.")
}