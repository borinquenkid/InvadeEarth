/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.*
import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.model.Player
import org2.invade.model.TurnMode
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import org2.invade.thread.GameThread
import java.util.*

class CropsWither(powerUpCost: Int) : DeathCard(powerUpCost, "Crops Wither") {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.turnMode = TurnMode.CHOOSE_PLAYER
        val player = gameThread!!.take() as Player
        board.sendMessage(player.name + " experiences a famine")
        if (checkForBlock(board, gameThread)) {
            return
        }
        for (card in ArrayList(player.cards)) {
            if (card !is MagicCard) {
                player.cards.remove(card)
                card.getDeck()!!.discard(card)
            }
        }
    }

    override val descriptionString: String
        get() = ("Choose a player.  That player discards all of his or her cards, "
                + "except for relics.")
}