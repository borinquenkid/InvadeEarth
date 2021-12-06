/*
 * DrawEachTurn.java
 *
 * Created on March 28, 2006, 2:53 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.*
import org2.invade.commandcards.AbstractCommandCard
import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.model.PlayableDeck
import org2.invade.model.TurnMode
import org2.invade.thread.GameThread

class PandorasBox(private val drawType: PlayableDeck) : MagicCard("Pandora's Box") {
    @Throws(EndGameException::class)
    override fun doAtTurnStart(board: Board, gameThread: GameThread) {
        if (!drawType.cards.isEmpty()) {
            val card = drawType.draw() as? AbstractCommandCard
                ?: // should never happen
                return
            val playableCard = card
            getPlayer()!!.cards.add(playableCard)
            val cost = playableCard.getPowerUpCost(board!!)
            getPlayer()!!.addEnergy(cost)
            val required = playableCard.requiredCommander
            playableCard.requiredCommander = null
            val mode = board.turnMode
            board.turnMode = TurnMode.ACKNOWLEDGE_EACH_PLAYER
            val canPlay = playableCard.canPlay(board)
            playableCard.requiredCommander = required
            board.turnMode = mode
            if (canPlay) {
                board.sendMessage("Pandora's Box is opened!")
                playableCard.play(board, gameThread!!)
            } else {
                // don't let them keep the energy if they don't play the card
                getPlayer()!!.addEnergy(-cost)
                getPlayer()!!.cards.remove(playableCard)
                drawType.discard(playableCard)
            }
        }
    }

    override val descriptionString: String
        get() = ("Draw a " + drawType.name
                + " card at the start of each of your turns.  Play that card immediately"
                + " without sacrificing any faith tokens.")
}