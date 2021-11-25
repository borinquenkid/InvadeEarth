/*
 * Board.java
 *
 * Created on June 20, 2005, 12:29 PM
 *
 */
package org2.invade.model

import org2.invade.*

import org2.invade.rules.BoardMessageListener
import org2.invade.rules.DefaultMoveVerifier
import org2.invade.rules.DefaultRules
import java.awt.Dimension
import java.awt.Point
import java.util.*

class Board {
    val territories: MutableList<Territory> = ArrayList()
    val size = Dimension(640, 480)
    val continents: MutableList<Continent> = ArrayList()
    var mapImage: String? = null
    val players = mutableListOf<Player>()
    var rules: Rules = DefaultRules()
        set(rules) {
            field = rules
            moveVerifier = rules.moveVerifier
        }
    var year = 0
    var turnMode = TurnMode.NONE
    lateinit var currentPlayer: Player
    var attackingTerritory: Territory? = null
    var defendingTerritory: Territory? = null
    var damagedTerritory: Territory? = null
    val attackerDice = mutableListOf<Die>()
    val defenderDice = mutableListOf<Die>()
    val turnChoices= mutableListOf<Int>()
    var isBeforeFirstInvasion = false
        get() = field && turnMode == TurnMode.DECLARE_INVASIONS
    var isBeforeFirstCard = false
    var random = Random()
    var numberToPlace = 1
    var decks: List<PlayableDeck> = ArrayList()
    private val allCards: MutableList<Card?> = ArrayList()
    val territoryDecks: MutableMap<TerritoryType, TerritoryDeck> = TreeMap()
    val cardsInPlay  = mutableListOf<Card>()
    var lastCardUsed: Card? = null
    private val listeners: MutableList<BoardMessageListener> = ArrayList()
    var moveVerifier: MoveVerifier = DefaultMoveVerifier()



    /* Returns the last territory in territories that contains
     * point within its boundaries or null if no territory contains point */
    fun getTerritoryAt(point: Point?): Territory? {
        var result: Territory? = null
        for (territory in territories) {
            if (territory.shape.contains(point)) {
                result = territory
            }
        }
        return result
    }

    /* Removes a territory and all edges connected to it from this board .*/
    fun removeTerritory(territory: Territory) {
        territories.remove(territory)
        for (from in territories) {
            from.setDirectedEdge(territory, null)
        }
    }

    fun removeContinent(continent: Continent) {
        continents.remove(continent)
        for (territory in territories) {
            if (territory.continent == continent) {
                territory.continent = null
            }
        }
    }

    fun getContinent(continent: Continent): List<Territory> {
        val result: MutableList<Territory> = ArrayList()
        for (territory in territories) {
            if (territory.continent == continent && !territory.isDevastated) {
                result.add(territory)
            }
        }
        return result
    }

    fun getTerritoriesOwned(player: Player): MutableList<Territory> {
        val result: MutableList<Territory> = ArrayList()
        for (territory in territories) {
            if (territory.owner === player) {
                result.add(territory)
            }
        }
        return result
    }

    fun getTerritoriesOwned(player: Player, type: TerritoryType): MutableList<Territory> {
        val result: MutableList<Territory> = ArrayList()
        for (territory in territories) {
            if (territory.owner === player && territory.type == type && !territory.isDevastated) {
                result.add(territory)
            }
        }
        return result
    }

    fun getTerritoriesHostileTo(player: Player, type: TerritoryType): List<Territory> {
        val result: MutableList<Territory> = ArrayList()
        for (territory in territories) {
            if (territory.owner !== player && territory.owner !== Player.NEUTRAL && territory.type == type && !territory.isDevastated) {
                result.add(territory)
            }
        }
        return result
    }

    // If player is null, returns the total for all players
    fun getUnitCount(player: Player?, unitType: SpecialUnit?): Int {
        var result = 0
        for (territory in territories) {
            if (territory.owner === player || player == null) {
                result += Collections.frequency(territory.force.specialUnits, unitType)
            }
        }
        if (player != null) {
            result += Collections.frequency(player.reinforcements.specialUnits, unitType)
        }
        return result
    }

    val livingPlayers: List<Player>
        get() {
            val result: MutableList<Player> = ArrayList()
            for (player in players) {
                if (player!!.isAlive) {
                    result.add(player)
                }
            }
            return result
        }

    fun nextPlayer() {
        currentPlayer = players[(players.indexOf(currentPlayer)
                + 1) % players.size]
    }

    /* Gets a set of the territories that can complete free moves from the
     * given territory.
     * If enough units are available, the result is the transitive closure
     * of the "free move adjacency" relation on the given territory. */
    fun getFreeMoves(from: Territory): Set<Territory> {
        if (!rules.isAllowLongFreeMoves) {
            return getFreeMoveAdjacent(from)
        }
        val owned = getTerritoriesOwned(from.owner)
        val result: MutableSet<Territory> = HashSet()
        var needTesting: Set<Territory>
        var willNeedTesting: MutableSet<Territory> = HashSet()
        willNeedTesting.add(from)
        while (!willNeedTesting.isEmpty()) {
            needTesting = willNeedTesting
            result.addAll(needTesting)
            willNeedTesting = HashSet()
            for (territory in needTesting) {
                willNeedTesting.addAll(getFreeMoveAdjacent(territory, owned))
            }
            willNeedTesting.removeAll(result)
        }
        return result
    }

    /* Gets the territories that are "adjacent" to a given territory for
     * the purposes of a free move; this includes territories that have an edge
     * from the given territory and territories that have a space station or
     * landing site when the given territory has respectively the other.
     * All territories must be owned by the owner of the given territory.
     */
    fun getFreeMoveAdjacent(from: Territory): Set<Territory> {
        val result = getFreeMoveAdjacent(
            from,
            getTerritoriesOwned(from.owner)
        )
        result.remove(from)
        return result
    }

    private fun getFreeMoveAdjacent(from: Territory, consider: Collection<Territory>): MutableSet<Territory> {
        val result: MutableSet<Territory> = HashSet(from.adjacent)
        result.retainAll(consider)
        if (from.force.specialUnits.contains(DefaultRules.SPACE_STATION)) {
            for (territory in consider) {
                if (!territory.isDevastated && territory.isLandingSite) {
                    result.add(territory)
                }
            }
        }
        if (from.isLandingSite) {
            for (territory in consider) {
                if (!territory.isDevastated
                    && territory.force.specialUnits.contains(DefaultRules.SPACE_STATION)
                ) {
                    result.add(territory)
                }
            }
        }
        return result
    }

    fun canFreeMove(from: Territory, to: Territory): Boolean {
        return getFreeMoves(from).contains(to)
    }

    fun getTerritoryDeck(territoryType: TerritoryType): TerritoryDeck {
        return territoryDecks[territoryType]!!
    }

    fun getAllCards(): List<Card?> {
        return allCards
    }

    fun resetDecks() {
        allCards.clear()
        decks = rules.getStartingDecks(this)
        for (deck in decks) {
            allCards.addAll(deck.cards)
            Collections.shuffle(deck.cards, random)
        }
        territoryDecks.clear()
        for (type in EnumSet.allOf(TerritoryType::class.java)) {
            val deck = TerritoryDeck()
            deck.name = "$type Territory Card"
            territoryDecks[type] = deck
        }
        for (territory in territories) {
            if (!territory.isDevastated) {
                getTerritoryDeck(territory.type)!!.add(territory)
            }
        }
        for (deck in territoryDecks.values) {
            Collections.shuffle(deck.cards, random)
        }
    }

    fun addBoardMessageListener(listener: BoardMessageListener) {
        listeners.add(listener)
    }

    fun removeBoardMessageListener(listener: BoardMessageListener) {
        listeners.remove(listener)
    }

    fun sendMessage(message: String?) {
        for (listener in listeners) {
            listener.receiveBoardMessage(message!!)
        }
    }

}