/*
 * AssembleMODs.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.gui.SoundDriver
import org2.invade.model.*
import org2.invade.rules.DefaultMoveVerifier
import org2.invade.thread.GameThread

/**
 *
 * @author Jonathan Crosmer
 */
class AssembleMODs
/** Creates a new instance of AssembleMODs  */(
    requiredCommander: SpecialUnit?,
    powerUpCost: Int,
    private val territoryType: TerritoryType
) : AbstractCommandCard(requiredCommander, powerUpCost, "Assemble MODs ($territoryType)") {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board!!.isBeforeFirstInvasion
                && !board.getTerritoriesOwned(board.currentPlayer, territoryType).isEmpty())
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.turnMode = TurnMode.CHOOSE_TERRITORY
        board.moveVerifier = object : AbstractMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                (move as Territory?)?.let { territory ->
                    DefaultMoveVerifier.verifyIsFriendly(territory, board!!.currentPlayer)
                    DefaultMoveVerifier.verifyType(territory, territoryType)
                }
            }
        }
        val territory = gameThread!!.take() as Territory
        board.moveVerifier = board.rules.getMoveVerifier()
        territory.force.addRegularUnits(3)
        territory.territoryStatus = Territory.Status.REINFORCED
        SoundDriver.play("armymarch.ogg")
        board.sendMessage(territory.name + " received reinforcements")
    }

    override val descriptionString: String
        get() = ("Place 3 MODs on any one "
                + territoryType.noun.toLowerCase() + " territory you " +
                "occupy.")
}