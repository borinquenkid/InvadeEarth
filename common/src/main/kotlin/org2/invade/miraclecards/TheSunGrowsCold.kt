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
import org2.invade.miraclecards.Heaven.Companion.getHeaven
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import org2.invade.rules.GodstormRules.Companion.isDeity

class TheSunGrowsCold(powerUpCost: Int) : WarCard(powerUpCost, "The Sun Grows Cold"), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board, gameThread)) {
            return
        }
        for (territory in board.territories) {
            for (special in territory.force.specialUnits) {
                if (isDeity(special)
                    && territory.force.getRegularUnits() > 0
                ) {
                    territory.force.addRegularUnits(-1)
                    getHeaven(board, territory.owner).addUnits(1)
                }
            }
            // Call update() here to avoid ConcurrentModificationException
            territory.update()
        }
    }

    override val descriptionString: String
        get() = ("Destroy 1 army in each territory that contains gods for each "
                + "god in that territory.")
}