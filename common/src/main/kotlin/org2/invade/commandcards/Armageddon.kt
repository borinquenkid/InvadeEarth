/*
 * Armageddon.java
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
class Armageddon(requiredCommander: SpecialUnit?, powerUpCost: Int) :
    NuclearCard(requiredCommander, powerUpCost, "Armageddon"), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        SoundDriver.play("nukedan.ogg")
        board!!.sendMessage("Play nuclear cards for free before clicking 'Acknowledge'")
        board.cardsInPlay.add(this)
        for (player in board.livingPlayers) {
            var acknowledge: Any? = null
            while (acknowledge !== SpecialMove.ACKNOWLEDGE) {
                board.turnMode = TurnMode.ACKNOWLEDGE_EACH_PLAYER
                board.currentPlayer = player
                acknowledge = gameThread!!.take()
                if (acknowledge is Card) {
                    acknowledge.play(board, gameThread)
                }
            }
        }
        board.cardsInPlay.remove(this)
    }


    override val descriptionString: String
        get() = "All players, in turn order, may play any number of nuclear " +
                "command cards without paying the energy cost."
}