/*
 * AbstractMissionCard.java
 *
 * Created on July 10, 2005, 5:30 PM
 *
 */
package org2.invade.classic

import org2.invade.gui.MapCanvas
import org2.invade.model.*
import org2.invade.thread.GameThread
import java.awt.Frame

/**
 *
 * @author Jonathan Crosmer
 */
abstract class AbstractMissionCard(
    protected var name: String,
    private val missionPoints: Int,
    private var deck: PlayableDeck? = null,
    private var player: Player? = null
) : Card {

    override fun getDeck(): PlayableDeck? {
        return deck
    }

    override fun setDeck(deck: PlayableDeck) {
        this.deck = deck
    }

    override fun canPlay(board: Board): Boolean {
        return true
    }

    override fun getPlayer(): Player? {
       return player
    }
    /* Play and doAction should only be called by a GameThread. */
    @Throws(EndGameException::class)
    override fun play(board: Board, gameThread: GameThread) {
        player = board!!.currentPlayer
        board.cardsInPlay.add(this)
    }

    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
        if (board!!.currentPlayer === player && isComplete(board)) {
            player!!.bonusPoints = missionPoints
            board!!.sendMessage(
                """${player.toString()} completed the Secret Mission "${getName(false, true)}"
$descriptionString"""
            )
            throw EndGameException()
        }
    }

    abstract fun isComplete(board: Board): Boolean
    override fun getName(hidden: Boolean, inPlay: Boolean): String {
        return if (hidden) {
            if (getDeck() == null) DEFAULT_DECK_NAME else deck.toString()
        } else name
    }

    override fun toString(): String {
        return getName(false, false)
    }

    open val descriptionString: String
        get() = "(No description)"

    override fun displayCard(parent: Frame, mapCanvas: MapCanvas) {
        MissionCardDisplay(parent, this).isVisible = true
    }

    override fun canDisplayWhenActive(board: Board): Boolean {
        return player === board!!.currentPlayer
    }

    companion object {
        const val DEFAULT_DECK_NAME = "Secret Mission Card"
    }

    /**
     * Creates a new instance of Card
     */
    init {
        deck = null
    }
}