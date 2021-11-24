/*
 * AlienWarning.java
 *
 * Created on March 14, 2006, 10:27 AM
 *
 */
package org2.invade.amoeba

import org2.invade.Board
import org2.invade.CommonBoardEvents
import org2.invade.EndGameException
import org2.invade.GameThread

class AlienWarning(private val units: Int) : AbstractAmoebaCard("Alien Warning") {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board.sendMessage("All players lose $units units")
        for (player in board.livingPlayers) {
            CommonBoardEvents.removeMODs(board, gameThread, player, units)
        }
    }
}