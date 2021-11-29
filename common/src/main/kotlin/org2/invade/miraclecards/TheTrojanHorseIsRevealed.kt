/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.miraclecards.Heaven.Companion.getHeaven
import org2.invade.model.*
import org2.invade.rules.DefaultMoveVerifier
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import org2.invade.thread.GameThread

class TheTrojanHorseIsRevealed(powerUpCost: Int, private val strength: Int) :
    DeathCard(powerUpCost, "The Trojan Horse Is Revealed") {
    override fun canPlay(board: Board): Boolean {
        if (!super.canPlay(board)) {
            return false
        }
        for (territory in board.getTerritoriesHostileTo(board.currentPlayer, TerritoryType.LAND)) {
            if (territory.force.getRegularUnits() == 1
                && territory.force.specialUnits.isEmpty()
            ) {
                return true
            }
        }
        return false
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board.turnMode = TurnMode.CHOOSE_TERRITORY
        board.moveVerifier = object : DefaultMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val territory = move as Territory?
                verifyIsEnemy(territory!!, board.currentPlayer)
                verify(
                    territory.force.getRegularUnits() == 1
                            && territory.force.specialUnits.isEmpty(),
                    "Choose a territory with only one army"
                )
            }
        }
        val territory = gameThread.take() as Territory
        board.moveVerifier = board.rules.getMoveVerifier()
        val effect = board.random.nextInt(strength) + 1
        board.sendMessage(
            "The Trojan Horse is revealed in " + territory.name
                    + " (" + effect + ")"
        )
        if (checkForBlock(board, gameThread)) {
            return
        }
        territory.force.clear()
        getHeaven(board, territory.owner).addUnits(1)
        territory.owner = board.currentPlayer
        territory.force.setRegularUnits(effect)
    }

    override val descriptionString: String
        get() = ("Choose another player's territory with only 1 army.  Destroy "
                + "that army and roll one of the dice.  Gain that many of "
                + "your own armies in the territory.")
}