/*
 * ColonyInfluence.java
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
class ColonyInfluence(requiredCommander: SpecialUnit, powerUpCost: Int) :
    AbstractCommandCard(requiredCommander, powerUpCost, "Colony Influence ($requiredCommander)"), AutomaticCard {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board!!.turnMode == TurnMode.ACKNOWLEDGE_GAME_OVER)
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.currentPlayer.bonusPoints = board.currentPlayer.bonusPoints + 3
    }

    override val descriptionString: String
        get() = "If your " + requiredCommander + " is still alive, move " +
                "your score marker ahead 3 spaces."
}