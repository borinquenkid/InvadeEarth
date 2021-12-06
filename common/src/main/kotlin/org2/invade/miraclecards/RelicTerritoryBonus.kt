/*
 * RelicTerritoryBonus.java
 *
 * Created on June 1, 2006, 1:12 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.thread.GameThread
import org2.invade.model.TurnMode
import java.util.*

class RelicTerritoryBonus : RuleCard() {
    private val territoryMap: MutableMap<String, String> = HashMap()
    private val bonusMap: MutableMap<String, Int> = HashMap()
    private var awardedBonuses = false
    fun addBonus(relicName: String, territoryName: String, bonusValue: Int) {
        territoryMap[relicName] = territoryName
        bonusMap[relicName] = bonusValue
    }

    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
        if (board.turnMode == TurnMode.ACKNOWLEDGE_GAME_OVER
            && !awardedBonuses
        ) {
            awardedBonuses = true
            for (card in board.cardsInPlay) {
                if (card is MagicCard) {
                    val relic = card
                    for (key in territoryMap.keys) {
                        if (relic.name.startsWith(key)) {
                            for (territory in board.getTerritoriesOwned(relic.getPlayer()!!)) {
                                if (territory.name == territoryMap[key]) {
                                    relic.getPlayer()!!.bonusPoints = (
                                            relic.getPlayer()!!.bonusPoints
                                                    + bonusMap[key]!!)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun getName(hidden: Boolean, inPlay: Boolean): String {
        return "Relic Territory Bonuses"
    }
}