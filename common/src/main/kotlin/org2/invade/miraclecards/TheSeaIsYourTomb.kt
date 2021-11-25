/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.*
import org2.invade.miraclecards.Heaven.Companion.getHeaven
import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import java.util.*

class TheSeaIsYourTomb(powerUpCost: Int, private val continentName: String) :
    DeathCard(powerUpCost, "The Sea is Your Tomb"), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board, gameThread)) {
            return
        }
        val remove: MutableList<Continent> = ArrayList()
        for (continent in board.continents) {
            if (continent.name == continentName) {
                for (territory in board.getContinent(continent)) {
                    getHeaven(board, territory.owner).addUnits(
                        territory.force.getRegularUnits()
                    )
                    territory.force.clear()
                    territory.owner = Player.NEUTRAL
                    territory.setDevastated(true, board)
                }
                remove.add(continent)
            }
        }
        board.continents.removeAll(remove)
    }

    override val descriptionString: String
        get() = "Sink $continentName."
}