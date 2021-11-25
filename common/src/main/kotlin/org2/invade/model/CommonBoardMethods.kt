/*
 * CommonBoardMethods.java
 *
 * Created on July 22, 2005, 12:17 PM
 *
 */
package org2.invade.model

import org2.invade.Player
import org2.invade.SpecialUnit
import org2.invade.Territory
import org2.invade.TerritoryType
import java.util.*

/* This class contains convenience methods to handle calculations that are common in
 * Risk games.  These are safe for any thread to execute, as long the handling
 * of the Board object is threadsafe.
 */
object CommonBoardMethods {
    @JvmStatic
    fun getContinentBonuses(board: Board, player: Player): Int {
        var result = 0
        for (continent in board.continents) {
            var giveBonus = true
            for (territory in board.getContinent(continent)) {
                if (territory.owner !== player) {
                    giveBonus = false
                }
            }
            if (giveBonus) {
                result += continent.bonus
            }
        }
        return result
    }

    fun getBasicSupply(board: Board, player: Player): Int {
        return Math.max(
            3, (board.getTerritoriesOwned(player).size
                    - board.getTerritoriesOwned(player, TerritoryType.UNDERWORLD).size) / 3
        )
    }

    @JvmStatic
    fun getMobileUnitCount(board: Board, player: Player): Int {
        var result = 0
        for (territory in board.territories) {
            if (territory.owner === player) {
                result += territory.force.mobileIndependentSize
            }
        }
        return result
    }

    fun hasMOD(board: Board, player: Player): Boolean {
        for (territory in board.territories) {
            if (territory.owner === player
                && territory.force.getRegularUnits() > 0
            ) {
                return true
            }
        }
        return false
    }

    fun isFrequencyJamAgainst(board: Board, player: Player): Boolean {
        for (card in board.cardsInPlay) {
            if (card is BlockCards
                && card.player === player
            ) {
                return true
            }
        }
        return false
    }

    fun isInvasionBlockedByCard(board: Board, from: Territory, to: Territory): Boolean {
        for (card in board.cardsInPlay) {
            if (card is BlockInvasion
                && (card as BlockInvasion).blocks(from, to)
            ) {
                return true
            }
        }
        return false
    }

    fun isAnyInPlay(board: Board, cardType: Class<*>): Boolean {
        for (card in board.cardsInPlay) {
            if (cardType.isInstance(card)) {
                return true
            }
        }
        return false
    }

    fun isInvasionAllowedByCard(board: Board, from: Territory, to: Territory): Boolean {
        for (card in board.cardsInPlay) {
            if (card is AllowInvasion
                && (card as AllowInvasion).allows(from!!, to!!)
            ) {
                return true
            }
        }
        return false
    }

    /* Checks whether any territories in the given list have room for a certain
     * number of a specified unit.  This method does not consider any 
     * information other than the maximum number per territory and currently 
     * stationed units in each territory; for example, it does not consider 
     * whether the player owning each territory may own more of the same unit.  */
    fun hasRoomFor(
        board: Board?, special: SpecialUnit,
        territories: List<Territory>, countToPlace: Int
    ): Boolean {
        if (special.maxPerTerritory < 0) {
            return !territories.isEmpty()
        }
        var slots = 0
        for (territory in territories) {
            slots += (special.maxPerTerritory
                    - Collections.frequency(territory.force.specialUnits, special))
        }
        return slots >= countToPlace
    }

    fun areEnemyCommanders(board: Board, player: Player): Boolean {
        for (territory in board.territories) {
            if (territory.owner !== player
                && territory.force.mobileForce.specialUnits.size > 0
            ) {
                return true
            }
        }
        return false
    }

    fun areMultiplePlayersAlive(board: Board): Boolean {
        var alive = 0
        for (player in board.players) {
            if (player.isAlive) {
                ++alive
            }
            if (alive > 1) {
                return true
            }
        }
        return false
    }
}