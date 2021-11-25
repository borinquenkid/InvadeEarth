/*
 * EnemiesConvert.java
 *
 * Created on March 22, 2006, 9:37 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.*
import org2.invade.model.AbstractMoveVerifier
import org2.invade.model.Board
import org2.invade.rules.DefaultMoveVerifier.Companion.verifyIsFriendly
import org2.invade.rules.DefaultMoveVerifier.Companion.verifyNotDevastated
import org2.invade.rules.DefaultMoveVerifier.Companion.verifyType
import org2.invade.rules.GodstormRules.Companion.checkForBlock

open class HeroesAreBorn @JvmOverloads constructor(
    powerUpCost: Int,
    var strength: Int,
    name: String? = "Heroes are Born"
) : WarCard(powerUpCost, name) {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && !board!!.getTerritoriesOwned(board.currentPlayer, TerritoryType.LAND).isEmpty())
    }

    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.turnMode = TurnMode.CHOOSE_TERRITORY
        board.moveVerifier = object : AbstractMoveVerifier() {
            @Throws(IllegalMoveException::class)
            override fun verifyWithAssumptions(board: Board, move: Any?) {
                val territory = move as Territory?
                verifyNotDevastated(territory)
                verifyIsFriendly(territory!!, board!!.currentPlayer)
                verifyType(territory, TerritoryType.LAND)
            }
        }
        val territory = gameThread!!.take() as Territory
        board.moveVerifier = board.rules.moveVerifier
        board.sendMessage(territory.name + " received reinforcements")
        if (checkForBlock(board, gameThread)) {
            return
        }
        territory.force.addRegularUnits(strength)
    }

    override val descriptionString: String
        get() = "Gain $strength armies in any one territory of your choice."
}