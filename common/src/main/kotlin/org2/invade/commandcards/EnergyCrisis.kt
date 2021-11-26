/*
 * EnergyCrisis.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.model.SpecialUnit
import org2.invade.thread.GameThread

/**
 *
 * @author Jonathan Crosmer
 */
class EnergyCrisis(requiredCommander: SpecialUnit?, powerUpCost: Int) :
    AbstractCommandCard(requiredCommander, powerUpCost, "Energy Crisis"), AutomaticCard {
    override fun canPlay(board: Board): Boolean {
        return super.canPlay(board) && board!!.isBeforeFirstInvasion
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        for (player in board!!.livingPlayers) {
            if (player !== board.currentPlayer && player.energy > 0) {
                player.addEnergy(-1)
                board.currentPlayer.addEnergy(1)
            }
        }
    }

    override val descriptionString: String
        get() = "Collect one energy from each opponent."
}