/*
 * ScatterBomb.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.*
import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.model.CommonBoardEvents

/**
 *
 * @author Jonathan Crosmer
 */
class ScatterBomb(
    requiredCommander: SpecialUnit?, powerUpCost: Int,
    val territoryType: TerritoryType, private val hits: Int
) : NuclearCard(requiredCommander, powerUpCost, "Scatter Bomb " + territoryType.noun), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        val current = board!!.currentPlayer
        SoundDriver.play("aexp4dan.ogg")
        for (i in 0 until hits) {
            val territory = board.getTerritoryDeck(territoryType).draw()
            if (territory != null) {
                if (territory.owner !== board.currentPlayer) {
                    board.sendMessage("Scatter bomb hits " + territory.name)
                    territory.numberToDestroy = (territory.force.mobileIndependentSize + 1) / 2
                    territory.territoryStatus = Territory.Status.DAMAGED
                    CommonBoardEvents.checkForDestroyed(board, gameThread, territory)
                }
                board.getTerritoryDeck(territoryType).discard(territory)
            }
            board.currentPlayer = current
        }
    }


    override val descriptionString: String
        get() = "Turn over " + hits + " " + territoryType.noun.toLowerCase() +
                " territory cards.  Destroy half the opponents' units on the " +
                territoryType.noun.toLowerCase() + " territories drawn.  " +
                "Round up."
}