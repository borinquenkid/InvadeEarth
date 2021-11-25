/*
 * DecoysRevealed.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.*
import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.model.CommonBoardEvents

/**
 *
 * @author Jonathan Crosmer
 */
class DecoysRevealed(requiredCommander: SpecialUnit?, powerUpCost: Int) :
    AbstractCommandCard(requiredCommander, powerUpCost, "Decoys Revealed"), AutomaticCard {
    override fun canPlay(board: Board): Boolean {
        return super.canPlay(board) && board!!.isBeforeFirstInvasion
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        val commanders = Force()
        for (territory in board!!.territories) {
            if (territory.owner === board.currentPlayer) {
                commanders.specialUnits.addAll(
                    territory.force.mobileForce.specialUnits
                )
                territory.force.subtract(commanders)
            }
        }
        board.currentPlayer.reinforcements!!.add(commanders)
        CommonBoardEvents.placeReinforcements(board, gameThread)
        /* If a player empties a territory that previously held only commanders
         * and does not replace them immediately, he loses control of that
         * territory. */for (territory in board.territories) {
            territory.update()
        }
    }

    override val descriptionString: String
        get() = "Move any number of your commanders to any number of " +
                "territories you occupy."
}