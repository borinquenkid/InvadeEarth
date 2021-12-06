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
class ScoutForces(requiredCommander: SpecialUnit?, powerUpCost: Int, private val territoryType: TerritoryType) :
    AbstractCommandCard(requiredCommander, powerUpCost, "Scout Forces"), AutomaticCard {
    private var territory: Territory? = null
    override fun canPlay(board: Board): Boolean {
        return super.canPlay(board) && board!!.isBeforeFirstInvasion
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        setPlayer(board!!.currentPlayer)
        territory = board.getTerritoryDeck(territoryType).draw()
        if (territory != null) {
            board.cardsInPlay.add(this)
            checkForAction(board, gameThread)
        }
    }

    @Throws(EndGameException::class)
    override fun checkForAction(board: Board, gameThread: GameThread) {
        if (territory!!.owner === getPlayer()) {
            board!!.sendMessage(getPlayer()!!.name + " recovers scouts in " + territory!!.name)
            territory!!.territoryStatus = Territory.Status.REINFORCED
            SoundDriver.play("armymarch.ogg")
            territory!!.force.addRegularUnits(5)
            board.cardsInPlay.remove(this)
            board.getTerritoryDeck(territoryType).discard(territory)
        }
    }

    override fun getName(hidden: Boolean, inPlay: Boolean): String {
        if (inPlay && !hidden) {
            return getName(false, false) + " (" + territory!!.name + ")"
        } else if (inPlay) {
            return getName(false, false) + " (" + getPlayer()!!.name + ")"
        }
        return super.getName(hidden, inPlay)
    }

    override val descriptionString: String
        get() = "Draw a " + territoryType.noun.toLowerCase() +
                " territory card and secretly place it facedown in " +
                "front of you.  Place 5 MODs on the territory card.  When " +
                "you occupy this territory, immediately place the MODs.  " +
                "Discard the territory card."
}