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

class TheTempleFalls(powerUpCost: Int) : WarCard(powerUpCost, "The Temple Falls") {
    override fun canPlay(board: Board): Boolean {
        if (!super.canPlay(board)) {
            return false
        }
        for (territory in board.territories) {
            if (territory.force.specialUnits.contains(GodstormRules.TEMPLE)) {
                for (owned in board.getTerritoriesOwned(territory.owner)) {
                    if (!owned.force.specialUnits.contains(GodstormRules.TEMPLE)) {
                        return true
                    }
                }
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
                verify(
                    from.force.specialUnits.contains(GodstormRules.TEMPLE),
                    "Choose a territory with a temple"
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
                verify(
                    !to.force.specialUnits.contains(GodstormRules.TEMPLE),
                    "Choose a territory with no temple"
                )
            }
        }
        val to = gameThread.take() as Territory
        board.moveVerifier = board.rules.getMoveVerifier()
        if (checkForBlock(board, gameThread)) {
            return
        }
        from.force.specialUnits.remove(GodstormRules.TEMPLE)
        to.force.specialUnits.add(GodstormRules.TEMPLE)
    }

    override val descriptionString: String
        get() = ("Move a temple any player controls to a different territory "
                + "that player controls.")
}