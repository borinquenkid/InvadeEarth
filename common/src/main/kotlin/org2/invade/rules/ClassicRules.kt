/*
 * ClassicRules.java
 *
 * Created on July 30, 2005, 9:15 PM
 *
 */
package org2.invade.rules

import org2.invade.*
import org2.invade.classic.BonusCard.Companion.getBonusCards
import org2.invade.classic.BonusCard
import java.util.*
import kotlin.Throws

/**
 *
 * @author Jonathan Crosmer
 */
open class ClassicRules : AbstractRules() {
    override fun toString(): String {
        return "Classic"
    }

    var evenDistributionRegular = 1
    var endYear = -1 // < 0 indicates no end year
    var startingRegularUnits = 40 // for two players
    var startingUnitsSubtrahend = 5 // for each player after the second
    var minStartingUnits = 20
    var contestedTerritoriesNeeded = 1
    var maxFreeMovesPerTurn = 1 // < 0 indicates unlimited
    var isAcknowledgeInvasions = false
    var isDefenderAcknowledgeInvasions = false
    var isAcknowledgeInvasionOnlyWhenNecessary = true
    open var wildCardCount = 2
    open var bonusValues = intArrayOf(4, 6, 8, 12, 15)
    open var bonusAddend = 5 // < 0 indicates reset result index
    open var maxCardsAtTurnStart = 4 // < 0 indicates unlimited
    open var maxCardsAfterCapture = 5 // < 0 indicates unlimited
    open var ownTerritoryCardBonus = 2
    open var isOnlyOneOwnTerritoryBonus = true
    var isRandomTerritoryAssignment = false
    override fun createGameAlgorithm(): GameAlgorithm {
        return ClassicGameAlgorithm()
    }

    override fun getStartingDecks(board: Board): List<PlayableDeck> {
        val result: MutableList<PlayableDeck> = ArrayList()
        val deck = PlayableDeck()
        deck.name = BonusCard.DEFAULT_DECK_NAME
        val types = BonusCard.Type.values()
        var index = 0
        for (territory in board.territories) {
            if (territory.type == TerritoryType.LAND) {
                deck.add(BonusCard(types[index], territory))
                index++
                index %= types.size
            }
        }
        for (i in 0 until wildCardCount) {
            deck.add(BonusCard())
        }
        result.add(deck)
        return result
    }

    internal open inner class ClassicGameAlgorithm : GameAlgorithm {
        @JvmField
        protected var board: Board? = null
        @JvmField
        protected var gameThread: GameThread? = null
        private var bonusIndex = 0
        private var cardAtEndOfTurn = false
        @Throws(EndGameException::class)
        override fun startGame(board: Board, gameThread: GameThread) {
            this.board = board
            this.gameThread = gameThread
            board!!.sendMessage(" -- Game start -- ")
            board.resetDecks()
            receiveStartingRegularUnits()
            claimTerritories()
            checkAllForElimination()
            evenDistribution(evenDistributionRegular)
            while (CommonBoardMethods.areMultiplePlayersAlive(board)
                && (endYear < 0 || board.year < endYear)
            ) {
                board.year = board.year + 1
                for (player in board.players) {
                    board.turnMode = TurnMode.TURN_START
                    CommonBoardEvents.checkCardsInPlay(board, gameThread)
                    if (!player.isAlive) {
                        continue
                    }
                    cardAtEndOfTurn = false
                    board.currentPlayer = player
                    board.attackingTerritory = null
                    board.defendingTerritory = null
                    receiveSupplies()
                    checkAllForElimination()
                    if (!player.isAlive) {
                        continue
                    }
                    CommonBoardEvents.placeReinforcements(board, gameThread)
                    if (maxCardsAtTurnStart < 0
                        || getBonusCards(player.cards).size
                        > maxCardsAtTurnStart
                    ) {
                        forcePlayCard()
                    }
                    declareInvasions()
                    checkAllForElimination()
                    if (!player.isAlive) {
                        continue
                    }
                    if (cardAtEndOfTurn) {
                        drawCard()
                    }
                    declareFreeMoves()
                    checkAllForElimination()
                }
            }
            board.turnMode = TurnMode.GAME_OVER
            board.sendMessage(" -- Game over --")
        }

        @Throws(EndGameException::class)
        fun receiveStartingRegularUnits() {
            var count = startingRegularUnits
            count -= (board!!.players.size - 2) * startingUnitsSubtrahend
            count = Math.min(Math.max(count, minStartingUnits), startingRegularUnits)
            CommonBoardEvents.receiveStartingRegularUnits(board, count)
        }

        @Throws(EndGameException::class)
        open fun claimTerritories() {
            Collections.shuffle(board!!.players, board!!.random)
            board!!.currentPlayer = board!!.players[0]
            val territories = board!!.getTerritoriesOwned(Player.NEUTRAL, TerritoryType.LAND)
            while (!territories.isEmpty()
                && board!!.currentPlayer.reinforcements!!.getRegularUnits() > 0
            ) {
                board!!.turnMode = TurnMode.CLAIM_TERRITORIES
                var territory: Territory
                territory = if (isRandomTerritoryAssignment) {
                    territories[board!!.random.nextInt(territories.size)]
                } else {
                    gameThread!!.take() as Territory
                }
                territory.owner = board!!.currentPlayer
                territories.remove(territory)

                //dan added this
                board!!.attackingTerritory = territory
                board!!.currentPlayer.reinforcements!!.addRegularUnits(-1)
                territory.force.addRegularUnits(1)
                CommonBoardEvents.checkCardsInPlay(board, gameThread)
                board!!.nextPlayer()
            }
            //dan added this
            board!!.attackingTerritory = null
        }

        @Throws(EndGameException::class)
        fun evenDistribution(number: Int) {
            while (true) {
                var allPlaced = true
                for (player in board!!.players) {
                    allPlaced = allPlaced and player.reinforcements!!.isEmpty
                }
                if (allPlaced) {
                    break
                }
                board!!.turnMode = TurnMode.EVEN_REINFORCEMENTS
                board!!.numberToPlace = number
                while (!board!!.currentPlayer.reinforcements!!.isEmpty &&
                    board!!.numberToPlace > 0
                ) {
                    val duple = gameThread!!.take() as ForcePlacement
                    val territory = duple.territory
                    val force = duple.force
                    board!!.currentPlayer.reinforcements!!.subtract(force)
                    territory.force.add(force)
                    board!!.numberToPlace = board!!.numberToPlace - force.size
                }
                board!!.nextPlayer()
            }
        }

        @Throws(EndGameException::class)
        open fun receiveSupplies() {
            CommonBoardEvents.checkCardsInPlay(board, gameThread)
            val player = board!!.currentPlayer
            val supply = (CommonBoardMethods.getBasicSupply(board, board!!.currentPlayer)
                    + CommonBoardMethods.getContinentBonuses(board, board!!.currentPlayer))
            player.reinforcements!!.addRegularUnits(supply)
            board!!.sendMessage(player.name + " receives " + supply + " units")
        }

        @Throws(EndGameException::class)
        fun drawCard() {
            var canDraw = false
            for (deck in board!!.decks) {
                if (deck.canDraw(board)) {
                    canDraw = true
                }
            }
            if (!canDraw) {
                return
            }
            board!!.turnMode = TurnMode.DRAW_CARD
            val taken = gameThread!!.take()
            if (taken !== SpecialMove.END_MOVE) {
                val deck = taken as PlayableDeck
                board!!.sendMessage(board!!.currentPlayer.name + " draws a " + deck)
                board!!.currentPlayer.cards.add(deck.draw())
            }
        }

        @Throws(EndGameException::class)
        open fun declareInvasions() {
            val current = board!!.currentPlayer
            board!!.isBeforeFirstInvasion = true
            board!!.isBeforeFirstCard = true
            var contestedTerritoriesTaken = 0
            while (true) {
                CommonBoardEvents.checkCardsInPlay(board, gameThread)
                board!!.currentPlayer = current
                board!!.turnMode = TurnMode.DECLARE_INVASIONS
                board!!.defendingTerritory = null
                val taken = gameThread!!.take()
                if (taken === SpecialMove.END_MOVE) {
                    break
                }
                if (taken is Card) {
                    taken.play(board!!, gameThread!!)
                    board!!.isBeforeFirstCard = false
                    finishSet()
                    continue
                }
                board!!.isBeforeFirstInvasion = false
                board!!.attackingTerritory = (taken as TerritoryDuple).first
                board!!.defendingTerritory = taken.second
                val defender = board!!.defendingTerritory.owner
                board!!.sendMessage(
                    current.name + " invades "
                            + board!!.defendingTerritory.name + " from "
                            + board!!.attackingTerritory.name
                )
                val contested = board!!.defendingTerritory.force.mobileIndependentSize > 0
                if (isAcknowledgeInvasions
                    && board!!.defendingTerritory.owner !== Player.NEUTRAL
                ) {
                    board!!.turnMode = TurnMode.ACKNOWLEDGE_INVASION
                    val ask: MutableList<Player> = ArrayList()
                    for (player in board!!.players) {
                        if (player !== board!!.attackingTerritory.owner
                            && player.isAlive
                        ) {
                            if (isAcknowledgeInvasionOnlyWhenNecessary) {
                                for (card in player.cards) {
                                    board!!.currentPlayer = player
                                    if (card.canPlay(board!!)) {
                                        ask.add(player)
                                        break
                                    }
                                }
                            } else if (isDefenderAcknowledgeInvasions) {
                                if (player === board!!.defendingTerritory.owner) {
                                    ask.add(player)
                                }
                            } else {
                                ask.add(player)
                            }
                        }
                    }
                    CommonBoardEvents.getAcknowledgements(
                        board, gameThread,
                        TurnMode.ACKNOWLEDGE_INVASION,
                        ask
                    )
                }
                if (CommonBoardMethods.isInvasionBlockedByCard(
                        board,
                        board!!.attackingTerritory,
                        board!!.defendingTerritory
                    )
                    || board!!.attackingTerritory.force.mobileIndependentSize <= 1
                ) {
                    continue
                }
                board!!.turnMode = TurnMode.DECLARE_ATTACK_FORCE
                board!!.currentPlayer = board!!.attackingTerritory.owner
                var attackForce =
                    if (board!!.players.contains(board!!.currentPlayer)) gameThread!!.take() as Force else board!!.attackingTerritory.force.getDefaultAttack(
                        board!!.rules
                    )
                if (board!!.defendingTerritory.force.mobileIndependentSize > 0) {
                    board!!.turnMode = TurnMode.DECLARE_DEFENSE_FORCE
                    board!!.currentPlayer = board!!.defendingTerritory.owner
                    val defenseForce =
                        if (board!!.players.contains(board!!.currentPlayer)) gameThread!!.take() as Force else board!!.defendingTerritory.force.getDefaultDefense(
                            board!!.rules
                        )
                    board!!.currentPlayer = board!!.attackingTerritory.owner

                    // Here is where we roll the dice!
                    battle(attackForce, defenseForce)
                    board!!.currentPlayer = board!!.attackingTerritory.owner
                }
                if (board!!.defendingTerritory.force.mobileIndependentSize <= 0) {
                    if (contested) {
                        board!!.sendMessage(
                            board!!.defendingTerritory.name
                                    + " falls"
                        )
                    }
                    attackForce = attackForce.mobileForce
                    board!!.defendingTerritory.owner = board!!.attackingTerritory.owner
                    board!!.attackingTerritory.force.subtract(attackForce)
                    board!!.defendingTerritory.force.add(attackForce)
                    for (special in ArrayList(board!!.defendingTerritory.force.specialUnits)) {
                        if (special.maxOwnable >= 0
                            && board!!.getUnitCount(current, special) > special.maxOwnable
                        ) {
                            board!!.defendingTerritory.force.specialUnits.remove(special)
                        }
                    }
                    if (board!!.attackingTerritory.force.mobileIndependentSize > 1) {
                        freeMove(board!!.attackingTerritory, board!!.defendingTerritory)
                    }
                    afterConqueringTerritory()
                    CommonBoardEvents.checkCardsInPlay(board, gameThread)
                    checkForElimination(defender)
                    if (contested && board!!.defendingTerritory.type !== TerritoryType.UNDERWORLD) {
                        ++contestedTerritoriesTaken
                        if (contestedTerritoriesTaken == contestedTerritoriesNeeded) {
                            receiveContestedTerritoryBonus()
                        }
                    }
                    board!!.attackingTerritory = board!!.defendingTerritory
                    board!!.defendingTerritory = null
                }
            }
            board!!.isBeforeFirstInvasion = false
        }

        @Throws(EndGameException::class)
        open fun battle(attackForce: Force, defenseForce: Force) {
            board!!.attackerDice.clear()
            for (dieType in getAttackDice(
                attackForce,
                board!!.attackingTerritory, board!!.defendingTerritory
            )) {
                board!!.attackerDice.add(Die(board!!.random, dieType))
            }
            Collections.sort(board!!.attackerDice)
            Collections.reverse(board!!.attackerDice)
            board!!.defenderDice.clear()
            for (dieType in getDefenseDice(
                defenseForce,
                board!!.attackingTerritory, board!!.defendingTerritory
            )) {
                board!!.defenderDice.add(Die(board!!.random, dieType))
            }
            Collections.sort(board!!.defenderDice)
            Collections.reverse(board!!.defenderDice)
            afterRoll(attackForce, defenseForce)
            for (i in 0 until Math.min(
                board!!.attackerDice.size,
                board!!.defenderDice.size
            )) {
                if (board!!.attackerDice[i].value
                    > board!!.defenderDice[i].value
                    || (board!!.attackerDice[i].value
                            == board!!.defenderDice[i].value
                            && attackerWinsTies(attackForce, defenseForce))
                ) {
                    board!!.defendingTerritory.addNumberToDestroy(1)
                } else {
                    board!!.attackingTerritory.addNumberToDestroy(1)
                }
            }
            board!!.turnMode = TurnMode.BATTLE_RESULTS
            gameThread!!.take()
            beforeRemovingUnits()
            CommonBoardEvents.checkForDestroyed(board, gameThread, board!!.attackingTerritory)
            CommonBoardEvents.checkForDestroyed(board, gameThread, board!!.defendingTerritory)
        }

        @Throws(EndGameException::class)
        open fun beforeRemovingUnits() {
        }

        // Can be used in subclasses to reroll certain dice, etc.
        @Throws(EndGameException::class)
        open fun afterRoll(attackForce: Force?, defenseForce: Force?) {
        }

        @Throws(EndGameException::class)
        open fun afterConqueringTerritory() {
        }

        open fun attackerWinsTies(attackForce: Force?, defenseForce: Force?): Boolean {
            return false
        }

        @Throws(EndGameException::class)
        open fun receiveContestedTerritoryBonus() {
            cardAtEndOfTurn = true
        }

        @Throws(EndGameException::class)
        open fun declareFreeMoves() {
            board!!.turnMode = TurnMode.DECLARE_FREE_MOVES
            CommonBoardEvents.checkCardsInPlay(board, gameThread)
            val current = board!!.currentPlayer
            var freeMoves = maxFreeMovesPerTurn + current.freeMoves
            current.freeMoves = 0
            var i = 0
            while (freeMoves < 0 || i < freeMoves) {
                board!!.currentPlayer = current
                board!!.turnMode = TurnMode.DECLARE_FREE_MOVES
                val taken = gameThread!!.take()
                if (taken === SpecialMove.END_MOVE) {
                    break
                } else if (taken is Card) {
                    taken.play(board!!, gameThread!!)
                } else {
                    if (freeMove((taken as TerritoryDuple).first, taken.second)) {
                        ++i
                    }
                }
                if (freeMoves >= 0) {
                    // Player might have used a card that awards an additional free move
                    freeMoves += current.freeMoves
                    current.freeMoves = 0
                }
            }
        }

        @Throws(EndGameException::class)
        fun freeMove(from: Territory, to: Territory): Boolean {
            board!!.attackingTerritory = from
            board!!.defendingTerritory = to
            board!!.turnMode = TurnMode.COMPLETE_FREE_MOVE
            val force = gameThread!!.take() as Force
            if (force.isEmpty) {
                return false
            }
            from.force.subtract(force)
            to.force.add(force)
            board!!.sendMessage(
                board!!.currentPlayer.name + " fortifies "
                        + to.name + " from " + from.name
            )
            return true
        }

        @Throws(EndGameException::class)
        fun checkForElimination(player: Player) {
            if (!player.isAlive) {
                return
            }
            val territories = board!!.getTerritoriesOwned(player)
            for (territory in ArrayList(territories)) {
                if (EnumSet.of(TerritoryType.HEAVEN, TerritoryType.UNDERWORLD).contains(territory.type)) {
                    territories.remove(territory)
                }
            }
            if (territories.isEmpty()
                && board!!.players.contains(player)
            ) {
                board!!.sendMessage(
                    "All units under the command of "
                            + player.name + " have surrendered"
                )
                /* "Bonus" will be -2 for second place, -3 for third, etc.,
             * so point system will rank players by reverse order of
             * elimination. */player.bonusPoints = -board!!.livingPlayers.size
                player.isAlive = false
                player.energy = 0
                player.reinforcements = ForceVacuum() // Goodbye units
                player.freeMoves = 0
                for (card in player.cards) {
                    surrenderCard(card)
                }
                player.cards.clear()
                afterCardSurrender()
                // Remove cards that target this player
                for (card in board!!.cardsInPlay) {
                    if (card.player === player) {
                        if (card.deck != null) {
                            card.deck!!.discard(card)
                        }
                    }
                }
                for (territory in board!!.getTerritoriesOwned(player, TerritoryType.UNDERWORLD)) {
                    territory.force.setRegularUnits(0)
                    territory.owner = Player.NEUTRAL
                    for (special in ArrayList(territory.force.specialUnits)) {
                        if (!special.isNeutral) {
                            territory.force.specialUnits.remove(special)
                        }
                    }
                }
            }
        }

        open fun surrenderCard(card: Card) {
            if (board!!.currentPlayer == null) {
                card.deck!!.discard(card)
            } else {
                board!!.currentPlayer.cards.add(card)
            }
        }

        @Throws(EndGameException::class)
        open fun afterCardSurrender() {
            while (getBonusCards(board!!.currentPlayer.cards).size
                > maxCardsAfterCapture
            ) {
                forcePlayCard()
                finishSet()
            }
        }

        @Throws(EndGameException::class)
        fun checkAllForElimination() {
            for (player in board!!.players) {
                checkForElimination(player)
            }
        }

        @Throws(EndGameException::class)
        fun finishSet() {
            checkForSet()
            while (isPlayingSet) {
                forcePlayCard()
                checkForSet()
            }
        }

        val isPlayingSet: Boolean
            get() = !getBonusCards(board!!.cardsInPlay).isEmpty()

        @Throws(EndGameException::class)
        fun checkForSet() {
            val cardSet = getBonusCards(
                board!!.cardsInPlay
            )
            if (cardSet.size == BonusCard.SET_SIZE) {
                receiveBonus(cardSet)
                for (card in cardSet) {
                    board!!.cardsInPlay.remove(card)
                    card.deck!!.discard(card)
                }
            }
        }

        @Throws(EndGameException::class)
        fun receiveBonus(cardSet: List<BonusCard>) {
            for (bonusCard in cardSet) {
                if (bonusCard.territory != null
                    && bonusCard.territory!!.owner
                    === board!!.currentPlayer
                ) {
                    bonusCard.territory!!.force.addRegularUnits(ownTerritoryCardBonus)
                    if (isOnlyOneOwnTerritoryBonus) {
                        break
                    }
                }
            }
            val bonus = cardBonus
            board!!.sendMessage(
                board!!.currentPlayer.name + " receives "
                        + bonus + " units"
            )
            board!!.currentPlayer.reinforcements!!.addRegularUnits(bonus)
            CommonBoardEvents.placeReinforcements(board, gameThread)
        }

        val cardBonus: Int
            get() {
                if (bonusValues.size == 0) {
                    if (bonusAddend <= 0) {
                        return 0
                    }
                    bonusIndex++
                    return bonusIndex * bonusAddend
                }
                var result = 0
                if (bonusIndex < bonusValues.size) {
                    result = bonusValues[bonusIndex]
                } else if (bonusAddend < 0) {
                    bonusIndex = 0
                    result = bonusValues[0]
                } else {
                    result = (bonusValues[bonusValues.size - 1]
                            + (bonusIndex - (bonusValues.size - 1)) * bonusAddend)
                }
                bonusIndex++
                return result
            }

        @Throws(EndGameException::class)
        fun forcePlayCard() {
            board!!.turnMode = TurnMode.FORCE_PLAY_CARD
            (gameThread!!.take() as Card).play(board!!, gameThread!!)
            finishSet()
        }
    }

    override fun getAttackDice(force: Force, from: Territory, to: Territory): List<DiceType> {
        val result: MutableList<DiceType> = ArrayList()
        for (special in force.specialUnits) {
            if (special.isMobile && special.isIndependentUnit) {
                if (hasAttackBonus(special, from.type) ||
                    hasAttackBonus(special, to.type)
                ) {
                    result.add(DiceType.EIGHT_SIDED)
                } else {
                    result.add(DiceType.SIX_SIDED)
                }
            }
        }
        if (force.getRegularUnits() > 0) {
            var i = 0
            while (i < force.getRegularUnits() && result.size < maxAttackDice) {
                result.add(DiceType.SIX_SIDED)
                ++i
            }
        }
        Collections.sort(result)
        while (result.size > maxAttackDice) {
            result.removeAt(0)
        }
        return result
    }

    override fun getDefenseDice(force: Force, from: Territory, to: Territory): List<DiceType> {
        val result: MutableList<DiceType> = ArrayList()
        var maxPower = false
        for (special in force.specialUnits) {
            if (special.isMobile && special.isIndependentUnit) {
                result.add(DiceType.EIGHT_SIDED)
            }
            if (special == DefaultRules.SPACE_STATION
                || special == AmoebaRules.ALIEN_LEADER
            ) {
                maxPower = true
            }
        }
        if (force.getRegularUnits() > 0) {
            var i = 0
            while (i < force.getRegularUnits() && result.size < maxDefenseDice) {
                result.add(DiceType.SIX_SIDED)
                ++i
            }
        }
        if (maxPower) {
            for (i in result.indices) {
                result[i] = DiceType.EIGHT_SIDED
            }
        }
        Collections.sort(result)
        while (result.size > maxDefenseDice) {
            result.removeAt(0)
        }
        return result
    }

    open fun hasAttackBonus(
        specialUnit: SpecialUnit?,
        territoryType: TerritoryType?
    ): Boolean {
        return false
    }
}