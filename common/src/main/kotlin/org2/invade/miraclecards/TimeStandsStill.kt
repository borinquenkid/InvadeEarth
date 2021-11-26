/*
 * EnemiesConvert.java
 *
 * Created on March 22, 2006, 9:37 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.thread.GameThread
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class TimeStandsStill(powerUpCost: Int, strength: Int) : WarCard(powerUpCost, "Time Stands Still"), AutomaticCard {
    override fun canPlay(board: Board): Boolean {
        return super.canPlay(board) && board.year > 1
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board, gameThread)) {
            return
        }
        board.year = board.year - 1
    }

    override val descriptionString: String
        get() = "Move the epoch marker back 1 space on the epoch chart."
}