/*
 * MothershipSyphon.java
 *
 * Created on March 13, 2006, 4:00 PM
 *
 */
package org2.invade.amoeba

import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.thread.GameThread

class MothershipSyphon : AbstractAmoebaCard("Mothership Syphon") {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board.sendMessage("Each player loses one energy")
        for (player in board.livingPlayers) {
            if (player.energy > 0) {
                player.addEnergy(-1)
            }
        }
    }
}