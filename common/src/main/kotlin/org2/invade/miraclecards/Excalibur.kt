/*
 * Excalibur.java
 *
 * Created on May 26, 2006, 1:32 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.thread.GameThread

class Excalibur(private val strength: Int) : MagicCard("Excalibur") {
    @Throws(EndGameException::class)
    override fun doAtTurnStart(board: Board, gameThread: GameThread) {
        for (continent in board.continents) {
            var own = true
            for (territory in board.getContinent(continent)) {
                if (territory.owner !== board.currentPlayer) {
                    own = false
                }
            }
            if (own) {
                board.currentPlayer.reinforcements!!.addRegularUnits(strength)
            }
        }
    }

    override val descriptionString: String
        get() = ("Gain " + strength + " additional armies for each continent "
                + "you control at the start of each of your turns.")
}