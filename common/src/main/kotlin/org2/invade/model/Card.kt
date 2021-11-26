/*
 * Card.java
 *
 * Created on July 10, 2005, 5:20 PM
 *
 */
package org2.invade.model

import org2.invade.gui.MapCanvas
import org2.invade.thread.GameThread
import java.awt.Frame
import kotlin.Throws

/**
 *
 * @author Jonathan Crosmer
 */
interface Card {
    fun canPlay(board: Board): Boolean

    @Throws(EndGameException::class)
    fun play(board: Board, gameThread: GameThread)
    fun getName(hidden: Boolean, inPlay: Boolean): String
     var deck: PlayableDeck?
        get() = deck
        set(value) {this.deck = value}
    fun displayCard(parent: Frame, mapCanvas: MapCanvas)

    /* Some cards may be "active" for a period of time.  The GameThread should
     * regularly call checkForAction() on each card that is active, that is,
     * whenever there exists a possibility that the rules allow an active card 
     * to perform some action.
     * The getPlayer() method returns the target player for cards that have
     * such a target; this information might be used to determine whether a
     * card should be "hidden" from the current player or to block or allow
     * certain moves.
     */
    @Throws(EndGameException::class)
    fun checkForAction(board: Board, gameThread: GameThread)
    var player: Player
        get() = player
        set(value) {this.player = value}

    /* When a card is active, it can be displayed at any time.  This method
     * allows display to be restricted.  Most cards should return true so that
     * players can view them.  Cards that are placed "face down" (like 
     * Secret Missions) should return false during the turn of a player not
     * authorized to view them. */
    fun canDisplayWhenActive(board: Board): Boolean
}