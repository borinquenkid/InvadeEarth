/*
 * EconomicCard.java
 *
 * Created on March 14, 2006, 2:54 PM
 *
 */
package org2.invade.model

import org2.invade.model.Board

/* For cards that alter global values such as the price of cards. */
interface EconomicCard {
    fun getCardPriceChange(board: Board?): Int
    fun getCardPowerUpChange(board: Board?): Int
    fun getBidChange(board: Board?): Int
}