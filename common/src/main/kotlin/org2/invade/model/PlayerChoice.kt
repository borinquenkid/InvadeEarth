/*
 * PlayerChoice.java
 *
 * Created on June 30, 2005, 3:33 PM
 *
 */
package org2.invade.model

/** Maps Player objects to integers that may record bids, turn order choices, etc.
 * The natural order is by choice value.
 */
class PlayerChoice(val player: Player, val choice: Int) : Comparable<PlayerChoice> {
    override fun compareTo(other: PlayerChoice): Int {
        return choice - other.choice
    }
}