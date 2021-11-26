/*
 * NuclearCard.java
 *
 * Created on July 22, 2005, 11:14 PM
 *
 */
package org2.invade.commandcards


import org2.invade.model.Board
import org2.invade.model.CommonBoardMethods
import org2.invade.model.SpecialUnit


/**
 *
 * @author Jonathan Crosmer
 */
abstract class NuclearCard(requiredCommander: SpecialUnit?, powerUpCost: Int, name: String?) :
    AbstractCommandCard(requiredCommander, powerUpCost, name!!) {
    override fun canPlay(board: Board): Boolean {
        return super.canPlay(board) &&
                (board!!.isBeforeFirstInvasion
                        ||
                        board.lastCardUsed is Armageddon)
    }

    override fun getPowerUpCost(board: Board): Int {
        return if (CommonBoardMethods.isAnyInPlay(board, Armageddon::class.java)) {
            0
        } else super.getPowerUpCost(board)
    }
}