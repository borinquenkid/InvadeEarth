/*
 * SkyCard.java
 *
 * Created on March 22, 2006, 9:34 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.thread.GameThread
import org2.invade.model.TurnMode
import org2.invade.rules.GodstormRules

abstract class MagicCard(name: String?) : AbstractMiracleCard(GodstormRules.MAGIC, 0, name) {
    private var currentTurn = -1
    override val whenString: String
        get() = "Play immediately."

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (!board.cardsInPlay.contains(this)) {
            setPlayer(board.currentPlayer)
            board.cardsInPlay.add(this)
        }
    }

    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
        super.checkForAction(board, gameThread)
        if (board.turnMode == TurnMode.TURN_START && currentTurn != board.year && getPlayer() === board.currentPlayer) {
            currentTurn = board.year
            doAtTurnStart(board, gameThread)
            board.turnMode = TurnMode.TURN_START
        }
    }

    @Throws(EndGameException::class)
    open fun doAtTurnStart(board: Board, gameThread: GameThread) {
    }

    override fun canPlay(board: Board): Boolean {
        return super.canPlay(board) && board.currentPlayer.cards.contains(this)
    }

    override val name: String
        get() {
            val result = super.name
            return "$result (${getPlayer()})"
        }
}