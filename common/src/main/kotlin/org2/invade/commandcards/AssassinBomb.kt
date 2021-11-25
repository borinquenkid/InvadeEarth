/*
 * AssassinBomb.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.*
import org2.invade.model.AbstractMoveVerifier
import org2.invade.model.Board
import org2.invade.model.CommonBoardMethods
import org2.invade.rules.DefaultMoveVerifier


/**
 *
 * @author Jonathan Crosmer
 */
class AssassinBomb(requiredCommander: SpecialUnit?, powerUpCost: Int) :
    NuclearCard(requiredCommander, powerUpCost, "Assassin Bomb") {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && CommonBoardMethods.areEnemyCommanders(board, board!!.currentPlayer))
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.turnMode = TurnMode.CHOOSE_TERRITORY
        board.moveVerifier = object : AbstractMoveVerifier() {
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                (move as Territory?)?.let{ territory ->
                    DefaultMoveVerifier.verifyIsEnemy(territory, board!!.currentPlayer)
                    DefaultMoveVerifier.verifyHasCommander(territory)
                    DefaultMoveVerifier.verifyNotDevastated(territory)
                }
            }

        }
        val territory = gameThread!!.take() as Territory
        board.moveVerifier = board.rules.moveVerifier
        board.defendingTerritory = territory
        board.turnMode = TurnMode.CHOOSE_COMMANDER
        val force = gameThread.take() as Force
        val unit = force.specialUnits[0]
        if (board.random.nextInt(4) != 0) {
            territory.force.subtract(force)
            territory.update()
            territory.territoryStatus = Territory.Status.DAMAGED
            board.sendMessage(unit.toString() + " was assassinated in " + territory.name)
            SoundDriver.play("bombtiqdan.ogg")
        } else {
            board.sendMessage(
                "An assassination attempt against "
                        + unit.toString() + " in " + territory.name + " failed"
            )
        }
    }


    override val descriptionString: String
        get() = "Choose an opponent's commander.  Roll an 8-sided die.  If " +
                "you roll a 3 or higher destroy the chosen commander."
}