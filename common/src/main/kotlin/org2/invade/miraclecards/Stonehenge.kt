/*
 * Stonehenge.java
 *
 * Created on May 26, 2006, 1:28 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.Board
import org2.invade.model.EconomicCard

class Stonehenge : MagicCard("Stonehenge"), EconomicCard {
    override fun getCardPriceChange(board: Board): Int {
        return if (board.currentPlayer === getPlayer()) -1 else 0
    }

    override fun getCardPowerUpChange(board: Board): Int {
        return 0
    }

    override fun getBidChange(board: Board): Int {
        return 0
    }

    override val descriptionString: String
        get() = ("Sacrifice only 1 faith token, instead of 2, to obtain miracle"
                + " cards on your turn.")
}