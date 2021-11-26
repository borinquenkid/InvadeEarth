/*
 * ForcePlayMagicCards.java
 *
 * Created on March 28, 2006, 3:15 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.thread.GameThread
import java.util.*

class ForcePlayMagicCards : RuleCard() {
    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
        for (player in board!!.players) {
            for (card in ArrayList(player.cards)) {
                if (card is MagicCard
                    && !board.cardsInPlay.contains(card)
                    && card.canPlay(board)
                ) {
                    card.play(board, gameThread)
                }
            }
        }
    }

    override fun getName(hidden: Boolean, inPlay: Boolean): String {
        return "Play all Magic Cards"
    }
}