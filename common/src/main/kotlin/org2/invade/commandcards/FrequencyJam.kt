/*
 * ScoutForces.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.gui.SoundDriver
import org2.invade.model.*
import org2.invade.thread.GameThread

/**
 *
 * @author Jonathan Crosmer
 */
class FrequencyJam(requiredCommander: SpecialUnit, powerUpCost: Int) :
    AbstractCommandCard(requiredCommander, powerUpCost, "Frequency Jam ($requiredCommander)"), BlockCards {
    override fun canPlay(board: Board): Boolean {
        return super.canPlay(board) && board!!.isBeforeFirstInvasion
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.turnMode = TurnMode.CHOOSE_PLAYER
        val player = gameThread!!.take() as Player
        setPlayer(player)
        board.sendMessage(player!!.name + " experiences a communications failure")
        board.cardsInPlay.add(this)
        SoundDriver.play("interference.wav")
    }

    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
        if (board!!.turnMode == TurnMode.DECLARE_FREE_MOVES) {
            board.cardsInPlay.remove(this)
        }
    }

    override fun getName(hidden: Boolean, inPlay: Boolean): String {
        return if (inPlay) {
            getName(false, false) + " (on " + getPlayer() + ")"
        } else super.getName(hidden, inPlay)
    }

    override val descriptionString: String
        get() = "Choose a player.  The chosen player cannot play command cards " +
                "during your turn."
}