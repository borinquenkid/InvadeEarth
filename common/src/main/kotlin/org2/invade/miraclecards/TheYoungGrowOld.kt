/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.miraclecards.Heaven.Companion.getHeaven
import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.model.TerritoryType
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import org2.invade.thread.GameThread

class TheYoungGrowOld(powerUpCost: Int) : DeathCard(powerUpCost, "The Young Grow Old"), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board, gameThread)) {
            return
        }
        for (territory in board.territories) {
            if (territory.type === TerritoryType.LAND
                && territory.force.getRegularUnits() > 1
            ) {
                territory.force.addRegularUnits(-1)
                getHeaven(board, territory.owner).addUnits(1)
                territory.update()
            }
        }
    }

    override val descriptionString: String
        get() = "Destroy 1 army in each territory that has more than 1 army."
}