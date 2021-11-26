/*
 * SkyCard.java
 *
 * Created on March 22, 2006, 9:34 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.Board
import org2.invade.model.TerritoryType
import org2.invade.model.TurnMode
import org2.invade.rules.GodstormRules

abstract class SkyCard(powerUpCost: Int, name: String?) : AbstractMiracleCard(GodstormRules.SKY, powerUpCost, name) {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board.turnMode == TurnMode.ACKNOWLEDGE_INVASION && board.defendingTerritory!!.owner == board.currentPlayer && board.defendingTerritory!!.type == TerritoryType.LAND)
    }

    override val whenString: String
        get() = "Play when attacked."
}