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
import java.util.*

class ParadiseIsLost(powerUpCost: Int) : DeathCard(powerUpCost, "Paradise is Lost") {
    override fun canPlay(board: Board): Boolean {
        if (!super.canPlay(board)) {
            return false
        }
        for (territory in board.territories) {
            if (territory.isPlague) {
                return true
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
                val territory = move as Territory?
                verify(
                    territory!!.isPlague,
                    "Choose a territory afflicted by the plague"
                )
            }
        }
        val old = gameThread.take() as Territory
        board.moveVerifier = board.rules.moveVerifier
        var newPlague: Territory? = null
        val discardThese: MutableList<Territory?> = ArrayList()
        while (newPlague == null) {
            newPlague = board.getTerritoryDeck(TerritoryType.LAND).draw()!!
            discardThese.add(newPlague)
            if (newPlague.isPlague) {
                newPlague = null
            }
        }
        for (territory in discardThese) {
            board.getTerritoryDeck(TerritoryType.LAND).discard(territory)
        }
        board.sendMessage("Plague strikes " + newPlague.name)
        if (checkForBlock(board, gameThread)) {
            return
        }
        old.isPlague = false
        newPlague.isPlague = true
    }

    override val descriptionString: String
        get() = ("Choose a plague marker in play.  Trun over the top card from "
                + "the territory deck and move the plague marker to the "
                + "territory shown.")
}