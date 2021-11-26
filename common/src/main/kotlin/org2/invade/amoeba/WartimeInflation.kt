/*
 * WartimeInflation.java
 *
 * Created on March 14, 2006, 2:48 PM
 *
 */
package org2.invade.amoeba

import org2.invade.commandcards.AbstractCommandCard
import org2.invade.model.Board
import org2.invade.model.EconomicCard
import org2.invade.model.EndGameException
import org2.invade.rules.DefaultRules
import org2.invade.thread.GameThread
import kotlin.Throws

class WartimeInflation(costShift: Int) : AbstractCommandCard(DefaultRules.DIPLOMAT, 0, "Wartime Inflation"),
    EconomicCard {
    private var costShift = 1
    private var year = 0
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        year = board!!.year
        board.cardsInPlay.add(this)
    }

    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
        if (board!!.year != year) {
            board.cardsInPlay.remove(this)
        }
    }

    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board) && board!!.isBeforeFirstInvasion
                && board.isBeforeFirstCard)
    }

    override fun getName(hidden: Boolean, inPlay: Boolean): String {
        return super.getName(false, true)
    }

    override fun getCardPriceChange(board: Board): Int {
        return costShift
    }

    override fun getCardPowerUpChange(board: Board): Int {
        return costShift
    }

    override fun getBidChange(board: Board): Int {
        return 0
    }

    override val descriptionString: String
        get() = ("For the remainder of the year, all energy costs (purchase costs"
                + " and effect costs) are increased by 1. ")
    override val whenString: String
        get() = (BEFORE_FIRST_INVASION + "You may not play this card if you have"
                + " played another Command Card this turn.")


    init {
        this.costShift = costShift
    }
}