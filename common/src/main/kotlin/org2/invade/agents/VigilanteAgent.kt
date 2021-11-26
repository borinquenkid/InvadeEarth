/*
 * VigilanteAgent.java
 *
 * Created on March 10, 2006, 9:19 AM
 *
 */
package org2.invade.agents

import org2.invade.model.Board
import org2.invade.model.Player
import java.util.*

class VigilanteAgent : BetaAgent() {
    override fun toString(): String {
        return "Vigilante Agent"
    }

    var vigilantism = 4.0
    override fun evaluate(board: Board): TerritoryValueMap {
        val result = super.evaluate(board)
        val players: List<Player> = ArrayList(board.players)
        val playerStrengthMap: MutableMap<Player, Double> = HashMap()
        for (player in players) {
            playerStrengthMap[player] = board.getTerritoriesOwned(player).size.toDouble()
        }
        // Sort from weakest to strongest
        Collections.sort(players) { first, second -> (playerStrengthMap[first]!! - playerStrengthMap[second]!!).toInt() }
        for (territory in board.territories) {
            if (territory.owner !== Player.NEUTRAL
                && territory.owner !== board.currentPlayer
            ) {
                result!!.addValue(
                    territory, players.indexOf(territory.owner)
                            * vigilantism
                )
            }
        }
        return result
    }
}