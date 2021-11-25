/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.*
import org2.invade.model.AbstractMoveVerifier
import org2.invade.model.Board
import org2.invade.model.Card
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import java.util.ArrayList
import kotlin.Throws

class AShrineIsPlundered(powerUpCost: Int) : WarCard(powerUpCost, "A Shrine is Plundered") {
    override fun canPlay(board: Board): Boolean {
        if (!super.canPlay(board)) {
            return false
        }
        for (card in board!!.cardsInPlay) {
            if (card is MagicCard
                && card.player !== board.currentPlayer
            ) {
                return true
            }
        }
        return false
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        val myCards: List<Card> = ArrayList(board!!.currentPlayer.cards)
        board.currentPlayer.cards.clear()
        for (card in board.cardsInPlay) {
            if (card is MagicCard
                && card.player !== board.currentPlayer
            ) {
                board.currentPlayer.cards.add(card)
            }
        }
        board.turnMode = TurnMode.FORCE_PLAY_CARD
        board.moveVerifier = object : AbstractMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val card = move as Card?
                verify(
                    board!!.currentPlayer.cards.contains(card),
                    "You may not take that card"
                )
            }
        }
        val card = gameThread!!.take() as Card
        board.moveVerifier = board.rules.moveVerifier
        board.currentPlayer.cards.clear()
        board.currentPlayer.cards.addAll(myCards)
        board.sendMessage(board.currentPlayer.toString() + " steals " + card.toString())
        if (checkForBlock(board, gameThread)) {
            return
        }
        (card as MagicCard).player = board.currentPlayer
    }

    override val descriptionString: String
        get() = "Steal a relic from another player."
}