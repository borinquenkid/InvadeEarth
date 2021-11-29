/*
 * DrawEachTurn.java
 *
 * Created on March 28, 2006, 2:53 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.*
import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.model.SpecialMove
import org2.invade.model.TurnMode
import org2.invade.thread.GameThread

class TheTreeOfLife : MagicCard("The Tree of Life") {
    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
        while (board.turnMode == TurnMode.BATTLE_RESULTS && player === board.defendingTerritory!!.owner && board.defendingTerritory!!.numberToDestroy > 0 && player!!.energy > 0) {
            val current = board.currentPlayer
            board.currentPlayer = player
            board.sendMessage("Use The Tree of Life (-1 faith instead of losing a defending army)?")
            board.turnMode = TurnMode.CHOOSE_YES_NO
            val choice = gameThread.take() as SpecialMove
            board.currentPlayer = current
            board.turnMode = TurnMode.BATTLE_RESULTS
            if (choice == SpecialMove.YES) {
                board.sendMessage(player.toString() + " activates The Tree of Life")
                board.defendingTerritory!!.numberToDestroy = board.defendingTerritory!!.numberToDestroy - 1
                player!!.addEnergy(-1)
            } else {
                break
            }
        }
    }

    override val descriptionString: String
        get() = "Sacrifice 1 faith token instead of losing a defending army."
}