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
import org2.invade.rules.GodstormRules
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import java.util.*

class ThousandWorkersAmass(powerUpCost: Int) : SkyCard(powerUpCost, "1000 Workers Amass"), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board, gameThread)) {
            return
        }
        board.defendingTerritory!!.force.specialUnits.add(temple)
    }

    override val descriptionString: String
        get() = "Place a temple in the defending territory."

    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && (temple.maxTotal < 0
                || board.getUnitCount(null, temple) < temple.maxTotal)
                && (temple.maxOwnable < 0
                || board.getUnitCount(
            board.defendingTerritory!!.owner,
            temple
        ) < temple.maxOwnable)
                && (temple.maxPerTerritory < 0
                || Collections.frequency(
            board.defendingTerritory!!.force.specialUnits,
            temple
        ) < temple.maxPerTerritory))
    }

    companion object {
        private val temple = GodstormRules.TEMPLE
    }
}