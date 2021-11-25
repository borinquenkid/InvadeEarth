/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.*
import org2.invade.model.AbstractMoveVerifier
import org2.invade.model.Board
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class TheWatersBoil(powerUpCost: Int) : DeathCard(powerUpCost, "The Waters Boil") {
    override fun canPlay(board: Board): Boolean {
        if (!super.canPlay(board)) {
            return false
        }
        for (territory in board.territories) {
            for (adjacent in territory.adjacent) {
                if (territory.getEdgeType(adjacent) != null && territory.getEdgeType(adjacent) == EdgeType.SECONDARY) {
                    return true
                }
            }
        }
        return false
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board.turnMode = TurnMode.CHOOSE_TERRITORY
        board.moveVerifier = object : AbstractMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val from = move as Territory?
                var hasWaterEdge = false
                for (adjacent in from!!.adjacent) {
                    if (EdgeType.SECONDARY == from.getEdgeType(adjacent)) {
                        hasWaterEdge = true
                    }
                }
                verify(hasWaterEdge, "Choose a territory with a water connection")
            }
        }
        val from = gameThread.take() as Territory
        board.moveVerifier = object : AbstractMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val to = move as Territory?
                verify(
                    EdgeType.SECONDARY == from.getEdgeType(to!!),
                    "Choose a territory connected by water"
                )
            }
        }
        val to = gameThread.take() as Territory
        board.moveVerifier = board.rules.moveVerifier
        board.sendMessage(
            "A maelstrom arises between " + from.name
                    + " and " + to.name
        )
        if (checkForBlock(board, gameThread)) {
            return
        }
        from.setUndirectedEdge(to, EdgeType.MAELSTROM)
    }

    override val descriptionString: String
        get() = ("Choose a water connection.  Place the maelstrom marker on "
                + "the connection.  It becomes permanently impassable.")
}