/*
 * GodswarBonus.java
 *
 * Created on March 22, 2006, 11:26 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.Player

interface GodswarBonus {
    fun getGodswarBonusValue(player: Player): Int
}