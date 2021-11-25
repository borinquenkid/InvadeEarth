/*
 * RuleCard.java
 *
 * Created on June 1, 2006, 1:11 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.*
import org2.invade.model.Board
import org2.invade.model.Card
import java.awt.Frame

abstract class RuleCard : Card {
    override fun canDisplayWhenActive(board: Board): Boolean {
        return false
    }

    override fun canPlay(board: Board): Boolean {
        return true
    }

    override fun displayCard(parent: Frame, mapCanvas: MapCanvas) {}
    override var deck: PlayableDeck?
        get() = null
        set(deck) {}

    @Throws(EndGameException::class)
    override fun play(board: Board, gameThread: GameThread) {
        board.cardsInPlay.add(this)
    }
}