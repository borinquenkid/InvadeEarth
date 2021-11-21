/*
 * ThisGroundIsSacred.java
 *
 * Created on March 22, 2006, 10:59 AM
 *
 */

package org2.invade.miraclecards;

import org2.invade.AutomaticCard;
import org2.invade.BlockInvasion;
import org2.invade.Board;
import org2.invade.EndGameException;
import org2.invade.GameThread;
import org2.invade.Territory;
import org2.invade.TurnMode;
import org2.invade.rules.GodstormRules;

public class ThisGroundIsSacred extends SkyCard implements BlockInvasion, AutomaticCard {
    
    private Territory sacred;
    
    public ThisGroundIsSacred(int powerUpCost) {
        super(powerUpCost, "This Ground is Sacred");
    }
    
    public void doAction(Board board, GameThread gameThread)
    throws EndGameException {
        if( GodstormRules.checkForBlock(board, gameThread) ) {
            return;
        }
        sacred = board.getDefendingTerritory();
        board.getCardsInPlay().add(this);
    }
    
    public void checkForAction(Board board, GameThread gameThread)
    throws EndGameException {
        if( board.getTurnMode().equals(TurnMode.DECLARE_FREE_MOVES) ) {
            board.getCardsInPlay().remove(this);
        }
    }
    
    public String getName(boolean hidden, boolean inPlay) {
        if( inPlay ) {
            return getName(false, false) + " (" + sacred.getName() + ")";
        }
        return super.getName(hidden, inPlay);
    }
    
    public boolean blocks(Territory from, Territory to) {
        return to == sacred;
    }
    
    public String getDescriptionString() {
        return "Stop this invasion.  The defending territory can't be "
                + "attacked this turn.";
    }
    
}
