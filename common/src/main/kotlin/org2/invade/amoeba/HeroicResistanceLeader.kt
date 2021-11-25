/*
 * HeroicResistanceLeader.java
 *
 * Created on March 14, 2006, 2:21 PM
 *
 */
package org2.invade.amoeba

import org2.invade.*
import org2.invade.model.AbstractMoveVerifier
import org2.invade.model.Board
import org2.invade.rules.DefaultMoveVerifier
import java.util.*

class HeroicResistanceLeader(private val unitCost: Int) : AbstractAmoebaCard("Heroic Resistance Leader") {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        val player = board.currentPlayer
        val territories = getCandidateTerritories(board)
        val units = getCandidateUnits(board)
        if (!territories.isEmpty() && !units.isEmpty()) {
            board.sendMessage("Gain a commander at the cost of $unitCost units")
            board.turnMode = TurnMode.CHOOSE_TERRITORY
            board.moveVerifier = object : AbstractMoveVerifier() {
                @Throws(IllegalMoveException::class)
                override fun verifyWithAssumptions(board: Board, move: Any?) {
                    val territory = move as Territory?
                    DefaultMoveVerifier.verify(
                        territories.contains(territory),
                        "Choose a friendly territory with enough units"
                    )
                }
            }
            val territory = gameThread.take() as Territory
            board.turnMode = TurnMode.BUY_UNITS
            // Note:  This class does allow the player to add a unit
            // that exceeds the MaxPerTerritory limit.  This "bug" is
            // not worth fixing, since it should never appear using any
            // included rule set.  (You cannot place space stations etc. with
            // this card.)
            board.moveVerifier = object : AbstractMoveVerifier() {
                @Throws(IllegalMoveException::class)
                override fun verifyWithAssumptions(board: Board, move: Any?) {
                    if (move is SpecialUnit) {
                        DefaultMoveVerifier.verify(
                            units.contains(move),
                            "Illegal unit selection"
                        )
                    }
                }
            }
            val `object` = gameThread.take()
            val unit = if (`object` is SpecialUnit) `object` else units[0]
            board.moveVerifier = board.rules.moveVerifier
            board.sendMessage("A " + unit + " rises up in " + territory.name)
            territory.force.addRegularUnits(-unitCost)
            territory.force.specialUnits.add(unit)
        }
    }

    fun getCandidateTerritories(board: Board): List<Territory?> {
        val result: MutableList<Territory?> = ArrayList()
        for (territory in board.getTerritoriesOwned(board.currentPlayer)) {
            if (territory.force.getRegularUnits() >= unitCost) {
                result.add(territory)
            }
        }
        return result
    }

    fun getCandidateUnits(board: Board): List<SpecialUnit> {
        val result: MutableList<SpecialUnit> = ArrayList()
        for (special in board.rules.unitsForPurchase) {
            if ((special.maxOwnable < 0
                        || board.getUnitCount(board.currentPlayer, special) < special.maxOwnable)
                && (special.maxTotal < 0
                        || board.getUnitCount(null, special) < special.maxTotal)
                && special.isMobile
            ) {
                result.add(special)
            }
        }
        return result
    }
}