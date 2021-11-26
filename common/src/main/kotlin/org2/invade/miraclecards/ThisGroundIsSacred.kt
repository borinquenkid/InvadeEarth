/*
 * ThisGroundIsSacred.java
 *
 * Created on March 22, 2006, 10:59 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.*
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import org2.invade.thread.GameThread

class ThisGroundIsSacred(powerUpCost: Int) : SkyCard(powerUpCost, "This Ground is Sacred"), BlockInvasion,
    AutomaticCard {
    private var sacred: Territory? = null

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board, gameThread)) {
            return
        }
        sacred = board.defendingTerritory
        board.cardsInPlay.add(this)
    }

    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
        if (board.turnMode == TurnMode.DECLARE_FREE_MOVES) {
            board.cardsInPlay.remove(this)
        }
    }

    override fun getName(hidden: Boolean, inPlay: Boolean): String {
        return if (inPlay) {
            getName(false, false) + " (" + sacred!!.name + ")"
        } else super.getName(hidden, inPlay)
    }

    override fun blocks(from: Territory, to: Territory): Boolean {
        return to == sacred
    }

    override val descriptionString: String
        get() = ("Stop this invasion.  The defending territory can't be "
                + "attacked this turn.")
}