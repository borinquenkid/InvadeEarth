/*
 * AlphaAgent.java
 *
 * Created on August 7, 2005, 2:50 PM
 *
 */
package org2.invade.agents

import org2.invade.*
import org2.invade.model.Board
import java.util.*

/**
 *
 * @author Jonathan Crosmer
 */
class AlphaAgent : RandomAgent() {
    override fun toString(): String {
        return "Alpha Agent"
    }

    override fun getMove(board: Board): Any? {
        if (board!!.turnMode == TurnMode.CLAIM_TERRITORIES) {
            if (board.getTerritoriesOwned(board.currentPlayer).isEmpty()) {
                return super.getMove(board)
            }
            for (territory in evaluate(board).territories) {
                if (board.moveVerifier.isLegal(board, territory)) {
                    return territory
                }
            }
        } else if (board.turnMode == TurnMode.REINFORCEMENTS || board.turnMode == TurnMode.EVEN_REINFORCEMENTS) {
            val force = board.currentPlayer.reinforcements!!.oneUnit
            for (territory in evaluate(board).territories) {
                val placement = ForcePlacement(territory, force)
                if (board.moveVerifier.isLegal(board, placement)) {
                    return placement
                }
            }
        } else if (board.turnMode == TurnMode.DECLARE_INVASIONS) {
            val map = evaluate(board)
            for (to in map.territories) {
                for (from in board.territories) {
                    val invasion = TerritoryDuple(from, to)
                    if (board.moveVerifier.isLegal(board, invasion)) {
                        val forceSize = from.force.mobileIndependentSize
                        if (forceSize > minAttackStrength
                            && map[to] > minAttackMotivation
                            + forceSize * unitMultiplier
                        ) {
                            return invasion
                        }
                    }
                }
            }
            return super.getMove(board)
        } else if (board.turnMode == TurnMode.DECLARE_FREE_MOVES) {
            if (Math.random() >= freeMoveChance) {
                return SpecialMove.END_MOVE
            }
            val map = evaluate(board)
            val reverseOrder: List<Territory?> = ArrayList(map.territories)
            Collections.reverse(reverseOrder)
            for (to in map.territories) {
                for (from in reverseOrder) {
                    val freeMove = TerritoryDuple(from, to)
                    if (board.moveVerifier.isLegal(board, freeMove)) {
                        return freeMove
                    }
                }
            }
            return SpecialMove.END_MOVE
        }
        return super.getMove(board)
    }

    var adjacentValue = 1.0
    var friendlyContinentValue = 2.0
    var hostileContinentValue = 0.2
    var unitMultiplier = -0.5
    var freeMoveChance = .80
    var minAttackMotivation = 7.0
    var minAttackStrength = 3
    var neutralValue = 5.0
    protected fun evaluate(board: Board): TerritoryValueMap {
        val result = TerritoryValueMap()
        for (territory in board!!.territories) {
            var lockedIn = true
            for (adjacent in territory.adjacent) {
                if (adjacent.owner === board.currentPlayer) {
                    result.addValue(territory, adjacentValue)
                } else {
                    lockedIn = false
                }
            }
            if (territory.continent != null) {
                for (sameContinent in board.getContinent(territory.continent!!)) {
                    if (sameContinent.owner === board.currentPlayer) {
                        result.addValue(territory, friendlyContinentValue)
                    } else if (sameContinent.owner !== Player.NEUTRAL) {
                        result.addValue(territory, hostileContinentValue)
                    }
                }
            }
            if (territory.owner === board.currentPlayer && lockedIn) {
                result[territory] = 0.0
            }
            result.addValue(territory, unitMultiplier * territory.force.size)
        }
        for (territory in board.getTerritoriesOwned(Player.NEUTRAL)) {
            result.addValue(territory, neutralValue)
        }
        return result
    }

    init {
        // Disable random attacking
        maxRandomAttacksPerTurn = 0
        minRandomAttacksPerTurn = 0
    }
}