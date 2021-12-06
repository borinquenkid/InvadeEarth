/*
 * AliensCatchACold.java
 *
 * Created on March 14, 2006, 11:43 AM
 *
 */
package org2.invade.amoeba

import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.model.PlayableDeck
import org2.invade.rules.AmoebaRules
import org2.invade.thread.GameThread

class AliensCatchACold : AbstractAmoebaCard("Aliens Catch a Cold") {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.sendMessage("All amoebae are destroyed")
        for (territory in board.getTerritoriesOwned(AmoebaRules.ALIENS)) {
            territory.force.clear()
            territory.update()
        }
    }


}