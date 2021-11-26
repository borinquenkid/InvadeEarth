/*
 * EnemiesConvert.java
 *
 * Created on March 22, 2006, 9:37 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.thread.GameThread
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class SwordsBecomePlowshares(powerUpCost: Int, private val strength: Int) :
    SkyCard(powerUpCost, "Swords Become Plowshares"), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        val effect = Math.min(
            board.random.nextInt(strength) + 1,
            board.attackingTerritory!!.force.getRegularUnits()
        )
        board.sendMessage(
            "Attacking armies throw down their weapons "
                    + board.defendingTerritory!!.owner.name
                    + " (" + effect + ")"
        )
        if (checkForBlock(board, gameThread)) {
            return
        }
        board.attackingTerritory!!.force.addRegularUnits(-effect)
        board.attackingTerritory!!.update()
    }

    override val descriptionString: String
        get() = ("Roll one of the dice and destroy that many armies in the "
                + "attacking territory.  The armies don't go to the Underworld.")
}