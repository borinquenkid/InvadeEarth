/*
 * SkyCard.java
 *
 * Created on March 22, 2006, 9:34 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.Board
import org2.invade.model.TurnMode
import org2.invade.rules.GodstormRules


abstract class DeathCard(powerUpCost: Int, name: String?) :
    AbstractMiracleCard(GodstormRules.DEATH, powerUpCost, name) {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board!!.turnMode == TurnMode.ACKNOWLEDGE_EACH_PLAYER)
    }

    override val whenString: String
        get() = "Play on your turn."
}