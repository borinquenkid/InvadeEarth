/*
 * Terraforming.java
 *
 * Created on March 14, 2006, 10:14 AM
 *
 */
package org2.invade.amoeba

import org2.invade.*
import org2.invade.model.AbstractMoveVerifier
import org2.invade.model.Board
import org2.invade.rules.DefaultMoveVerifier

class Terraforming : AbstractAmoebaCard("Terraforming") {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        var exists = false
        for (territory in board.territories) {
            if (territory.isDevastated) {
                exists = true
            }
        }
        if (!exists) {
            return
        }
        board.sendMessage("Select a devastated territory")
        board.turnMode = TurnMode.CHOOSE_TERRITORY
        board.moveVerifier = object : AbstractMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val territory = move as Territory?
                DefaultMoveVerifier.verify(territory!!.isDevastated, "Select a devastated territory")
            }
        }
        val territory = gameThread.take() as Territory
        board.moveVerifier = board.rules.moveVerifier
        board.sendMessage(territory.name + " is restored")
        territory.setDevastated(false, board)
    }
}