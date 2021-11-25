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
import org2.invade.rules.GodstormRules
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class FireRainsDown(powerUpCost: Int) : DeathCard(powerUpCost, "Fire Rains Down") {
    override fun canPlay(board: Board): Boolean {
        if (!super.canPlay(board)) {
            return false
        }
        for (territory in board!!.territories) {
            if (territory.force.specialUnits.contains(GodstormRules.TEMPLE)) {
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
                    territory!!.force.specialUnits.contains(GodstormRules.TEMPLE),
                    "Choose a territory with a temple"
                )
            }
        }
        val territory = gameThread.take() as Territory
        board.moveVerifier = board.rules.moveVerifier
        board.sendMessage("Fire rains down upon " + territory.name)
        if (checkForBlock(board, gameThread)) {
            return
        }

        // Rain destruction!
        territory.force.specialUnits.remove(GodstormRules.TEMPLE)
        destroyOne(territory, board)
        for (adjacent in territory.adjacent) {
            destroyOne(adjacent, board)
        }
    }

    private fun destroyOne(territory: Territory, board: Board) {
        if (territory.force.getRegularUnits() > 0) {
            territory.force.addRegularUnits(-1)
            Heaven.getHeaven(board, territory.owner).addUnits(1)
            territory.update()
        }
    }

    override val descriptionString: String
        get() = ("Destroy a temple of your choice.  Destroy 1 army in the "
                + "temple's territory, as well as each adjacent territory.")
}