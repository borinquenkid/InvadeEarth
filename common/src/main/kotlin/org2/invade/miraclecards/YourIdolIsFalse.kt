/*
 * YourIdolIsFalse.java
 *
 * Created on March 22, 2006, 11:36 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.*
import org2.invade.model.AbstractMoveVerifier
import org2.invade.model.Board
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import org2.invade.rules.GodstormRules.Companion.hasDeity

open class YourIdolIsFalse : SkyCard {
    constructor(powerUpCost: Int) : super(powerUpCost, "Your Idol is False") {}
    constructor(powerUpCost: Int, name: String?) : super(powerUpCost, name) {}

    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && hasDeity(board.attackingTerritory!!.force))
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        val attacking = board.attackingTerritory!!
        val force = chooseAnAttackingGod(board, gameThread)
        board.sendMessage(
            force.specialUnits[0].toString()
                    + " is banished from " + attacking.name
        )
        if (checkForBlock(board, gameThread)) {
            return
        }
        attacking.force.subtract(force)
        attacking.update()
    }

    @Throws(EndGameException::class)
    protected fun chooseAnAttackingGod(board: Board, gameThread: GameThread): Force {
        val defending = board.defendingTerritory!!
        val attacking = board.attackingTerritory!!
        board.defendingTerritory = attacking
        board.turnMode = TurnMode.CHOOSE_COMMANDER
        board.moveVerifier = object : AbstractMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val force = move as Force?
                verify(
                    force!!.mobileForce.size == 1
                            && hasDeity(force),
                    "Choose a god"
                )
            }
        }
        val force = gameThread.take() as Force
        board.moveVerifier = board.rules.moveVerifier
        board.defendingTerritory = defending
        return force
    }

    override val descriptionString: String
        get() = "Banish a god of your choice from the attacking territory."
}