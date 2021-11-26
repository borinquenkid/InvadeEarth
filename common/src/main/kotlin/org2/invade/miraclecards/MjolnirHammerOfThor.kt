/*
 * Stonehenge.java
 *
 * Created on May 26, 2006, 1:28 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.Player

class MjolnirHammerOfThor(private val strength: Int) : MagicCard("Mjolnir, Hammer of Thor"), GodswarBonus {
    override val descriptionString: String
        get() = "Add +$strength to the result of any godswar battles you fight."

    override fun getGodswarBonusValue(player: Player): Int {
        return if (player === player) strength else 0
    }
}