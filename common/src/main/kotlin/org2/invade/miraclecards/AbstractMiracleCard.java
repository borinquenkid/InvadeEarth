/*
 * AbstractMiracleCard.java
 *
 * Created on February 24, 2006, 2:02 PM
 *
 */

package org2.invade.miraclecards;

import org2.invade.Board;
import org2.invade.Player;
import org2.invade.SpecialUnit;
import org2.invade.commandcards.AbstractCommandCard;

public abstract class AbstractMiracleCard extends AbstractCommandCard {
    
    public AbstractMiracleCard(SpecialUnit requiredUnit, int powerUpCost, String name) {
        super(requiredUnit, powerUpCost, name);
    }
    
    public String getPlayMessage(String playerName, String name) {
        return playerName + ", by the " + getRequiredCommander()
        + ", invokes " + name;
    }
    
    public String getWhenString() {
        return BEFORE_FIRST_INVASION;
    }
    
}
