/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */

package org2.invade.miraclecards;

import org2.invade.AbstractMoveVerifier;
import org2.invade.Board;
import org2.invade.CommonBoardEvents;
import org2.invade.EndGameException;
import org2.invade.GameThread;
import org2.invade.IllegalMoveException;
import org2.invade.Territory;
import org2.invade.TurnMode;
import org2.invade.rules.GodstormRules;

public class TheGodsForsakeUs extends DeathCard {
    
    public TheGodsForsakeUs(int powerUpCost) {
        super(powerUpCost, "The Gods Forsake Us");
    }
    
    public boolean canPlay(Board board) {
        if( ! super.canPlay(board) ) {
            return false;
        }
        for( Territory territory : board.getTerritories() ) {
            if( (!territory.getForce().getSpecialUnits().contains(GodstormRules.TEMPLE))
            && !territory.isPlague() ) {
                return true;
            }
        }
        return false;
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        board.setTurnMode(TurnMode.CHOOSE_TERRITORY);
        board.setMoveVerifier(new AbstractMoveVerifier() {
            public void verifyWithAssumptions(Board board, Object move)
            throws IllegalMoveException {
                Territory territory = (Territory)move;
                verify( ! territory.getForce().getSpecialUnits().contains(GodstormRules.TEMPLE),
                        "Choose a territory without a temple");
                verify( ! territory.isPlague(),
                        "Choose a territory free of the plague");
            }
        });
        Territory territory = (Territory)gameThread.take();
        board.setMoveVerifier(board.getRules().getMoveVerifier());
        board.sendMessage("Plague strikes " + territory.getName());
        
        if( GodstormRules.checkForBlock(board, gameThread) ) {
            return;
        }
        territory.setPlague(true);
        CommonBoardEvents.sufferPlague(board, territory);
    }
    
    public String getDescriptionString() {
        return "Choose a territory that doesn't contain a temple or a plague "
                + "marker.  Place the extra plague marker in that territory.  "
                + "(Halve the number of armies, rounded down, and banish all "
                + "gods in that territory immediately.)";
    }
    
}
