/*
 * EnemiesConvert.java
 *
 * Created on March 22, 2006, 9:37 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.*
import org2.invade.rules.DefaultMoveVerifier
import org2.invade.rules.GodstormRules
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import org2.invade.thread.GameThread

class PrayersAreAnswered(powerUpCost: Int, private val strength: Int) : WarCard(powerUpCost, "Prayers are Answered") {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board.getUnitCount(board.currentPlayer, GodstormRules.TEMPLE) > 0)
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board.turnMode = TurnMode.CHOOSE_TERRITORY
        board.moveVerifier = object : DefaultMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val territory = move as Territory?
                verifyIsFriendly(territory!!, board.currentPlayer)
                verify(
                    territory.force.specialUnits.contains(
                        GodstormRules.TEMPLE
                    ), "Choose a territory with a temple"
                )
            }
        }
        val territory = gameThread.take() as Territory
        board.moveVerifier = board.rules.getMoveVerifier()
        val effect = Math.min(
            board.random.nextInt(strength) + 1,
            territory.force.getRegularUnits()
        )
        board.sendMessage(
            territory.name + " receives reinforcements "
                    + "(" + effect + ")"
        )
        if (checkForBlock(board, gameThread)) {
            return
        }
        territory.force.addRegularUnits(effect)
    }

    override val descriptionString: String
        get() = ("Choose a territory with a temple you control.  Roll one of "
                + "the dice and gain that many armies in that territory.")
}