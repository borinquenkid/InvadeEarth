/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */

package org2.invade.miraclecards;

import org2.invade.AutomaticCard;
import org2.invade.Board;
import org2.invade.EndGameException;
import org2.invade.GameThread;
import org2.invade.Territory;
import org2.invade.TerritoryType;
import org2.invade.rules.GodstormRules;

public class TheYoungGrowOld extends DeathCard implements AutomaticCard {
    
    public TheYoungGrowOld(int powerUpCost) {
        super(powerUpCost, "The Young Grow Old");
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        if( GodstormRules.checkForBlock(board, gameThread) ) {
            return;
        }
        for( Territory territory : board.getTerritories() ) {
            if( territory.getType() == TerritoryType.LAND
                    && territory.getForce().getRegularUnits() > 1 ) {
                territory.getForce().addRegularUnits(-1);
                Heaven.getHeaven(board, territory.getOwner()).addUnits(1);
                territory.update();
            }
        }
    }
    
    public String getDescriptionString() {
        return "Destroy 1 army in each territory that has more than 1 army.";
    }
    
}
