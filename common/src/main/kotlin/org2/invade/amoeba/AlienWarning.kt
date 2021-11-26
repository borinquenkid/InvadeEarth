/*
 * AlienWarning.java
 *
 * Created on March 14, 2006, 10:27 AM
 *
 */
package org2.invade.amoeba

import org2.invade.model.Board
import org2.invade.model.CommonBoardEvents
import org2.invade.model.EndGameException
import org2.invade.thread.GameThread

class AlienWarning(private val units: Int) : AbstractAmoebaCard("Alien Warning") {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board.sendMessage("All players lose $units units")
        for (player in board.livingPlayers) {
            CommonBoardEvents.removeMODs(board, gameThread, player, units)
        }
    }
}