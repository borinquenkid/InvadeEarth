/*
 * AbstractRules.java
 *
 * Created on July 30, 2005, 9:17 PM
 *
 */
package org2.invade.rules

import org2.invade.*
import org2.invade.gui.MapIcon
import org2.invade.model.*
import java.util.ArrayList
import javax.swing.Icon

/**
 *
 * @author Jonathan Crosmer
 */
abstract class AbstractRules : Rules {
    override var maxAttackDice = 3
    override var maxDefenseDice = 2
    override var allowLongFreeMoves = false
    override var currencyName:String? = null
    override var turnName = "Turn"
    override var devastatedIcon =  MapIcon.DEVASTATION_MARKER




    override fun getStartingDecks(board: Board): List<PlayableDeck> {
        return ArrayList()
    }

    override fun getMoveVerifier(): MoveVerifier {
        return DefaultMoveVerifier()
    }

    override fun getUnitsForPurchase(): List<SpecialUnit> {
        return emptyList()
    }

    override fun getUnitsUsed(): List<SpecialUnit> {
        return getUnitsForPurchase()
    }

    override fun getUnitWithName(name: String): SpecialUnit {
        for (unit in getUnitsUsed()) {
            if (unit.toString() == name) {
                return unit
            }
        }
        return SpecialUnit.UNKNOWN
    }



    override fun canAcknowledge(board: Board, player: Player): Boolean {
        return true
    }

}