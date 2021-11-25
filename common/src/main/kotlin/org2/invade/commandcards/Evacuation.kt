/*
 * Evacuation.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.*
import org2.invade.model.AbstractMoveVerifier
import org2.invade.model.Board
import org2.invade.rules.DefaultMoveVerifier

/**
 *
 * @author Jonathan Crosmer
 */
class Evacuation(requiredCommander: SpecialUnit?, powerUpCost: Int) :
    AbstractCommandCard(requiredCommander, powerUpCost, "Evacuation") {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board!!.turnMode == TurnMode.ACKNOWLEDGE_INVASION && board.defendingTerritory!!.owner == board.currentPlayer && board.getTerritoriesOwned(
            board.currentPlayer
        ).size > 1)
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.turnMode = TurnMode.CHOOSE_TERRITORY
        board.moveVerifier = object : AbstractMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                (move as Territory?)?.let { territory ->
                    DefaultMoveVerifier.verifyIsFriendly(territory, board!!.currentPlayer)
                }
            }
        }
        val territory = gameThread!!.take() as Territory
        board.moveVerifier = board.rules.moveVerifier
        val force = board.defendingTerritory!!.force.mobileForce
        territory.force.add(force)
        board.defendingTerritory!!.force.subtract(force)
        board.defendingTerritory!!.update()
        territory.update()
        board.sendMessage(
            "Units in " + board.defendingTerritory!!.name
                    + " were evacuated to " + territory.name
        )
    }

    override val whenString: String
        get() = getOnInvadeYouString(null)
    override val descriptionString: String
        get() = "Move all units from the attacked territory to any territory " +
                "you occupy."
}