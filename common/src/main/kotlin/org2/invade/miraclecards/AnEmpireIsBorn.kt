/*
 * EnemiesConvert.java
 *
 * Created on March 22, 2006, 9:37 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.*
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import org2.invade.rules.GodstormRules
import org2.invade.thread.GameThread
import kotlin.Throws

class AnEmpireIsBorn(powerUpCost: Int) : WarCard(powerUpCost, "An Empire is Born"), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board!!, gameThread)) {
            return
        }
        board.currentPlayer.reinforcements!!.specialUnits.add(temple)
        CommonBoardEvents.placeReinforcements(board, gameThread)
    }

    override val descriptionString: String
        get() = "Place a temple in any territory you control."

    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && (board!!.getUnitCount(board.currentPlayer, GodstormRules.TEMPLE)
                < GodstormRules.TEMPLE.maxOwnable
                || GodstormRules.TEMPLE.maxOwnable < 0)
                && CommonBoardMethods.hasRoomFor(
            board, GodstormRules.TEMPLE,
            board.getTerritoriesOwned(board.currentPlayer, TerritoryType.LAND), 1
        ))
    }

    companion object {
        private val temple = GodstormRules.TEMPLE
    }
}