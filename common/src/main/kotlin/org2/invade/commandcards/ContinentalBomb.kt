/*
 * ContinentalBomb.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.*
import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.model.CommonBoardEvents
import java.util.*

/**
 *
 * @author Jonathan Crosmer
 */
class ContinentalBomb(
    requiredCommander: SpecialUnit?, powerUpCost: Int,
    val territoryType: TerritoryType, name: String?
) : NuclearCard(requiredCommander, powerUpCost, name), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        val possibleTargets: MutableList<Continent?> = ArrayList()
        for (territory in board!!.territories) {
            if (territory.type == territoryType && !possibleTargets.contains(territory.continent)) {
                possibleTargets.add(territory.continent)
            }
        }
        if (!possibleTargets.isEmpty()) {
            val target = possibleTargets[board.random.nextInt(possibleTargets.size)]
            board.sendMessage(getName(false, true) + " strikes " + target!!.name)
            SoundDriver.play("nukedan.ogg")
            for (territory in board.getContinent(target)) {
                territory.addNumberToDestroy(1)
                territory.territoryStatus = Territory.Status.DAMAGED
                CommonBoardEvents.checkForDestroyed(board, gameThread, territory)
            }
        }
    }

    override val descriptionString: String
        get() = "Roll a 6-sided die.  Destroy one unit in each territory in " +
                "the " + territoryType.toString() + " zone rolled."
}