/*
 * Reinforcements.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.gui.SoundDriver
import org2.invade.model.*
import org2.invade.rules.DefaultMoveVerifier
import org2.invade.thread.GameThread
import java.util.*

/**
 *
 * @author Jonathan Crosmer
 */
class Reinforcements(requiredCommander: SpecialUnit?, powerUpCost: Int, private val territoryType: TerritoryType) :
    AbstractCommandCard(requiredCommander, powerUpCost, "Reinforcements ($territoryType)") {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board!!.isBeforeFirstInvasion
                && !board.getTerritoriesOwned(board.currentPlayer, territoryType).isEmpty())
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.turnMode = TurnMode.CHOOSE_TERRITORY
        val max = Math.min(3, board.getTerritoriesOwned(board.currentPlayer, territoryType).size)
        val chosen: MutableList<Territory?> = ArrayList()
        for (i in 0 until max) {
            board.moveVerifier = object : AbstractMoveVerifier() {
                @Throws(IllegalMoveException::class)
                override fun verifyWithAssumptions(board: Board, move: Any?) {
                    (move as Territory?)?.let { territory ->
                        DefaultMoveVerifier.verifyIsFriendly(territory, board!!.currentPlayer)
                        DefaultMoveVerifier.verifyType(territory, territoryType)
                        verify(!chosen.contains(territory), "The units must be placed in different territories")
                    }
                }
            }
            val territory = gameThread!!.take() as Territory
            territory.territoryStatus = Territory.Status.REINFORCED
            board.sendMessage(territory.name + " received reinforcements")
            SoundDriver.play("armymarch.ogg")
            territory.force.addRegularUnits(1)
            chosen.add(territory)
        }
        board.moveVerifier = board.rules.getMoveVerifier()
    }

    override val descriptionString: String
        get() = ("Place 3 MODs, one each on three different "
                + territoryType.noun.toLowerCase() + " territories you " +
                "occupy.")
}