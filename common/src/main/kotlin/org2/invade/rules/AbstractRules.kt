/*
 * AbstractRules.java
 *
 * Created on July 30, 2005, 9:17 PM
 *
 */
package org2.invade.rules

import org2.invade.*
import org2.invade.gui.MapIcon
import org2.invade.model.Board
import org2.invade.model.PlayableDeck
import org2.invade.model.Player
import org2.invade.model.SpecialUnit
import java.util.ArrayList
import javax.swing.Icon

/**
 *
 * @author Jonathan Crosmer
 */
abstract class AbstractRules : Rules {
    private var maxAttackDice = 3
    private var maxDefenseDice = 2
    private var allowLongFreeMoves = false
    override fun getMaxAttackDice(): Int {
        return maxAttackDice
    }

    fun setMaxAttackDice(maxAttackDice: Int) {
        this.maxAttackDice = maxAttackDice
    }

    override fun getMaxDefenseDice(): Int {
        return maxDefenseDice
    }

    fun setMaxDefenseDice(maxDefenseDice: Int) {
        this.maxDefenseDice = maxDefenseDice
    }

    override fun isAllowLongFreeMoves(): Boolean {
        return allowLongFreeMoves
    }

    fun setAllowLongFreeMoves(allowLongFreeMoves: Boolean) {
        this.allowLongFreeMoves = allowLongFreeMoves
    }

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
        return unitsForPurchase
    }

    override fun getUnitWithName(name: String): SpecialUnit {
        for (unit in unitsUsed) {
            if (unit.toString() == name) {
                return unit
            }
        }
        return SpecialUnit.UNKNOWN
    }

    override fun getCurrencyName(): String? {
        return null
    }

    override fun getTurnName(): String {
        return "Turn"
    }

    override fun canAcknowledge(board: Board, player: Player): Boolean {
        return true
    }

    override fun getDevastatedIcon(): Icon {
        return MapIcon.DEVASTATION_MARKER
    }
}