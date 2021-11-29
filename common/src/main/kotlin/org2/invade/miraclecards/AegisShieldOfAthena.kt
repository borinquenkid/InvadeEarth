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
import kotlin.Throws

class AegisShieldOfAthena : MagicCard("Aegis, Shield of Athena"), BlockMiracle {
    @Throws(EndGameException::class)
    override fun checkForBlock(board: Board, gameThread: GameThread): Boolean {
        val current = board.currentPlayer
        board.currentPlayer = player
        board.sendMessage("Use Aegis, Shield of Athena (block miracle effects)?")
        board.turnMode = TurnMode.CHOOSE_YES_NO
        val choice = gameThread.take() as SpecialMove
        board.currentPlayer = current
        if (choice == SpecialMove.YES) {
            board.sendMessage(player.toString() + " activates Aegis, Shield of Athena")
            board.cardsInPlay.remove(this)
            deck!!.discard(this)
            return true
        }
        return false
    }

    override val descriptionString: String
        get() = ("Discard Aegis, Shield of Athena to cancel the effects of any "
                + "miracle card just played.  Relics can't be cancelled.")
}