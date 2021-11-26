/*
 * AbstractMiracleCard.java
 *
 * Created on February 24, 2006, 2:02 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.SpecialUnit
import org2.invade.commandcards.AbstractCommandCard

abstract class AbstractMiracleCard(requiredUnit: SpecialUnit?, powerUpCost: Int, name: String?) :
    AbstractCommandCard(requiredUnit, powerUpCost, name!!) {
    override fun getPlayMessage(playerName: String, name: String): String? {
        return (playerName + ", by the " + requiredCommander
                + ", invokes " + name)
    }
}