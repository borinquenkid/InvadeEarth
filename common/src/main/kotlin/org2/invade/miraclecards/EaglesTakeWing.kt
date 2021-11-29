/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.*

import org2.invade.rules.GodstormRules.Companion.checkForBlock

import org2.invade.rules.DefaultMoveVerifier
import org2.invade.thread.GameThread
import kotlin.Throws

class EaglesTakeWing(powerUpCost: Int) : WarCard(powerUpCost, "Eagles Take Wing") {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board.getTerritoriesOwned(
            board.currentPlayer,
            TerritoryType.LAND
        ).size > 1)
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board.turnMode = TurnMode.CHOOSE_TERRITORY
        board.moveVerifier = object : DefaultMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val from = move as Territory?
                verifyIsFriendly(from!!, board!!.currentPlayer)
                verifyType(from, TerritoryType.LAND)
            }
        }
        val from = gameThread.take() as Territory
        board.moveVerifier = object : DefaultMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val to = move as Territory?
                verifyIsFriendly(to!!, board!!.currentPlayer)
                verifyType(to, TerritoryType.LAND)
                verify(from != to, "Choose a different territory")
            }
        }
        val to = gameThread.take() as Territory
        board.moveVerifier = board.rules.getMoveVerifier()
        board.attackingTerritory = from
        board.defendingTerritory = to
        board.turnMode = TurnMode.COMPLETE_FREE_MOVE
        val force = gameThread.take() as Force
        board.sendMessage(
            "Units from " + from.name + " move to "
                    + to.name
        )
        if (checkForBlock(board, gameThread)) {
            return
        }
        from.force.subtract(force)
        to.force.add(force)
    }

    override val descriptionString: String
        get() = ("Move any number of armies and gods from one territory you "
                + "control to another territory you control.")
}