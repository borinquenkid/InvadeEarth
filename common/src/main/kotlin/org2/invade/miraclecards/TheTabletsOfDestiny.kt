/*
 * Stonehenge.java
 *
 * Created on May 26, 2006, 1:28 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.Board
import org2.invade.model.EconomicCard

class TheTabletsOfDestiny : MagicCard("The Tablets of Destiny"), EconomicCard {
    override fun getCardPriceChange(board: Board): Int {
        return 0
    }

    override fun getCardPowerUpChange(board: Board): Int {
        return 0
    }

    override fun getBidChange(board: Board): Int {
        return if (board.currentPlayer === getPlayer()) 3 else 0
    }

    override val descriptionString: String
        get() = ("When you sacrifice faith tokens for your turn-order bid, "
                + "add +3 to the total.")
}