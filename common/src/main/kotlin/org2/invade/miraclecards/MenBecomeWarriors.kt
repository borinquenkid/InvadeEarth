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

class MenBecomeWarriors(powerUpCost: Int, private val strength: Int) : SkyCard(powerUpCost, "Men Become Warriors"),
    AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board, gameThread)) {
            return
        }
        board.defendingTerritory!!.force.addRegularUnits(strength)
    }

    override val descriptionString: String
        get() = "Gain $strength armies in the defending territory."
}