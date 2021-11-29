/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.*
import org2.invade.rules.DefaultMoveVerifier
import org2.invade.rules.GodstormRules
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import org2.invade.thread.GameThread

class TheDeadWalk(powerUpCost: Int, private val strength: Int) : DeathCard(powerUpCost, "The Dead Walk") {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board.getUnitCount(board.currentPlayer, GodstormRules.TEMPLE) > 0 && board.getTerritoriesOwned(
            board.currentPlayer,
            TerritoryType.UNDERWORLD
        ).size > 0)
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board.turnMode = TurnMode.CHOOSE_TERRITORY
        board.moveVerifier = object : DefaultMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val from = move as Territory?
                verifyIsFriendly(from!!, board.currentPlayer)
                verifyType(from, TerritoryType.UNDERWORLD)
            }
        }
        val from = gameThread.take() as Territory
        board.moveVerifier = object : DefaultMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val to = move as Territory?
                verifyIsFriendly(to!!, board.currentPlayer)
                verify(
                    to.force.specialUnits.contains(
                        GodstormRules.TEMPLE
                    ), "Choose a territory with a temple"
                )
            }
        }
        val to = gameThread.take() as Territory
        board.moveVerifier = board.rules.getMoveVerifier()
        board.attackingTerritory = from
        board.defendingTerritory = to
        board.turnMode = TurnMode.COMPLETE_FREE_MOVE
        val force = gameThread.take() as Force
        force.specialUnits.clear()
        if (force.getRegularUnits() > strength) {
            force.setRegularUnits(strength)
        }
        board.sendMessage(
            "The dead of " + from.name + " awaken in "
                    + to.name + " (" + force.getRegularUnits() + ")"
        )
        if (checkForBlock(board, gameThread)) {
            return
        }
        from.force.subtract(force)
        to.force.add(force)
    }

    override val descriptionString: String
        get() = ("Move up to " + strength + " of your armies from any Underworld "
                + "space to a temple you control.")
}