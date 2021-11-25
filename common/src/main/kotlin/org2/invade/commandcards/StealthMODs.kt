/*
 * StealthMODs.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.*
import org2.invade.model.AutomaticCard
import org2.invade.model.Board

/**
 *
 * @author Jonathan Crosmer
 */
class StealthMODs(requiredCommander: SpecialUnit?, powerUpCost: Int, private val territoryType: TerritoryType) :
    AbstractCommandCard(requiredCommander, powerUpCost, "Stealth MODs ($territoryType)"), AutomaticCard {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board!!.turnMode == TurnMode.ACKNOWLEDGE_INVASION && board.defendingTerritory!!.owner != Player.NEUTRAL
                && board.defendingTerritory!!.type == territoryType)
    }

    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.defendingTerritory!!.force.addRegularUnits(3)
        board.defendingTerritory!!.territoryStatus = Territory.Status.REINFORCED
        SoundDriver.play("warning_horndan.wav")
    }

    override val whenString: String
        get() = getOnInvasionString(territoryType)
    override val descriptionString: String
        get() = ("Place 3 additional defending MODs in the defending "
                + territoryType.noun.toLowerCase() + " territory.")
}