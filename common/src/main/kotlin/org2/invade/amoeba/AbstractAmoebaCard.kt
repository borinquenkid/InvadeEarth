/*
 * AbstractAmoebaCard.java
 *
 * Created on March 13, 2006, 4:04 PM
 *
 */
package org2.invade.amoeba

import org2.invade.model.Board
import org2.invade.model.SpecialUnit
import org2.invade.commandcards.AbstractCommandCard

abstract class AbstractAmoebaCard(name: String?) : AbstractCommandCard(null, 0, name!!) {
    override fun canPlay(board: Board): Boolean {
        return true
    }

    override fun getPlayMessage(playerName: String, name: String): String? {
        return "$playerName draws $name"
    }

    override fun getPowerUpCost(board: Board): Int {
        return 0
    }

    override var requiredCommander: SpecialUnit?
        get() = null
        set(requiredCommander) {
            super.requiredCommander = requiredCommander
        }
    override val whenString: String
        get() = "Play immediately."
}