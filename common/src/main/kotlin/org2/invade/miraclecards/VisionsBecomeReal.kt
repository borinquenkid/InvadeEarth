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
import java.util.*

class VisionsBecomeReal(powerUpCost: Int) : WarCard(powerUpCost, "Visions Become Real") {
    override fun canPlay(board: Board): Boolean {
        if (!super.canPlay(board)) {
            return false
        }
        for (player in board.livingPlayers) {
            if (player !== board.currentPlayer
                && !player.cards.isEmpty()
            ) {
                return true
            }
        }
        return false
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board.turnMode = TurnMode.CHOOSE_PLAYER
        board.moveVerifier = object : AbstractMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val player = move as Player?
                verify(
                    player !== board.currentPlayer,
                    "Choose a different player"
                )
                verify(
                    !player!!.cards.isEmpty(),
                    "Choose a player with cards"
                )
            }
        }
        val target = gameThread.take() as Player
        board.moveVerifier = board.rules.moveVerifier
        val myCards: List<Card> = ArrayList(board.currentPlayer.cards)
        board.currentPlayer.cards.clear()
        board.currentPlayer.cards.addAll(target.cards)
        board.turnMode = TurnMode.FORCE_PLAY_CARD
        board.moveVerifier = object : AbstractMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val card = move as Card?
                verify(
                    board.currentPlayer.cards.contains(card),
                    "You may not take that card"
                )
            }
        }
        val card = gameThread.take() as Card
        board.moveVerifier = board.rules.moveVerifier
        board.currentPlayer.cards.clear()
        board.currentPlayer.cards.addAll(myCards)
        board.sendMessage(
            board.currentPlayer.toString() + " takes a card from "
                    + target
        )
        if (checkForBlock(board, gameThread)) {
            return
        }
        target.cards.remove(card)
        board.currentPlayer.cards.add(card)
    }

    override val descriptionString: String
        get() = ("Look at another player's miracle cards in hand and take one "
                + "of those cards.")
}