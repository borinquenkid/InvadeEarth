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
import org2.invade.model.CommonBoardEvents
import org2.invade.rules.GodstormRules
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class TheGodsForsakeUs(powerUpCost: Int) : DeathCard(powerUpCost, "The Gods Forsake Us") {
    override fun canPlay(board: Board): Boolean {
        if (!super.canPlay(board)) {
            return false
        }
        for (territory in board.territories) {
            if (!territory.force.specialUnits.contains(GodstormRules.TEMPLE)
                && !territory.isPlague
            ) {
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
                    !territory!!.force.specialUnits.contains(GodstormRules.TEMPLE),
                    "Choose a territory without a temple"
                )
                verify(
                    !territory.isPlague,
                    "Choose a territory free of the plague"
                )
            }
        }
        val territory = gameThread.take() as Territory
        board.moveVerifier = board.rules.moveVerifier
        board.sendMessage("Plague strikes " + territory.name)
        if (checkForBlock(board, gameThread)) {
            return
        }
        territory.isPlague = true
        CommonBoardEvents.sufferPlague(board, territory)
    }

    override val descriptionString: String
        get() = ("Choose a territory that doesn't contain a temple or a plague "
                + "marker.  Place the extra plague marker in that territory.  "
                + "(Halve the number of armies, rounded down, and banish all "
                + "gods in that territory immediately.)")
}