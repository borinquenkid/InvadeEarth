/*
 * TheMightyTurnMeek.java
 *
 * Created on March 22, 2006, 12:00 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.*
import org2.invade.model.AbstractMoveVerifier
import org2.invade.model.Board
import org2.invade.rules.GodstormRules
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class TheMightyTurnMeek(powerUpCost: Int) : YourIdolIsFalse(powerUpCost, "The Mighty Turn Meek") {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board.getUnitCount(
            board.attackingTerritory!!.owner,
            GodstormRules.TEMPLE
        ) > 0)
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        val attacking = board.attackingTerritory
        val force = chooseAnAttackingGod(board, gameThread)
        board.turnMode = TurnMode.CHOOSE_TERRITORY
        board.moveVerifier = object : AbstractMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val territory = move as Territory?
                verify(
                    territory!!.owner === attacking!!.owner, "Choose a territory controlled by "
                            + attacking!!.owner.name
                )
                verify(
                    territory!!.force.specialUnits.contains(GodstormRules.TEMPLE),
                    "Choose a territory with a temple"
                )
            }
        }
        val moveTo = gameThread.take() as Territory
        board.moveVerifier = board.rules.moveVerifier
        board.sendMessage(
            force!!.specialUnits[0].toString()
                    + " flees to a temple in " + moveTo.name
        )
        if (checkForBlock(board, gameThread)) {
            return
        }
        attacking!!.force.subtract(force)
        moveTo.force.add(force)
        attacking.update()
    }

    override val whenString: String
        get() = ("Play when attacked and only if the attacking player controls "
                + "a temple.")
    override val descriptionString: String
        get() = ("Move a god from the attacking territory to a territory "
                + "with a temple the attacking player controls.")
}