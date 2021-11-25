/*
 * DefaultRules.java
 *
 * Created on July 12, 2005, 11:04 AM
 *
 */
package org2.invade.rules

import org2.invade.*

import org2.invade.commandcards.*
import org2.invade.commandcards.InvadeEarth
import org2.invade.model.Board
import org2.invade.model.Card
import org2.invade.model.CommonBoardEvents
import org2.invade.model.CommonBoardMethods
import java.awt.Color
import java.util.*
import kotlin.Throws

open class DefaultRules : ClassicRules() {
    override fun toString(): String {
        return "Invade Earth A.D. 2210"
    }

    var maxCardsPerTurn = 4 // < 0 indicates unlimited
    var evenDistributionSpecial = 1
    var startingEnergy = 3
    var numberDevastated = 4
    override fun createGameAlgorithm(): GameAlgorithm {
        return DefaultGameAlgorithm()
    }

    override fun getStartingDecks(board: Board): List<PlayableDeck> {
        val result: MutableList<PlayableDeck> = ArrayList()
        val landDeck = PlayableDeck()
        landDeck.name = "Land Command Card"
        landDeck.requiredUnit = LAND
        landDeck.add(
            AssembleMODs(LAND, 1, TerritoryType.LAND),
            AssembleMODs(LAND, 1, TerritoryType.LAND),
            AssembleMODs(LAND, 1, TerritoryType.LAND),
            Reinforcements(LAND, 0, TerritoryType.LAND),
            Reinforcements(LAND, 0, TerritoryType.LAND),
            Reinforcements(LAND, 0, TerritoryType.LAND),
            DeathTrap(LAND, 3, TerritoryType.LAND, "Land Death Trap"),
            StealthMODs(LAND, 0, TerritoryType.LAND),
            StealthMODs(LAND, 0, TerritoryType.LAND),
            StealthMODs(LAND, 0, TerritoryType.LAND),
            StealthMODs(LAND, 0, TerritoryType.LAND),
            StealthMODs(LAND, 0, TerritoryType.LAND),
            StealthStation(LAND, 0, TerritoryType.LAND),
            ScoutForces(LAND, 0, TerritoryType.LAND),
            ScoutForces(LAND, 0, TerritoryType.LAND),
            ScoutForces(LAND, 0, TerritoryType.LAND),
            ColonyInfluence(LAND, 0),
            ColonyInfluence(LAND, 0),
            FrequencyJam(LAND, 0),
            FrequencyJam(LAND, 0)
        )
        result.add(landDeck)
        val navalDeck = PlayableDeck()
        navalDeck.name = "Naval Command Card"
        navalDeck.requiredUnit = NAVAL
        navalDeck.add(
            AssembleMODs(NAVAL, 1, TerritoryType.WATER),
            AssembleMODs(NAVAL, 1, TerritoryType.WATER),
            AssembleMODs(NAVAL, 1, TerritoryType.WATER),
            Reinforcements(NAVAL, 0, TerritoryType.WATER),
            Reinforcements(NAVAL, 0, TerritoryType.WATER),
            DeathTrap(NAVAL, 3, TerritoryType.WATER, "Water Death Trap"),
            StealthMODs(NAVAL, 0, TerritoryType.WATER),
            StealthMODs(NAVAL, 0, TerritoryType.WATER),
            StealthMODs(NAVAL, 0, TerritoryType.WATER),
            StealthMODs(NAVAL, 0, TerritoryType.WATER),
            StealthMODs(NAVAL, 0, TerritoryType.WATER),
            HiddenEnergy(NAVAL, 0, TerritoryType.WATER),
            HiddenEnergy(NAVAL, 0, TerritoryType.WATER),
            HiddenEnergy(NAVAL, 0, TerritoryType.WATER),
            HiddenEnergy(NAVAL, 0, TerritoryType.WATER),
            ColonyInfluence(NAVAL, 0),
            ColonyInfluence(NAVAL, 0),
            FrequencyJam(NAVAL, 0),
            FrequencyJam(NAVAL, 0)
        )
        result.add(navalDeck)
        val spaceDeck = PlayableDeck()
        spaceDeck.name = "Space Command Card"
        spaceDeck.requiredUnit = SPACE
        spaceDeck.add(
            AssembleMODs(SPACE, 1, TerritoryType.MOON),
            AssembleMODs(SPACE, 1, TerritoryType.MOON),
            AssembleMODs(SPACE, 1, TerritoryType.MOON),
            Reinforcements(SPACE, 0, TerritoryType.MOON),
            Reinforcements(SPACE, 0, TerritoryType.MOON),
            Reinforcements(SPACE, 0, TerritoryType.MOON),
            DeathTrap(SPACE, 3, TerritoryType.MOON, "Orbital Mines"),
            DeathTrap(SPACE, 3, TerritoryType.MOON, "Orbital Mines"),
            StealthMODs(SPACE, 0, TerritoryType.MOON),
            StealthMODs(SPACE, 0, TerritoryType.MOON),
            StealthMODs(SPACE, 0, TerritoryType.MOON),
            StealthMODs(SPACE, 0, TerritoryType.MOON),
            StealthMODs(SPACE, 0, TerritoryType.MOON),
            ColonyInfluence(SPACE, 0),
            ColonyInfluence(SPACE, 0),
            FrequencyJam(SPACE, 0),
            FrequencyJam(SPACE, 0),
            EnergyExtraction(SPACE, 1, TerritoryType.MOON),
            InvadeEarth(SPACE, 0),
            InvadeEarth(SPACE, 0),
            InvadeEarth(SPACE, 0)
        )
        result.add(spaceDeck)
        val diplomatDeck = PlayableDeck()
        diplomatDeck.name = "Diplomat Command Card"
        diplomatDeck.requiredUnit = DIPLOMAT
        diplomatDeck.add(
            ColonyInfluence(DIPLOMAT, 0),
            ColonyInfluence(DIPLOMAT, 0),
            ColonyInfluence(DIPLOMAT, 0),
            ColonyInfluence(DIPLOMAT, 0),
            TerritorialStation(DIPLOMAT, 1),
            TerritorialStation(DIPLOMAT, 1),
            TerritorialStation(DIPLOMAT, 1),
            DecoysRevealed(DIPLOMAT, 0),
            DecoysRevealed(DIPLOMAT, 0),
            Evacuation(DIPLOMAT, 0),
            Evacuation(DIPLOMAT, 0),
            Redeployment(DIPLOMAT, 0),
            Redeployment(DIPLOMAT, 0),
            Redeployment(DIPLOMAT, 0),
            MODReduction(DIPLOMAT, 2),
            MODReduction(DIPLOMAT, 2),
            EnergyCrisis(DIPLOMAT, 0),
            EnergyCrisis(DIPLOMAT, 0),
            CeaseFire(DIPLOMAT, 2),
            CeaseFire(DIPLOMAT, 2)
        )
        result.add(diplomatDeck)
        val nuclearDeck = PlayableDeck()
        nuclearDeck.name = "Nuclear Command Card"
        nuclearDeck.requiredUnit = NUCLEAR
        nuclearDeck.add(
            Armageddon(NUCLEAR, 4),
            RocketStrike(NUCLEAR, 2, TerritoryType.LAND),
            RocketStrike(NUCLEAR, 2, TerritoryType.LAND),
            RocketStrike(NUCLEAR, 2, TerritoryType.WATER),
            RocketStrike(NUCLEAR, 2, TerritoryType.WATER),
            RocketStrike(NUCLEAR, 2, TerritoryType.MOON),
            RocketStrike(NUCLEAR, 2, TerritoryType.MOON),
            ScatterBomb(NUCLEAR, 1, TerritoryType.LAND, 3),
            ScatterBomb(NUCLEAR, 1, TerritoryType.LAND, 3),
            ScatterBomb(NUCLEAR, 1, TerritoryType.LAND, 3),
            ScatterBomb(NUCLEAR, 1, TerritoryType.WATER, 2),
            ScatterBomb(NUCLEAR, 1, TerritoryType.WATER, 2),
            ScatterBomb(NUCLEAR, 1, TerritoryType.MOON, 2),
            ScatterBomb(NUCLEAR, 1, TerritoryType.MOON, 2),
            ContinentalBomb(NUCLEAR, 3, TerritoryType.LAND, "The Mother"),
            ContinentalBomb(NUCLEAR, 3, TerritoryType.WATER, "Aqua Brother"),
            ContinentalBomb(NUCLEAR, 3, TerritoryType.MOON, "Nicky Boy"),
            AssassinBomb(NUCLEAR, 1),
            AssassinBomb(NUCLEAR, 1),
            AssassinBomb(NUCLEAR, 1)
        )
        result.add(nuclearDeck)
        return result
    }

    // Eliminate unused properties so they will not be displayed in RulesDialog
    @get:SuppressedProperty
    override var wildCardCount: Int
        get() = 0
        set(wildCardCount) {
            super.wildCardCount = wildCardCount
        }

    @get:SuppressedProperty
    override var bonusValues: IntArray
        get() = intArrayOf()
        set(bonusValues) {
            super.bonusValues = bonusValues
        }

    @get:SuppressedProperty
    override var bonusAddend: Int
        get() = 0
        set(bonusAddend) {
            super.bonusAddend = bonusAddend
        }

    @get:SuppressedProperty
    override var maxCardsAtTurnStart: Int
        get() = 0
        set(maxCardsAtTurnStart) {
            super.maxCardsAtTurnStart = maxCardsAtTurnStart
        }

    @get:SuppressedProperty
    override var maxCardsAfterCapture: Int
        get() = 0
        set(maxCardsAfterCapture) {
            super.maxCardsAfterCapture = maxCardsAfterCapture
        }

    @get:SuppressedProperty
    override var ownTerritoryCardBonus: Int
        get() = 0
        set(ownTerritoryCardBonus) {
            super.ownTerritoryCardBonus = ownTerritoryCardBonus
        }

    @get:SuppressedProperty
    override var isOnlyOneOwnTerritoryBonus: Boolean
        get() = false
        set(isOnlyOneOwnTerritoryBonus) {
            super.isOnlyOneOwnTerritoryBonus = isOnlyOneOwnTerritoryBonus
        }

    internal open inner class DefaultGameAlgorithm : ClassicGameAlgorithm() {
        @Throws(EndGameException::class)
        override fun startGame(board: Board, gameThread: GameThread) {
            this.board = board
            this.gameThread = gameThread
            board!!.sendMessage(" -- Game start -- ")
            board.resetDecks()
            devastateTerritories()
            receiveStartingEnergy()
            receiveStartingRegularUnits()
            claimTerritories()
            checkAllForElimination()
            evenDistribution(evenDistributionRegular)
            board.currentPlayer = board.players[0]
            receiveStartingSpecialUnits()
            evenDistribution(evenDistributionSpecial)
            while (CommonBoardMethods.areMultiplePlayersAlive(board)
                && (endYear < 0 || board.year < endYear)
            ) {
                board.year = board.year + 1
                placeBids()
                chooseTurnOrder()
                for (player in board.players) {
                    if (!player.isAlive) {
                        continue
                    }
                    board.currentPlayer = player
                    board.attackingTerritory = null
                    board.defendingTerritory = null
                    board.turnMode = TurnMode.TURN_START
                    CommonBoardEvents.checkCardsInPlay(board, gameThread)
                    checkAllForElimination()
                    if (!player.isAlive) {
                        continue
                    }
                    receiveSupplies()
                    checkAllForElimination()
                    if (!player.isAlive) {
                        continue
                    }
                    CommonBoardEvents.placeReinforcements(board, gameThread)
                    buyUnits()
                    CommonBoardEvents.checkCardsInPlay(board, gameThread)
                    CommonBoardEvents.placeReinforcements(board, gameThread)
                    buyCards()
                    CommonBoardEvents.checkCardsInPlay(board, gameThread)
                    CommonBoardEvents.placeReinforcements(board, gameThread)
                    declareInvasions()
                    declareFreeMoves()
                    checkAllForElimination()
                }
            }
            board.sendMessage("End of game")
            CommonBoardEvents.getAcknowledgements(
                board, gameThread,
                TurnMode.ACKNOWLEDGE_GAME_OVER, board.livingPlayers
            )
            board.turnMode = TurnMode.GAME_OVER
            board.sendMessage(" -- Game over --")
        }

        @Throws(EndGameException::class)
        open fun devastateTerritories() {
            for (i in 0 until numberDevastated) {
                // Draw but do not discard
                board!!.getTerritoryDeck(TerritoryType.LAND).draw()!!.setDevastated(true, board!!)
            }
        }

        @Throws(EndGameException::class)
        fun receiveStartingEnergy() {
            for (player in board!!.players) {
                player.addEnergy(startingEnergy)
            }
        }

        @Throws(EndGameException::class)
        open fun receiveStartingSpecialUnits() {
            val starting = Force()
            starting.specialUnits.add(SPACE_STATION)
            starting.specialUnits.add(DIPLOMAT)
            starting.specialUnits.add(LAND)
            for (player in board!!.players) {
                player.reinforcements!!.add(starting)
            }
        }

        @Throws(EndGameException::class)
        fun placeBids() {
            val choices: MutableList<PlayerChoice?> = ArrayList()
            board!!.turnMode = TurnMode.BID
            for (player in board!!.livingPlayers) {
                board!!.currentPlayer = player
                val value = gameThread!!.take() as Int
                choices.add(PlayerChoice(player, value + getBidModifier(board!!)))
            }
            Collections.shuffle(choices, board!!.random) // Tie breakers are random
            Collections.sort(choices)
            Collections.reverse(choices)
            board!!.players.removeAll(board!!.livingPlayers)
            for (bid in choices) {
                board!!.players.add(bid!!.player)
                board!!.currentPlayer = bid.player
                bid.player.addEnergy(-(bid.choice - getBidModifier(board!!)))
            }
        }

        fun getBidModifier(board: Board): Int {
            var modifier = 0
            for (card in board.cardsInPlay) {
                if (card is EconomicCard
                    && card.player === board.currentPlayer
                ) {
                    modifier += (card as EconomicCard).getBidChange(board)
                }
            }
            return modifier
        }

        @Throws(EndGameException::class)
        fun chooseTurnOrder() {
            val choices: MutableList<PlayerChoice> = ArrayList()
            board!!.turnMode = TurnMode.CHOOSE_ORDER
            board!!.turnChoices.clear()
            for (i in 1..board!!.livingPlayers.size) {
                board!!.turnChoices.add(i)
            }
            for (player in board!!.livingPlayers) {
                board!!.currentPlayer = player
                val value = gameThread!!.take() as Int
                board!!.sendMessage(player.name + " selects turn order #" + value)
                choices.add(PlayerChoice(player, value))
                board!!.turnChoices.remove(Integer.valueOf(value))
            }
            Collections.sort(choices)
            board!!.players.removeAll(board!!.livingPlayers)
            for (choice in choices) {
                board!!.players.add(choice.player)
            }
        }

        @Throws(EndGameException::class)
        override fun receiveSupplies() {
            val player = board!!.currentPlayer
            val supply = (CommonBoardMethods.getBasicSupply(board, board!!.currentPlayer)
                    + CommonBoardMethods.getContinentBonuses(board, board!!.currentPlayer))
            player.addEnergy(supply)
            player.reinforcements!!.addRegularUnits(supply)
            board!!.sendMessage(player.name + " receives " + supply + " units and " + currencyName!!.toLowerCase())

            // Space stations generate one unit per turn
            for (territory in board!!.territories) {
                if (territory.owner === player
                    && territory.force.specialUnits.contains(
                        SPACE_STATION
                    )
                ) {
                    territory.force.addRegularUnits(1)
                }
            }
        }

        @Throws(EndGameException::class)
        fun buyUnits() {
            while (true) {
                board!!.turnMode = TurnMode.BUY_UNITS
                val taken = gameThread!!.take()
                if (taken === SpecialMove.END_MOVE) {
                    break
                }
                val unit = taken as SpecialUnit
                board!!.sendMessage(board!!.currentPlayer.name + " buys a " + unit)
                board!!.currentPlayer.addEnergy(-unit.price)
                board!!.currentPlayer.reinforcements!!.specialUnits.add(unit)
            }
        }

        @Throws(EndGameException::class)
        fun buyCards() {
            var i = 0
            while (maxCardsPerTurn < 0
                || i < maxCardsPerTurn
            ) {
                board!!.turnMode = TurnMode.BUY_CARDS
                val taken = gameThread!!.take()
                if (taken === SpecialMove.END_MOVE) {
                    break
                }
                val deck = taken as PlayableDeck
                board!!.sendMessage(board!!.currentPlayer.name + " buys a " + deck)
                board!!.currentPlayer.addEnergy(-deck.getPrice(board))
                board!!.currentPlayer.cards.add(deck.draw())
                ++i
            }
        }

        @Throws(EndGameException::class)
        override fun receiveContestedTerritoryBonus() {
            board!!.currentPlayer.addEnergy(1)
            drawCard()
        }

        override fun surrenderCard(card: Card) {
            card.deck!!.discard(card)
        }

        override fun afterCardSurrender() {}
    }

    override fun getUnitsForPurchase(): List<SpecialUnit> {
        return Arrays.asList(
            *arrayOf(
                SPACE_STATION, LAND, DIPLOMAT, NAVAL, SPACE, NUCLEAR
            )
        )
    }

    override fun hasAttackBonus(
        specialUnit: SpecialUnit?,
        territoryType: TerritoryType?
    ): Boolean {
        if (specialUnit == LAND && territoryType == TerritoryType.LAND) {
            return true
        } else if (specialUnit == NAVAL && territoryType == TerritoryType.WATER) {
            return true
        } else if (specialUnit == SPACE && territoryType == TerritoryType.MOON) {
            return true
        } else if (specialUnit == NUCLEAR) {
            return true
        }
        return false
    }

    @SuppressedProperty
    override fun getCurrencyName(): String? {
        return "Energy"
    }

    @SuppressedProperty
    override fun getTurnName(): String {
        return "Year"
    }

    companion object {
        @JvmField
        val SPACE_STATION = SpecialUnit(
            "Space Station", 5, Color.BLACK, false, true,
            false, 4, 1, -1, "spacestation.png"
        )
        val LAND = SpecialUnit(
            "Land Commander", 3,
            TerritoryType.LAND.color, true, true, false, 1, -1, -1,
            "land.png"
        )
        @JvmField
        val DIPLOMAT = SpecialUnit(
            "Diplomat", 3, Color(0, 96, 64),
            true, true, false, 1, -1, -1, "diplomat.png"
        )
        val NAVAL = SpecialUnit(
            "Naval Commander", 3,
            TerritoryType.WATER.color, true, true, false, 1, -1, -1,
            "naval.png"
        )
        val SPACE = SpecialUnit(
            "Space Commander", 3,
            TerritoryType.MOON.color, true, true, false, 1, -1, -1,
            "space.png"
        )
        val NUCLEAR = SpecialUnit(
            "Nuclear Commander", 3, Color(255, 128, 0),
            true, true, false, 1, -1, -1, "nuclear.png"
        )
    }

    init {
        evenDistributionRegular = 3
        endYear = 5
        contestedTerritoriesNeeded = 3
        isAcknowledgeInvasions = true
        isAllowLongFreeMoves = true
    }
}