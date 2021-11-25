/*
 * RocketStrike.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.*
import org2.invade.model.AbstractMoveVerifier
import org2.invade.model.Board
import org2.invade.model.CommonBoardEvents
import org2.invade.rules.DefaultMoveVerifier

/**
 *
 * @author Jonathan Crosmer
 */
class RocketStrike(
    requiredCommander: SpecialUnit?, powerUpCost: Int,
    private val territoryType: TerritoryType
) : NuclearCard(requiredCommander, powerUpCost, "Rocket Strike " + territoryType.noun) {
    override fun canPlay(board: Board): Boolean {
        return super.canPlay(board) && board!!.getTerritoriesHostileTo(
            board.currentPlayer, territoryType
        ).size > 0
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.turnMode = TurnMode.CHOOSE_TERRITORY
        board.moveVerifier = object : AbstractMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                (move as Territory?)?.let { territory ->
                    DefaultMoveVerifier.verifyIsEnemy(territory, board!!.currentPlayer)
                    DefaultMoveVerifier.verifyHasUnits(territory)
                    DefaultMoveVerifier.verifyNotDevastated(territory)
                    DefaultMoveVerifier.verifyType(territory, territoryType)
                }
            }
        }
        val territory = gameThread!!.take() as Territory
        board.moveVerifier = board.rules.moveVerifier
        SoundDriver.play("rocketsdan2.ogg")
        territory.numberToDestroy = Math.min(
            board.random.nextInt(6) + 1,
            territory.force.mobileIndependentSize
        )
        territory.territoryStatus = Territory.Status.DAMAGED
        board.sendMessage(
            "Nuclear strike is launched on "
                    + territory.name + " ("
                    + territory.numberToDestroy + ")"
        )
        CommonBoardEvents.checkForDestroyed(board, gameThread, territory)
    }

    override val descriptionString: String
        get() = "Choose any opponent's " + territoryType.noun.toLowerCase() +
                " territory.  Roll a 6-sided die.  Your opponent must destroy " +
                "units equal to the number rolled in the chosen territory."
}