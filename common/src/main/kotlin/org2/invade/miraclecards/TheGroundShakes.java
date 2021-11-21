/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */

package org2.invade.miraclecards;

import org2.invade.AutomaticCard;
import org2.invade.Board;
import org2.invade.Continent;
import org2.invade.EndGameException;
import org2.invade.GameThread;
import org2.invade.Territory;
import org2.invade.rules.GodstormRules;

public class TheGroundShakes extends DeathCard implements AutomaticCard {
    
    public TheGroundShakes(int powerUpCost) {
        super(powerUpCost, "The Ground Shakes");
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        Continent target = board.getContinents().get(
                board.getRandom().nextInt(board.getContinents().size()));
        board.sendMessage("A great earthquake strikes " + target.getName());
        
        if( GodstormRules.checkForBlock(board, gameThread) ) {
            return;
        }
        for( Territory territory : board.getContinent(target) ) {
            int destroy = territory.getForce().getRegularUnits() / 2;
            territory.getForce().addRegularUnits(- destroy);
            Heaven.getHeaven(board, territory.getOwner()).addUnits(destroy);
            territory.update();
        }
    }
    
    public String getDescriptionString() {
        return "Choose a continent randomly.  Halve the number of armies in each "
                + "territory on that continent.";
    }
    
}
