/*
 * GodstormRules.java
 *
 * Created on August 26, 2005, 11:03 AM
 *
 */
package org2.invade.rules

import org2.invade.*
import org2.invade.gui.MapIcon
import org2.invade.miraclecards.*
import org2.invade.model.*
import org2.invade.thread.GameThread
import java.awt.Color
import java.util.*
import javax.swing.Icon

class GodstormRules : DefaultRules() {
    override fun toString(): String {
        return "Pantheon (Unfinished)"
    }

    var numberPlagued = 4
    var baseGodswarDice = 3
    override fun createGameAlgorithm(): GameAlgorithm {
        return GodstormGameAlgorithm()
    }

    override fun getStartingDecks(board: Board): List<PlayableDeck> {
        val result: MutableList<PlayableDeck> = ArrayList()
        val warDeck = PlayableDeck()
        warDeck.name = "War God Miracle"
        warDeck.setPrice(2)
        warDeck.requiredUnit = WAR
        warDeck.add(
            VisionsBecomeReal(0),
            EaglesTakeWing(1),
            FaithShallDeliver(1, 2),
            TheSirenCalls(3),
            PrayersAreAnswered(0, 6),
            TheFaithfulGather(0, 2),
            AnEmpireIsBorn(0),
            HeroesAreBorn(0, 3),
            OurFaithIsOurStrength(0, 2),
            TheSunGrowsCold(0),
            StormsRage(0, 6),
            ChampionsArise(0),
            TimeStandsStill(4, 1),
            TheLandIsPurged(2),
            TheTempleFalls(0),
            AShrineIsPlundered(1),
            OnlyAshRemains(0)
        )
        result.add(warDeck)
        val deathDeck = PlayableDeck()
        deathDeck.name = "Death God Miracle"
        deathDeck.setPrice(2)
        deathDeck.requiredUnit = DEATH
        deathDeck.add(
            CropsWither(2),
            CropsWither(2),
            TheDeadWalk(2, 6),
            TheDeadWalk(2, 6),
            RagnarokCometh(3),
            TheYoungGrowOld(2),
            DeathsDoorCloses(2),
            BloodCoatsTheLand(1),
            TheGroundShakes(2),
            TheSeaIsYourTomb(3, "Atlantis"),
            TheMightyHaveFallen(4, 3),
            DiamondsTurnToRust(3),
            FireRainsDown(4),
            TheGodsForsakeUs(3),
            ParadiseIsLost(2),
            TheTrojanHorseIsRevealed(2, 6),
            TheWatersBoil(4)
        )
        result.add(deathDeck)
        val skyDeck = PlayableDeck()
        skyDeck.name = "Sky God Miracle"
        skyDeck.setPrice(2)
        skyDeck.requiredUnit = SKY
        skyDeck.add(
            EnemiesConvert(2, 2),
            YourIdolIsFalse(1),
            TheFogLifts(0, 4),
            TheFogLifts(0, 4),
            TheMightyTurnMeek(0),
            TheMightyTurnMeek(0),
            FireSearsTheSky(0, 4),
            FireSearsTheSky(0, 4),
            SwordsBecomePlowshares(1, 6),
            SwordsBecomePlowshares(1, 6),
            ThousandWorkersAmass(0),
            ThousandWorkersAmass(0),
            MenBecomeWarriors(1, 3),
            MenBecomeWarriors(1, 3),
            LavaErupts(2, 6),
            ThisGroundIsSacred(3)
        )
        result.add(skyDeck)
        val magicDeck = PlayableDeck()
        magicDeck.name = "Magic Goddess Miracle"
        magicDeck.setPrice(2)
        magicDeck.requiredUnit = MAGIC
        magicDeck.add(
            DrawEachTurn("The Golden Fleece", warDeck),
            DrawEachTurn("Arawn's Cauldron of Life", deathDeck),
            DrawEachTurn("The Great Pyramids", skyDeck),
            Stonehenge(),
            TheWineOfEternalLife(1),
            FreyasTearsOfGold(1),
            PandorasBox(deathDeck),
            TheTabletsOfDestiny(),
            GungnirSpearOfOdin(),
            Excalibur(2),
            MjolnirHammerOfThor(3),
            TheBookOfTheDead(),
            TheTreeOfLife(),
            AegisShieldOfAthena()
        )
        result.add(magicDeck)
        return result
    }

    internal inner class GodstormGameAlgorithm : DefaultGameAlgorithm() {
        // So the sky labor can only be completed once per turn
        protected var skyLaborComplete = false

        // This stuff happens at the beginning of the game
        @Throws(EndGameException::class)
        override fun devastateTerritories() {
            board!!.sendMessage("BETA WARNING:  This rule set is not fully tested.")
            board!!.sendMessage("Please report any bugs you find.")
            super.devastateTerritories()
            afflictTerritoriesWithPlague()

            // Create the heavens
            for (player in board!!.players) {
                val heaven = Heaven()
                board!!.currentPlayer = player
                heaven.play(board!!, gameThread!!)
            }

            // Add rules that are implemented by cards
            ForcePlayMagicCards().play(board!!, gameThread!!)
            val relicTerritoryBonus = RelicTerritoryBonus()
            relicTerritoryBonus.addBonus("Mjolnir, Hammer of Thor", "Thule", 1)
            relicTerritoryBonus.addBonus("The Tree of Life", "Babylon", 1)
            relicTerritoryBonus.addBonus("Pandora's Box", "Graecia", 1)
            relicTerritoryBonus.addBonus("Stonehenge", "Anglia", 1)
            relicTerritoryBonus.addBonus("The Great Pyramids", "Egypt", 1)
            relicTerritoryBonus.play(board!!, gameThread!!)
        }

        @Throws(EndGameException::class)
        fun afflictTerritoriesWithPlague() {
            for (i in 0 until numberPlagued) {
                val territory = board!!.getTerritoryDeck(TerritoryType.LAND).draw()!!
                territory.isPlague = true
                board!!.getTerritoryDeck(TerritoryType.LAND).discard(territory)
            }
            Collections.shuffle(
                board!!.getTerritoryDeck(TerritoryType.LAND).cards,
                board!!.random
            )
        }

        @Throws(EndGameException::class)
        override fun receiveStartingSpecialUnits() {
            val starting = Force()
            starting.specialUnits.add(TEMPLE)
            starting.specialUnits.add(WAR)
            for (player in board!!.players) {
                player.reinforcements!!.add(starting)
            }
        }

        @Throws(EndGameException::class)
        override fun receiveSupplies() {
            val player = board!!.currentPlayer
            CommonBoardEvents.checkCardsInPlay(board, gameThread)
            CommonBoardEvents.placeReinforcements(board, gameThread)

            // Temples generate one unit and one faith (energy) per turn.
            // Also, players resurrect one unit from each crypt
            // to any temple each turn.
            var resurrection = 0
            for (territory in board!!.territories) {
                if (territory.owner === player) {
                    for (unit in territory.force.specialUnits) {
                        if (unit == TEMPLE) {
                            territory.force.addRegularUnits(1)
                            player.addEnergy(1)
                        }
                        if (unit == CRYPT) {
                            var maxPerCrypt = 1
                            if (hasCardInPlay(board!!.currentPlayer, TheScalesOfOsiris::class.java)) {
                                maxPerCrypt *= 2
                            }
                            val amount = Math.min(maxPerCrypt, territory.force.getRegularUnits() - 1)
                            if (amount > 0) {
                                resurrection += amount
                                territory.force.setRegularUnits(
                                    territory.force.getRegularUnits() - amount
                                )
                            }
                        }
                    }
                }
            }

            // Force placement of resurrected units in temples
            if (resurrection > 0
                && board!!.getUnitCount(board!!.currentPlayer, TEMPLE) > 0
            ) {
                board!!.sendMessage("The priests of $player celebrate a resurrection ($resurrection)")
                val old = board!!.moveVerifier
                board!!.moveVerifier = ResurrectionMoveVerifier()
                player.reinforcements!!.addRegularUnits(resurrection)
                CommonBoardEvents.placeReinforcements(board, gameThread)
                board!!.moveVerifier = old
            }
            super.receiveSupplies()
        }

        @Throws(EndGameException::class)
        override fun declareInvasions() {
            skyLaborComplete = false
            board!!.sendMessage("Play miracle cards")
            CommonBoardEvents.getAcknowledgement(board, gameThread, TurnMode.ACKNOWLEDGE_EACH_PLAYER)
            sufferPlague()
            super.declareInvasions()
        }

        @Throws(EndGameException::class)
        fun sufferPlague() {
            for (territory in board!!.getTerritoriesOwned(board!!.currentPlayer)) {
                CommonBoardEvents.sufferPlague(board, territory)
            }
        }

        @Throws(EndGameException::class)
        override fun battle(attackForce: Force, defenseForce: Force) {
            if (hasDeity(attackForce) && hasDeity(defenseForce)) {
                wageGodswar(attackForce, defenseForce)
                return
            }
            super.battle(attackForce, defenseForce)
        }

        @Throws(EndGameException::class)
        override fun beforeRemovingUnits() {
            if (board!!.moveVerifier is InvadeTheUnderworldMoveVerifier) {
                return
            }
            CommonBoardEvents.checkCardsInPlay(board, gameThread)
            val attacker = board!!.attackingTerritory!!.owner
            val defender = board!!.defendingTerritory!!.owner
            if (!board!!.attackingTerritory!!.force.specialUnits.contains(DEATH)) {
                val heaven = Heaven.getHeaven(board!!, defender!!)
                heaven.addUnits(
                    board!!.defendingTerritory!!.numberToDestroy
                )
            }
            val heaven = Heaven.getHeaven(board!!, attacker)
            heaven.addUnits(board!!.attackingTerritory!!.numberToDestroy)
        }

        @Throws(EndGameException::class)
        override fun afterConqueringTerritory() {
            CommonBoardEvents.sufferPlague(board, board!!.defendingTerritory!!)
        }

        override fun attackerWinsTies(attackForce: Force?, defenseForce: Force?): Boolean {
            return attackForce!!.specialUnits.contains(WAR)
        }

        @Throws(EndGameException::class)
        override fun afterRoll(attackForce: Force?, defenseForce: Force?) {
            if (hasTriple(board!!.attackerDice)) {
                laborCompleted(
                    MAGIC, board!!.attackingTerritory!!.owner,
                    "roll at least 3 of the same number"
                )
            }
            if (hasTriple(board!!.defenderDice)) {
                laborCompleted(
                    MAGIC, board!!.defendingTerritory!!.owner,
                    "roll at least 3 of the same number"
                )
            }
            var rerolled = false
            if (board!!.attackingTerritory!!.force.specialUnits.contains(MAGIC)
                || hasCardInPlay(board!!.attackingTerritory!!.owner, GungnirSpearOfOdin::class.java)
            ) {
                if (hasOne(board!!.attackerDice)) {
                    rerolled = true
                    rerollOnes(board!!.attackerDice)
                }
            }
            if (board!!.defendingTerritory!!.force.specialUnits.contains(MAGIC)
                || board!!.defendingTerritory!!.force.specialUnits.contains(TEMPLE)
                || hasCardInPlay(board!!.defendingTerritory!!.owner, GungnirSpearOfOdin::class.java)
            ) {
                if (hasOne(board!!.defenderDice)) {
                    rerolled = true
                    rerollOnes(board!!.defenderDice)
                }
            }
            if (rerolled) {
                afterRoll(attackForce, defenseForce)
            }
        }

        fun hasTriple(dice: List<Die>?): Boolean {
            val diceCopy: List<Die> = ArrayList(dice)
            Collections.sort(diceCopy)
            var value = 0
            var copies = 0
            for (die in diceCopy) {
                if (die.value == value) {
                    copies++
                } else {
                    copies = 1
                    value = die.value
                }
                if (copies >= 3) {
                    return true
                }
            }
            return false
        }

        @Throws(EndGameException::class)
        fun hasOne(dice: List<Die>): Boolean {
            for (die in dice) {
                if (die.value == 1) {
                    return true
                }
            }
            return false
        }

        @Throws(EndGameException::class)
        fun rerollOnes(dice: MutableList<Die>) {
            for (die in dice) {
                if (die!!.value == 1) {
                    die.roll(board!!.random)
                }
            }
            Collections.sort(dice)
            Collections.reverse(dice)
        }

        @Throws(EndGameException::class)
        fun wageGodswar(attackForce: Force, defenseForce: Force) {
            board!!.sendMessage("Godswar!")

            // Choose a god to send in
            // Temporarily set the "defending territory" to the attacking one
            // because other code assumes that CHOOSE_COMMANDER means choose
            // one from the defending territory
            val defendingTerritory = board!!.defendingTerritory
            board!!.turnMode = TurnMode.CHOOSE_COMMANDER
            board!!.defendingTerritory = board!!.attackingTerritory
            board!!.currentPlayer = board!!.defendingTerritory!!.owner
            var force = gameThread!!.take() as Force
            val attackingGod = force.specialUnits[0]
            board!!.defendingTerritory = defendingTerritory
            board!!.currentPlayer = board!!.defendingTerritory!!.owner
            force = gameThread!!.take() as Force
            val defendingGod = force.specialUnits[0]
            var attackDice = baseGodswarDice
            var defenseDice = baseGodswarDice
            attackDice += (Collections.frequency(attackForce.specialUnits, SKY)
                    + board!!.getUnitCount(board!!.attackingTerritory!!.owner, ALTAR))
            defenseDice += (Collections.frequency(defenseForce.specialUnits, SKY)
                    + board!!.getUnitCount(board!!.defendingTerritory!!.owner, ALTAR))
            board!!.attackerDice.clear()
            board!!.defenderDice.clear()
            for (i in 0 until attackDice) {
                board!!.attackerDice.add(Die(board!!.random, DiceType.SIX_SIDED))
            }
            for (i in 0 until defenseDice) {
                board!!.defenderDice.add(Die(board!!.random, DiceType.SIX_SIDED))
            }
            afterRoll(attackForce, defenseForce)
            var attackValue = 0
            var defenseValue = 0
            for (die in board!!.attackerDice) {
                attackValue += die.value
            }
            for (die in board!!.defenderDice) {
                defenseValue += die.value
            }
            attackValue += board!!.attackingTerritory!!.force.mobileIndependentSize
            defenseValue += board!!.defendingTerritory!!.force.mobileIndependentSize
            for (card in board!!.cardsInPlay) {
                if (card is GodswarBonus) {
                    attackValue += (card as GodswarBonus).getGodswarBonusValue(board!!.attackingTerritory!!.owner)
                    defenseValue += (card as GodswarBonus).getGodswarBonusValue(board!!.defendingTerritory!!.owner)
                }
            }
            board!!.sendMessage("Result:  $attackValue vs. $defenseValue")
            if (attackValue > defenseValue || (attackValue == defenseValue
                        && attackerWinsTies(attackForce, defenseForce))
            ) {
                defenseForce.specialUnits.remove(defendingGod)
                board!!.defendingTerritory!!.force.specialUnits.remove(defendingGod)
                board!!.sendMessage("$defendingGod is defeated")
                if (!skyLaborComplete) {
                    skyLaborComplete = true
                    laborCompleted(SKY, board!!.attackingTerritory!!.owner, "defeat an enemy god on your turn")
                }
            } else {
                attackForce.specialUnits.remove(attackingGod)
                board!!.attackingTerritory!!.force.specialUnits.remove(attackingGod)
                board!!.sendMessage("$attackingGod is defeated")
            }
            board!!.currentPlayer = board!!.attackingTerritory!!.owner
            board!!.turnMode = TurnMode.BATTLE_RESULTS
            gameThread!!.take()

            // Force battle round if one side has lost all gods
            if (!(hasDeity(board!!.defendingTerritory!!.force)
                        && hasDeity(board!!.attackingTerritory!!.force))
            ) {
                battle(attackForce, defenseForce)
            }
        }

        @Throws(EndGameException::class)
        override fun declareFreeMoves() {
            super.declareFreeMoves()
            board!!.attackingTerritory = null
            board!!.defendingTerritory = null
            checkAllForElimination()
            if (board!!.currentPlayer.isAlive) {
                embarkFromHeaven()
                invadeTheUnderworld()
            }
        }

        @Throws(EndGameException::class)
        fun embarkFromHeaven() {
            val player = board!!.currentPlayer
            val heavenCard = Heaven.getHeaven(board!!, player)
            if (heavenCard.units > 0) {
                player.reinforcements!!.addRegularUnits(heavenCard.units)
                heavenCard.units = 0
                for (territory in board!!.territories) {
                    if (territory.type === TerritoryType.HEAVEN) {
                        territory.owner = player
                        territory.force.clear()
                        territory.force.addRegularUnits(1)
                    }
                }
                board!!.sendMessage("Embark from Heaven")
                board!!.moveVerifier = EmbarkFromHeavenMoveVerifier()
                CommonBoardEvents.placeReinforcements(board, gameThread)
                board!!.moveVerifier = moveVerifier
            }
        }

        @Throws(EndGameException::class)
        fun invadeTheUnderworld() {
            board!!.sendMessage("Invade the Underworld")
            board!!.moveVerifier = InvadeTheUnderworldMoveVerifier()
            super.declareInvasions()
            board!!.moveVerifier = moveVerifier

            // Return armies (if any) to heaven card
            val player = board!!.currentPlayer
            val heavenCard = Heaven.getHeaven(board!!, player)
            for (territory in board!!.getTerritoriesOwned(
                player, TerritoryType.HEAVEN
            )) {
                heavenCard.addUnits(territory.force.getRegularUnits() - 1)
                territory.force.clear()
                territory.update()
            }
            for (territory in board!!.getTerritoriesOwned(player)) {
                if (territory.force.specialUnits.contains(CRYPT)) {
                    laborCompleted(DEATH, player, "control a crypt at the end of your turn")
                    break
                }
            }
        }

        @Throws(EndGameException::class)
        override fun receiveContestedTerritoryBonus() {
            laborCompleted(WAR, board!!.currentPlayer, "conquer 3 or more territories on your turn")
        }

        @Throws(EndGameException::class)
        fun laborCompleted(god: SpecialUnit, player: Player, laborDescription: String) {
            if (hasAnywhere(player, god)) {
                for (deck in board!!.decks) {
                    if (deck.requiredUnit == god) {
                        val card = deck.draw()
                        if (card != null) {
                            board!!.sendMessage(
                                player.name
                                        + " completes a Labor for the " + god + " ("
                                        + laborDescription + ")"
                            )
                            player.cards.add(card)
                        }
                    }
                }
                CommonBoardEvents.checkCardsInPlay(board, gameThread)
            }
        }

        fun hasAnywhere(player: Player, specialUnit: SpecialUnit?): Boolean {
            for (territory in board!!.getTerritoriesOwned(player)) {
                if (territory.force.specialUnits.contains(specialUnit)) {
                    return true
                }
            }
            return false
        }

        fun hasCardInPlay(player: Player, clazz: Class<out Card?>): Boolean {
            for (card in board!!.cardsInPlay) {
                if (clazz.isInstance(card) && card.player === player) {
                    return true
                }
            }
            return false
        }
    }

    override fun getMoveVerifier(): MoveVerifier {
        return GodstormMoveVerifier()
    }

    override fun getUnitsForPurchase(): List<SpecialUnit> {
        return Arrays.asList(
            *arrayOf(
                TEMPLE, WAR, MAGIC, SKY, DEATH
            )
        )
    }

    override fun getUnitsUsed(): List<SpecialUnit> {
        return Arrays.asList(
            *arrayOf(
                TEMPLE, WAR, MAGIC, SKY, DEATH, ALTAR, CRYPT, GATE
            )
        )
    }

    @SuppressedProperty
    override fun getCurrencyName(): String? {
        return "Faith"
    }

    @SuppressedProperty
    override fun getTurnName(): String {
        return "Epoch"
    }

    override fun getDevastatedIcon(): Icon {
        return MapIcon.SUNK_MARKER
    }

    companion object {
        @JvmField
        val TEMPLE = SpecialUnit("Temple", 5, Color.CYAN, false, true, true, -1, 1, 12, "temple.png")
        @JvmField
        val WAR = SpecialUnit("God of War", 3, Color.RED, true, false, false, 1, -1, -1, "war.png")
        @JvmField
        val MAGIC = SpecialUnit(
            "Goddess of Magic", 3, Color(250, 230, 0),
            true, false, false, 1, -1, -1, "magic.png"
        )
        @JvmField
        val SKY = SpecialUnit(
            "God of the Sky", 3, Color(200, 112, 255),
            true, false, false, 1, -1, -1, "sky.png"
        )
        @JvmField
        val DEATH = SpecialUnit(
            "God of Death", 3, Color(50, 255, 120),
            true, false, false, 1, -1, -1, "death.png"
        )

        /* These cannot be purchased; they exist only on the map. */
        @JvmField
        val CRYPT = SpecialUnit("Crypt", 5, Color.GRAY, false, true, true, -1, -1, -1, "crypt.png")
        @JvmField
        val ALTAR = SpecialUnit("Altar", 5, Color(255, 128, 0), false, true, true, -1, -1, -1, "altar.png")
        @JvmField
        val GATE = SpecialUnit("Gate", 5, Color.BLACK, false, true, true, -1, -1, -1, "gate.png")

        // Used by miracles to check whether the effects should be blocked
        // (e.g. by Aegis, Shield of Athena)
        @JvmStatic
        @Throws(EndGameException::class)
        fun checkForBlock(board: Board, gameThread: GameThread): Boolean {
            /* Make copy so we do not get concurrent modification exceptions
         * when cards are "used up" */
            val cards: List<Card> = ArrayList(board.cardsInPlay)
            for (card in cards) {
                if (card is BlockMiracle) {
                    if ((card as BlockMiracle).checkForBlock(board, gameThread)) {
                        return true
                    }
                }
            }
            return false
        }

        @JvmStatic
        fun hasDeity(force: Force): Boolean {
            for (unit in force.specialUnits) {
                if (isDeity(unit)) {
                    return true
                }
            }
            return false
        }

        // This is a proper method, not a property
        @JvmStatic
        @SuppressedProperty
        fun isDeity(unit: SpecialUnit): Boolean {
            return unit == WAR || unit == MAGIC || unit == SKY || unit == DEATH
        }
    }

    init {
        numberDevastated = 0
        isRandomTerritoryAssignment = true
        isDefenderAcknowledgeInvasions = true
        evenDistributionSpecial = 2
    }
}