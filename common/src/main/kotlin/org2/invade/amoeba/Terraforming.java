/*
 * Terraforming.java
 *
 * Created on March 14, 2006, 10:14 AM
 *
 */

package org2.invade.amoeba;

import org2.invade.AbstractMoveVerifier;
import org2.invade.Board;
import org2.invade.EndGameException;
import org2.invade.GameThread;
import org2.invade.IllegalMoveException;
import org2.invade.Territory;
import org2.invade.TurnMode;
import org2.invade.rules.DefaultMoveVerifier;

public class Terraforming extends AbstractAmoebaCard {
    
    public Terraforming() {
        super("Terraforming");
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        boolean exists = false;
        for( Territory territory : board.getTerritories() ) {
            if( territory.isDevastated() ) {
                exists = true;
            }
        }
        if( ! exists ) {
            return;
        }
        board.sendMessage("Select a devastated territory");        
        board.setTurnMode(TurnMode.CHOOSE_TERRITORY);
        board.setMoveVerifier(new AbstractMoveVerifier(){
            public void verifyWithAssumptions(Board board, Object move)
            throws IllegalMoveException {
                Territory territory = (Territory)move;
                DefaultMoveVerifier.verify(territory.isDevastated(), "Select a devastated territory");
            }
        });
        Territory territory = (Territory)gameThread.take();
        board.setMoveVerifier(board.getRules().getMoveVerifier());
        board.sendMessage(territory.getName() + " is restored");
        territory.setDevastated(false, board);
    }
    
}
