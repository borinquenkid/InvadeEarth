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
import org2.invade.model.TerritoryType
import org2.invade.rules.GodstormRules
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import org2.invade.thread.GameThread

class DeathsDoorCloses(powerUpCost: Int) : DeathCard(powerUpCost, "Death's Door Closes"), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board!!, gameThread)) {
            return
        }
        for (territory in board.territories) {
            if (territory.type === TerritoryType.UNDERWORLD
                && (territory.force.specialUnits.contains(GodstormRules.CRYPT)
                        || territory.force.specialUnits.contains(GodstormRules.ALTAR))
            ) {
                territory.force.setRegularUnits(
                    (territory.force.getRegularUnits()
                            + 1) / 2
                )
                territory.update()
            }
        }
    }

    override val descriptionString: String
        get() = ("Halve the number of armies in every crypt and altar space in "
                + "the Underworld.")
}