/*
 * ThisGroundIsSacred.java
 *
 * Created on March 22, 2006, 10:59 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.*
import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class FireSearsTheSky(powerUpCost: Int, private val strength: Int) : SkyCard(powerUpCost, "Fire Sears the Sky"),
    GodswarBonus, AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board, gameThread)) {
            return
        }
        player = board.currentPlayer
        board.cardsInPlay.add(this)
    }

    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
        if (board!!.turnMode == TurnMode.DECLARE_FREE_MOVES) {
            board.cardsInPlay.remove(this)
        }
    }

    override fun getGodswarBonusValue(player: Player): Int {
        return if (player !== this.player) {
            0
        } else strength
    }

    override val descriptionString: String
        get() = ("Add +" + strength + " to the result of any godswar battles "
                + "you fight until the end of this turn.")
}