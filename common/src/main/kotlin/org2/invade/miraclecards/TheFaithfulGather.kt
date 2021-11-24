/*
 * EnemiesConvert.java
 *
 * Created on March 22, 2006, 9:37 AM
 *
 */

package org2.invade.miraclecards;

import org2.invade.AutomaticCard;
import org2.invade.Board;
import org2.invade.EndGameException;
import org2.invade.GameThread;
import org2.invade.SpecialUnit;
import org2.invade.Territory;
import org2.invade.rules.GodstormRules;

public class TheFaithfulGather extends WarCard implements AutomaticCard {
    
    private int strength;
    
    public TheFaithfulGather(int powerUpCost, int strength) {
        super(powerUpCost, "The Faithful Gather");
        this.strength = strength;
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        if( GodstormRules.checkForBlock(board, gameThread) ) {
            return;
        }
        for(Territory territory : board.getTerritories()) {
            if(territory.getOwner() == board.getCurrentPlayer()
            && territory.getForce().getSpecialUnits().contains(GodstormRules.TEMPLE)) {
                territory.getForce().addRegularUnits(strength);
            }
        }
    }
    
    public String getDescriptionString() {
        return "Gain " + strength + " armies in each territory where you "
                + "control a temple.";
    }
    
}
