/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.*
import org2.invade.rules.DefaultMoveVerifier
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import org2.invade.thread.GameThread

class TheSirenCalls(powerUpCost: Int) : WarCard(powerUpCost, "The Siren Calls") {
    override fun canPlay(board: Board): Boolean {
        if (!super.canPlay(board)) {
            return false
        }
        for (territory in board.territories) {
            if (territory.owner !== board.currentPlayer
                && board.getTerritoriesOwned(territory.owner).size > 1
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
                val from = move as Territory?
                verifyType(from!!, TerritoryType.LAND)
                verifyIsEnemy(from, board.currentPlayer)
                verify(
                    board.getTerritoriesOwned(from.owner).size > 1,
                    "Choose a player with multiple territories"
                )
            }
        }
        val from = gameThread.take() as Territory
        board.moveVerifier = object : DefaultMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val to = move as Territory?
                verify(
                    to!!.owner === from.owner,
                    "Choose a territory owned by " + from.owner.name
                )
                verifyType(to!!, TerritoryType.LAND)
                verify(to != from, "Choose a different territory")
            }
        }
        val to = gameThread.take() as Territory
        board.moveVerifier = board.rules.getMoveVerifier()
        board.sendMessage(
            "Forces in " + from.name + " and " + to.name
                    + " are swapped"
        )
        if (checkForBlock(board, gameThread)) {
            return
        }
        val fromForce = from.force.mobileForce
        val toForce = to.force.mobileForce
        from.force.subtract(fromForce)
        from.force.add(toForce)
        to.force.subtract(toForce)
        to.force.add(fromForce)
    }

    override val descriptionString: String
        get() = ("Swap all of the armies and gods between any 2 territories "
                + "that another player controls.")
}