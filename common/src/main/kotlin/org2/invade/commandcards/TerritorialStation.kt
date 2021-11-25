/*
 * TerritorialStation.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.*
import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.model.CommonBoardEvents
import org2.invade.model.CommonBoardMethods
import org2.invade.rules.DefaultRules

/**
 *
 * @author Jonathan Crosmer
 */
class TerritorialStation(requiredCommander: SpecialUnit?, powerUpCost: Int) :
    AbstractCommandCard(requiredCommander, powerUpCost, "Territorial Station"), AutomaticCard {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board!!.isBeforeFirstInvasion
                && (board.getUnitCount(board.currentPlayer, DefaultRules.SPACE_STATION)
                < DefaultRules.SPACE_STATION.maxOwnable
                || DefaultRules.SPACE_STATION.maxOwnable < 0)
                && CommonBoardMethods.hasRoomFor(
            board, DefaultRules.SPACE_STATION,
            board.getTerritoriesOwned(board.currentPlayer, TerritoryType.LAND), 1
        ))
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.currentPlayer.reinforcements!!.specialUnits.add(DefaultRules.SPACE_STATION)
        CommonBoardEvents.placeReinforcements(board, gameThread)
    }

    override val descriptionString: String
        get() = "Place a space station on any land territory you occupy."
}