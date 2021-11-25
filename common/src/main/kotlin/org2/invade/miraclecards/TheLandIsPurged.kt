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
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class TheLandIsPurged(powerUpCost: Int) : WarCard(powerUpCost, "The Land Is Purged") {
    override fun canPlay(board: Board): Boolean {
        if (!super.canPlay(board)) {
            return false
        }
        for (territory in board.territories) {
            if (territory.isPlague) {
                return true
            }
        }
        return false
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board.turnMode = TurnMode.CHOOSE_TERRITORY
        board.moveVerifier = object : AbstractMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val territory = move as Territory?
                verify(
                    territory!!.isPlague,
                    "Choose a territory afflicted by the plague"
                )
            }
        }
        val territory = gameThread.take() as Territory
        board.moveVerifier = board.rules.moveVerifier
        board.sendMessage(territory.name + " is purged")
        if (checkForBlock(board, gameThread)) {
            return
        }
        territory.isPlague = false
        territory.force.setRegularUnits(0)
        territory.update()
    }

    override val descriptionString: String
        get() = ("Choose a territory with a plague marker.  Destroy that "
                + "plague marker and any armies in its territory.")
}