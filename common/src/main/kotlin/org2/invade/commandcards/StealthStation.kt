/*
 * StealthMODs.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */
package org2.invade.commandcards

import org2.invade.gui.SoundDriver
import org2.invade.model.*
import org2.invade.rules.DefaultRules
import org2.invade.thread.GameThread
import java.util.*

/**
 *
 * @author Jonathan Crosmer
 */
class StealthStation(requiredCommander: SpecialUnit?, powerUpCost: Int, private val territoryType: TerritoryType) :
    AbstractCommandCard(requiredCommander, powerUpCost, "Stealth Station"), AutomaticCard {
    override fun canPlay(board: Board): Boolean {
        return (super.canPlay(board)
                && board!!.turnMode == TurnMode.ACKNOWLEDGE_INVASION && board.defendingTerritory!!.owner == board.currentPlayer && board.defendingTerritory!!.type == TerritoryType.LAND && (DefaultRules.SPACE_STATION.maxTotal < 0
                || board.getUnitCount(null, DefaultRules.SPACE_STATION) < DefaultRules.SPACE_STATION.maxTotal)
                && (DefaultRules.SPACE_STATION.maxOwnable < 0
                || board.getUnitCount(
            board.defendingTerritory!!.owner,
            DefaultRules.SPACE_STATION
        ) < DefaultRules.SPACE_STATION.maxOwnable)
                && (DefaultRules.SPACE_STATION.maxPerTerritory < 0
                || Collections.frequency(
            board.defendingTerritory!!.force.specialUnits,
            DefaultRules.SPACE_STATION
        ) < DefaultRules.SPACE_STATION.maxPerTerritory))
    }

    override fun doAction(board: Board, gameThread: GameThread) {
        board!!.defendingTerritory!!.force.specialUnits.add(DefaultRules.SPACE_STATION)
        board.defendingTerritory!!.territoryStatus = Territory.Status.REINFORCED
        SoundDriver.play("warning_horndan.wav")
    }

    override val whenString: String
        get() = getOnInvadeYouString(territoryType)
    override val descriptionString: String
        get() = "Place a space station in the defending " +
                territoryType.noun.toLowerCase() + " territory."
}