/*
 * DrawEachTurn.java
 *
 * Created on March 28, 2006, 2:53 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.thread.GameThread
import org2.invade.model.PlayableDeck

class DrawEachTurn(name: String?, private val drawType: PlayableDeck) : MagicCard(name) {
    @Throws(EndGameException::class)
    override fun doAtTurnStart(board: Board, gameThread: GameThread) {
        if (!drawType.cards.isEmpty()) {
            getPlayer()?.cards?.add(drawType.draw()!!)
        }
    }

    override val descriptionString: String
        get() = ("Draw a " + drawType.name
                + " card at the start of each of your turns.")
}