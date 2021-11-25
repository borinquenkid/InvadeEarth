/*
 * InvadeEarth.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.*
import org2.invade.model.AllowInvasion
import org2.invade.model.AutomaticCard
import org2.invade.model.Board

/**
 *
 * @author Jonathan Crosmer
 */
class InvadeEarth(requiredCommander: SpecialUnit?, powerUpCost: Int) :
    AbstractCommandCard(requiredCommander, powerUpCost, "Invade Earth"), AllowInvasion, AutomaticCard {
    private var territory: Territory? = null
    override fun canPlay(board: Board): Boolean {
        return super.canPlay(board) && board!!.isBeforeFirstInvasion
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        territory = board!!.getTerritoryDeck(TerritoryType.LAND).drawNotOwnedBy(
            board.currentPlayer
        )
        if (territory != null) {
            board.sendMessage(
                territory!!.name + " is vulnerable to an " +
                        "attack from space"
            )
            board.cardsInPlay.add(this)
            checkForAction(board, gameThread)
        }
    }

    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
        if (board!!.turnMode == TurnMode.DECLARE_FREE_MOVES) {
            board.getTerritoryDeck(TerritoryType.LAND).discard(territory)
            board.cardsInPlay.remove(this)
        }
    }

    override fun allows(from: Territory, to: Territory): Boolean {
        return from.type == TerritoryType.MOON && to == territory
    }

    override fun getName(hidden: Boolean, inPlay: Boolean): String {
        return if (inPlay) {
            getName(false, false) + " (" + territory!!.name + ")"
        } else super.getName(hidden, inPlay)
    }

    override val descriptionString: String
        get() = "Turn over land territory cards until you turn over a " +
                "territory you do not occupy.  During this turn you may " +
                "attack this land territory from any moon territories you " +
                "occupy."
}