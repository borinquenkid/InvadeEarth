/*
 * AbstractMissionCard.java
 *
 * Created on July 10, 2005, 5:30 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.gui.MapCanvas
import org2.invade.model.*
import org2.invade.rules.GodstormRules
import org2.invade.thread.GameThread
import java.awt.Frame

/**
 *
 * @author Jonathan Crosmer
 */
class Heaven : Card, AllowInvasion {
    private var deck: PlayableDeck? = null
    private var player: Player? = null
    var units = 0

    override fun getPlayer(): Player? {
        return player
    }
    override fun canPlay(board: Board): Boolean {
        return true
    }

    override fun getDeck(): PlayableDeck? {
        return deck
    }

    override fun setDeck(deck: PlayableDeck) {
        this.deck = deck
    }

    /* Play and doAction should only be called by a GameThread. */
    @Throws(EndGameException::class)
    override fun play(board: Board, gameThread: GameThread) {
        this.player = board.currentPlayer
        board.cardsInPlay.add(this)
    }

    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
    }

    override fun getName(hidden: Boolean, inPlay: Boolean): String {
        return "Heaven ($player: $units)"
    }

    override fun toString(): String {
        return getName(false, false)
    }

    val descriptionString: String
        get() = ""

    override fun displayCard(parent: Frame, mapCanvas: MapCanvas) {}
    override fun canDisplayWhenActive(board: Board): Boolean {
        return false
    }

    fun addUnits(units: Int) {
        this.units += units
    }

    override fun allows(from: Territory, to: Territory): Boolean {
        return (from.type === TerritoryType.HEAVEN
                && to.force.specialUnits.contains(GodstormRules.GATE))
    }

    companion object {
        private val VOID_HEAVEN = Heaven()

        @JvmStatic
        fun getHeaven(board: Board, player: Player): Heaven {
            for (card in board.cardsInPlay) {
                if (card is Heaven
                    && card.getPlayer() === player
                ) {
                    return card
                }
            }
            return VOID_HEAVEN
        }
    }

    /**
     * Creates a new instance of Card
     */
    init {
        deck = null
        units = 0
    }
}