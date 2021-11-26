/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.thread.GameThread
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class BloodCoatsTheLand(powerUpCost: Int) : DeathCard(powerUpCost, "Blood Coats the Land"), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        val target = board!!.continents[board.random.nextInt(board.continents.size)]
        board.sendMessage("Blood coats " + target.name)
        if (checkForBlock(board, gameThread)) {
            return
        }
        for (territory in board.getContinent(target)) {
            if (territory.force.getRegularUnits() > 0) {
                territory.force.addRegularUnits(-1)
                Heaven.getHeaven(board, territory.owner).addUnits(1)
                territory.update()
            }
        }
    }

    override val descriptionString: String
        get() = ("Choose a continent randomly.  Destroy 1 army in each "
                + "territory on that continent.")
}