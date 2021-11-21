/*
 * AbstractAmoebaCard.java
 *
 * Created on March 13, 2006, 4:04 PM
 *
 */

package org2.invade.amoeba;

import org2.invade.Board;
import org2.invade.SpecialUnit;
import org2.invade.commandcards.AbstractCommandCard;

public abstract class AbstractAmoebaCard extends AbstractCommandCard {
    
    public AbstractAmoebaCard(String name) {
        super(null, 0, name);
    }
    
    public boolean canPlay(Board board) {
        return true;
    }


    public String getPlayMessage(String playerName, String name) {
        return playerName + " draws " + name;
    }

    
    public int getPowerUpCost(Board board) {
        return 0;
    }


    public SpecialUnit getRequiredCommander() {
        return null;
    }


    public String getWhenString() {
        return "Play immediately.";
    }
    
}
