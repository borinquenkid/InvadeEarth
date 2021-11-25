/*
 * AlienDevastation.java
 *
 * Created on March 14, 2006, 9:09 AM
 *
 */
package org2.invade.amoeba

import org2.invade.*
import org2.invade.model.AbstractMoveVerifier
import org2.invade.model.Board
import org2.invade.rules.DefaultMoveVerifier

class AlienDevastation(private val territoryType: TerritoryType) : AbstractAmoebaCard(
    "Alien $territoryType Devastation"
) {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        val invaded = board.getTerritoryDeck(territoryType)!!.draw()
        if (invaded != null) {
            board.attackingTerritory = null
            board.defendingTerritory = invaded
            board.sendMessage("Aliens devastate " + invaded.name)
            if (board.players.contains(invaded.owner)
                && invaded.force.mobileForce.size > 0
            ) {
                val adjacent = board.getFreeMoveAdjacent(invaded)
                if (!adjacent.isEmpty()) {
                    board.sendMessage("To where will the units retreat?")
                    board.currentPlayer = invaded.owner
                    board.turnMode = TurnMode.CHOOSE_TERRITORY
                    board.moveVerifier = object : AbstractMoveVerifier() {
                        @Throws(IllegalMoveException::class)
                        override fun verifyWithAssumptions(board: Board, move: Any?) {
                            val territory = move as Territory?
                            DefaultMoveVerifier.verify(
                                adjacent.contains(territory),
                                "You may not retreat there"
                            )
                        }
                    }
                    val territory = gameThread.take() as Territory
                    board.moveVerifier = board.rules.moveVerifier
                    board.sendMessage("${territory.owner} retreats to ${territory.name}")
                    territory.force.add(invaded.force.mobileForce)
                }
            }
            invaded.force.clear()
            invaded.owner = Player.NEUTRAL
            invaded.setDevastated(true, board)
            board.getTerritoryDeck(territoryType)!!.discard(invaded)
        }
    }
}