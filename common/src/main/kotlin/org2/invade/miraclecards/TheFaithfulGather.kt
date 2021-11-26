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
import org2.invade.rules.GodstormRules
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class TheFaithfulGather(powerUpCost: Int, private val strength: Int) : WarCard(powerUpCost, "The Faithful Gather"),
    AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board, gameThread)) {
            return
        }
        for (territory in board.territories) {
            if (territory.owner === board.currentPlayer
                && territory.force.specialUnits.contains(GodstormRules.TEMPLE)
            ) {
                territory.force.addRegularUnits(strength)
            }
        }
    }

    override val descriptionString: String
        get() = ("Gain " + strength + " armies in each territory where you "
                + "control a temple.")
}