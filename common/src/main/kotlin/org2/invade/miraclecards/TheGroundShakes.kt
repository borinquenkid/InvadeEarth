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
import org2.invade.miraclecards.Heaven.Companion.getHeaven
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class TheGroundShakes(powerUpCost: Int) : DeathCard(powerUpCost, "The Ground Shakes"), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        val target = board.continents[board.random.nextInt(board.continents.size)]
        board.sendMessage("A great earthquake strikes " + target.name)
        if (checkForBlock(board, gameThread)) {
            return
        }
        for (territory in board.getContinent(target)) {
            val destroy = territory.force.getRegularUnits() / 2
            territory.force.addRegularUnits(-destroy)
            getHeaven(board, territory.owner).addUnits(destroy)
            territory.update()
        }
    }

    override val descriptionString: String
        get() = ("Choose a continent randomly.  Halve the number of armies in each "
                + "territory on that continent.")
}