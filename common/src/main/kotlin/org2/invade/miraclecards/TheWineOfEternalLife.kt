/*
 * TheWineOfEternalLife.java
 *
 * Created on May 26, 2006, 1:32 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.thread.GameThread

class TheWineOfEternalLife(private val strength: Int) : MagicCard("The Wine of Eternal Life") {
    @Throws(EndGameException::class)
    override fun doAtTurnStart(board: Board, gameThread: GameThread) {
        board!!.currentPlayer.reinforcements!!.addRegularUnits(strength)
    }

    override val descriptionString: String
        get() = ("Gain " + strength + " additional army at"
                + " the start of each of your turns.")
}