/*
 * DefaultMoveVerifier.java
 *
 * Created on August 3, 2005, 1:23 PM
 *
 */
package org2.invade.rules

import org2.invade.*
import org2.invade.model.AbstractMoveVerifier
import org2.invade.model.Board
import org2.invade.model.Card
import org2.invade.model.CommonBoardMethods
import java.util.*

open class DefaultMoveVerifier : AbstractMoveVerifier() {
    @Throws(IllegalMoveException::class)
    override fun verifyWithAssumptions(board: Board, move: Any?) {
        if (move is Card) {
            verify(
                board!!.currentPlayer.cards.contains(move as Card?),
                CARD_NOT_IN_HAND
            )
            verify(move.canPlay(board), ILLEGAL_CARD)
        } else if (board!!.turnMode == TurnMode.FORCE_PLAY_CARD) {
            /* This will not be executed unless an agent ignored a
             * TurnMode.FORCE_PLAY_CARD directive. */
            verify(false, IGNORED_FORCE_PLAY_CARD)
        } else if (board.turnMode == TurnMode.CLAIM_TERRITORIES) {
            verify(
                (move as Territory?)!!.owner === Player.NEUTRAL,
                CLAIM_NEUTRAL
            )
            verify(
                (move as Territory?)!!.type == TerritoryType.LAND,
                CLAIM_LAND
            )
            verifyNotDevastated(move)
        } else if (board.turnMode == TurnMode.EVEN_REINFORCEMENTS || board.turnMode == TurnMode.REINFORCEMENTS) {
            val duple = move as ForcePlacement?
            val territory = duple!!.territory
            val force = duple.force
            verify(
                territory.owner === board.currentPlayer,
                REINFORCE_FRIENDLY
            )
            verify(
                !force.specialUnits.contains(DefaultRules.SPACE_STATION)
                        || territory.type == TerritoryType.LAND, SPACE_STATION_PLACEMENT
            )
            /* Verify that this move will not cause the selected territory
             * to have too many units of a particular type */run {
                val temp = Force()
                temp.add(force)
                temp.add(territory.force)
                for (special in temp.specialUnits) {
                    verify(
                        special.maxPerTerritory < 0
                                || Collections.frequency(temp.specialUnits, special)
                                <= special.maxPerTerritory, UNITS_PER_TERRITORY
                    )
                }
            }
            if (board.turnMode == TurnMode.EVEN_REINFORCEMENTS) {
                verify(
                    force.size <= board.numberToPlace,
                    WRONG_NUMBER_OF_UNITS
                )
            }
        } else if (board.turnMode == TurnMode.DECLARE_INVASIONS) {
            if (!checkForSentinel(SpecialMove.END_MOVE, move!!)) {
                val duple = move as TerritoryDuple?
                verifyInvasion(board, duple!!.first, duple.second)
            }
        } else if (board.turnMode == TurnMode.DECLARE_FREE_MOVES) {
            if (!checkForSentinel(SpecialMove.END_MOVE, move!!)) {
                val duple = move as TerritoryDuple?
                verifyIsFriendly(duple!!.first, board.currentPlayer)
                verifyIsFriendly(duple.second, board.currentPlayer)
                verify(
                    duple.first.force.mobileForce.size > 1,
                    NOT_ENOUGH_UNITS
                )
                verify(
                    board.canFreeMove(duple.first, duple.second),
                    FREE_MOVE_NOT_PERMITTED
                )
            }
        } else if (board.turnMode == TurnMode.BID) {
            verify(
                (move as Int?)!! <= board.currentPlayer.energy,
                NOT_ENOUGH_ENERGY
            )
            verify(move!! >= 0, BID_MUST_BE_NONNEGATIVE)
        } else if (board.turnMode == TurnMode.CHOOSE_ORDER) {
            verify(
                board.turnChoices.contains(move as Int?),
                TURN_ORDER_NOT_AVAILABLE
            )
        } else if (board.turnMode == TurnMode.BUY_UNITS) {
            if (!checkForSentinel(SpecialMove.END_MOVE, move!!)) {
                val special = move as SpecialUnit?
                val player = board.currentPlayer
                verify(player.energy >= special!!.price, NOT_ENOUGH_ENERGY)
                verify(
                    special.maxOwnable < 0
                            || board.getUnitCount(player, special) < special.maxOwnable,
                    UNIT_LIMIT
                )
                verify(
                    special.maxTotal < 0
                            || board.getUnitCount(null, special) < special.maxTotal,
                    UNIT_LIMIT
                )
                if (special == DefaultRules.SPACE_STATION) {
                    verify(
                        CommonBoardMethods.hasRoomFor(
                            board, special,
                            board.getTerritoriesOwned(player, TerritoryType.LAND),
                            Collections.frequency(player.reinforcements!!.specialUnits, special) + 1
                        ),
                        NO_ROOM
                    )
                } else {
                    verify(
                        CommonBoardMethods.hasRoomFor(
                            board, special,
                            board.getTerritoriesOwned(player),
                            Collections.frequency(player.reinforcements!!.specialUnits, special) + 1
                        ), NO_ROOM
                    )
                }
            }
        } else if (board.turnMode == TurnMode.CHOOSE_DESTROYED) {
            verify(
                (move as Force?)!!.mobileIndependentSize
                        == board.damagedTerritory!!.numberToDestroy,
                WRONG_NUMBER_OF_UNITS
            )
            verify(
                move!!.mobileIndependentSize == move!!.size,
                DESTROY_MOBILE_UNITS
            )
        } else if (board.turnMode == TurnMode.DECLARE_ATTACK_FORCE || board.turnMode == TurnMode.COMPLETE_FREE_MOVE || board.turnMode == TurnMode.DECLARE_DEFENSE_FORCE) {
            if (board.turnMode != TurnMode.DECLARE_DEFENSE_FORCE) {
                verify(
                    (move as Force?)!!.mobileIndependentSize <
                            board.attackingTerritory!!.force.mobileIndependentSize,
                    LEAVE_ONE_BEHIND
                )
            }
            if (board.turnMode != TurnMode.COMPLETE_FREE_MOVE) {
                verify((move as Force?)!!.mobileIndependentSize > 0, NEED_UNITS_FOR_BATTLE)
            }
        } else if (board.turnMode == TurnMode.BATTLE_RESULTS || board.turnMode == TurnMode.ACKNOWLEDGE_INVASION || board.turnMode == TurnMode.ACKNOWLEDGE_GAME_OVER || board.turnMode == TurnMode.ACKNOWLEDGE_EACH_PLAYER) {
            verifySentinel(SpecialMove.ACKNOWLEDGE, move!!)
        } else if (board.turnMode == TurnMode.CHOOSE_YES_NO) {
            verify(move is SpecialMove, WRONG_TYPE)
            verify(
                move === SpecialMove.YES || move === SpecialMove.NO,
                "Wrong sentinel type (need yes/no): $move"
            )
        } else if (board.turnMode == TurnMode.DRAW_CARD) {
            if (!checkForSentinel(SpecialMove.END_MOVE, move!!)) {
                verify((move as PlayableDeck?)!!.canDraw(board), CANNOT_DRAW)
            }
        } else if (board.turnMode == TurnMode.BUY_CARDS) {
            if (!checkForSentinel(SpecialMove.END_MOVE, move!!)) {
                verify((move as PlayableDeck?)!!.canBuy(board), CANNOT_BUY)
            }
        } else if (board.turnMode == TurnMode.DESTROY_A_REGULAR_UNIT) {
            val territory = move as Territory?
            verify(
                territory!!.owner === board.currentPlayer,
                DESTROY_IN_FRIENDLY
            )
            verify(
                territory!!.force.getRegularUnits() > 0,
                NOT_ENOUGH_UNITS
            )
        } else if (board.turnMode == TurnMode.CHOOSE_COMMANDER) {
            verify(
                (move as Force?)!!.size == 1 && move!!.getRegularUnits() == 0 && move!!.specialUnits[0].isMobile,
                CHOOSE_COMMANDER
            )
        } else if (board.turnMode == TurnMode.CHOOSE_PLAYER) {
            val castCheck = move as Player?
        } else if (board.turnMode == TurnMode.CHOOSE_TERRITORY) {
            val castCheck = move as Territory?
        }
    }

    companion object {
        /* Error messages for illegal moves */
        const val DEVASTATED = "Select a territory that is not devastated"
        const val CLAIM_NEUTRAL = "Only neutral territories may be claimed"
        const val CLAIM_LAND = "Only land territories may be claimed"
        const val REINFORCE_FRIENDLY = "Reinforcements must be placed in friendly territories"
        const val SPACE_STATION_PLACEMENT = "Space Stations must be placed in land territories"
        const val UNITS_PER_TERRITORY = "Placement would exceed the limit per territory of a special unit"
        const val ATTACK_NOT_PERMITTED = "That attack is impossible"
        const val FREE_MOVE_NOT_PERMITTED = "That free move is impossible"
        const val NOT_ENOUGH_UNITS = "Not enough units"
        const val COMMANDER_NEEDED = "A required commander is not available"
        const val CEASE_FIRE = "Invasion is blocked by an active card"
        const val NOT_ENOUGH_ENERGY = "Not enough available"
        const val BID_MUST_BE_NONNEGATIVE = "Bid must be nonnegative"
        const val TURN_ORDER_NOT_AVAILABLE = "Invalid turn order choice"
        const val UNIT_LIMIT = "Purchase would exceed a unit limit for that type"
        const val NO_ROOM = "No room to place that unit"
        const val ILLEGAL_CARD = "That card may not be played at this time"
        const val CARD_NOT_IN_HAND = "Only the player holding a card may play it"
        const val WRONG_NUMBER_OF_UNITS = "Wrong number of units"
        const val NEED_UNITS_FOR_BATTLE = "At least one unit must be sent into battle"
        const val LEAVE_ONE_BEHIND = "At least one unit must be left behind"
        const val CHOOSE_COMMANDER = "Select one commander"
        const val CANNOT_BUY = "Card purchase not allowed"
        const val CANNOT_DRAW = "Drawing from that deck is not allowed"
        const val DESTROY_IN_FRIENDLY = "Select a friendly territory"
        const val IGNORED_FORCE_PLAY_CARD = "A card must be played"
        const val WRONG_TYPE = "Wrong territory type"
        const val SELECT_FRIENDLY = "Select a friendly territory"
        const val SELECT_WITH_COMMANDER = "Select a territory with a commander"
        const val SELECT_ENEMY = "Select an enemy territory"
        const val DESTROY_MOBILE_UNITS = "Wrong unit type"
        const val SELECT_WITH_UNITS = "Select a territory with units"

        /* Checks to see whether a territory can invade another territory
     * (either directly, through a space station, or through a card),
     * if that territory has a sufficient force (at least two mobile units),
     * if the invading player has the necessary commander(s),
     * if the defending player does not have a cease fire agreement,
     * and if the defending territory is not devastated.
     * If any condition is violated, an IllegalMoveException is thrown.
     */
        @Throws(IllegalMoveException::class)
        fun verifyInvasion(board: Board, from: Territory, to: Territory) {
            verifyIsFriendly(from, board!!.currentPlayer)
            verifyIsEnemy(to, board.currentPlayer)
            verify(
                from.hasEdgeTo(to)
                        || (to.isLandingSite
                        && from.force.specialUnits.contains(DefaultRules.SPACE_STATION))
                        || CommonBoardMethods.isInvasionAllowedByCard(board, from, to), ATTACK_NOT_PERMITTED
            )
            verify(from.force.mobileIndependentSize > 1, NOT_ENOUGH_UNITS)
            if (from.type == TerritoryType.WATER || to.type == TerritoryType.WATER) {
                verify(board.getUnitCount(from.owner, DefaultRules.NAVAL) > 0, COMMANDER_NEEDED)
            } else if (from.type == TerritoryType.MOON || to.type == TerritoryType.MOON) {
                verify(board.getUnitCount(from.owner, DefaultRules.SPACE) > 0, COMMANDER_NEEDED)
            }
            verify(
                !CommonBoardMethods.isInvasionBlockedByCard(board, from, to),
                CEASE_FIRE
            )
        }

        @JvmStatic
        @Throws(IllegalMoveException::class)
        fun verifyNotDevastated(territory: Territory?) {
            verify(!territory!!.isDevastated, DEVASTATED)
        }

        @JvmStatic
        @Throws(IllegalMoveException::class)
        fun verifyType(territory: Territory, type: TerritoryType) {
            verify(territory.type == type, WRONG_TYPE)
        }

        @JvmStatic
        @Throws(IllegalMoveException::class)
        fun verifyIsFriendly(territory: Territory, owner: Player) {
            verify(territory.owner === owner, SELECT_FRIENDLY)
        }

        @JvmStatic
        @Throws(IllegalMoveException::class)
        fun verifyIsEnemy(territory: Territory, notOwner: Player) {
            verify(territory.owner !== notOwner, SELECT_ENEMY)
        }

        @Throws(IllegalMoveException::class)
        fun verifyHasCommander(territory: Territory) {
            verify(
                territory.force.mobileForce.specialUnits.size > 0,
                SELECT_WITH_COMMANDER
            )
        }

        @JvmStatic
        @Throws(IllegalMoveException::class)
        fun verifyHasUnits(territory: Territory) {
            verify(!territory.force.mobileForce.isEmpty, SELECT_WITH_UNITS)
        }

        /* A convenience method to assert a condition. */
        @JvmStatic
        @Throws(IllegalMoveException::class)
        fun verify(condition: Boolean, message: String) {
            if (!condition) {
                throw IllegalMoveException(message)
            }
        }


    }
}