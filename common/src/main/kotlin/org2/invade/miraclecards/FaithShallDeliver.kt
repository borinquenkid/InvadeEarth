/*
 * EnemiesConvert.java
 *
 * Created on March 22, 2006, 9:37 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.*
import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class FaithShallDeliver(powerUpCost: Int, private val strength: Int) : WarCard(powerUpCost, "Faith Shall Deliver"),
    AutomaticCard {
    override fun canPlay(board: Board): Boolean {
        if (!super.canPlay(board)) {
            return false
        }
        for (deck in board.decks) {
            if (deck.canDraw(board)) {
                return true
            }
        }
        return false
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board, gameThread)) {
            return
        }
        board.turnMode = TurnMode.DRAW_CARD
        val deck = gameThread.take() as PlayableDeck
        var i = 0
        while (i < strength && !deck.cards.isEmpty()) {
            board.currentPlayer.cards.add(deck.draw())
            ++i
        }
    }

    override val descriptionString: String
        get() = "Draw $strength cards from any miracle card deck."
}