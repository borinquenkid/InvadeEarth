/*
 * LavaErupts.java
 *
 * Created on March 22, 2006, 11:17 AM
 *
 */
package org2.invade.miraclecards

import org2.invade.miraclecards.Heaven.Companion.getHeaven
import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.model.Territory
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import org2.invade.thread.GameThread

class LavaErupts(powerUpCost: Int, private val strength: Int) : SkyCard(powerUpCost, "Lava Erupts"), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board, gameThread)) {
            return
        }
        erupt(board, board.attackingTerritory!!)
        for (territory in board.attackingTerritory!!.adjacent) {
            erupt(board, territory)
        }
    }

    private fun erupt(board: Board, territory: Territory) {
        val effect = Math.min(
            board.random.nextInt(strength) + 1,
            territory.force.getRegularUnits()
        )
        board.sendMessage(
            "Lava erupts in " + territory.name + " ("
                    + effect + ")"
        )
        territory.force.addRegularUnits(-effect)
        getHeaven(board, territory.owner).addUnits(effect)
        territory.update()
    }

    override val descriptionString: String
        get() = ("Roll one of the dice and destroy that many armies in the "
                + "attacking territory.  Repeat this for each adjacent "
                + "territory (including the defending territory).")
}