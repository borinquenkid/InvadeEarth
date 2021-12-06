/*
 * RuleCard.java
 *
 * Created on June 1, 2006, 1:11 PM
 *
 */
package org2.invade.miraclecards


import org2.invade.gui.MapCanvas
import org2.invade.model.*
import org2.invade.thread.GameThread
import java.awt.Frame

abstract class RuleCard : Card {
    override fun canDisplayWhenActive(board: Board): Boolean {
        return false
    }

    override fun canPlay(board: Board): Boolean {
        return true
    }

    override fun displayCard(parent: Frame, mapCanvas: MapCanvas) {}


    override fun getDeck(): PlayableDeck? {
       return null
    }

    override fun setDeck(deck: PlayableDeck) {

    }

    override fun getPlayer(): Player? {
        return Player.NEUTRAL
    }

    @Throws(EndGameException::class)
    override fun play(board: Board, gameThread: GameThread) {
        board.cardsInPlay.add(this)
    }
}