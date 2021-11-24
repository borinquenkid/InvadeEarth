/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */

package org2.invade.miraclecards;

import java.util.ArrayList;
import java.util.List;
import org2.invade.AutomaticCard;
import org2.invade.Board;
import org2.invade.Continent;
import org2.invade.EndGameException;
import org2.invade.GameThread;
import org2.invade.Player;
import org2.invade.Territory;
import org2.invade.rules.GodstormRules;

public class TheSeaIsYourTomb extends DeathCard implements AutomaticCard {
    
    private String continentName;
    
    public TheSeaIsYourTomb(int powerUpCost, String continentName) {
        super(powerUpCost, "The Sea is Your Tomb");
        this.continentName = continentName;
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        if( GodstormRules.checkForBlock(board, gameThread) ) {
            return;
        }
        
        List<Continent> remove = new ArrayList<Continent>();
        for( Continent continent : board.getContinents() ) {
            if( continent.getName().equals(continentName) ) {
                for( Territory territory : board.getContinent(continent) ) {
                    Heaven.getHeaven(board, territory.getOwner()).addUnits(
                            territory.getForce().getRegularUnits());
                    territory.getForce().clear();
                    territory.setOwner(Player.NEUTRAL);
                    territory.setDevastated(true, board);
                }
                remove.add(continent);
            }
        }
        board.getContinents().removeAll(remove);
    }
    
    public String getDescriptionString() {
        return "Sink " + continentName + ".";
    }
    
}
