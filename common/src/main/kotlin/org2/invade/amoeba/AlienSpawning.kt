/*
 * AlienSpawning.java
 *
 * Created on March 14, 2006, 11:41 AM
 *
 */
package org2.invade.amoeba

import org2.invade.*
import org2.invade.model.Board
import org2.invade.rules.AmoebaRules

class AlienSpawning : AbstractAmoebaCard("Alien Spawning") {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.sendMessage("Amoebae undergo mitosis")
        for (territory in board.getTerritoriesOwned(AmoebaRules.ALIENS)) {
            territory.force.setRegularUnits(territory.force.getRegularUnits() * 2)
        }
    }

}