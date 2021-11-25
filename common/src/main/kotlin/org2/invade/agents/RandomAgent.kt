/*
 * LazyRandomAgent.java
 *
 * Created on August 3, 2005, 10:15 AM
 *
 */
package org2.invade.agents

import org2.invade.*
import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.model.Card
import java.util.*

open class RandomAgent : LazyRandomAgent() {
    override fun toString(): String {
        return "Random Agent"
    }

    var minRandomAttacksPerTurn = 3
    var maxRandomAttacksPerTurn = 6
    private var attacksThisTurn = 0
    override fun getMove(board: Board): Any? {
        val card = playCard(board)
        if (card != null) {
            return card
        }
        if (board!!.turnMode == TurnMode.DECLARE_INVASIONS) {
            if (attacksThisTurn >= maxRandomAttacksPerTurn) {
                return SpecialMove.END_MOVE
            }
            val myTerritories = board.getTerritoriesOwned(board.currentPlayer)
            Collections.shuffle(myTerritories)
            for (mine in myTerritories) {
                val enemyTerritories: MutableList<Territory?> = ArrayList(
                    board.territories
                )
                enemyTerritories.removeAll(myTerritories)
                Collections.shuffle(enemyTerritories)
                for (enemy in enemyTerritories) {
                    val invasion = TerritoryDuple(mine, enemy)
                    if (board.moveVerifier.isLegal(board, invasion)) {
                        attacksThisTurn++
                        return invasion
                    }
                }
            }
        } else if (board.turnMode == TurnMode.BUY_CARDS) {
            val decks: List<PlayableDeck?> = ArrayList(
                board.decks
            )
            Collections.shuffle(decks)
            for (deck in decks) {
                if (deck!!.canBuy(board)) {
                    return deck
                }
            }
        } else if (board.turnMode == TurnMode.BUY_UNITS) {
            val units: List<SpecialUnit?> = ArrayList(
                board.rules.unitsForPurchase
            )
            Collections.shuffle(units)
            for (unit in units) {
                if (board.moveVerifier.isLegal(board, unit)) {
                    return unit
                }
            }
        } else if (board.turnMode == TurnMode.REINFORCEMENTS) {
            attacksThisTurn = maxRandomAttacksPerTurn -
                    random.nextInt(
                        maxRandomAttacksPerTurn
                                - minRandomAttacksPerTurn + 1
                    ) - minRandomAttacksPerTurn
        } else if (board.turnMode == TurnMode.CHOOSE_PLAYER) {
            val players: List<Player?> = ArrayList(
                board.players
            )
            Collections.shuffle(players)
            for (player in players) {
                if (board.moveVerifier.isLegal(board, player)) {
                    return player
                }
            }
        } else if (board.turnMode == TurnMode.CHOOSE_TERRITORY) {
            val territories: List<Territory?> = ArrayList(
                board.territories
            )
            Collections.shuffle(territories)
            for (territory in territories) {
                if (board.moveVerifier.isLegal(board, territory)) {
                    return territory
                }
            }
        }
        return super.getMove(board)
    }

    protected open fun playCard(board: Board): Card? {
        for (card in board!!.currentPlayer.cards) {
            if (card is AutomaticCard
                && board.moveVerifier.isLegal(board, card)
            ) {
                return card
            }
        }
        return null
    }
}