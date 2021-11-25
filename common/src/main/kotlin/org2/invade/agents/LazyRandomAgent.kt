/*
 * LazyRandomAgent.java
 *
 * Created on August 3, 2005, 10:15 AM
 *
 */
package org2.invade.agents

import org2.invade.*
import org2.invade.model.Board
import java.util.*

open class LazyRandomAgent : LazyAgent() {
    override fun toString(): String {
        return "Lazy Random Agent"
    }

    @JvmField
    protected var random = Random()
    override fun getMove(board: Board): Any? {
        if (board!!.turnMode == TurnMode.CLAIM_TERRITORIES) {
            val territories = board.getTerritoriesOwned(Player.NEUTRAL, TerritoryType.LAND)
            return territories[random.nextInt(territories.size)]
        } else if (board.turnMode == TurnMode.REINFORCEMENTS || board.turnMode == TurnMode.EVEN_REINFORCEMENTS) {
            /* This agent will always place one unit at a time.  The
             * GameAlgorithm should allow the agent to move again until
             * units are exhausted.  This will insure that the agent will
             * always be able to place all of the available units. */
            val force = board.currentPlayer.reinforcements!!.oneUnit
            val territories = board.getTerritoriesOwned(board.currentPlayer).toMutableList()
            var territory: Territory?
            var placement: ForcePlacement
            do {
                territory = territories.removeAt(random.nextInt(territories.size))
                placement = ForcePlacement(territory, force)
            } while (!board.moveVerifier.isLegal(board, placement))
            return placement
        } else if (board.turnMode == TurnMode.BID) {
            return Integer.valueOf(random.nextInt(board.currentPlayer.energy + 1))
        } else if (board.turnMode == TurnMode.CHOOSE_ORDER) {
            return board.turnChoices[random.nextInt(board.turnChoices.size)]
        } else if (board.turnMode == TurnMode.DRAW_CARD) {
            // Shuffle the deck order so we do not choose the same deck each time
            val shuffledDecks: List<PlayableDeck?> = ArrayList(
                board.decks
            )
            Collections.shuffle(shuffledDecks)
            for (deck in shuffledDecks) {
                if (deck!!.canDraw(board)) {
                    return deck
                }
            }
            return SpecialMove.END_MOVE
        } else if (board.turnMode == TurnMode.FORCE_PLAY_CARD) {
            // Play the first card possible
            for (card in board.currentPlayer.cards) {
                if (board.moveVerifier.isLegal(board, card)) {
                    return card
                }
            }
        } else if (board.turnMode == TurnMode.DESTROY_A_REGULAR_UNIT) {
            val territories = board.getTerritoriesOwned(board.currentPlayer)
            Collections.shuffle(territories)
            for (territory in territories) {
                if (territory!!.force.getRegularUnits() > 0) {
                    return territory
                }
            }
        } else if (board.turnMode == TurnMode.CHOOSE_COMMANDER) {
            for (unit in board.defendingTerritory!!.force.specialUnits) {
                val force = Force()
                force.specialUnits.add(unit)
                if (board.moveVerifier.isLegal(board, force)) {
                    return force
                }
            }
        } else if (board.turnMode == TurnMode.CHOOSE_TERRITORY) {
            for (territory in board.territories) {
                if (board.moveVerifier.isLegal(board, territory)) {
                    return territory
                }
            }
        } else if (board.turnMode == TurnMode.CHOOSE_YES_NO) {
            return SpecialMove.YES
        }
        return super.getMove(board)
    }
}