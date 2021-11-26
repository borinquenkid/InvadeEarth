/*
 * FreyasTearsOfGold.java
 *
 * Created on May 26, 2006, 1:32 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.thread.GameThread

class FreyasTearsOfGold(private val strength: Int) : MagicCard("Freya's Tears of Gold") {
    @Throws(EndGameException::class)
    override fun doAtTurnStart(board: Board, gameThread: GameThread) {
        board.currentPlayer.addEnergy(strength)
    }

    override val descriptionString: String
        get() = ("Gain " + strength + " additional faith token at"
                + " the start of each of your turns.")
}