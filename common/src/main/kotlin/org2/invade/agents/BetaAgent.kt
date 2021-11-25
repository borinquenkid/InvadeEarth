/*
 * BetaAgent.java
 *
 * Created on August 7, 2005, 2:50 PM
 *
 */
package org2.invade.agents

import org2.invade.*

import org2.invade.commandcards.*
import org2.invade.commandcards.InvadeEarth
import org2.invade.miraclecards.*
import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.model.Card
import org2.invade.rules.ClassicRules
import org2.invade.rules.DefaultRules
import org2.invade.rules.GodstormRules
import java.util.*

/**
 * @author Jonathan Crosmer
 */
open class BetaAgent : RandomAgent() {
    override fun toString(): String {
        return "Beta Agent"
    }

    override fun getMove(board: Board): Any? {

        // Any cards we attempt to play may have subsequent required choices
        var card = board.lastCardUsed
        if (card != null) {
            if (board.turnMode == TurnMode.CHOOSE_PLAYER) {
                // For FrequencyJam
                val players: List<Player?> = ArrayList(board.players)
                Collections.shuffle(players)
                for (player in players) {
                    if (player !== board.currentPlayer) {
                        return player
                    }
                }
            } else if (board.turnMode == TurnMode.CHOOSE_TERRITORY) {
                val territory = pickAnImportantTerritory(board)
                if (territory != null) {
                    return territory
                }
            }
        } else {
            // Play cards, if possible
            card = playCard(board)
            if (card != null) {
                return card
            }
        }
        if (board.turnMode == TurnMode.CLAIM_TERRITORIES) {
            val territory = pickAnImportantTerritory(board)
            if (territory != null) {
                return territory
            }
        } else {
            val currentPlayer = board.currentPlayer
            if (board.turnMode == TurnMode.DESTROY_A_REGULAR_UNIT) {
                val territoriesOwned = board.getTerritoriesOwned(currentPlayer)
                Collections.sort(territoriesOwned) { first, second ->
                    (second.force.getRegularUnits()
                            - first.force.getRegularUnits())
                }
                for (territory in territoriesOwned) {
                    if (territory.force.getRegularUnits() > 1) {
                        return territory
                    }
                }
            } else if (board.turnMode == TurnMode.REINFORCEMENTS || board.turnMode == TurnMode.EVEN_REINFORCEMENTS) {
                // Use normal evaluation of territories except with special units
                // Attempt to place special units in highly populated territories
                val force = currentPlayer.reinforcements.oneUnit
                val territories: List<Territory?> = evaluate(board).territories
                if (force.getRegularUnits() <= 0) {
                    // Sort territories so that those with the most units are first
                    Collections.sort(territories) { first, second -> second!!.force.getRegularUnits() - first!!.force.getRegularUnits() }
                    // Scramble the first few so that not all commanders go in the same place
                    // if we have more than a few territories
                    if (territories.size >= 4) {
                        Collections.shuffle(territories.subList(0, 3))
                    }
                }
                for (territory in territories) {
                    val placement = ForcePlacement(territory, force)
                    if (board.moveVerifier.isLegal(board, placement)) {
                        return placement
                    }
                }
            } else if (board.turnMode == TurnMode.DECLARE_INVASIONS) {
                val map = evaluate(board)
                for (to in map.territories) {
                    for (from in board.territories) {
                        val invasion = TerritoryDuple(from, to)
                        if (board.moveVerifier.isLegal(board, invasion)) {
                            val forceSize = (from.force.getRegularUnits()
                                    - (from.force.specialUnits.size * specialUnitMultiplier).toInt())
                            if ((forceSize > minAttackStrength
                                        || to.owner === Player.NEUTRAL)
                                && from.force.specialUnits.size
                                < from.force.getRegularUnits()
                            ) {
                                if (map[to] > minAttackMotivation
                                    + forceSize * unitMultiplier
                                ) {
                                    return invasion
                                }
                            }
                            /* Last turn make as many attacks as possible
                             * with regular units. */
                            val lastYear =
                                if (board.rules is ClassicRules) (board.rules as ClassicRules).endYear else -1
                            if (isBerserkOnLastTurn && board.year >= 0 && board.year == lastYear && from.force.getRegularUnits() > 0) {
                                return invasion
                            }
                        }
                    }
                }
                return super.getMove(board)
            } else if (board.turnMode == TurnMode.DECLARE_FREE_MOVES) {
                if (Math.random() >= freeMoveChance) {
                    return SpecialMove.END_MOVE
                }
                val map = evaluate(board)
                val reverseOrder: List<Territory?> = ArrayList(map.territories)
                Collections.reverse(reverseOrder)
                for (to in map.territories) {
                    for (from in reverseOrder) {
                        if (from!!.force.size > minAttackStrength) {
                            val freeMove = TerritoryDuple(from, to)
                            if (board.moveVerifier.isLegal(board, freeMove)) {
                                return freeMove
                            }
                        }
                    }
                }
                return SpecialMove.END_MOVE
            } else if (board.turnMode == TurnMode.COMPLETE_FREE_MOVE) {
                return getForceToMoveIn(board)
            } else if (board.turnMode == TurnMode.DECLARE_ATTACK_FORCE) {
                val defaultForce = board.attackingTerritory!!.force.getDefaultAttack(board.rules)
                // If territory cannot fall this turn, throw in everything we have
                if (board.defendingTerritory!!.force.mobileIndependentSize
                    > board.rules.maxDefenseDice
                ) {
                    return defaultForce
                }
                // If territory is not a "dead end", we send in everything
                // Here we will let "dead end" be a territory where the getForceToMoveIn()
                // method would refuse a free move
                var force = getForceToMoveIn(board)
                if (!force.isEmpty) {
                    return defaultForce
                }
                // If territory might fall and it is a dead end, we do not want
                // to send in everything; try sending only regular units
                if (board.attackingTerritory!!.force.getRegularUnits() > 1) {
                    force = Force()
                    force.setRegularUnits(
                        Math.min(
                            board.attackingTerritory!!.force.getRegularUnits() - 1,
                            board.rules.maxAttackDice
                        )
                    )
                    return force
                }
                // No regular units; send only one arbitrary unit
                return board.attackingTerritory!!.force.oneMobileIndependentUnit
            } else if (board.turnMode == TurnMode.CHOOSE_ORDER) {
                if (board.rules is ClassicRules) {
                    if ((board.rules as ClassicRules).endYear == board.year) {
                        return board.turnChoices[board.turnChoices.size - 1]
                    }
                }
                return board.turnChoices[0]
            } else if (board.turnMode == TurnMode.BID) {
                var maxEnergy = 0
                for (player in board.players) {
                    if (player !== currentPlayer) {
                        maxEnergy = Math.max(maxEnergy, player.energy)
                    }
                }
                if (currentPlayer.energy > maxEnergy) {
                    return Integer.valueOf(maxEnergy + 1)
                }
            } else if (board.turnMode == TurnMode.BUY_CARDS || board.turnMode == TurnMode.BID) {
                return if (currentPlayer.energy >= minEnergyForPurchase) {
                    super.getMove(board)
                } else {
                    SpecialMove.END_MOVE
                }
            } else if (board.turnMode == TurnMode.BUY_UNITS) {
                if (currentPlayer.energy >= minEnergyForUnitPurchase) {
                    val units: List<SpecialUnit?> = ArrayList(board.rules.unitsForPurchase)
                    Collections.shuffle(units)
                    for (unit in units) {
                        if (board.moveVerifier.isLegal(board, unit)
                            && unit != DefaultRules.SPACE_STATION
                            && unit != GodstormRules.TEMPLE
                        ) {
                            return unit
                        }
                    }
                }
                return SpecialMove.END_MOVE
            }
        }
        return super.getMove(board)
    }

    override fun playCard(board: Board): Card? {
        // Play Armageddon first to conserve energy
        for (card in board.currentPlayer.cards) {
            if (card is Armageddon
                && board.moveVerifier.isLegal(board, card)
            ) {
                return card
            }
        }
        for (card in board.currentPlayer.cards) {
            if (board.moveVerifier.isLegal(board, card)) {
                if (card is RocketStrike
                    || card is Reinforcements
                    || card is AssembleMODs
                    || card is AssassinBomb
                    || card is FrequencyJam
                    || card is StormsRage
                    || card is AnEmpireIsBorn
                    || card is HeroesAreBorn
                    || card is OnlyAshRemains
                    || card is AShrineIsPlundered
                    || card is TheGodsForsakeUs
                ) {
                    return card
                }
                // Do not play StealthMOD's to help enemies
                if (card is StealthMODs) {
                    if (board.defendingTerritory!!.owner === board.currentPlayer) {
                        return card
                    }
                } else if (card is InvadeEarth) {
                    val territories = board.getTerritoriesOwned(
                        board.currentPlayer, TerritoryType.MOON
                    )
                    var moonStrength = 0
                    for (territory in territories) {
                        moonStrength += territory.force.getRegularUnits()
                    }
                    if (moonStrength >= territories.size * 2 + 4) {
                        return card
                    }
                } else if (card is ScatterBomb
                    || card is ContinentalBomb
                ) {
                    val type = if (card is ScatterBomb) card.territoryType else (card as ContinentalBomb).territoryType
                    val hostile = board.getTerritoriesHostileTo(
                        board.currentPlayer, type
                    )
                    val owned = board.getTerritoriesOwned(
                        board.currentPlayer, type
                    )
                    if (hostile.size > owned.size) {
                        return card
                    }
                } else if (card is AutomaticCard) {
                    return card
                }
            }
        }
        return null
    }

    var adjacentValue = 1.0
    var friendlyContinentValue = 1.2
    var hostileContinentValue = -0.4
    var oneNeutralLeftInContinent = 25.0
    var unitMultiplier = -0.75
    var dominationUnitMultiplier = -0.1
    var specialUnitMultiplier = 2.5
    var freeMoveChance = .90
    var minAttackMotivation = 1.5
    var minAttackStrength = 2
    var neutralValue = 7.0
    var continentLockedInValue = 0.0
    var continentNotLockedInValue = -.3
    var dominationThreshold = 0.55
    var minEnergyForPurchase = 3
    var minEnergyForUnitPurchase = 6
    var isBerserkOnLastTurn = true
    var leaveWithImmobileUnits = 2.0
    var leaveBehindContinentBorder = 0.5
    var lockedInValue = -30.0

    // since landing sites are handled separately we have to do this
    var landingSiteValue = 6.0
    protected fun pickAnImportantTerritory(board: Board): Territory? {
        for (territory in evaluate(board).territories) {
            if (board.moveVerifier.isLegal(board, territory)) {
                return territory
            }
        }
        return null
    }

    protected fun getForceToMoveIn(board: Board): Force {
        // Let's not walk into a plague
        if (board.defendingTerritory!!.isPlague) {
            return Force()
        }
        /* If defending territory is surrounded by friendly territories,
         * do not move in units */for (adjacent in board.defendingTerritory!!.adjacent) {
            val attackingTerritory = board.attackingTerritory!!
            if (adjacent.owner !== attackingTerritory.owner) {
                // If some units are immoble or we are leaving a border territory,
                // leave some regular units behind
                val freeMove = attackingTerritory.force.defaultFreeMove
                var leaveBehind = 0.0
                for (unit in attackingTerritory.force.specialUnits) {
                    if (!unit.isMobile) {
                        leaveBehind += leaveWithImmobileUnits
                    }
                }
                for (adjacent2 in attackingTerritory.adjacent) {
                    if (adjacent2.continent != attackingTerritory.continent
                        && attackingTerritory.continent != null
                    ) {
                        leaveBehind += leaveBehindContinentBorder * Math.max(
                            1,
                            attackingTerritory.continent!!.bonus
                        )
                    }
                }
                freeMove.setRegularUnits(freeMove.getRegularUnits() - leaveBehind.toInt())
                return if (freeMove.getRegularUnits() < 0) {
                    // Not enough units to leave behind;
                    // decline free move
                    Force()
                } else freeMove
            }
        }
        return Force()
    }

    protected open fun evaluate(board: Board): TerritoryValueMap {
        val result = TerritoryValueMap()
        val territories = board.territories
        for (territory in territories) {
            if (territory.owner === board.currentPlayer) {
                result.addValue(territory, adjacentValue * territory.adjacent.size)
            }
            if (territory.continent != null) {
                var neutralLeftInContinent = 0
                for (sameContinent in board.getContinent(territory.continent!!)) {
                    if (sameContinent.owner === board.currentPlayer) {
                        result.addValue(territory, friendlyContinentValue)
                    } else if (sameContinent.owner !== Player.NEUTRAL) {
                        result.addValue(territory, hostileContinentValue)
                    }
                    if (sameContinent.owner === Player.NEUTRAL) {
                        neutralLeftInContinent++
                    }
                }
                if (neutralLeftInContinent == 1 && territory.owner === Player.NEUTRAL) {
                    result.addValue(territory, oneNeutralLeftInContinent)
                }
                result.addValue(territory, getContinentValue(board, territory.continent!!))
            }
            val territoriesOwned = board.getTerritoriesOwned(board.currentPlayer)
            val size = territoriesOwned.size.toDouble()
            val size1 = territories.size.toDouble()
            val domination: Boolean = size/ size1 >= dominationThreshold
            if (territory.owner === board.currentPlayer
                && isLockedIn(territory, !domination)
            ) {
                result.addValue(territory, lockedInValue)
            }
            result.addValue(
                territory, (if (domination) dominationUnitMultiplier else unitMultiplier)
                        * territory.force.getRegularUnits()
            )
            if (board.turnMode == TurnMode.DECLARE_FREE_MOVES
                || board.turnMode == TurnMode.COMPLETE_FREE_MOVE
            ) {
                result.addValue(
                    territory, -1 * specialUnitMultiplier
                            * territory.force.specialUnits.size
                )
            } else {
                result.addValue(
                    territory, specialUnitMultiplier
                            * territory.force.specialUnits.size
                )
            }
            if (territory.isLandingSite) {
                result.addValue(territory, landingSiteValue)
            }
            if (territory.isPlague) {
                result[territory] = 0.0
            }
        }
        for (territory in board.getTerritoriesOwned(Player.NEUTRAL)) {
            result.addValue(territory!!, neutralValue)
        }
        return result
    }

    protected fun isLockedIn(territory: Territory, considerContinentBorders: Boolean): Boolean {
        if (territory.isLandingSite) {
            return false
        }
        for (adjacent in territory.adjacent) {
            if (adjacent.owner !== territory.owner
                || considerContinentBorders && adjacent.continent != territory.continent
            ) {
                return false
            }
        }
        return true
    }

    protected fun getContinentValue(board: Board, continent: Continent): Double {
        var result = 0.0
        for (territory in board.getContinent(continent)) {
            result += if (isLockedIn(territory, true)) {
                continentLockedInValue
            } else {
                continentNotLockedInValue
            }
        }
        return result
    }

    init {
        // Disable random attacking
        maxRandomAttacksPerTurn = 0
        minRandomAttacksPerTurn = 0
    }
}