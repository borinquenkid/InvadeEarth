/*
 * TheFogLifts.java
 *
 * Created on March 22, 2006, 12:16 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.*
import org2.invade.model.AbstractMoveVerifier
import org2.invade.model.Board
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class TheFogLifts(powerUpCost: Int, private val strength: Int) : SkyCard(powerUpCost, "The Fog Lifts") {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board.getTerritoriesOwned(
            board.defendingTerritory!!.owner,
            TerritoryType.LAND
        ).size > 1)
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        val defending = board.defendingTerritory
        val attacking = board.attackingTerritory
        board.turnMode = TurnMode.CHOOSE_TERRITORY
        board.moveVerifier = object : AbstractMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val territory = move as Territory?
                verify(
                    territory!!.owner === defending!!.owner
                            && territory != defending,
                    "Choose another one of your territories"
                )
            }
        }
        val moveFrom = gameThread.take() as Territory
        board.moveVerifier = board.rules.moveVerifier
        board.attackingTerritory = moveFrom
        board.turnMode = TurnMode.COMPLETE_FREE_MOVE
        val force = gameThread.take() as Force
        force.specialUnits.clear()
        if (force.getRegularUnits() > strength) {
            force.setRegularUnits(strength)
        }
        board.sendMessage(
            "Armies from " + moveFrom.name + " are "
                    + "revealed (" + force.getRegularUnits() + ")"
        )
        if (checkForBlock(board, gameThread)) {
            return
        }
        moveFrom.force.subtract(force)
        defending!!.force.add(force)
        board.attackingTerritory = attacking
    }

    override val descriptionString: String
        get() = ("Move up to " + strength + " of your armies from one of your "
                + "territories to the defending territory.")
}