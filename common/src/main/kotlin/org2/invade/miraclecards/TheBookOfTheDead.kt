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

class TheBookOfTheDead : MagicCard("The Book of the Dead") {
    @Throws(EndGameException::class)
    override fun doAtTurnStart(board: Board, gameThread: GameThread) {
        board!!.sendMessage("Use The Book of the Dead (+4 faith, -2 armies)?")
        board.turnMode = TurnMode.CHOOSE_YES_NO
        val choice = gameThread!!.take() as SpecialMove
        if (choice == SpecialMove.YES) {
            board.sendMessage(board.currentPlayer.toString() + " activates The Book of the Dead")
            board.currentPlayer.addEnergy(4)
            board.currentPlayer.reinforcements!!.addRegularUnits(-2)
        }
    }

    override val descriptionString: String
        get() = ("Gain 4 faith tokens once each turn if you choose to raise "
                + "2 fewer armies at the start of each of your turns.")
}