/*
 * EnemiesConvert.java
 *
 * Created on March 22, 2006, 9:37 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.thread.GameThread

import kotlin.Throws

class ChampionsArise(powerUpCost: Int) : HeroesAreBorn(powerUpCost, 0, "Champions Arise") {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        strength = board!!.currentPlayer.energy / 2
        super.doAction(board, gameThread)
    }

    override val descriptionString: String
        get() = ("Gain 1 army for every 2 faith tokens you have.  (You don't "
                + "have to sacrifice the tokens.)  Place the armies in any "
                + "one territory you control.")
}