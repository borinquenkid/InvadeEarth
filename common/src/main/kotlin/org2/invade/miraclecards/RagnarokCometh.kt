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
import org2.invade.rules.GodstormRules
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class RagnarokCometh(powerUpCost: Int) : DeathCard(powerUpCost, "Ragnarok Cometh"), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board, gameThread)) {
            return
        }
        for (territory in board.territories) {
            territory.force.specialUnits.remove(GodstormRules.WAR)
            territory.force.specialUnits.remove(GodstormRules.SKY)
            territory.update()
        }
    }

    override val descriptionString: String
        get() = "Banish all War gods and Sky gods."
}