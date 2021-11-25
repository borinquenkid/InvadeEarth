/*
 * MODReduction.java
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
class MODReduction(requiredCommander: SpecialUnit?, powerUpCost: Int) :
    AbstractCommandCard(requiredCommander, powerUpCost, "MOD Reduction"), AutomaticCard {
    override fun canPlay(board: Board): Boolean {
        return super.canPlay(board) && board!!.isBeforeFirstInvasion
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.sendMessage(
            "At an international summit, all leaders agree to " +
                    "decommission MOD units"
        )
        board.sendMessage("Click territories to remove units one at a time")
        val current = board.currentPlayer
        for (player in board.livingPlayers) {
            if (player !== current) {
                CommonBoardEvents.removeMODs(board, gameThread, player, 4)
            }
        }
        CommonBoardEvents.removeMODs(board, gameThread, current, 2)
    }

    override val descriptionString: String
        get() = "All of your opponents must remove 4 MODs in turn order.  " +
                "Then you remove 2 MODs."
}