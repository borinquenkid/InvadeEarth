/*
 * SkyCard.java
 *
 * Created on March 22, 2006, 9:34 AM
 *
 */

package org2.invade.miraclecards;

import org2.invade.Board;
import org2.invade.TerritoryType;
import org2.invade.TurnMode;
import org2.invade.rules.GodstormRules;

public abstract class DeathCard extends AbstractMiracleCard {
    public DeathCard(int powerUpCost, String name) {
        super(GodstormRules.DEATH, powerUpCost, name);
    }
        
    public boolean canPlay(Board board) {
        return super.canPlay(board)
        && board.getTurnMode() == TurnMode.ACKNOWLEDGE_EACH_PLAYER;
    }
    
    public String getWhenString() {
        return "Play on your turn.";
    }    
}
