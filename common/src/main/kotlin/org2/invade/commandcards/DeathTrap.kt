/*
 * DeathTrap.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.*
import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.model.CommonBoardEvents

/**
 *
 * @author Jonathan Crosmer
 */
class DeathTrap(
    requiredCommander: SpecialUnit?,
    powerUpCost: Int,
    private val territoryType: TerritoryType,
    name: String?
) : AbstractCommandCard(requiredCommander, powerUpCost, name!!), AutomaticCard {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board!!.turnMode == TurnMode.ACKNOWLEDGE_INVASION && board.defendingTerritory!!.owner == board.currentPlayer && board.defendingTerritory!!.type == territoryType)
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        SoundDriver.play("deathtrap.ogg")
        board!!.attackingTerritory!!.numberToDestroy = (board!!.attackingTerritory!!.force.mobileIndependentSize + 1) / 2
        board!!.attackingTerritory!!.territoryStatus = Territory.Status.DAMAGED
        CommonBoardEvents.checkForDestroyed(board, gameThread, board.attackingTerritory!!)
    }

    override val whenString: String
        get() = getOnInvadeYouString(territoryType)
    override val descriptionString: String
        get() = "Your opponent must destroy half the units in the invading " +
                "territory.  Round up."
}