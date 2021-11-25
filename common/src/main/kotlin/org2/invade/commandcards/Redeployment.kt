/*
 * Redeployment.java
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
class Redeployment(requiredCommander: SpecialUnit?, powerUpCost: Int) :
    AbstractCommandCard(requiredCommander, powerUpCost, "Redeployment"), AutomaticCard {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board!!.turnMode == TurnMode.DECLARE_FREE_MOVES)
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.currentPlayer.freeMoves = board.currentPlayer.freeMoves + 1
    }

    override val descriptionString: String
        get() = "Take an extra free move this turn.  You may only take this " +
                "free move after you have finished attacking."
}