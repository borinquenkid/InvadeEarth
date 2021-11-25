/*
 * EnemiesConvert.java
 *
 * Created on March 22, 2006, 9:37 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.*
import org2.invade.miraclecards.Heaven.Companion.getHeaven
import org2.invade.model.AbstractMoveVerifier
import org2.invade.model.Board
import org2.invade.rules.DefaultMoveVerifier.Companion.verifyHasUnits
import org2.invade.rules.DefaultMoveVerifier.Companion.verifyNotDevastated
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class StormsRage(powerUpCost: Int, private val strength: Int) : WarCard(powerUpCost, "Storms Rage") {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board.turnMode = TurnMode.CHOOSE_TERRITORY
        board.moveVerifier = object : AbstractMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val territory = move as Territory?
                verifyHasUnits(territory!!)
                verifyNotDevastated(territory)
            }
        }
        val territory = gameThread.take() as Territory
        board.moveVerifier = board.rules.moveVerifier
        val effect = Math.min(
            board.random.nextInt(strength) + 1,
            territory.force.getRegularUnits()
        )
        board.sendMessage(
            "Storms rage in " + territory.name + " ("
                    + effect + ")"
        )
        if (checkForBlock(board, gameThread)) {
            return
        }
        territory.force.addRegularUnits(-effect)
        getHeaven(board, territory.owner).addUnits(effect)
        territory.update()
    }

    override val descriptionString: String
        get() = ("Choose a territory.  Roll one of the dice and destroy that "
                + "many armies in the territory.")
}