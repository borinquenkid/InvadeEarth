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
import org2.invade.model.Territory
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import org2.invade.thread.GameThread
import java.util.*

class TheMightyHaveFallen(powerUpCost: Int, private val strength: Int) :
    DeathCard(powerUpCost, "The Mighty Have Fallen"), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board, gameThread)) {
            return
        }
        val territories: List<Territory?> = ArrayList(board.territories)
        Collections.shuffle(territories, board.random) // break ties randomly
        Collections.sort(territories) { first, second -> second!!.force.getRegularUnits() - first!!.force.getRegularUnits() }
        for (i in 0 until strength) {
            val territory = territories[i]
            val destroy = territory!!.force.getRegularUnits() / 2
            territory.force.addRegularUnits(-destroy)
            getHeaven(board, territory.owner).addUnits(destroy)
            territory.update()
        }
    }

    override val descriptionString: String
        get() = ("Halve the number of armies in the " + strength + " largest "
                + "armies on the Ancient Earth gameboard.")
}