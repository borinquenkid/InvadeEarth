/*
 * Rules.java
 *
 * Created on July 12, 2005, 11:04 AM
 *
 */
package org2.invade.model


import javax.swing.Icon

interface Rules {
    val maxAttackDice: Int
    val maxDefenseDice: Int
    val isAllowLongFreeMoves: Boolean
    fun getStartingDecks(board: Board?): List<PlayableDeck?>?
    fun createGameAlgorithm(): GameAlgorithm?
    val moveVerifier: MoveVerifier?
    override fun toString(): String // Should return a descriptive rule set name
    fun getDefenseDice(force: Force?, from: Territory?, to: Territory?): List<DiceType?>?
    fun getAttackDice(force: Force?, from: Territory?, to: Territory?): List<DiceType?>?
    val unitsForPurchase: List<SpecialUnit?>?
    val unitsUsed: List<SpecialUnit?>?
    fun getUnitWithName(name: String?): SpecialUnit?
    val currencyName: String?
    val turnName: String?
    fun canAcknowledge(board: Board?, player: Player?): Boolean
    val devastatedIcon: Icon?
}