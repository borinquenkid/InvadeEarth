/*
 * EnemiesConvert.java
 *
 * Created on March 22, 2006, 9:37 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.thread.GameThread
import org2.invade.rules.GodstormRules.Companion.checkForBlock

class EnemiesConvert(powerUpCost: Int, private val strength: Int) : SkyCard(powerUpCost, "Enemies Convert"),
    AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        val convert = Math.min(strength, board.attackingTerritory!!.force.getRegularUnits())
        board.sendMessage(
            "Armies rebel and join "
                    + board.defendingTerritory!!.owner.name
                    + " (" + convert + ")"
        )
        if (checkForBlock(board, gameThread)) {
            return
        }
        board.attackingTerritory!!.force.addRegularUnits(-convert)
        board.defendingTerritory!!.force.addRegularUnits(convert)
        board.attackingTerritory!!.update()
    }

    override val descriptionString: String
        get() = ("Destroy " + strength + " armies in the attacking territory "
                + "and gain " + strength + " of your armies in the defending "
                + "territory.  The destroyed armies don't go to the Underworld.")
}