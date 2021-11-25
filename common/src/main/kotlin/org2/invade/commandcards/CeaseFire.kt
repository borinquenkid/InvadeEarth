/*
 * CeaseFire.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.*
import org2.invade.model.AutomaticCard
import org2.invade.model.BlockInvasion
import org2.invade.model.Board

/**
 *
 * @author Jonathan Crosmer
 */
class CeaseFire(requiredCommander: SpecialUnit?, powerUpCost: Int) :
    AbstractCommandCard(requiredCommander, powerUpCost, "Cease Fire"), BlockInvasion, AutomaticCard {
    private var attacker: Player? = null
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board!!.turnMode == TurnMode.ACKNOWLEDGE_INVASION && board.defendingTerritory!!.owner == board.currentPlayer)
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        player = board!!.currentPlayer
        attacker = board.attackingTerritory!!.owner
        board.cardsInPlay.add(this)
    }

    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
        if (board!!.turnMode == TurnMode.DECLARE_FREE_MOVES) {
            board.cardsInPlay.remove(this)
        }
    }

    override fun getName(hidden: Boolean, inPlay: Boolean): String {
        return if (inPlay) {
            getName(false, false) + " (" + attacker + " and " + player + ")"
        } else super.getName(hidden, inPlay)
    }

    override val whenString: String
        get() = getOnInvadeYouString(null)
    override val descriptionString: String
        get() = "Prevent the invasion.  The attacking player cannot attack any " +
                "of your territories for the rest of his/her turn."

    override fun blocks(from: Territory, to: Territory): Boolean {
        return from.owner === attacker && to.owner === player
    }
}