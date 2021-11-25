/*
 * HiddenEnergy.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.*
import org2.invade.model.AutomaticCard
import org2.invade.model.Board

/**
 *
 * @author Jonathan Crosmer
 */
class HiddenEnergy(requiredCommander: SpecialUnit?, powerUpCost: Int, private val territoryType: TerritoryType) :
    AbstractCommandCard(requiredCommander, powerUpCost, "Hidden Energy"), AutomaticCard {
    private var territory: Territory? = null
    override fun canPlay(board: Board): Boolean {
        return super.canPlay(board) && board!!.isBeforeFirstInvasion
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        player = board!!.currentPlayer
        territory = board.getTerritoryDeck(territoryType).draw()
        if (territory != null) {
            board.sendMessage(territory!!.name + " contains hidden energy")
            board.cardsInPlay.add(this)
            checkForAction(board, gameThread)
        }
    }

    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
        board!!.getTerritoryDeck(territoryType).discard(territory)
        if (territory!!.owner === player) {
            player!!.addEnergy(4)
            board.sendMessage("Hidden energy sources were harvested")
            board.cardsInPlay.remove(this)
        } else if (board.turnMode == TurnMode.DECLARE_FREE_MOVES) {
            board.cardsInPlay.remove(this)
        }
    }

    override fun getName(hidden: Boolean, inPlay: Boolean): String {
        return if (inPlay) {
            getName(false, false) + " (" + territory!!.name + ")"
        } else super.getName(hidden, inPlay)
    }

    override val descriptionString: String
        get() = "Draw a " + territoryType.noun.toLowerCase() + " card.  " +
                "If you occupy this water territory at the end of your turn, " +
                "collect 4 energy.  Discard the territory card at the end of " +
                "this turn."
}